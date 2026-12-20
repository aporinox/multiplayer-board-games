#include <iostream>
#include <sstream>
#include "Player.h"

#include "Card.h"

Player::Player(std::string name)
	:name(name) {
}

std::string Player::getName() const {
	return name;
}

bool Player::isDead() const {
	for (const Card& card : *hand.getCardVector()) {
		if (!card.getIsRevealed()) {
			return false;
		}
	}
	return true;
}

bool Player::isReady() const {
	return ready;
}

void Player::setReady() {
	if (isHandSorted()) {
		ready = true;
	}
}

int Player::checkCard(int index, int value) {
	if (index < 0 || index >= getHandSize()) {
		return -1; //index error
	}
	Card& card = hand.getCardbyIndex(index);
	if (card.getValue() == value) {
		card.setIsRevealed(true);
		return 1;
	}
	return 0;
}

void Player::addHand(const Card& card) {
	hand.addCard(card);
}

void Player::setHand(const Cards& hand) {
	this->hand = hand;
}

bool Player::isHandSorted() const {
	return hand.areCardsSorted();
}

int Player::getHandSize() const {
	return hand.getCardVector()->size();
}

std::string Player::serializeHand() const {
	return hand.serializeCards();
}

bool Player::isDrawnCardExisting() {
	for (int i = 0; i < getHandSize(); i++) {
		if (hand.getCardbyIndex(i).getJustDrawn()) {
			return true;
		}
	}
	return false;
}

Card& Player::getDrawnCard() {
	for (int i = 0; i < getHandSize(); i++) {
		if (hand.getCardbyIndex(i).getJustDrawn()) {
			return hand.getCardbyIndex(i);
		}
	}
}

bool Player::isCardExisting(int index) const {
	if (index < 0 || index >= getHandSize()) {
		return false;
	}
	return true;
}

Card& Player::getCardbyIndex(int index) {
	return hand.getCardbyIndex(index);
}

const Card& Player::getCardbyIndex(int index) const {
	return hand.getCardbyIndex(index);
}

void Player::shuffleHand() {
	hand.shuffle();
}

void Player::moveCard(int index, int offset) {
	hand.moveCard(index, offset);
}