package com.aporinox.onecard.network.packet.ingame;

import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class PacketAddCardToPlayer implements Packet {
    private int clientID;
    private int cardValue;
    private int cardSuit;

    public PacketAddCardToPlayer() {
    }

    public PacketAddCardToPlayer(int clientID, int cardValue, int cardSuit) {
        this.clientID = clientID;
        this.cardValue = cardValue;
        this.cardSuit = cardSuit;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(clientID);
        out.writeInt(cardValue);
        out.writeInt(cardSuit);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        clientID = in.readInt();
        cardValue = in.readInt();
        cardSuit = in.readInt();
    }

    @Override
    public PacketType getType() {
        return PacketType.ADD_CARD_TO_PLAYER;
    }

    public int getClientID() {
        return clientID;
    }

    public int getCardValue() {
        return cardValue;
    }

    public int getCardSuit() {
        return cardSuit;
    }

}
