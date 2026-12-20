package com.aporinox.onecard.game;

import com.aporinox.onecard.Server;
import com.aporinox.onecard.game.card.Card;
import com.aporinox.onecard.game.card.CardSuit;
import com.aporinox.onecard.game.card.attack.AttackCard;
import com.aporinox.onecard.game.card.attack.BlackJoker;
import com.aporinox.onecard.game.card.attack.RedJoker;
import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.ingame.*;
import com.aporinox.onecard.network.serverhandler.SPacket;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Game {
    private Game() {};
    private static Game instance;
    private final List<Player> players = new CopyOnWriteArrayList<>();
    private final List<Card> cards = new CopyOnWriteArrayList<>();
    private final List<Card> deck = new CopyOnWriteArrayList<>();
    private final List<Card> usedCards = new CopyOnWriteArrayList<>();
    private int playerCount = 0;
    private int currentTurnPlayer = 0;
    private int nextTurnPlayer = 0;
    private int currentDamage = 0;
    private int nextTurnDamage = 0;
    private int turnDirection = 1;
    private boolean playedThisTurn;
    private static final int HIDDEN_CARD = -1; // sent instead of an opponent's card value and suit

    private final List<Player> winners = new CopyOnWriteArrayList<>();
    private final List<Player> losers = new CopyOnWriteArrayList<>();

    public static Game getInstance() {
        return instance;
    }
    public static void reset() {
        instance = new Game();
    }

    public void initGame() {
        for (ClientHandler client : Server.getClients()) {
            players.add(new Player(client.getClientID()));
            playerCount++;
        }
        Collections.shuffle(players);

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

        deck.addAll(cards);
        Collections.shuffle(deck);
    }

    //game start's entry point
    public void initDraw() {
        for (Player player : players) {
            for (int i = 0; i < 2; i++) {
                Card card = deck.removeFirst();
                sendCardToPlayer(player, card);
                player.changeCardCount(1);
            }
        }

        Card card = deck.removeFirst();
        Server.sendQueue.add(
                new SPacket(
                        new PacketPlayedAdditionalCard(0, card.getValue(), card.getSuit().ordinal()), 0
                )
        );
        startTurn();
    }

    public void startTurn() {
        playedThisTurn = false;
        currentTurnPlayer = nextTurnPlayer;
        currentDamage = nextTurnDamage;
        if (currentDamage > 0) {
            Server.sendQueue.add(new SPacket
                    (
                            new PacketUnderAttack(currentDamage)
                            , players.get(currentTurnPlayer).getClientID()
                    )
            );
        }
        Server.sendQueue.add(new SPacket(new PacketStartTurn(players.get(currentTurnPlayer).getClientID()), players.get(currentTurnPlayer).getClientID()));
        updateTurnCount(1);
    }
    public void endTurn() {
        if (!playedThisTurn) {
            Player player = players.get(currentTurnPlayer);
            int amount = currentDamage == 0 ? 1 : currentDamage;
            for (int i = 0; i < amount; i++) {
                drawDeck(player);
            }
            nextTurnDamage = 0;
            Server.sendQueue.add(new SPacket
                    (
                            new PacketAttackOver()
                            , players.get(currentTurnPlayer).getClientID()
                    )
            );
        }

        for (Player player : players) {
            if (player.getCardCount() == 0) {
                player.outOfGame = true;

                if (nextTurnPlayer == players.indexOf(player)) {
                    updateTurnCount(1);
                }
                Player nextPlayer = players.get(this.nextTurnPlayer);
                players.remove(player);
                winners.add(player);
                playerCount--;
                nextTurnPlayer = players.indexOf(nextPlayer);

                Server.sendQueue.add(new SPacket
                        (
                                new PacketGameClear(player.getClientID())
                                , player.getClientID()
                        )
                );

            }
            if (player.getCardCount() >= 20) {
                player.outOfGame = true;

                if (nextTurnPlayer == players.indexOf(player)) {
                    updateTurnCount(1);
                }
                Player nextPlayer = players.get(this.nextTurnPlayer);
                players.remove(player);
                losers.add(player);
                playerCount--;
                nextTurnPlayer = players.indexOf(nextPlayer);

                Server.sendQueue.add(new SPacket
                        (
                                new PacketGameDead(player.getClientID())
                                , player.getClientID()
                        )
                );
            }
        }
        if(players.size() <= 1) {
            endGame();
        }
        else
            startTurn();
    }

    public void endGame() {
        Player player = null;
        if (!players.isEmpty())
            player = players.removeFirst();

        players.addAll(winners);
        if(player != null)
            players.add(player);
        for (int i = losers.size() - 1; i >= 0; i--) {
            players.add(losers.get(i));
        }

        Server.sendQueue.add(new SPacket(new PacketEnd(players.stream().map(Player::getClientID).toList()), 0));
    }

    public void drawDeck(Player player) {
        if (deck.isEmpty()) {
            Card lastcard = usedCards.removeLast();
            deck.addAll(usedCards);
            usedCards.clear();
            usedCards.add(lastcard);
            Collections.shuffle(deck);
        }
        Card card = deck.removeFirst();
        sendCardToPlayer(player, card);
        player.changeCardCount(1);
    }

    // The card's value goes only to its owner; the others learn only that the owner got one more card.
    private void sendCardToPlayer(Player player, Card card) {
        SPacket toOwner = new SPacket(
                new PacketAddCardToPlayer(player.getClientID(), card.getValue(), card.getSuit().ordinal()),
                player.getClientID()
        );
        toOwner.setSendClientOnly(true);
        Server.sendQueue.add(toOwner);

        SPacket toOthers = new SPacket(
                new PacketAddCardToPlayer(player.getClientID(), HIDDEN_CARD, HIDDEN_CARD),
                player.getClientID()
        );
        toOthers.setSendExceptClient(true);
        Server.sendQueue.add(toOthers);
    }

    public void updateTurnCount(int offset) {
        nextTurnPlayer = (nextTurnPlayer + offset * turnDirection);
        while (nextTurnPlayer < 0)
            nextTurnPlayer += playerCount;
        nextTurnPlayer %= playerCount;
    }

    public List<Integer> getClientIDs() {
        return players.stream().map(Player::getClientID).toList();
    }

    public void setPlayedThisTurn(boolean playedThisTurn) {
        this.playedThisTurn = playedThisTurn;
    }

    public void processCard(int value, int suit) {
        switch (value) {
            case 11: //jump
                if (nextTurnPlayer == (currentTurnPlayer + turnDirection) % playerCount)
                    updateTurnCount(1);
                else
                    updateTurnCount(2);
                break;
            case 12: //reverse
                turnDirection *= -1;
                updateTurnCount(2);
                break;
            case 13:
                setPlayedThisTurn(false);
                Server.sendQueue.add(new SPacket
                        (
                                new PacketProcessK(players.get(currentTurnPlayer).getClientID())
                                , players.get(currentTurnPlayer).getClientID()
                        )
                );
                break;
        }
        Card card = getCard(value, CardSuit.values()[suit]);
        if (card == null)
            return;
        dumpCard(card);
        if(card instanceof AttackCard) {
            if (currentDamage == 0 && nextTurnDamage == 0) {
                Server.sendQueue.add(new SPacket
                        (
                                new PacketUnderAttack(currentDamage)
                                , players.get(currentTurnPlayer).getClientID()
                        )
                );
            }
            nextTurnDamage += ((AttackCard) card).getDamage();
        }
    }

    public void dumpCard(Card card) {
        usedCards.add(card);
    }

    public Card getCard(int value, CardSuit suit) {
        for (Card card : cards) {
            if (card.getValue() == value && card.getSuit() == suit) {
                return card;
            }
        }
        return null;
    }

    public Player getPlayer(int clientID) {
        for (Player player : players) {
            if (player.getClientID() == clientID) {
                return player;
            }
        }
        return null;
    }


}
