package com.aporinox.onecard.game.card.attack;

import com.aporinox.onecard.game.card.Card;
import com.aporinox.onecard.game.card.CardSuit;

public class AttackCard extends Card {

    public AttackCard(int value, CardSuit suit) {
        super(value, suit);
    }

    public boolean isPlayableUnderWhenAttack(Card card) {
        if (card instanceof AttackCard) {
            if (this.getDamage() >= card.getDamage()) {
                return isPlayableUnder(card);
            }
        }
        return false;
    }

    public boolean isStackableUnderWhenAttack(Card card) {
        if (card instanceof AttackCard) {
            if (this.getDamage() >= card.getDamage()) {
                return isStackableUnder(card);
            }
        }
        return false;
    }

    public int getDamage() {

        if (value == 1) {
            if(suit == CardSuit.SPADE) {
                return 5;
            }
            return 3;
        } else if (value == 2) {
            return 2;
        } else {
            return 0;
        }
    }

}
