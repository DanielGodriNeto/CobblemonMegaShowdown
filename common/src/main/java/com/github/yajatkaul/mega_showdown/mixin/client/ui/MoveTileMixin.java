package com.github.yajatkaul.mega_showdown.mixin.client.ui;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection;
import com.cobblemon.mod.common.pokemon.Species;
import com.github.yajatkaul.mega_showdown.client.battle.hud.MovePreviewWidget;
import com.github.yajatkaul.mega_showdown.config.MegaShowdownConfig;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BattleMoveSelection.MoveTile.class, remap = false)
public abstract class MoveTileMixin {
    @Shadow
    public abstract boolean isHovered(double mouseX, double mouseY);

    @Shadow
    private MoveTemplate moveTemplate;

    // 1.5.2's MoveTile has no `pokemon` / `elementalType` fields; the active Pokémon is reached through the
    // parent selection's request, and the move's type comes off the MoveTemplate.
    @Shadow
    public abstract BattleMoveSelection getMoveSelection();

    @Unique
    private MovePreviewWidget mega_showdown$previewWidget;

    @Inject(method = "render", at = @At("TAIL"))
    private void addPreview(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (this.isHovered(mouseX, mouseY) && MegaShowdownConfig.showMoveInspector) {
            if (this.mega_showdown$previewWidget == null)
                this.mega_showdown$previewWidget = new MovePreviewWidget(this.moveTemplate);
            Species species = this.getMoveSelection().getRequest().getActivePokemon().getBattlePokemon().getSpecies();
            this.mega_showdown$previewWidget.setSTAB(
                    species.getPrimaryType(), species.getSecondaryType(), this.moveTemplate.getElementalType());
            this.mega_showdown$previewWidget.render(context, mouseX, mouseY, delta);
        }
    }
}
