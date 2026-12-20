package com.aporinox.onecard.network.clienthandler.lobby;

import com.aporinox.onecard.game.Lobby;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerReady;

public class PacketPlayerReadyHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        PacketPlayerReady p = (PacketPlayerReady) packet;
        Lobby.getInstance().setReady(p.getClientID(), p.isReady());
    }
}
