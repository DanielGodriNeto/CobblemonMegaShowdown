package com.github.yajatkaul.mega_showdown.networking.client.handler;

import com.github.yajatkaul.mega_showdown.config.MegaShowdownConfig;
import com.github.yajatkaul.mega_showdown.networking.client.packet.ConfigSyncPacket;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;

public class ConfigSyncHandler {
    public static void handle(FriendlyByteBuf buf, NetworkManager.PacketContext context) {
        ConfigSyncPacket packet = ConfigSyncPacket.decode(buf);
        MegaShowdownConfig.outSideMega = packet.outSideMega();
        MegaShowdownConfig.outSideUltraBurst = packet.outSideUltraBurst();
    }
}
