package com.aporinox.onecard.game.card.attack;

import com.aporinox.onecard.game.card.Card;
import com.aporinox.onecard.game.card.CardSuit;

public class BlackJoker extends AttackCard {
    public BlackJoker() {
        super(0, CardSuit.BLACKJOKER);
    }

    @Override
    public int getDamage() {
        return 7;
    }

    @Override
    public boolean isStackableUnder(Card card) {
        return false;
    }

    @Override
    public boolean isPlayableUnder(Card card) {
        if (card.getSuit() == CardSuit.SPADE || card.getSuit() == CardSuit.CLUB || card.getValue() == this.value) {
            return true;
        }
        return false;
    }
}
