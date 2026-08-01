package com.github.yajatkaul.mega_showdown.networking.server;

import com.github.yajatkaul.mega_showdown.networking.server.handler.MegaEvoHandler;
import com.github.yajatkaul.mega_showdown.networking.server.handler.SecretSwordMoveSwapHandler;
import com.github.yajatkaul.mega_showdown.networking.server.handler.UltraBurstHandler;
import com.github.yajatkaul.mega_showdown.networking.server.packet.MegaEvoPacket;
import com.github.yajatkaul.mega_showdown.networking.server.packet.SecretSwordMoveSwapPacket;
import com.github.yajatkaul.mega_showdown.networking.server.packet.UltraBurstPacket;
import dev.architectury.networking.NetworkManager;

public class MegaShowdownNetworkHandlerServer {
    // 1.20.1 / Architectury 9.x: S2C packets need no sender-side registration (that was the 13.x
    // registerS2CPayloadType API); only the C2S receivers are registered here.
    public static void register() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, MegaEvoPacket.PACKET_ID, MegaEvoHandler::handle);
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, UltraBurstPacket.PACKET_ID, UltraBurstHandler::handle);
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, SecretSwordMoveSwapPacket.PACKET_ID, SecretSwordMoveSwapHandler::handle);
    }
}
