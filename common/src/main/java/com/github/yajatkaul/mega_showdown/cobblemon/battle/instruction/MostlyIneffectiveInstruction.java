package com.github.yajatkaul.mega_showdown.cobblemon.battle.instruction;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.dispatch.CauserInstruction;
import com.cobblemon.mod.common.battles.dispatch.InstructionSet;
import com.cobblemon.mod.common.battles.dispatch.InterpreterInstruction;
import com.cobblemon.mod.common.battles.interpreter.instructions.MoveInstruction;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.util.LocalizationUtilsKt;
import kotlin.Unit;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;

public record MostlyIneffectiveInstruction(
        BattleMessage message,
        InstructionSet instructionSet
) implements InterpreterInstruction {
    @Override
    public void invoke(@NotNull PokemonBattle pokemonBattle) {
        BattlePokemon battlePokemon = message.battlePokemon(0, pokemonBattle);
        if (battlePokemon == null) return;

        pokemonBattle.dispatchGo(() -> {
            // TODO(Phase 3): 1.5.2 MoveInstruction has no getSpreadTargets() (no multi-battles), so the
            // "_spread" variant of this message is unreachable until multi-battle support returns.
            pokemonBattle.broadcastChatMessage(LocalizationUtilsKt.battleLang("mostlyIneffective").withStyle(ChatFormatting.YELLOW));
            pokemonBattle.getMinorBattleActions().put(battlePokemon.getUuid(), message);
            return Unit.INSTANCE;
        });
    }
}
