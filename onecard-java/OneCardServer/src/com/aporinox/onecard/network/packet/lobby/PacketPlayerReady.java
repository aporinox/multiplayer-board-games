package com.aporinox.onecard.network.packet.lobby;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class PacketPlayerReady implements Packet {

    private int clientID;
    private boolean isReady;

    public PacketPlayerReady(int clientID, boolean isReady) {
        this.clientID = clientID;
        this.isReady = isReady;
    }

    public PacketPlayerReady() {

    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(clientID);
        out.writeBoolean(isReady);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        clientID = in.readInt();
        isReady = in.readBoolean();
    }

    public int getClientID() {
        return clientID;
    }

    public boolean isReady() {
        return isReady;
    }

    @Override
    public PacketType getType() {
        return PacketType.PLAYER_READY;
    }
}
