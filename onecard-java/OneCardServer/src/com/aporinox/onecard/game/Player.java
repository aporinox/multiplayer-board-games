package com.aporinox.onecard.game;

public class Player {
    private int clientID;
    private int cardCount;
    public boolean outOfGame;

    public Player(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }

    public void changeCardCount(int offset) {
        cardCount += offset;
    }

    public int getCardCount() {
        return cardCount;
    }
}
