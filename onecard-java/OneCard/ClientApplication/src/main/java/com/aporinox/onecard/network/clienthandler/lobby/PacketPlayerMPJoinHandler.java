package com.aporinox.onecard.network.clienthandler.lobby;

import com.aporinox.onecard.game.Lobby;
import com.aporinox.onecard.game.player.PlayerMP;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerMPJoin;

public class PacketPlayerMPJoinHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        PacketPlayerMPJoin p = (PacketPlayerMPJoin) packet;
        PlayerMP player = new PlayerMP(p.getClientID(), p.getUsername());
        Lobby.getInstance().addPlayer(player);
        Lobby.getInstance().setPlayerMP(player);
    }
}
