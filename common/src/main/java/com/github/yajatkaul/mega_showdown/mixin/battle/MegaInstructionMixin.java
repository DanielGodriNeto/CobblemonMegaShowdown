package com.github.yajatkaul.mega_showdown.mixin.battle;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.interpreter.instructions.MegaInstruction;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.github.yajatkaul.mega_showdown.api.event.MegaEvolutionCallback;
import kotlin.Unit;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Showdown mega evolves the Pokemon internally, but 1.5.2 has no {@code MEGA_EVOLUTION} observable
 * (the {@code api.events.battles.instruction} package does not exist yet), so nothing on the
 * Cobblemon side ever applied the mega aspect — the Pokemon kept its base form for the whole
 * battle and no revert data was recorded. Out of battle the form change runs through
 * {@code MegaGimmick.megaToggle} instead, which is why only the in-battle path was broken.
 *
 * <p>13.x posts its event from inside {@code MegaInstruction}'s {@code dispatchWaiting} block, i.e.
 * after the "mega evolved" message is broadcast. Injecting at the tail and queueing our own
 * dispatch keeps that ordering: vanilla's dispatch is already enqueued by this point, so ours runs
 * directly after it rather than racing the broadcast.
 */
@Mixin(value = MegaInstruction.class, remap = false)
public class MegaInstructionMixin {
    @Shadow
    @Final
    private BattleMessage message;

    @Inject(method = "invoke", at = @At("TAIL"), remap = false)
    private void injectAfterInvoke(PokemonBattle battle, CallbackInfo ci) {
        BattlePokemon battlePokemon = message.battlePokemon(0, battle);

        if (battlePokemon == null) {
            return;
        }

        battle.dispatchWaiting(0f, () -> {
            MegaEvolutionCallback.EVENT.invoker().onMegaEvolution(battle, battlePokemon);
            return Unit.INSTANCE;
        });
    }
}
