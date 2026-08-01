package com.github.yajatkaul.mega_showdown.networking.server.packet;

import com.github.yajatkaul.mega_showdown.MegaShowdown;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/** 1.20.1 backport: raw {@link FriendlyByteBuf} C2S packet. @see MegaEvoPacket */
public record UltraBurstPacket(UUID pokemonId) {
    public static final ResourceLocation PACKET_ID = new ResourceLocation(MegaShowdown.MOD_ID, "ultra_burst");

    public static UltraBurstPacket decode(FriendlyByteBuf buf) {
        return new UltraBurstPacket(buf.readUUID());
    }

    public FriendlyByteBuf toBuffer() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeUUID(pokemonId);
        return buf;
    }
}
