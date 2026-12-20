#include <iostream>
#include "Board.h"

Board::Board() {
}

void Board::initDecks() {
	for (int i = -1; i < 12; i++) {
		BlackDeck.addCard(Card(i, Card::CardBLACK));
		WhiteDeck.addCard(Card(i, Card::CardWHITE));
	}
	BlackDeck.shuffle();
	WhiteDeck.shuffle();
}

Card Board::drawCard(int deckIndex) {
	Cards& cards = (deckIndex == 0) ? BlackDeck : WhiteDeck;
	Card card = cards.getCardVector()->back();
	cards.getCardVector()->pop_back();
	return card;
}

int Board::getDeckSize(int deckIndex) {
	return (deckIndex == 0) ? BlackDeck.getCardVector()->size() : WhiteDeck.getCardVector()->size();
}

bool Board::areDecksEmpty() {
	return getDeckSize(0) == 0 && getDeckSize(1) == 0;
}