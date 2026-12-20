package com.aporinox.onecard.network.serverhandler.ingame;

import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.serverhandler.PacketHandler;

public class PacketEndTurnHandler implements PacketHandler {
    @Override
    public void handle(Packet packet, ClientHandler client) {
        Game.getInstance().endTurn();
    }
}
