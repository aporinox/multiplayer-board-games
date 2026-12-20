// PacketStartHandler.java
package com.aporinox.onecard.network.serverhandler.lobby;

import com.aporinox.onecard.Server;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketInitGame;
import com.aporinox.onecard.network.serverhandler.PacketHandler;
import com.aporinox.onecard.network.serverhandler.SPacket;

public class PacketStartHandler implements PacketHandler {
    @Override
    public void handle(Packet packet, ClientHandler client) {
        // server-side start handling
        if (Server.getClients().size() < Server.MIN_PLAYERS ||
                Server.getClients().size() > Server.MAX_PLAYERS) {
            return;
        }
        Server.setGame(true);
        Game.reset();
        Game.getInstance().initGame();

        SPacket sp1 = new SPacket(new PacketInitGame(Game.getInstance().getClientIDs()), client.getClientID());
        Server.sendQueue.add(sp1);

        // send start packet to all clients
        SPacket sp = new SPacket(packet, client.getClientID());
        Server.sendQueue.add(sp);

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        Game.getInstance().initDraw();
    }
}