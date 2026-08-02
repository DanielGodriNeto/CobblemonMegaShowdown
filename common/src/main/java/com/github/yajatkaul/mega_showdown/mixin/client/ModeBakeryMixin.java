package com.github.yajatkaul.mega_showdown.mixin.client;

import com.github.yajatkaul.mega_showdown.api.codec.item.ItemRenderingCodec;
import com.github.yajatkaul.mega_showdown.render.ItemRenderingLoader;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBakery.class)
public abstract class ModeBakeryMixin {
    // 1.20.1 has no loadSpecialItemModelAndDependencies; the equivalent is the private loadTopLevel.
    @Shadow
    private void loadTopLevel(ModelResourceLocation modelResourceLocation) {
        throw new AssertionError();
    }

    // ordinal 3 is the last loadTopLevel call in the 1.20.1 constructor (SPYGLASS_IN_HAND_MODEL); injecting
    // after it registers our models before the topLevelModels dependency pass runs.
    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/ModelBakery;loadTopLevel(Lnet/minecraft/client/resources/model/ModelResourceLocation;)V", ordinal = 3, shift = At.Shift.AFTER))
    private void onInit(CallbackInfo ci) {
        for (ItemRenderingCodec itemRender : ItemRenderingLoader.entries()) {
            this.loadTopLevel(new ModelResourceLocation(itemRender.itemId(), "inventory"));
            this.loadTopLevel(new ModelResourceLocation(itemRender.itemId_3d(), "inventory"));
        }
    }
}
