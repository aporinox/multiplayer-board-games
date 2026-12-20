package com.aporinox.onecard.network.serverhandler;

import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;

import java.util.List;

public class SPacket {
    private final Packet packet;
    private final int clientID;
    private boolean sendClientOnly;
    private boolean sendExceptClient;

    public SPacket(Packet packet, int clientID) {
        this.packet = packet;
        this.clientID = clientID;
    }

    public void setSendClientOnly(boolean sendClientOnly) {
        this.sendClientOnly = sendClientOnly;
    }

    public void setSendExceptClient(boolean sendExceptClient) {
        this.sendExceptClient = sendExceptClient;
    }

    public boolean isSendClientOnly() {
        return sendClientOnly;
    }

    public boolean isSendExceptClient() {
        return sendExceptClient;
    }

    public void sendPacket(List<ClientHandler> clients) {
        for (final ClientHandler client : clients) {
            if (sendClientOnly && client.getClientID() != this.clientID) {
                continue;
            }
            if (sendExceptClient && client.getClientID() == this.clientID) {
                continue;
            }
            client.sendPacket(this.packet);
        }
    }
}
