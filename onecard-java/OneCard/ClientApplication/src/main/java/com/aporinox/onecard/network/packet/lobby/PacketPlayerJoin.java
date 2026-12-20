package com.aporinox.onecard.network.packet.lobby;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class PacketPlayerJoin implements Packet {

    private String username;
    private int clientID;

    public PacketPlayerJoin(String username, int clientID) {
        this.username = username;
        this.clientID = clientID;
    }

    public PacketPlayerJoin() {

    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(clientID);
        out.writeUTF(username);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        clientID = in.readInt();
        username = in.readUTF();
    }

    public String getUsername() {
        return username;
    }

    public int getClientID() {
        return clientID;
    }

    @Override
    public PacketType getType() {
        return PacketType.PLAYER_JOIN;
    }
}
