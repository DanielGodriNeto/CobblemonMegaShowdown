package com.github.yajatkaul.mega_showdown.mixin.battle;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.interpreter.instructions.DetailsChangeInstruction;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.github.yajatkaul.mega_showdown.api.event.FormeChangeCallback;
import kotlin.Unit;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Showdown's {@code |detailschange|} covers the <em>permanent</em> forme changes — Primal Reversion,
 * Ash-Greninja, Zygarde-Complete, Terapagos, Ogerpon's Tera formes, Necrozma-Ultra, and Mega
 * Evolution. 1.5.2's {@link DetailsChangeInstruction} only broadcasts a chat line; nothing applies
 * the aspect. This is the counterpart of {@code FormeChangeInstruction} for the temporary
 * ({@code |-formechange|}) case.
 *
 * <p>Injected at TAIL and queued through {@code dispatchWaiting} for the same reason
 * {@code MegaInstructionMixin} does: vanilla's dispatch is already enqueued by this point, so ours
 * runs directly after the broadcast rather than racing it.
 *
 * <p>Mega Evolution arrives here too, but it is already handled by {@code MegaInstructionMixin}
 * via {@code |-mega|}; no {@code battle_form} entry uses a mega forme id, so the lookup in
 * {@code CobbleEvents.formeChanged} simply finds nothing and returns.
 */
@Mixin(value = DetailsChangeInstruction.class, remap = false)
public class DetailsChangeInstructionMixin {
    @Shadow
    @Final
    private BattleMessage message;

    @Inject(method = "invoke", at = @At("TAIL"), remap = false)
    private void injectAfterInvoke(PokemonBattle battle, CallbackInfo ci) {
        BattlePokemon battlePokemon = message.battlePokemon(0, battle);
        if (battlePokemon == null) {
            return;
        }

        String formeName = FormeChangeCallback.formeNameOf(message.argumentAt(1));
        if (formeName == null) {
            return;
        }

        battle.dispatchWaiting(0f, () -> {
            FormeChangeCallback.EVENT.invoker().onFormeChange(battle, battlePokemon, formeName);
            return Unit.INSTANCE;
        });
    }
}
