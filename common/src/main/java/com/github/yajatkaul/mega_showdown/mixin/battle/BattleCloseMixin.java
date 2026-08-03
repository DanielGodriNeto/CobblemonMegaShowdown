package com.github.yajatkaul.mega_showdown.mixin.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.github.yajatkaul.mega_showdown.utils.AspectUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.5.2's {@link PokemonBattle} has no {@code onEndHandlers} list, so there is no per-battle end
 * hook to register from {@code hookBattleStarted}. Subscribing to {@code BATTLE_VICTORY} plus
 * {@code BATTLE_FLED} instead would only cover two of the ways a battle can finish — a forced end
 * ({@code /battleclear}, an actor being removed, {@code PokemonBattle.stop()}) fires neither, and
 * would leave party Pokemon stuck in their battle forms.
 *
 * <p>{@code BattleRegistry.closeBattle} is the single choke point every termination funnels
 * through: {@code PokemonBattle.end()} always calls it last, and {@code stop()} calls
 * {@code end()}. It is also the exact site where 13.x invokes {@code onEndHandlers}, so injecting
 * at its head reproduces the original behaviour — and its original ordering — for every end path.
 */
@Mixin(value = BattleRegistry.class, remap = false)
public class BattleCloseMixin {
    @Inject(method = "closeBattle", at = @At("HEAD"), remap = false)
    private void revertPartyOnBattleEnd(PokemonBattle battle, CallbackInfo ci) {
        battle.getPlayers().forEach(AspectUtils::revertPokemonsIfRequiredBattleEnd);
    }
}
