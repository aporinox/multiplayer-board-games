package com.aporinox.onecard.network.serverhandler;

import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;

public interface PacketHandler {
    void handle(Packet packet, ClientHandler client);
}
