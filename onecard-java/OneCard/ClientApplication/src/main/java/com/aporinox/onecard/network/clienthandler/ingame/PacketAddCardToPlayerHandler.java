package com.aporinox.onecard.network.clienthandler.ingame;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.aporinox.onecard.activity.GameActivity;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.game.card.Card;
import com.aporinox.onecard.game.card.CardSuit;
import com.aporinox.onecard.game.player.Player;
import com.aporinox.onecard.game.player.PlayerMP;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketAddCardToPlayer;

public class PacketAddCardToPlayerHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        PacketAddCardToPlayer p = (PacketAddCardToPlayer) packet;
        Game game = Game.getInstance();
        Player player = game.getPlayer(p.getClientID());
        if (player == null) {
            return;
        }
        if (player instanceof PlayerMP) {
            Card card = game.getCard(p.getCardValue(), CardSuit.values()[p.getCardSuit()]);
            if (card == null) {
                return;
            }
            ((PlayerMP) player).addCard(card);
        }
        else {
            player.setCardCount(player.getCardCount() + 1);
            new Handler(Looper.getMainLooper()).post(() -> {
                Context context = Game.getInstance().getContext();
                ((GameActivity) context).updateOpponentCards(player.getOpponentIndex(), player.getCardCount());
            });
        }
    }
}
