package com.github.yajatkaul.mega_showdown.render.layerEntities;

import com.cobblemon.mod.common.client.entity.PokemonClientDelegate;
import com.cobblemon.mod.common.client.render.MatrixWrapper;
import com.cobblemon.mod.common.client.render.models.blockbench.PoseableEntityModel;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.GenericBedrockEntityModelRepository;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.RenderContext;
import com.cobblemon.mod.common.entity.generic.GenericBedrockEntity;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.api.codec.sizer.LayerCodec;
import com.github.yajatkaul.mega_showdown.render.LayerDataLoader;
import com.github.yajatkaul.mega_showdown.render.layerEntities.states.DmaxHatState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import kotlin.Unit;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DynamaxCloudsLayer extends LayerEntity {
    private final ResourceLocation poserId = new ResourceLocation("cobblemon", "dmax_clouds");
    private final Set<String> aspects = new HashSet<>();

    public DynamaxCloudsLayer() {
        super(new DmaxHatState());
    }

    @Override
    public void render(RenderContext context, PokemonClientDelegate clientDelegate, PokemonEntity entity, Pokemon pokemon, float entityYaw, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(context, clientDelegate, entity, pokemon, entityYaw, poseStack, buffer, packedLight);

        if (entity.getPokemon().getSpecies().getName().equals("Calyrex")) {
            aspects.add("blue");
        } else {
            aspects.remove("blue");
        }

        Map<String, MatrixWrapper> locatorStates = clientDelegate.getLocatorStates();

        MatrixWrapper headLocator;
        if (locatorStates.containsKey("clouds_loc")) {
            headLocator = locatorStates.get("clouds_loc");
        } else {
            headLocator = locatorStates.get("head");
        }

        if (headLocator == null) return;

        // Get model and texture
        PoseableEntityModel<GenericBedrockEntity> model = GenericBedrockEntityModelRepository.INSTANCE.getPoser(poserId, aspects);
        ResourceLocation texture = GenericBedrockEntityModelRepository.INSTANCE.getTexture(poserId, aspects, 0f);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(texture));

        model.setBufferProvider(buffer);
        state.setCurrentModel(model);

        // Setup context
        context.put(RenderContext.Companion.getASPECTS(), aspects);
        context.put(RenderContext.Companion.getTEXTURE(), texture);
        context.put(RenderContext.Companion.getSPECIES(), poserId);

        LayerCodec.Settings settings = LayerDataLoader.getSettings(pokemon, "msd:dmax");

        poseStack.pushPose();

        poseStack.mulPoseMatrix(headLocator.getMatrix());
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(180));

        poseStack.translate(0.08, 0.0, 0.0);

        if (settings != null) {
            settings.translate().ifPresent((translate) -> {
                poseStack.translate(translate.get(0), translate.get(1), translate.get(2));
            });

            settings.rotation().ifPresent((rotation) -> {
                poseStack.mulPose(Axis.XP.rotationDegrees(rotation.get(0)));
                poseStack.mulPose(Axis.YP.rotationDegrees(rotation.get(1)));
                poseStack.mulPose(Axis.ZP.rotationDegrees(rotation.get(2)));
            });

            settings.scale().ifPresent((scale) -> {
                poseStack.scale(scale.get(0), scale.get(1), scale.get(2));
            });
        }

        // Apply animations
        model.setupAnimStateful(
                null,
                state,
                0F,
                0F,
                ticks,
                0F,
                0F
        );
        // Render
        model.render(context, poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);

        model.withLayerContext(
                buffer,
                state,
                GenericBedrockEntityModelRepository.INSTANCE.getLayers(poserId, aspects),
                () -> {
                    model.render(context, poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
                    return Unit.INSTANCE;
                }
        );
        model.setDefault();
        poseStack.popPose();
    }
}
