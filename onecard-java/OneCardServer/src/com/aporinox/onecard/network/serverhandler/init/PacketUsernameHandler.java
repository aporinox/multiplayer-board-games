package com.aporinox.onecard.network.serverhandler.init;

import com.aporinox.onecard.Server;
import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.init.PacketUsername;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerJoin;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerMPJoin;
import com.aporinox.onecard.network.serverhandler.PacketHandler;
import com.aporinox.onecard.network.serverhandler.SPacket;

public class PacketUsernameHandler implements PacketHandler {

    @Override
    public void handle(Packet packet, ClientHandler client) {
        PacketUsername packetUsername = (PacketUsername) packet;
        String username = packetUsername.getUsername();
        client.setUsername(username);

        //send join packet to the new client, except the new client itself
        for (final ClientHandler c : Server.getClients()) {
            if (c.getClientID() == client.getClientID()) {
                SPacket sp = new SPacket(new PacketPlayerMPJoin(c.getUsername(), client.getClientID()), client.getClientID());
                sp.setSendClientOnly(true);
                Server.sendQueue.add(sp);
                continue;
            }


            SPacket sp = new SPacket(new PacketPlayerJoin(c.getUsername(), c.getClientID()), client.getClientID());
            sp.setSendClientOnly(true);
            Server.sendQueue.add(sp);
        }

        SPacket sp = new SPacket(new PacketPlayerJoin(username, client.getClientID()), client.getClientID());
        sp.setSendExceptClient(true);
        Server.sendQueue.add(sp);
    }

}
