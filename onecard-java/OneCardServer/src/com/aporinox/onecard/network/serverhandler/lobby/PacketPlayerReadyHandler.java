// PacketPlayerReadyHandler.java
package com.aporinox.onecard.network.serverhandler.lobby;

import com.aporinox.onecard.Server;
import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.serverhandler.PacketHandler;
import com.aporinox.onecard.network.serverhandler.SPacket;

public class PacketPlayerReadyHandler implements PacketHandler {
    @Override
    public void handle(Packet packet, ClientHandler client) {
        // server-side ready handling

        // send ready packet to all clients
        SPacket sp = new SPacket(packet, client.getClientID());
        Server.sendQueue.add(sp);
    }
}