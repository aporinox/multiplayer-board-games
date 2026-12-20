#ifndef BOARD_H
#define BOARD_H

#include <vector>
#include "Card.h"
#include "Player.h"

class Board {

private:
	Cards BlackDeck;
	Cards WhiteDeck;

public:
	Board();
	void initDecks();
	bool areDecksEmpty();
	Card drawCard(int deckIndex);
	int getDeckSize(int deckIndex);
};

#endif