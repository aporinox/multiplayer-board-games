package com.aporinox.onecard.network.packet.ingame;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class PacketStartTurn implements Packet {

    private int clientID;

    public PacketStartTurn() {
    }

    public PacketStartTurn(int clientID) {
        this.clientID = clientID;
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
        return PacketType.START_TURN;
    }

    public int getClientID() {
        return clientID;
    }
}
