package com.aporinox.onecard.network.serverhandler.ingame;

import com.aporinox.onecard.Server;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketPlayAdditionalCard;
import com.aporinox.onecard.network.packet.ingame.PacketPlayedAdditionalCard;
import com.aporinox.onecard.network.packet.ingame.PacketRemoveCardFromPlayer;
import com.aporinox.onecard.network.serverhandler.PacketHandler;
import com.aporinox.onecard.network.serverhandler.SPacket;

public class PacketPlayAdditionalCardHandler implements PacketHandler {
    @Override
    public void handle(Packet packet, ClientHandler client) {
        PacketPlayAdditionalCard p = (PacketPlayAdditionalCard) packet;
        // Use the ID the server assigned to this connection, not the one written in the packet.
        int playerID = client.getClientID();

        Server.sendQueue.add(
                new SPacket(
                        new PacketPlayedAdditionalCard(playerID, p.getCardValue(), p.getCardSuit()), client.getClientID()
                )
        );
        Server.sendQueue.add(
                new SPacket(
                        new PacketRemoveCardFromPlayer(playerID, p.getCardValue(), p.getCardSuit()), client.getClientID()
                )
        );

        Game.getInstance().processCard(p.getCardValue(), p.getCardSuit());
        Game.getInstance().getPlayer(playerID).changeCardCount(-1);
    }
}
