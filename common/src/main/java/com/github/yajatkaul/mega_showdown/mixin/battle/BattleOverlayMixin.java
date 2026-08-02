package com.github.yajatkaul.mega_showdown.mixin.battle;

import com.cobblemon.mod.common.client.battle.ActiveClientBattlePokemon;
import com.cobblemon.mod.common.client.gui.battle.BattleOverlay;
import com.github.yajatkaul.mega_showdown.client.battle.hud.BattleHUD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BattleOverlay.class)
public abstract class BattleOverlayMixin extends Gui {
    private BattleOverlayMixin(Minecraft client) {
        super(client, client.getItemRenderer());
    }

    @Inject(method = "drawTile", at = @At("TAIL"))
    private void drawStatChanges(
            GuiGraphics context,
            float tickDelta,
            ActiveClientBattlePokemon activeBattlePokemon,
            boolean left,
            int rank,
            CallbackInfo info
    ) {
        // 1.5.2 BattleOverlay.drawTile has no compact mode; always non-compact.
        BattleHUD.drawStatChanges(context, activeBattlePokemon, left, rank, false);
    }
}
