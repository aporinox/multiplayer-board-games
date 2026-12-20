package com.aporinox.onecard.network.clienthandler;

import com.aporinox.onecard.network.packet.Packet;

public interface PacketHandler {
    void handle(Packet packet);

}
