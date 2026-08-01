package com.github.yajatkaul.mega_showdown.networking.client.packet;

import com.github.yajatkaul.mega_showdown.MegaShowdown;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** 1.20.1 backport: raw {@link FriendlyByteBuf} S2C packet. @see ConfigSyncPacket */
public record InteractionWheelPacket(boolean shouldMega, boolean shouldUltra, boolean canMega,
                                     boolean canUltra) {
    public static final ResourceLocation PACKET_ID = new ResourceLocation(MegaShowdown.MOD_ID, "interaction_wheel_packet");

    public static InteractionWheelPacket decode(FriendlyByteBuf buf) {
        return new InteractionWheelPacket(buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }

    public FriendlyByteBuf toBuffer() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBoolean(shouldMega);
        buf.writeBoolean(shouldUltra);
        buf.writeBoolean(canMega);
        buf.writeBoolean(canUltra);
        return buf;
    }
}
