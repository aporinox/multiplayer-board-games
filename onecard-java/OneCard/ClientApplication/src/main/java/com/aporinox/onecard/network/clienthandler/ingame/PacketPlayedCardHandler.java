package com.aporinox.onecard.network.clienthandler.ingame;

import android.os.Handler;
import android.os.Looper;

import com.aporinox.onecard.activity.GameActivity;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.game.card.CardSuit;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketPlayedCard;

public class PacketPlayedCardHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        PacketPlayedCard p = (PacketPlayedCard) packet;
        int clientID = p.getClientID();
        int cardValue = p.getCardValue();
        CardSuit cardSuit = CardSuit.values()[p.getCardSuit()];

        if (clientID == Game.getInstance().getPlayerMP().getClientID()) {
            Game.getInstance().setPlayedThisTurn(true);
        }

        Game.getInstance().setLastUsedCard(Game.getInstance().getCard(cardValue, cardSuit));
        new Handler(Looper.getMainLooper()).post(() -> {
            GameActivity context = (GameActivity) Game.getInstance().getContext();
            context.setUsedCard(cardValue, cardSuit);
        });
    }

}
