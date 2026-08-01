package com.github.yajatkaul.mega_showdown.networking.client.packet;

import com.github.yajatkaul.mega_showdown.MegaShowdown;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.20.1 backport: raw {@link FriendlyByteBuf} S2C packet. Sent via
 * {@code NetworkManager.sendToPlayer(player, PACKET_ID, packet.toBuffer())}.
 */
public record ConfigSyncPacket(boolean outSideMega, boolean outSideUltraBurst) {
    public static final ResourceLocation PACKET_ID = new ResourceLocation(MegaShowdown.MOD_ID, "config_sync");

    public static ConfigSyncPacket decode(FriendlyByteBuf buf) {
        return new ConfigSyncPacket(buf.readBoolean(), buf.readBoolean());
    }

    public FriendlyByteBuf toBuffer() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBoolean(outSideMega);
        buf.writeBoolean(outSideUltraBurst);
        return buf;
    }
}
