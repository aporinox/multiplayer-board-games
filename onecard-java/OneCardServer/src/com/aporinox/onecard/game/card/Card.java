package com.aporinox.onecard.game.card;

import com.aporinox.onecard.game.card.attack.BlackJoker;
import com.aporinox.onecard.game.card.attack.RedJoker;

//make an Card class that will be used to create a card object.
//Standard poker card.
public class Card {

    protected final int value; //1~13
    protected final CardSuit suit;

    public Card(int value, CardSuit suit) {
        this.value = value;
        this.suit = suit;
    }

    public int getValue() {
        return value;
    }

    public CardSuit getSuit() {
        return suit;
    }

    public int getDamage() {
        return 0;
    }

    public boolean isStackableUnder(Card card) {
        if (card.value == this.value) {
            return true;
        }
        return false;
    }

    public boolean isPlayableUnder(Card card) {
        if (card instanceof BlackJoker) {
            return this.suit == CardSuit.CLUB || this.suit == CardSuit.SPADE;
        }
        if (card instanceof RedJoker) {
            return this.suit == CardSuit.HEART || this.suit == CardSuit.DIAMOND;
        }
        if (card.getSuit() == this.suit || card.getValue() == this.value) {
            return true;
        }
        return false;
    }
}
