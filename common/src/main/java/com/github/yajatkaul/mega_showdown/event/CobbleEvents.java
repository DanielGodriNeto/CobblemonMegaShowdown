package com.github.yajatkaul.mega_showdown.event;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.drop.ItemDropEntry;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.BattleFaintedEvent;
import com.cobblemon.mod.common.api.events.battles.BattleStartedPostEvent;
import com.cobblemon.mod.common.api.events.battles.BattleStartedPreEvent;
import com.cobblemon.mod.common.api.events.drops.LootDroppedEvent;
import com.cobblemon.mod.common.api.events.pokeball.ThrownPokeballHitEvent;
import com.cobblemon.mod.common.api.events.pokemon.HeldItemEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokemonCapturedEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokemonSentPostEvent;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.cobblemon.mod.common.battles.dispatch.UntilDispatch;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.MegaShowdown;
import com.github.yajatkaul.mega_showdown.advancement.AdvancementHelper;
import com.github.yajatkaul.mega_showdown.api.codec.BattleFormChange;
import com.github.yajatkaul.mega_showdown.api.codec.Effect;
import com.github.yajatkaul.mega_showdown.api.codec.HeldItemFormChange;
import com.github.yajatkaul.mega_showdown.api.codec.ZCrystal;
import com.github.yajatkaul.mega_showdown.api.event.DynamaxEndCallback;
import com.github.yajatkaul.mega_showdown.api.event.DynamaxStartCallback;
import com.github.yajatkaul.mega_showdown.api.event.FormeChangeCallback;
import com.github.yajatkaul.mega_showdown.api.event.MegaEvolutionCallback;
import com.github.yajatkaul.mega_showdown.api.event.UltraBurstCallback;
import com.github.yajatkaul.mega_showdown.config.MegaShowdownConfig;
import com.github.yajatkaul.mega_showdown.datapack.MegaShowdownDatapackRegister;
import com.github.yajatkaul.mega_showdown.gimmick.MaxGimmick;
import com.github.yajatkaul.mega_showdown.gimmick.MegaGimmick;
import com.github.yajatkaul.mega_showdown.gimmick.UltraGimmick;
import com.github.yajatkaul.mega_showdown.item.MegaShowdownItems;
import com.github.yajatkaul.mega_showdown.item.custom.form_change.FormChangeHeldItem;
import com.github.yajatkaul.mega_showdown.sound.MegaShowdownSounds;
import com.github.yajatkaul.mega_showdown.tag.MegaShowdownTags;
import com.github.yajatkaul.mega_showdown.utils.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class CobbleEvents {
    public static void register() {
        CobblemonEvents.HELD_ITEM_PRE.subscribe(Priority.NORMAL, Observables.handler(CobbleEvents::heldItemChange));
        CobblemonEvents.BATTLE_STARTED_PRE.subscribe(Priority.NORMAL, Observables.handler(CobbleEvents::hookBattlePre));
        CobblemonEvents.BATTLE_STARTED_POST.subscribe(Priority.NORMAL, Observables.handler(CobbleEvents::hookBattleStarted));
        CobblemonEvents.BATTLE_FAINTED.subscribe(Priority.NORMAL, Observables.handler(CobbleEvents::devolveFainted));
        CobblemonEvents.POKEMON_SENT_POST.subscribe(Priority.NORMAL, Observables.handler(CobbleEvents::pokemonSent));
        CobblemonEvents.THROWN_POKEBALL_HIT.subscribe(Priority.NORMAL, Observables.handler(CobbleEvents::pokeballHit));
        CobblemonEvents.POKEMON_CAPTURED.subscribe(Priority.NORMAL, Observables.handler(CobbleEvents::fixTera));
        CobblemonEvents.LOOT_DROPPED.subscribe(Priority.NORMAL, Observables.handler(CobbleEvents::dropShardPokemon));

        // 1.5.2 backport: PokemonBattle has no onEndHandlers, so the per-battle end hook that used
        // to be registered in hookBattleStarted lives in BattleCloseMixin instead — see that class
        // for why BATTLE_VICTORY + BATTLE_FLED are not enough to cover every way a battle can end.

        // TODO(Phase 3 — gimmick re-fit): Cobblemon 1.5.2 has no TERASTALLIZATION or
        // ZPOWER_USED observables (the api.events.battles.instruction package does not
        // exist). The removed subscriptions + handlers (terrastallizationUsed,
        // zMovesUsed) must be re-wired to read the interpreter / instruction stream, the
        // way MegaInstructionMixin now does for mega evolution. Original event-driven
        // impls preserved in git history (branch: 1.21 line) — see BACKPORT plan
        // Phase 3. Also removed: POKEMON_HEALED (no PokemonHealedEvent/HealingSource)
        // and RIDE_EVENT_PRE (no RidePokemonEvent) — RED features, drop/re-fit.

        DynamaxStartCallback.EVENT.register(CobbleEvents::dynamaxStarted);
        DynamaxEndCallback.EVENT.register(CobbleEvents::dynamaxEnded);
        UltraBurstCallback.EVENT.register(CobbleEvents::ultraBurst);
        MegaEvolutionCallback.EVENT.register(CobbleEvents::megaEvolution);
        // Stands in for 13.x's CobblemonEvents.FORME_CHANGE — see FormeChangeCallback.
        FormeChangeCallback.EVENT.register(CobbleEvents::formeChanged);
    }

    /**
     * Drives the {@code battle_form} datapack registry. Port of the 13.x {@code FORME_CHANGE}
     * subscription; the forme id now arrives from the interpreter instead of the (absent) event.
     */
    private static void formeChanged(PokemonBattle battle, BattlePokemon battlePokemon, String formeName) {
        Pokemon pokemon = battlePokemon.getEffectedPokemon();

        if (MegaShowdownConfig.debugMode) {
            MegaShowdown.LOGGER.info("Forme change: {} -> {}", pokemon.getSpecies().getName(), formeName);
        }

        if (pokemon.getSpecies().getName().equals("Greninja") && formeName.equals("ash")) {
            AdvancementHelper.grantAdvancement(pokemon.getOwnerPlayer(), "bond/ash_greninja");
        } else if (pokemon.getSpecies().getName().equals("Greninja") && pokemon.getAspects().contains("bond")) {
            AdvancementHelper.grantAdvancement(pokemon.getOwnerPlayer(), "bond/ash_battle_bond");
        }

        for (BattleFormChange battleFormChange : MegaShowdownDatapackRegister.BATTLE_FORM_CHANGE_REGISTRY) {
            if (formeName.equals(battleFormChange.showdownFormChangeId())
                    && battleFormChange.pokemons().contains(pokemon.getSpecies().getName())
                    && battleFormChange.aspects().validate_apply(pokemon)) {
                Effect.getEffect(battleFormChange.effect()).applyEffectsBattle(pokemon,
                        battleFormChange.aspects().aspectApply().aspects(),
                        battleFormChange.aspects().aspectApply().pokemonProperties(),
                        null,
                        battlePokemon
                );

                AspectUtils.appendRevertDataPokemon(
                        Effect.getEffect(battleFormChange.effect()),
                        battleFormChange.aspects().aspectRevert().aspects(),
                        battleFormChange.aspects().aspectRevert().pokemonProperties(),
                        pokemon,
                        "battle_end_revert"
                );
                return;
            }
        }
    }

    private static void dropShardPokemon(LootDroppedEvent event) {
        if (!MegaShowdownConfig.terastallization) {
            return;
        }

        if (event.getEntity() instanceof PokemonEntity pokemonEntity) {
            Pokemon pokemon = pokemonEntity.getPokemon();
            Item correspondingTeraShard = TeraHelper.getTeraShardForType(pokemon.getPrimaryType());

            Random random = new Random();

            boolean otherSuccess = MegaShowdownConfig.teraShardDropRate > 0 && random.nextDouble() < (MegaShowdownConfig.teraShardDropRate / 100.0);
            boolean stellarSuccess = MegaShowdownConfig.stellarShardDropRate > 0 && random.nextDouble() < (MegaShowdownConfig.stellarShardDropRate / 100.0);

            if (otherSuccess) {
                ItemStack stack = new ItemStack(correspondingTeraShard);

                Level level = (Level) pokemonEntity.level();

                ItemEntity itemEntity = new ItemEntity(
                        level,
                        pokemonEntity.getX(), pokemonEntity.getY(), pokemonEntity.getZ(),
                        stack
                );

                level.addFreshEntity(itemEntity);
            } else if (stellarSuccess) {
                event.getDrops().add(itemDrop(BuiltInRegistries.ITEM.getKey(MegaShowdownItems.STELLAR_TERA_SHARD.get())));
            }
        }
    }

    /**
     * 1.5.2's {@link ItemDropEntry} exposes {@code item} as an open val with no setter, so the
     * only way to point one at a specific item is to override the getter.
     */
    private static ItemDropEntry itemDrop(ResourceLocation itemId) {
        return new ItemDropEntry() {
            @Override
            public ResourceLocation getItem() {
                return itemId;
            }
        };
    }

    private static void fixTera(PokemonCapturedEvent event) {
        Pokemon pokemon = event.getPokemon();

        if (pokemon.getSpecies().getName().equals("Ogerpon")) {
            if (pokemon.getAspects().contains("teal-mask")) {
                pokemon.setTeraType(TeraTypes.getGRASS());
            } else if (pokemon.getAspects().contains("wellspring-mask")) {
                pokemon.setTeraType(TeraTypes.getWATER());
            } else if (pokemon.getAspects().contains("hearthflame-mask")) {
                pokemon.setTeraType(TeraTypes.getFIRE());
            } else if (pokemon.getAspects().contains("cornerstone-mask")) {
                pokemon.setTeraType(TeraTypes.getROCK());
            } else {
                pokemon.setTeraType(TeraTypes.forElementalType(pokemon.getPrimaryType()));
            }
        } else if (pokemon.getSpecies().getName().equals("Terapagos")) {
            pokemon.setTeraType(TeraTypes.getSTELLAR());
        }
    }

    private static void pokeballHit(ThrownPokeballHitEvent event) {
        if (event.getPokemon().getAspects().contains("core-percent")) {
            event.cancel();
        }
    }

    private static void pokemonSent(PokemonSentPostEvent event) {
        PokemonEntity pokemon = event.getPokemonEntity();

        if (pokemon.getPokemon().getPersistentData().getBoolean("is_tera") && MegaShowdownConfig.legacyTeraEffect) {
            GlowHandler.applyTeraGlow(pokemon, "msd:tera_" + pokemon.getPokemon().getTeraType().showdownId());
        }
    }

    private static void devolveFainted(BattleFaintedEvent event) {
        Pokemon pokemon = event.getKilled().getEffectedPokemon();

        if (pokemon.getPersistentData().contains("battle_end_revert")) {
            List<AspectUtils.EffectPair> effects = AspectUtils.getRevertDataPokemon(pokemon, "battle_end_revert");

            for (AspectUtils.EffectPair effectPair : effects) {
                effectPair.effect().revertEffects(pokemon, effectPair.aspects(), effectPair.pokemonProperties(), null);
            }
            pokemon.getPersistentData().remove("battle_end_revert");
        }

        if (pokemon.getPersistentData().getBoolean("is_tera")) {
            pokemon.getAspects().stream().filter(a -> a.startsWith("msd:tera_")).forEach(name -> {
                AspectUtils.removeForcedAspect(pokemon, name);
            });
            if (pokemon.getEntity() != null) {
                if (MegaShowdownConfig.legacyTeraEffect) {
                    pokemon.getEntity().setGlowingTag(false);
                }
            }
            pokemon.getPersistentData().remove("is_tera");
        }

        if (pokemon.getPersistentData().getBoolean("is_max")) {
            if (pokemon.getAspects().contains("gmax")) {
                Effect.getEffect("mega_showdown:dynamax").revertEffectsBattle(pokemon, List.of("dynamax_form=none"), Optional.empty(), null, event.getKilled());
            } else {
                AspectUtils.removeForcedAspect(pokemon, "msd:dmax");
                Effect.getEffect("mega_showdown:dynamax").revertEffectsBattle(pokemon, List.of(), Optional.empty(), null, event.getKilled());
            }
            MaxGimmick.startGradualScalingDown(pokemon);
            pokemon.getPersistentData().putBoolean("is_max", false);
        }
    }

    private static void ultraBurst(PokemonBattle battle, BattlePokemon battlePokemon) {
        Pokemon pokemon = battlePokemon.getEntity().getPokemon();
        UltraGimmick.ultraBurstInBattle(pokemon, battlePokemon);
    }

    private static void megaEvolution(PokemonBattle battle, BattlePokemon battlePokemon) {
        AdvancementHelper.grantAdvancement(battlePokemon.getOriginalPokemon().getOwnerPlayer(), "mega/mega_evolve");
        MegaGimmick.megaEvolveInBattle(battlePokemon.getEffectedPokemon(), battlePokemon);
    }

    private static void dynamaxEnded(PokemonBattle battle, BattlePokemon battlePokemon) {
        Pokemon pokemon = battlePokemon.getEffectedPokemon();
        MaxGimmick.startGradualScalingDown(pokemon);

        if (battlePokemon.getEntity().getPokemon().getAspects().contains("gmax")) {
            Effect.getEffect("mega_showdown:dynamax").revertEffectsBattle(pokemon, List.of("dynamax_form=none"), Optional.empty(), null, battlePokemon);
        } else {
            AspectUtils.removeForcedAspect(pokemon, "msd:dmax");
            Effect.getEffect("mega_showdown:dynamax").revertEffectsBattle(pokemon, List.of(), Optional.empty(), null, battlePokemon);
        }
    }

    private static void dynamaxStarted(PokemonBattle battle, BattlePokemon battlePokemon, Boolean gmax) {
        Pokemon pokemon = battlePokemon.getEffectedPokemon();
        AdvancementHelper.grantAdvancement(pokemon.getOwnerPlayer(), "dynamax/dynamax");

        if (gmax) {
            AdvancementHelper.grantAdvancement(pokemon.getOwnerPlayer(), "dynamax/gigantamax");
            Effect.getEffect("mega_showdown:dynamax").applyEffectsBattle(pokemon, List.of("dynamax_form=gmax"), Optional.empty(), null, battlePokemon);
            AspectUtils.appendRevertDataPokemon(
                    Effect.empty(),
                    List.of("dynamax_form=none"),
                    Optional.empty(),
                    pokemon,
                    "battle_end_revert"
            );

            battle.dispatchToFront(() -> new UntilDispatch(() -> true));
        } else {
            AspectUtils.addForcedAspect(pokemon, "msd:dmax");
            Effect.getEffect("mega_showdown:dynamax").applyEffectsBattle(pokemon, List.of(), Optional.empty(), null, battlePokemon);
        }

        pokemon.getPersistentData().putBoolean("is_max", true);

        PokemonEntity pokemonEntity = pokemon.getEntity();

        if (pokemonEntity != null) {
            MaxGimmick.startGradualScaling(pokemon, MegaShowdownConfig.dynamaxScaleFactor);

            BlockPos entityPos = pokemon.getEntity().getOnPos();
            ((Level) pokemonEntity.level()).playSound(
                    null, entityPos.getX(), entityPos.getY(), entityPos.getZ(),
                    MegaShowdownSounds.DYNAMAX.get(),
                    SoundSource.PLAYERS, 0.2f, 0.8f
            );
        }
    }

    private static void hookBattlePre(BattleStartedPreEvent event) {
        AtomicBoolean cancelled = new AtomicBoolean(false);
        event.getBattle().getActivePokemon().forEach(pkmn -> {
            if (pkmn.getBattlePokemon().getEffectedPokemon().getAspects().contains("core-percent")) {
                event.cancel();
                cancelled.set(true);
            }
        });
        if (cancelled.get()) {
            return;
        }

        event.getBattle().getPlayers().forEach(serverPlayer -> {
            PlayerPartyStore playerPartyStore = Cobblemon.INSTANCE.getStorage().getParty(serverPlayer);
            AspectUtils.revertPokemonsIfRequiredBattleStart(playerPartyStore);
        });
    }

    private static void hookBattleStarted(BattleStartedPostEvent event) {
        if (MegaShowdownConfig.debugMode) {
            event.getBattle().setMute(false);
        }
    }

    private static void heldItemChange(HeldItemEvent.Pre event) {
        Pokemon pokemon = event.getPokemon();

        ItemStack itemReceiving = event.getReceiving();
        ItemStack itemReturning = event.getReturning();

        if (itemReturning.getItem() == event.getReceiving().getItem()) {
            return;
        }

        if (itemReturning.getItem() instanceof FormChangeHeldItem formChangeItem) {
            formChangeItem.revert(pokemon);
        }

        if (itemReceiving.getItem() instanceof FormChangeHeldItem formChangeItem) {
            formChangeItem.apply(pokemon);
        }

        HeldItemFormChange heldItemFormChangeReturning = RegistryLocator.getComponent(HeldItemFormChange.class, itemReturning);

        if (heldItemFormChangeReturning != null) {
            heldItemFormChangeReturning.revert(pokemon);
        }

        HeldItemFormChange heldItemFormChangeReceiving = RegistryLocator.getComponent(HeldItemFormChange.class, itemReceiving);

        if (heldItemFormChangeReceiving != null) {
            heldItemFormChangeReceiving.apply(pokemon);
        }

        MegaGimmick megaGimmick = RegistryLocator.getComponent(MegaGimmick.class, itemReturning);

        if (megaGimmick != null
                && megaGimmick.pokemons().contains(pokemon.getSpecies().getName())
                && MegaGimmick.isMega(pokemon)) {
            MegaGimmick.megaToggle(pokemon);
        }

        if (pokemon.getSpecies().getName().equals("Necrozma") && pokemon.getAspects().contains("ultra-fusion")) {
            ZCrystal zCrystal = RegistryLocator.getComponent(ZCrystal.class, itemReturning);

            if (zCrystal != null && zCrystal.showdown_item_id().equals("ultranecroziumz")) {
                UltraGimmick.ultraBurstToggle(pokemon);
            }
        }
    }
}
