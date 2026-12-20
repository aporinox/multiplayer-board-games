package com.aporinox.onecard.network.packet.lobby;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class PacketPlayerLeave implements Packet {
    private int clientID;

    public PacketPlayerLeave(int clientID) {
        this.clientID = clientID;
    }

    public PacketPlayerLeave() {

    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(clientID);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        clientID = in.readInt();
    }

    public int getClientID() {
        return clientID;
    }

    @Override
    public PacketType getType() {
        return PacketType.PLAYER_LEAVE;
    }
}
