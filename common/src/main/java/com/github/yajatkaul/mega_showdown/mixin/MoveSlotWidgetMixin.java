package com.github.yajatkaul.mega_showdown.mixin;

import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.client.gui.summary.Summary;
import com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MoveSlotWidget;
import com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MovesWidget;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.networking.server.packet.SecretSwordMoveSwapPacket;
import dev.architectury.networking.NetworkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MoveSlotWidget.class, remap = false)
public class MoveSlotWidgetMixin {
    // 1.5.2's constructor is (int, int, Move, MovesWidget) — 13.x passed a trailing Pokemon that no
    // longer exists, so the Pokémon is reached through the owning widget's Summary instead.
    @Inject(method = "<init>", at = @At("TAIL"))
    private void inject(int pX, int pY, Move move, MovesWidget movesWidget, CallbackInfo ci) {
        if (move == null || movesWidget == null) {
            return;
        }

        Summary summary = movesWidget.getSummary();
        Pokemon pokemon = summary == null ? null : summary.selectedPokemon;

        if (pokemon != null && pokemon.getSpecies().getName().equals("Keldeo")) {
            NetworkManager.sendToServer(SecretSwordMoveSwapPacket.PACKET_ID, new SecretSwordMoveSwapPacket("MoveSwapped").toBuffer());
        }
    }
}
