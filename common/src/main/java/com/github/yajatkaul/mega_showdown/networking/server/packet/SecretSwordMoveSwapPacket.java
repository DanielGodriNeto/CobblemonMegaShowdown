package com.github.yajatkaul.mega_showdown.networking.server.packet;

import com.github.yajatkaul.mega_showdown.MegaShowdown;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** 1.20.1 backport: raw {@link FriendlyByteBuf} C2S packet. @see MegaEvoPacket */
public record SecretSwordMoveSwapPacket(String name) {
    public static final ResourceLocation PACKET_ID = new ResourceLocation(MegaShowdown.MOD_ID, "secret_sword_move_swap");

    public static SecretSwordMoveSwapPacket decode(FriendlyByteBuf buf) {
        return new SecretSwordMoveSwapPacket(buf.readUtf());
    }

    public FriendlyByteBuf toBuffer() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeUtf(name);
        return buf;
    }
}
