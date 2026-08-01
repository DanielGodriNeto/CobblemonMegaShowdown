package com.github.yajatkaul.mega_showdown.networking.server.packet;

import com.github.yajatkaul.mega_showdown.MegaShowdown;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/**
 * 1.20.1 backport: raw {@link FriendlyByteBuf} packet (Architectury 9.x NetworkManager has no
 * {@code StreamCodec}/{@code CustomPacketPayload}). Sent C2S via
 * {@code NetworkManager.sendToServer(PACKET_ID, packet.toBuffer())}.
 */
public record MegaEvoPacket(UUID pokemonId) {
    public static final ResourceLocation PACKET_ID = new ResourceLocation(MegaShowdown.MOD_ID, "mega_evo");

    public static MegaEvoPacket decode(FriendlyByteBuf buf) {
        return new MegaEvoPacket(buf.readUUID());
    }

    public FriendlyByteBuf toBuffer() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeUUID(pokemonId);
        return buf;
    }
}
