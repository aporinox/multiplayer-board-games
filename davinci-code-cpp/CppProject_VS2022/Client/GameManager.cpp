#include <iostream>
#include <string>
#include <sstream>
#include "GameManager.h"

#include "Packet.h"
#include "Player.h"
#include "GuiManager.h"

using std::string;
using std::to_string;

GameManager::GameManager() {
	guimanager.init();
}

bool GameManager::GuiUpdate() {

	bool value = guimanager.tick(Players, BlackDeckSize, WhiteDeckSize, selectedCard, guessedCard);

	while (!guimanager.EventQueue.empty()) {
		Event event = guimanager.EventQueue.front();
		guimanager.EventQueue.pop();

		switch (event.eventtype) {
		case EventType::join:
			addPacket(
				Packet{ PacketCode::JOIN, "/join." + event.datas[0] }
			);
			break;
		case EventType::sort:
			moveSelectedCard(stoi(event.datas[0]));
			break;
		case EventType::select:
			selectCard(event.datas[0], stoi(event.datas[1]));
			break;
		case EventType::decide:
			addPacket(
				Packet{ PacketCode::GAME_SORT, "/servergame.sort." + thePlayer().getName() + "." + thePlayer().serializeHand() }
			);
			break;
		case EventType::draw:
			addPacket(
				Packet{ PacketCode::GAME_DRAW, "/servergame.draw." + thePlayer().getName() + "." + event.datas[0] }
			);
			break;
		case EventType::guess:
			guessBySelectedCard(stoi(event.datas[0]));
			break;
		case EventType::reveal:
			revealBySelectedCard();
			break;
		case EventType::turnend:
			addPacket(
				Packet{ PacketCode::GAME_TURNEND, "/servergame.turnend." + thePlayer().getName() }
			);
			break;

		}
	}
	return value;
}

void GameManager::Update(const DecryptedPacket& packet) {
	switch (packet.packetcode) {

	case PacketCode::GAME_JOINED:
		joinGame(packet.datas[0]);
		break;

	case PacketCode::GAME_TELL:
		if (packet.datas[0] == PlayerMPName) {
			//displayMessage(packet.datas[1]);
		}
		break;

	case PacketCode::GAME_START:
		startGame(std::stoi(packet.datas[0]), packet.datas[1]);
		break;

	case PacketCode::GAME_UPDATEINITDRAW:
		updateHand(packet.datas[0], packet.datas[1]);
		if (packet.datas[0] == PlayerMPName) {
			startInitSortHand();
		}
		break;

	case PacketCode::GAME_UPDATE:
		updateHand(packet.datas[0], packet.datas[1]);
		break;

	case PacketCode::GAME_UPDATEDRAW:
		updateHand(packet.datas[0], packet.datas[1]);
		if (packet.datas[0] == PlayerMPName) {
			startSortHand();
		}
		break;

	case PacketCode::GAME_UPDATESORT:
		updateHand(packet.datas[0], packet.datas[1]);
		if (packet.datas[0] == PlayerMPName) {
			stopSortHand();
		}
		break;

	case PacketCode::GAME_UPDATEDECK:
		updateDeck(stoi(packet.datas[0]), stoi(packet.datas[1]));
		break;

	case PacketCode::GAME_TURNSTARTED:
		startTurn(packet.datas[0]);
		break;

	case PacketCode::GAME_GUESSSTARTED:
		if (packet.datas[0] == PlayerMPName) {
			guess();
		}
		break;

	case PacketCode::GAME_UPDATEGUESSFAILED:
		guessFailed(packet.datas[0], packet.datas[1], stoi(packet.datas[2]), stoi(packet.datas[3]), packet.datas[4]);
		break;

	case PacketCode::GAME_UPDATEGUESSSUCCEED:
		guessSucceed(packet.datas[0], packet.datas[1], stoi(packet.datas[2]), stoi(packet.datas[3]), packet.datas[4]);
		break;

	case PacketCode::GAME_UPDATEGUESSREVEALSTARTED:
		guessFailedReveal(packet.datas[0], packet.datas[1], stoi(packet.datas[2]), stoi(packet.datas[3]));
		break;

	case PacketCode::GAME_ANOTHERGUESSSTARTED:
		if (packet.datas[0] == PlayerMPName) {
			guessAgain();
		}
		break;

	case PacketCode::GAME_TURNENDED:
		endTurn();
		break;
	case PacketCode::GAME_END:
		gameEnd(packet.datas[0]);
		break;
	}
}

void GameManager::guessBySelectedCard(int value) {
	if (selectedCard == nullptr) {
		return;
	}
	for (const Player& player : Players) {
		for (int i = 0; i < player.getHandSize(); i++) {
			if (&player.getCardbyIndex(i) == selectedCard) {
				if (player.getName() != thePlayer().getName() && !selectedCard->getIsRevealed())
					addPacket(
						Packet{ PacketCode::GAME_SORT,
						"/servergame.guess." + thePlayer().getName() + "." + player.getName() + "." + to_string(i) + "." + to_string(value) }
					);
			}
		}
	}
}

