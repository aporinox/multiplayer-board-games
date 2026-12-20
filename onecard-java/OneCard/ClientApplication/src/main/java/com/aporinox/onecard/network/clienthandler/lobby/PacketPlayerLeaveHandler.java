package com.aporinox.onecard.network.clienthandler.lobby;

import com.aporinox.onecard.game.Lobby;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerLeave;

public class PacketPlayerLeaveHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        PacketPlayerLeave p = (PacketPlayerLeave) packet;
        Lobby.getInstance().removePlayer(p.getClientID());
    }
}
