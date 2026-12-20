package com.aporinox.onecard.network.serverhandler.ingame;

import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.game.card.Card;
import com.aporinox.onecard.game.card.CardSuit;
import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketTrashCard;
import com.aporinox.onecard.network.serverhandler.PacketHandler;

public class PacketTrashCardHandler implements PacketHandler {
    @Override
    public void handle(Packet packet, ClientHandler client) {
        PacketTrashCard p = (PacketTrashCard) packet;
        Card card = Game.getInstance().getCard(p.getCardValue(), CardSuit.values()[p.getCardSuit()]);
        Game.getInstance().dumpCard(card);
    }
}
