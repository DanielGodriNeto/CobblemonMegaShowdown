package com.github.yajatkaul.mega_showdown.fabric.mixin;

import com.cobblemon.mod.common.data.CobblemonDataProvider;
import com.github.yajatkaul.mega_showdown.datapack.CustomTypeStatusRegistry;
import com.github.yajatkaul.mega_showdown.fabric.datapack.showdown.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CobblemonDataProvider.class, remap = false)
public class CobblemonDataProviderMixin {

    @Inject(method = "registerDefaults", at = @At(value = "HEAD"))
    private void register(CallbackInfo ci) {
        CobblemonDataProvider self = (CobblemonDataProvider) (Object) this;

        self.register(CustomTypeStatusRegistry.INSTANCE);
        self.register(Moves.INSTANCE);
        self.register(Abilities.INSTANCE);
        self.register(Conditions.INSTANCE);
        self.register(HeldItems.INSTANCE);
        self.register(TypeCharts.INSTANCE);
        self.register(Scripts.INSTANCE);
    }
}