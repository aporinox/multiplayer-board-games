package com.aporinox.onecard.game;

import android.content.Context;

import com.aporinox.onecard.game.card.Card;
import com.aporinox.onecard.game.card.CardSuit;
import com.aporinox.onecard.game.card.attack.AttackCard;
import com.aporinox.onecard.game.card.attack.BlackJoker;
import com.aporinox.onecard.game.card.attack.RedJoker;
import com.aporinox.onecard.game.player.Player;
import com.aporinox.onecard.game.player.PlayerMP;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private Game() {
        for(int j = 1; j <= 2; j++) {
            cards.add(new AttackCard(j, CardSuit.SPADE));
            cards.add(new AttackCard(j, CardSuit.HEART));
            cards.add(new AttackCard(j, CardSuit.DIAMOND));
            cards.add(new AttackCard(j, CardSuit.CLUB));
        }
        for(int j = 3; j <= 13; j++) {
            cards.add(new Card(j, CardSuit.SPADE));
            cards.add(new Card(j, CardSuit.HEART));
            cards.add(new Card(j, CardSuit.DIAMOND));
            cards.add(new Card(j, CardSuit.CLUB));
        }
        cards.add(new BlackJoker());
        cards.add(new RedJoker());
    };

    private static Game instance;
    private PlayerMP thePlayer;
    private final List<Player> players = new ArrayList<>();
    private final List<Card> cards = new ArrayList<>();
    private Card lastUsedCard;
    private Context context;
    private boolean inTurn;
    private boolean playedThisTurn;
    private boolean underAttack;

    public static Game getInstance() {
        return instance;
    }

    public static void reset() {
        instance = new Game();
    }

    public void addPlayer(Player player) {
        players.add(player);
    }

    public Player getPlayer(int clientID) {
        for (Player player : players) {
            if (player.getClientID() == clientID) {
                return player;
            }
        }
        return null;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public PlayerMP getPlayerMP() {
        return thePlayer;
    }

    public void setPlayerMP(PlayerMP player) {
        thePlayer = player;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public Context getContext() {
        return context;
    }

    public Card getCard(int value, CardSuit suit) {
        for (Card card : cards) {
            if (card.getValue() == value && card.getSuit() == suit) {
                return card;
            }
        }
        return null;
    }

    public void startTurn() {
        this.playedThisTurn = false;
        this.inTurn = true;
    }

    public void endTurn() {
        this.inTurn = false;
        this.playedThisTurn = false;

    }

    public boolean isInTurn() {
        return inTurn;
    }

    public void setLastUsedCard(Card card) {
        lastUsedCard = card;
    }

    public void setPlayedThisTurn(boolean playedThisTurn) {
        this.playedThisTurn = playedThisTurn;
    }

    public boolean hasPlayedThisTurn() {
        return playedThisTurn;
    }

    public Card getlastUsedCard() {
        return lastUsedCard;
    }

    public boolean isUnderAttack() {
        return underAttack;
    }

    public void setUnderAttack(boolean underAttack) {
        this.underAttack = underAttack;
    }
}
