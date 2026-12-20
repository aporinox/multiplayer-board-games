package com.aporinox.onecard.game.player;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.aporinox.onecard.game.card.Card;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class PlayerMP extends Player {
    public PlayerMP(int clientID, String username) {
        super(clientID, username);
    }

    private final List<Card> cards = new CopyOnWriteArrayList<>();
    private final MutableLiveData<List<Card>> cardsLiveData = new MutableLiveData<>(cards);

    public synchronized void addCard(Card card) {
        cards.add(card);
        cardsLiveData.postValue(cards);
    }

    public synchronized void removeCard(Card card) {
        cards.remove(card);
        cardsLiveData.postValue(cards);
    }

    public LiveData<List<Card>> getCardsLiveData() {
        return cardsLiveData;
    }

    public List<Card> getCards() {
        return cards;
    }
}
