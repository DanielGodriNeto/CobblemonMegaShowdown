package com.github.yajatkaul.mega_showdown.mixin;

import com.cobblemon.mod.common.client.entity.PokemonClientDelegate;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PokemonClientDelegate.class, remap = false)
public abstract class PokemonClientDelegateMixin {
    @Shadow
    public PokemonEntity currentEntity;

    @Inject(
            // 1.5.2 name; 13.x called this onSyncedDataUpdated.
            method = "onTrackedDataSet",
            // 13.x anchored on the `Set.contains` of its accessor set. 1.5.2 dispatches with a chain
            // of identity comparisons instead and has no ASPECTS branch at all, so there is nothing
            // to anchor on — inject at HEAD and filter for the accessor here. Getting this wrong is
            // not a silent no-op: a failed injector aborts the whole class transform, and
            // PokemonEntity's constructor loads this delegate, so *no* Pokémon spawns client-side.
            at = @At("HEAD"),
            remap = false
    )
    public void inject(EntityDataAccessor<?> data, CallbackInfo ci) {
        if (!PokemonEntity.getASPECTS().equals(data)) {
            return;
        }

        PokemonEntity entity = currentEntity;
        if (entity == null) {
            return;
        }

        // The tracked value is already applied by the time the delegate is notified.
        var pokemon = entity.getPokemon();
        pokemon.setAspects(entity.getAspects());
        pokemon.updateForm();
        entity.refreshDimensions();
    }
}
