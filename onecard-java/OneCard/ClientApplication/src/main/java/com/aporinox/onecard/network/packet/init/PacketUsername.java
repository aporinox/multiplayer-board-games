package com.aporinox.onecard.network.packet.init;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class PacketUsername implements Packet {
    private String username;

    public PacketUsername() {
    }

    public PacketUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeUTF(username);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        username = in.readUTF();
    }

    @Override
    public PacketType getType() {
        return PacketType.USERNAME;
    }
}
