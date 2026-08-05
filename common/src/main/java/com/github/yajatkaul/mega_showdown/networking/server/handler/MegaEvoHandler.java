package com.github.yajatkaul.mega_showdown.networking.server.handler;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.MegaShowdown;
import com.github.yajatkaul.mega_showdown.config.MegaShowdownConfig;
import com.github.yajatkaul.mega_showdown.gimmick.MegaGimmick;
import com.github.yajatkaul.mega_showdown.networking.server.packet.MegaEvoPacket;
import com.github.yajatkaul.mega_showdown.utils.PlayerUtils;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class MegaEvoHandler {
    public static void handle(FriendlyByteBuf buf, NetworkManager.PacketContext context) {
        MegaEvoPacket packet = MegaEvoPacket.decode(buf);
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        Pokemon pokemon = PlayerUtils.getPartyPokemonFromUUID(player, packet.pokemonId());

        if (MegaShowdownConfig.debugMode) {
            MegaShowdown.LOGGER.info("[msd-debug] MegaEvoPacket for entity {} resolved party Pokemon: {}",
                    packet.pokemonId(), pokemon == null ? "<none>" : pokemon.getSpecies().getName());
        }

        if (pokemon != null) {
            MegaGimmick.megaToggle(pokemon);
        }
    }
}
