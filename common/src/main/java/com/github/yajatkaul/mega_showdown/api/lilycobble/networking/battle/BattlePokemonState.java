package com.github.yajatkaul.mega_showdown.api.lilycobble.networking.battle;

import com.cobblemon.mod.common.api.battles.interpreter.BattleContext;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.pokemon.PokemonPropertyExtractor;
import com.cobblemon.mod.common.api.pokemon.status.Status;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.status.PersistentStatusContainer;
import com.github.yajatkaul.mega_showdown.api.lilycobble.pokemon.PokemonPropertiesSupplier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@SuppressWarnings("unused")
public record BattlePokemonState(
        UUID uuid,
        Optional<PokemonPropertiesSupplier> pokemonProperties,
        double healthPercentage,
        Optional<String> status,
        Optional<String> item,
        Map<String, Integer> statChanges,
        Optional<List<String>> moves
) {
    public static final Codec<BattlePokemonState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("uuid").forGetter(BattlePokemonState::uuid),
            PokemonPropertiesSupplier.CODEC.optionalFieldOf("pokemon_properties").forGetter(BattlePokemonState::pokemonProperties),
            Codec.DOUBLE.fieldOf("health_percentage").forGetter(BattlePokemonState::healthPercentage),
            Codec.STRING.optionalFieldOf("status").forGetter(BattlePokemonState::status),
            Codec.STRING.optionalFieldOf("item").forGetter(BattlePokemonState::item),
            Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("stat_changes").forGetter(BattlePokemonState::statChanges),
            Codec.STRING.listOf().optionalFieldOf("move").forGetter(BattlePokemonState::moves)
    ).apply(instance, BattlePokemonState::new));

    public static BattlePokemonState decode(FriendlyByteBuf buf) {
        UUID uuid = buf.readUUID();
        Optional<PokemonPropertiesSupplier> properties = buf.readOptional(PokemonPropertiesSupplier::decode);
        double healthPercentage = buf.readDouble();
        Optional<String> status = buf.readOptional(FriendlyByteBuf::readUtf);
        Optional<String> item = buf.readOptional(FriendlyByteBuf::readUtf);
        Map<String, Integer> statChanges = buf.readMap(FriendlyByteBuf::readUtf, FriendlyByteBuf::readInt);
        Optional<List<String>> moves = buf.readOptional(b -> b.readList(FriendlyByteBuf::readUtf));
        return new BattlePokemonState(uuid, properties, healthPercentage, status, item, statChanges, moves);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(uuid);
        buf.writeOptional(pokemonProperties, (b, p) -> p.encode(b));
        buf.writeDouble(healthPercentage);
        buf.writeOptional(status, FriendlyByteBuf::writeUtf);
        buf.writeOptional(item, FriendlyByteBuf::writeUtf);
        buf.writeMap(statChanges, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeInt);
        buf.writeOptional(moves, (b, list) -> b.writeCollection(list, FriendlyByteBuf::writeUtf));
    }

    /**
     * Creates a BattlePokemonState that hides all information not normally known to the player.
     * <p>
     * Equivalent to the standard Cobblemon experience.
     */
    public static BattlePokemonState hidden(BattlePokemon pokemon) {
        return of(pokemon, false, false, false, false);
    }

    /**
     * Creates a BattlePokemonState that includes the species and form of the Pokémon.
     * <p>
     * Equivalent to mainline Team Preview.
     */
    public static BattlePokemonState teamPreview(BattlePokemon pokemon) {
        return of(pokemon, true, false, false, false);
    }

    /**
     * Creates a BattlePokemonState that includes species, form, ability, moves, and item.
     * <p>
     * Equivalent to Open Team Sheet rules.
     */
    public static BattlePokemonState openTeamSheet(BattlePokemon pokemon) {
        return of(pokemon, true, true, true, true);
    }

    public static BattlePokemonState of(BattlePokemon pokemon, boolean includeProperties, boolean includeAbility, boolean includeMoves, boolean includeItem) {
        Map<String, Integer> statChanges = new HashMap<>();
        Collection<BattleContext> boosts = pokemon.getContextManager().get(BattleContext.Type.BOOST);
        Collection<BattleContext> unboosts = pokemon.getContextManager().get(BattleContext.Type.UNBOOST);
        Collection<BattleContext> volatiles = pokemon.getContextManager().get(BattleContext.Type.VOLATILE);

        if (boosts != null) {
            for (BattleContext boost : boosts) {
                statChanges.compute(boost.getId(), (key, value) -> (value == null ? 0 : value) + 1);
            }
        }

        if (unboosts != null) {
            for (BattleContext unboost : unboosts) {
                statChanges.compute(unboost.getId(), (key, value) -> (value == null ? 0 : value) - 1);
            }
        }

        if (volatiles != null) {
            for (BattleContext vol : volatiles) {
                switch (vol.getId()) {
                    case "focusenergy" -> statChanges.compute("crt", (key, value) -> (value == null ? 0 : value) + 2);
                    case "dragoncheer" -> {
                        boolean isDragon = pokemon.getEffectedPokemon().getPrimaryType() == ElementalTypes.INSTANCE.getDRAGON() || pokemon.getEffectedPokemon().getSecondaryType() == ElementalTypes.INSTANCE.getDRAGON();
                        statChanges.compute("crt", (key, value) -> (value == null ? 0 : value) + (isDragon ? 2 : 1));
                    }
                    default -> {
                    }
                }
            }
        }

        Optional<PokemonPropertiesSupplier> properties;
        List<PokemonPropertyExtractor> extractors = new ArrayList<>();

        if (includeProperties) {
            extractors.add(PokemonPropertyExtractor.SPECIES);
            extractors.add(PokemonPropertyExtractor.FORM);
            extractors.add(PokemonPropertyExtractor.ASPECTS);
            extractors.add(PokemonPropertyExtractor.SHINY);
        }
        if (includeAbility) {
            extractors.add(PokemonPropertyExtractor.ABILITY);
        }

        if (extractors.isEmpty()) properties = Optional.empty();
        else
            properties = Optional.of(new PokemonPropertiesSupplier(pokemon.getEffectedPokemon().createPokemonProperties(extractors)));

        Optional<List<String>> moves;
        if (includeMoves) {
            moves = Optional.of(
                    pokemon.getEffectedPokemon().getMoveSet().getMoves()
                            .stream()
                            .filter(Objects::nonNull)
                            .map(Move::getName)
                            .toList()
            );
        } else moves = Optional.empty();

        Optional<String> item;
        if (includeItem) item = Optional.ofNullable(pokemon.getHeldItemManager().showdownId(pokemon));
        else item = Optional.empty();

        return new BattlePokemonState(
                pokemon.getUuid(),
                properties,
                (double) pokemon.getHealth() / pokemon.getMaxHealth(),
                Optional.ofNullable(pokemon.getEffectedPokemon().getStatus())
                        .map(PersistentStatusContainer::getStatus)
                        .map(Status::getShowdownName),
                item,
                statChanges,
                moves
        );
    }

    public boolean isAlive() {
        return this.healthPercentage > 0;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof BattlePokemonState os)) return false;
        return Double.compare(this.healthPercentage, os.healthPercentage()) == 0
                && Objects.equals(this.uuid, os.uuid())
                && Objects.equals(this.status, os.status())
                && Objects.equals(this.item, os.item())
                && Objects.equals(this.moves, os.moves())
                && Objects.equals(this.statChanges, os.statChanges())
                && Objects.equals(this.pokemonProperties, os.pokemonProperties());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.uuid, this.pokemonProperties, this.healthPercentage, this.status, this.item, this.statChanges, this.moves);
    }

    @Override
    public @NotNull String toString() {
        return "BattlePokemonState{" +
                "uuid=" + this.uuid +
                ", pokemonProperties=" + this.pokemonProperties +
                ", healthPercentage=" + this.healthPercentage +
                ", status=" + this.status +
                ", item=" + this.item +
                ", statChanges=" + this.statChanges +
                ", moves=" + this.moves +
                '}';
    }
}
