package com.aporinox.onecard.network.packet.ingame;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class PacketUnderAttack implements Packet {
    private int damage;

    public PacketUnderAttack() {
    }


    public PacketUnderAttack(int damage) {
        this.damage = damage;
    }

    public int getDamage() {
        return damage;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(damage);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        damage = in.readInt();
    }

    @Override
    public PacketType getType() {
        return PacketType.UNDER_ATTACK;
    }
}
