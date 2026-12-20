package com.aporinox.onecard.network.clienthandler.ingame;

import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketProcessK;

public class PacketProcessKHandler implements PacketHandler {

    @Override
    public void handle(Packet packet) {
        PacketProcessK p = (PacketProcessK) packet;
        if (p.getClientID() == Game.getInstance().getPlayerMP().getClientID()) {
            Game.getInstance().setPlayedThisTurn(false);
        }
    }
}
