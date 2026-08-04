package com.github.yajatkaul.mega_showdown.cobblemon.battle.instruction;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.dispatch.InterpreterInstruction;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.github.yajatkaul.mega_showdown.api.event.FormeChangeCallback;
import kotlin.Unit;
import org.jetbrains.annotations.NotNull;

/**
 * Format: {@code |-formechange|POKEMON|SPECIES|HP STATUS}
 *
 * <p>Showdown's temporary forme changes — Castform, Cherrim, Aegislash, Meloetta, Mimikyu, Minior,
 * Wishiwashi, Darmanitan-Zen, Eiscue, Morpeko, Cramorant, Xerneas. Cobblemon 1.5.2's
 * {@code ShowdownInterpreter} has no parser registered for this message type at all, so it fell
 * through to {@code UnknownInstruction} and the whole {@code battle_form} datapack registry was
 * dead. Registered from {@code ShowdownInterpreterMixin}.
 *
 * <p>No chat broadcast: 1.5.2 ships no {@code battle.formechange.*} lang keys, so anything we sent
 * would render as a raw translation key.
 */
public record FormeChangeInstruction(
        BattleMessage message
) implements InterpreterInstruction {
    @Override
    public void invoke(@NotNull PokemonBattle battle) {
        BattlePokemon battlePokemon = message.battlePokemon(0, battle);
        if (battlePokemon == null) return;

        String formeName = FormeChangeCallback.formeNameOf(message.argumentAt(1));
        if (formeName == null) return;

        battle.dispatchWaiting(0f, () -> {
            battle.getMinorBattleActions().put(battlePokemon.getUuid(), message);
            FormeChangeCallback.EVENT.invoker().onFormeChange(battle, battlePokemon, formeName);
            return Unit.INSTANCE;
        });
    }
}
