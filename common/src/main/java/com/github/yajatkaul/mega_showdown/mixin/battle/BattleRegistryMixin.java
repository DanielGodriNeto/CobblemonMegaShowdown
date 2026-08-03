package com.github.yajatkaul.mega_showdown.mixin.battle;

import com.cobblemon.mod.common.api.storage.PokemonStoreManager;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.github.yajatkaul.mega_showdown.utils.AspectUtils;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.5.2's {@code BattleRegistry} has no {@code onPlayerDisconnect} hook, so this rides
 * {@link PokemonStoreManager#onPlayerDisconnect(ServerPlayer)} instead — it fires for every disconnecting
 * player, and the battle filter below is unchanged from the 13.x version.
 */
@Mixin(value = PokemonStoreManager.class, remap = false)
public class BattleRegistryMixin {
    @Inject(method = "onPlayerDisconnect", at = @At(value = "HEAD"), remap = false)
    private void onPlayerDisconnect(ServerPlayer player, CallbackInfo ci) {
        if (BattleRegistry.INSTANCE.getBattleByParticipatingPlayer(player) != null) {
            AspectUtils.battleDisconnecter.add(player.getUUID());
        }
    }
}
