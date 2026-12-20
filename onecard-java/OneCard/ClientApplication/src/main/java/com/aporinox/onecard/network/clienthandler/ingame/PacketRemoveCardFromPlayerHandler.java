package com.aporinox.onecard.network.clienthandler.ingame;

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
import com.aporinox.onecard.network.packet.ingame.PacketRemoveCardFromPlayer;

public class PacketRemoveCardFromPlayerHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        PacketRemoveCardFromPlayer p = (PacketRemoveCardFromPlayer) packet;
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
            ((PlayerMP) player).removeCard(card);
        }
        else {
            player.setCardCount(player.getCardCount() - 1);
            new Handler(Looper.getMainLooper()).post(() -> {
                GameActivity context = (GameActivity) Game.getInstance().getContext();
                context.updateOpponentCards(player.getOpponentIndex(), player.getCardCount());
            });
        }
    }
}
