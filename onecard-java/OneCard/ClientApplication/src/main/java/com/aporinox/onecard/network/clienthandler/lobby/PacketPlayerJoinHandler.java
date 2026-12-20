package com.aporinox.onecard.network.clienthandler.lobby;

import com.aporinox.onecard.game.Lobby;
import com.aporinox.onecard.game.player.Player;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerJoin;

public class PacketPlayerJoinHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        PacketPlayerJoin p = (PacketPlayerJoin) packet;
        Lobby.getInstance().addPlayer(new Player(p.getClientID(), p.getUsername()));
    }
}
