package com.github.yajatkaul.mega_showdown.mixin;

import com.cobblemon.mod.common.api.pokemon.feature.SpeciesFeatureAssignments;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.MegaShowdown;
import com.github.yajatkaul.mega_showdown.config.MegaShowdownConfig;
import com.github.yajatkaul.mega_showdown.gimmick.MegaGimmick;
import com.github.yajatkaul.mega_showdown.gimmick.UltraGimmick;
import com.github.yajatkaul.mega_showdown.networking.client.packet.InteractionWheelPacket;
import com.github.yajatkaul.mega_showdown.render.layerEntities.states.TeraCrystalState;
import com.github.yajatkaul.mega_showdown.utils.duck.cobblemon.interfaces.PokemonEntityDuck;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

@Mixin(value = PokemonEntity.class, remap = false)
public abstract class PokemonEntityMixin implements PokemonEntityDuck {
    @Unique
    private final TeraCrystalState mega_showdown$teraCrystalState = new TeraCrystalState();
    @Unique
    private boolean mega_showdown$teraCrystalPlayed = false;
    @Unique
    private boolean mega_showdown$teraCrystalPass = false;
    @Unique
    private double mega_showdown$animCrystalSeconds = 0.0;
    @Unique
    private long mega_showdown$lastCrystalTimeNs = -1L;

    @Inject(
            method = "recallWithAnimation",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cancelRecallDuringEvolution(CallbackInfoReturnable<CompletableFuture<Pokemon>> cir) {
        PokemonEntity self = (PokemonEntity) (Object) this;

        boolean form_changing = self.getPokemon().getPersistentData().getBoolean("form_changing");
        if (form_changing) {
            CompletableFuture<Pokemon> future = new CompletableFuture<>();
            future.complete(self.getPokemon());
            cir.setReturnValue(future);
        }
    }

    // 1.5.2 has no showInteractionWheel method — the wheel is opened inline in mobInteract, which sends
    // InteractPokemonUIPacket when the owner main-hand interacts while sneaking. Injecting at HEAD keeps our
    // packet ahead of Cobblemon's, so WheelDataClient is populated before the GUI-creation event fires.
    // remap = true overrides the class-level remap = false: mobInteract is vanilla, not a Cobblemon method.
    @Inject(
            method = "mobInteract",
            at = @At("HEAD"),
            remap = true
    )
    private void showInteractionWheelInject(Player interactingPlayer, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (hand != InteractionHand.MAIN_HAND) return;
        if (!(interactingPlayer instanceof ServerPlayer player)) return;
        if (!player.isShiftKeyDown()) return;

        PokemonEntity self = (PokemonEntity) (Object) this;
        Pokemon pokemon = self.getPokemon();

        if (self.isBattling()) {
            NetworkManager.sendToPlayer(player, InteractionWheelPacket.PACKET_ID, new InteractionWheelPacket(false, false, false, false).toBuffer());
        } else if (pokemon.getOwnerPlayer() == player) {
            boolean shouldPokemonMega = (SpeciesFeatureAssignments.INSTANCE.getFeatures(pokemon.getSpecies()).contains("mega_evolution") || pokemon.getSpecies().getFeatures().contains("mega_evolution"));
            boolean shouldPokemonUltra = pokemon.getSpecies().getName().equals("Necrozma");

            boolean canPokemonMega = MegaGimmick.isMega(pokemon) || MegaGimmick.canMega(pokemon);
            boolean canPokemonUltra = UltraGimmick.isUltra(pokemon) || UltraGimmick.canUltraBurst(pokemon);

            if (MegaShowdownConfig.debugMode) {
                MegaShowdown.LOGGER.info(
                        "[msd-debug] wheel packet for {}: shouldMega={} canMega={} shouldUltra={} canUltra={} heldItem={}",
                        pokemon.getSpecies().getName(), shouldPokemonMega, canPokemonMega, shouldPokemonUltra, canPokemonUltra,
                        BuiltInRegistries.ITEM.getKey(pokemon.heldItem().getItem())
                );
            }

            NetworkManager.sendToPlayer(player, InteractionWheelPacket.PACKET_ID, new InteractionWheelPacket(shouldPokemonMega, shouldPokemonUltra, canPokemonMega, canPokemonUltra).toBuffer());
        }
    }

    @Inject(
            method = "tryMountingShoulder",
            at = @At("HEAD"),
            cancellable = true
    )
    private void injectShoulder(ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
        PokemonEntity self = (PokemonEntity) (Object) this;
        Pokemon pokemon = self.getPokemon();

        if (pokemon.getPersistentData().getBoolean("form_changing")) {
            cir.cancel();
        }
    }

    // 1.5.2 calls this offerHeldItem and has no isCosmetic flag (13.x: offerItem(player, stack, isCosmetic)).
    @Inject(
            method = "offerHeldItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private void injectShoulder(Player player, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        PokemonEntity self = (PokemonEntity) (Object) this;
        Pokemon pokemon = self.getPokemon();

        if (pokemon.getPersistentData().getBoolean("form_changing")) {
            cir.cancel();
        }
    }

    @Override
    public TeraCrystalState mega_showdown$getTeraCrystalState() {
        return this.mega_showdown$teraCrystalState;
    }

    @Override
    public boolean mega_showdown$isTeraCrystalPlayed() {
        return this.mega_showdown$teraCrystalPlayed;
    }

    @Override
    public void mega_showdown$setTeraCrystalPlayed(boolean value) {
        this.mega_showdown$teraCrystalPlayed = value;
    }

    @Override
    public boolean mega_showdown$isTeraCrystalPass() {
        return this.mega_showdown$teraCrystalPass;
    }

    @Override
    public void mega_showdown$setTeraCrystalPass(boolean value) {
        this.mega_showdown$teraCrystalPass = value;
    }

    @Override
    public double mega_showdown$getAnimCrystalSeconds() {
        return this.mega_showdown$animCrystalSeconds;
    }

    @Override
    public void mega_showdown$setAnimCrystalSeconds(double value) {
        this.mega_showdown$animCrystalSeconds = value;
    }

    @Override
    public long mega_showdown$getLastCrystalTimeNs() {
        return this.mega_showdown$lastCrystalTimeNs;
    }

    @Override
    public void mega_showdown$setLastCrystalTimeNs(long value) {
        this.mega_showdown$lastCrystalTimeNs = value;
    }
}