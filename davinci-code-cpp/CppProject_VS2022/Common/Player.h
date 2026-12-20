#ifndef PLAYER_H
#define PLAYER_H

#include <vector>
#include "Card.h"
#include <string>

class Player {

private:
	Cards hand;
	std::string name;
	bool ready{ false };

public:
	Player(std::string name);
	std::string getName() const;
	bool isDead() const;
	bool isReady() const;
	void setReady();

	void addHand(const Card& card);
	void setHand(const Cards& hand);
	bool isHandSorted() const;
	int getHandSize() const;
	void shuffleHand();
	std::string serializeHand() const;

	int checkCard(int index, int value);
	bool isDrawnCardExisting();
	Card& getDrawnCard();
	bool isCardExisting(int index) const;
	Card& getCardbyIndex(int index);
	const Card& getCardbyIndex(int index) const;
	void moveCard(int index, int offset);

};

#endif