package com.aporinox.onecard.network.serverhandler;

import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;

public class RPacket {
    private final Packet packet;
    private final ClientHandler client;

    public RPacket(Packet packet, ClientHandler client) {
        this.packet = packet;
        this.client = client;
    }

    public Packet getPacket() {
        return packet;
    }

    public ClientHandler getClient() {
        return client;
    }
}
