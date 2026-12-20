package com.aporinox.onecard.game.player;

public class Player {
    private final int clientID;
    private final String username;
    private boolean isReady;
    private int cardCount, opponentIndex;

    public Player(int clientID, String username) {
        this.clientID = clientID;
        this.username = username;
    }

    public int getClientID() {
        return clientID;
    }

    public String getUsername() {
        return username;
    }

    public boolean isReady() {
        return isReady;
    }

    public void setReady(boolean isReady) {
        this.isReady = isReady;
    }

    public int getCardCount() {
        return cardCount;
    }

    public void setCardCount(int cardCount) {
        this.cardCount = cardCount;
    }

    public int getOpponentIndex() {
        return opponentIndex;
    }

    public void setOpponentIndex(int opponentIndex) {
        this.opponentIndex = opponentIndex;
    }

}
