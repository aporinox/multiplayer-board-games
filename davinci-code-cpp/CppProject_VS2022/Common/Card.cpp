#include <sstream>
#include <algorithm>
#include <random>
#include <iostream>
#include <chrono>
#include "Card.h"


Card::Card(int value, CardColor color)
	: value(value), color(color) {
}

int Card::getValue() const {
	return value;
}

Card::CardColor Card::getColor() const {
	return color;
}

bool Card::getIsRevealed() const {
	return isRevealed;
}

void Card::setIsRevealed(bool revealed) {
	isRevealed = revealed;
}

bool Card::getJustDrawn() const {
	return justDrawn;
}

void Card::setJustDrawn(bool justdrawn) {
	justDrawn = justdrawn;
}

std::string Card::serializeCard() const {
	int serial = (value + 1) + (static_cast<int>(color) * 16) + (isRevealed * 32) + (justDrawn * 64);
	return std::to_string(serial);
}

Card deserializeCard(const std::string& data) {
	int serial = (stoi(data));
	int value = serial % 16 - 1;
	int color = (serial / 16) % 2;
	bool isRevealed = (serial / 32) % 2;
	bool justDrawn = (serial / 64) % 2;
	Card card = Card(value, static_cast<Card::CardColor>(color));
	card.setIsRevealed(isRevealed);
	card.setJustDrawn(justDrawn);
	return card;
}

Cards::Cards() {
}

std::string Cards::serializeCards() const {
	std::ostringstream oss;
	for (const Card& card : card_vector) {
		oss << card.serializeCard() << "\n";
	}
	return oss.str();
}

Cards deserializeCards(const std::string& data) {
	Cards cards;
	std::istringstream iss(data);
	std::string line;
	while (std::getline(iss, line)) {
		cards.addCard(deserializeCard(line));
	}
	return cards;
}


//check if the card is sorted
//if the number is same, black comes first
//joker card(whose value is -1) can be anywhere
bool Cards::areCardsSorted() const {

	if (card_vector.size() < 2) {
		return true;
	}

	std::vector<Card> copiedhand;

	for (const Card& card : card_vector) {
		if (card.getValue() == -1) {
			continue;
		}
		copiedhand.push_back(card);
	}

	for (int i = 0; i < copiedhand.size() - 1; i++) {
		if (copiedhand[i].getValue() > copiedhand[i + 1].getValue()) {
			return false;
		}
		else if (copiedhand[i].getValue() == copiedhand[i + 1].getValue()) {
			if (copiedhand[i].getColor() > copiedhand[i + 1].getColor()) {
				return false;
			}
		}
	}
	return true;
}

Card& Cards::getCardbyIndex(int index) {
	return card_vector[index];
}

const Card& Cards::getCardbyIndex(int index) const {
	return card_vector[index];
}

void Cards::addCard(const Card& card) {
	card_vector.push_back(card);
}

std::vector<Card>* Cards::getCardVector() const {
	return const_cast<std::vector<Card>*>(&card_vector);
}

void Cards::setCardVector(const std::vector<Card>& card_vector) {
	this->card_vector = card_vector;
}

void Cards::shuffle() {
	unsigned seed = std::chrono::system_clock::now().time_since_epoch().count();
	std::shuffle(card_vector.begin(), card_vector.end(), std::default_random_engine(seed));
}

void Cards::moveCard(int index, int offset) {
	if (index < 0 || index >= card_vector.size() || index + offset < 0 || index + offset >= card_vector.size()) {
		return;
	}
	std::swap(card_vector[index], card_vector[index + offset]);
}