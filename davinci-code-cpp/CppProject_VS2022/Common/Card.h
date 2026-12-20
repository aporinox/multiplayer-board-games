#ifndef CARD_H
#define CARD_H

#include <vector>
#include <string>

class Card {

public:

	enum CardColor {
		CardBLACK,
		CardWHITE
	};

	Card(int value, CardColor color);
	int getValue() const;
	CardColor getColor() const;
	bool getIsRevealed() const;
	void setIsRevealed(bool revealed);
	bool getJustDrawn() const;
	void setJustDrawn(bool justdrawn);

	std::string serializeCard() const;

private:
	int value; // 0 to 11, -1 for joker
	CardColor color;
	bool isRevealed{ false };
	bool justDrawn{ false };
	bool isSelected{ false };
};

class Cards {

private:
	std::vector<Card> card_vector;

public:
	Cards();
	bool areCardsSorted() const;
	std::string serializeCards() const;
	Card& getCardbyIndex(int index);
	const Card& getCardbyIndex(int index) const;

	void addCard(const Card& card);
	std::vector<Card>* getCardVector() const;
	void setCardVector(const std::vector<Card>& card_vector);
	void shuffle();
	void moveCard(int index, int offset);

};


Card deserializeCard(const std::string& data);
Cards deserializeCards(const std::string& data);



#endif