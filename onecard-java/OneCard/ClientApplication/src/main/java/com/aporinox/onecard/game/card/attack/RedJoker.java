package com.aporinox.onecard.game.card.attack;

import com.aporinox.onecard.game.card.Card;
import com.aporinox.onecard.game.card.CardSuit;

public class RedJoker extends AttackCard {
    public RedJoker() {
        super(0, CardSuit.REDJOKER);
    }

    @Override
    public int getDamage() {
        return 10;
    }

    @Override
    public boolean isStackableUnder(Card card) {
        return false;
    }

    @Override
    public boolean isPlayableUnder(Card card) {
        if (card.getSuit() == CardSuit.HEART || card.getSuit() == CardSuit.DIAMOND || card.getValue() == this.value) {
            return true;
        }
        return false;
    }

}
