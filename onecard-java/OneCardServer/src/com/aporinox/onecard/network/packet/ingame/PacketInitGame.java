package com.aporinox.onecard.network.packet.ingame;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PacketInitGame implements Packet {

    private List<Integer> clientIDs = new ArrayList<>();

    public PacketInitGame(List<Integer> clientIDs) {
        this.clientIDs.addAll(clientIDs);
    }

    public PacketInitGame() {
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(clientIDs.size());
        for (Integer clientID : clientIDs) {
            out.writeInt(clientID);
        }
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int size = in.readByte();
        for (int i = 0; i < size; i++) {
            clientIDs.add(in.readInt());
        }
    }

    @Override
    public PacketType getType() {
        return PacketType.INIT_GAME;
    }

    public List<Integer> getClientIDs() {
        return clientIDs;
    }
}
