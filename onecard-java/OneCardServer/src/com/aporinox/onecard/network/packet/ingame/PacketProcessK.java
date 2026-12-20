package com.aporinox.onecard.network.packet.ingame;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class PacketProcessK implements Packet {

    private int clientID;
    public PacketProcessK() {
    }

    public PacketProcessK(int ClientID) {
        this.clientID = ClientID;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(clientID);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        clientID = in.readInt();
    }

    @Override
    public PacketType getType() {
        return PacketType.PROCESS_K;
    }

    public int getClientID() {
        return clientID;
    }
}
