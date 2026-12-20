package com.aporinox.onecard.network.packet.ingame;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class PacketAttackOver implements Packet {
    @Override
    public void write(DataOutputStream out) throws IOException {

    }

    @Override
    public void read(DataInputStream in) throws IOException {

    }

    @Override
    public PacketType getType() {
        return PacketType.ATTACK_OVER;
    }
}