void GameManager::revealBySelectedCard() {
	if (selectedCard == nullptr) {
		return;
	}
	for (int i = 0; i < thePlayer().getHandSize(); i++) {
		if (&thePlayer().getCardbyIndex(i) == selectedCard) {
			if (!selectedCard->getIsRevealed())
				addPacket(
					Packet{ PacketCode::GAME_REVEAL, "/servergame.reveal." + thePlayer().getName() + "." + to_string(i) }
				);
		}
	}

}


void GameManager::moveSelectedCard(int offset) {
	if (selectedCard == nullptr) {
		return;
	}
	for (int i = 0; i < thePlayer().getHandSize(); i++) {
		if (&thePlayer().getCardbyIndex(i) == selectedCard) {
			if (thePlayer().isCardExisting(i + offset)) {
				thePlayer().moveCard(i, offset);
				selectedCard = &thePlayer().getCardbyIndex(i + offset);
				break;
			}
		}
	}
}

void GameManager::selectCard(const string& PlayerName, int index) {
	for (Player& player : Players) {
		if (player.getName() == PlayerName) {
			if (player.isCardExisting(index)) {
				Card& newcard = player.getCardbyIndex(index);

				if (&newcard == selectedCard) {
					selectedCard = nullptr;
				}
				else {
					selectedCard = &newcard;
				}
			}
		}
	}
}

void GameManager::GuiClose() {
	guimanager.close();
}

Player& GameManager::thePlayer() {
	return getPlayer(PlayerMPName);
}

Player& GameManager::getPlayer(const string& PlayerName) {
	for (Player& player : Players) {
		if (player.getName() == PlayerName) {
			return player;
		}
	}
}

void GameManager::addPacket(const Packet& packet) {
	PacketQueue.push(packet);
}

void GameManager::joinGame(const std::string& data) {
	PlayerMPName = data;

	guimanager.joinGame(PlayerMPName);
}

void GameManager::initPlayers(int playercount, const std::string& data) {
	std::vector<std::string> playerNames;
	std::istringstream iss(data);
	std::string name;
	while (std::getline(iss, name, '\n')) {
		Players.push_back(Player(name));
	}
	PlayerCount = playercount;
}

void GameManager::updateHand(const string& PlayerName, const string& data) {
	for (Player& player : Players) {
		if (player.getName() == PlayerName) {
			Cards cards = deserializeCards(data);
			player.setHand(cards);
		}
	}
}

void GameManager::updateDeck(int index, int size) {
	int& decksize = index == 0 ? BlackDeckSize : WhiteDeckSize;
	decksize = size;
}

void GameManager::startGame(int playercount, const std::string& data) {
	initPlayers(playercount, data);

	guimanager.startGame();
}


void GameManager::startInitSortHand() {


	guimanager.startInitSortHand();
}

void GameManager::startTurn(const string& PlayerName) {

	guessedCard = nullptr;
	guimanager.startTurn(PlayerName);
	if (PlayerName == PlayerMPName) {
		draw();
	}
}

void GameManager::draw() {


	guimanager.draw();
}

void GameManager::startSortHand() {


	selectedCard = &thePlayer().getDrawnCard();
	guimanager.startSortHand();
}

void GameManager::stopSortHand() {


	guimanager.stopSortHand();
}

void GameManager::guess() {


	guimanager.guess();
}

void GameManager::guessFailed(const string& PlayerName, const string& guessedPlayerName, int index, int value, const string& carddata) {

	updateHand(PlayerName, carddata);

	guessedCard = &getPlayer(guessedPlayerName).getCardbyIndex(index);
	guimanager.guessFailed(value);
}

void GameManager::guessSucceed(const string& PlayerName, const string& guessedPlayerName, int index, int value, const string& carddata) {

	updateHand(guessedPlayerName, carddata);

	guessedCard = &getPlayer(guessedPlayerName).getCardbyIndex(index);
	guimanager.guessSucceed(value);

}

void GameManager::guessFailedReveal(const string& PlayerName, const string& guessedPlayerName, int index, int value) {


	guessedCard = &getPlayer(guessedPlayerName).getCardbyIndex(index);
	guimanager.guessFailed(value);
	if (PlayerName == PlayerMPName) {
		reveal();
	}
}

void GameManager::reveal() {


	guimanager.reveal();
}

void GameManager::guessAgain() {


	guimanager.guessAgain();
}

void GameManager::endTurn() {

}

void GameManager::gameEnd(const string& winner) {


	guimanager.gameEnd(winner);

}
