#include <iostream>
#include <algorithm>
#include <random>
#include <chrono>
#include <boost/thread.hpp>
#include "GameManager.h"

#include "Board.h"
#include "Packet.h"
#include "Player.h"

#define PLAYER_NUM 2

using std::string;
using std::to_string;

GameManager::GameManager() {

}

void GameManager::Update(const DecryptedPacket& packet) {
	switch (packet.packetcode) {
	case PacketCode::JOIN:
		if (waitGame()) {
			addPlayer(packet.datas[0]);
			if (!waitGame()) {
				startGame();
			}
		}
		break;
	case PacketCode::GAME_SORT:
		if (phase == Phase::WAIT_SORTALL) {
			updateHandifSorted(packet.datas[0], packet.datas[1]);
			getPlayer(packet.datas[0]).setReady();
			bool flag = false;
			for (const Player& player : Players) {
				if (!player.isReady()) {
					flag = true;
					break;
				}
			}
			if (!flag) {
				startTurn(getTurnPlayer());
			}
		}
		if (phase == Phase::WAIT_SORT) {
			if (packet.datas[0] == getTurnPlayer().getName()) {
				updateHandifSorted(packet.datas[0], packet.datas[1]);
				if (getTurnPlayer().isHandSorted()) {
					startGuess(getTurnPlayer());
				}
			}
		}
		break;
	case PacketCode::GAME_DRAW:
		if (phase == Phase::WAIT_DRAW) {
			if (packet.datas[0] == getTurnPlayer().getName()) {
				draw(getTurnPlayer(), std::stoi(packet.datas[1]));
			}
		}
		break;
	case PacketCode::GAME_GUESS:
		if (phase == Phase::WAIT_GUESS || phase == Phase::WAIT_AFTERGUESS) {
			if (packet.datas[0] == getTurnPlayer().getName()) {
				Guess(getTurnPlayer(), packet.datas[1], std::stoi(packet.datas[2]), std::stoi(packet.datas[3]));
			}
		}
		break;
	case PacketCode::GAME_REVEAL:
		if (phase == Phase::WAIT_REVEAL) {
			if (packet.datas[0] == getTurnPlayer().getName()) {
				Reveal(getTurnPlayer(), std::stoi(packet.datas[1]));
			}
		}
		break;
	case PacketCode::GAME_TURNEND:
		if (phase == Phase::WAIT_AFTERGUESS) {
			if (packet.datas[0] == getTurnPlayer().getName()) {
				endTurn();
			}
		}
	}
}



void GameManager::addPacket(const Packet& packet) {
	PacketQueue.push(packet);
}

void GameManager::addPlayer(const string& name) {
	if (Players.size() >= PLAYER_NUM) {
		return;
	}
	Players.push_back(Player(name));
}

Player& GameManager::getPlayer(const string& PlayerName) {
	for (Player& player : Players) {
		if (player.getName() == PlayerName) {
			return player;
		}
	}
}

bool GameManager::waitGame() {
	return Players.size() < PLAYER_NUM;
}

void GameManager::startGame() {

	std::string playerNames;
	for (const Player& player : Players) {
		playerNames += player.getName() + "\n";
	}

	addPacket(
		Packet{ PacketCode::GAME_START, "/clientgame.start." + to_string(Players.size()) + "." + playerNames }
	);

	std::shuffle(Players.begin(), Players.end(), std::default_random_engine(std::chrono::system_clock::now().time_since_epoch().count()));

	board.initDecks();
	initPlayers(Players);

	for (const Player& player : Players) {
		addPacket(
			Packet{ PacketCode::GAME_UPDATEINITDRAW, "/clientgame.updateinitdraw." + player.getName() + "." + player.serializeHand() }
		);
	}

	for (int deckIndex = 0; deckIndex < 2; deckIndex++) {
		addPacket(
			Packet{ PacketCode::GAME_UPDATEDECK, "/clientgame.updatedeck." + to_string(deckIndex) + "." + to_string(board.getDeckSize(deckIndex)) }
		);
	}


	phase = Phase::WAIT_SORTALL;
}

void GameManager::initPlayers(std::vector<Player>& Players) {
	for (Player& player : Players) {
		for (int i = 0; i < 2; i++) {
			player.addHand(board.drawCard(0));
			player.addHand(board.drawCard(1));
		}
		player.shuffleHand();
	}
}

Player& GameManager::getTurnPlayer() {
	if (phase == Phase::TURNEND) {
		turnPlayer += 1;
		turnPlayer %= PLAYER_NUM;
	}
	return Players[turnPlayer];
}

void GameManager::startTurn(const Player& player) {

	if (checkGameEnd()) {
		endGame();
		return;
	}

	phase = Phase::TURNSTART;
	addPacket(
		Packet{ PacketCode::GAME_TURNSTARTED, "/clientgame.turnstarted." + player.getName() }
	);
	phase = Phase::WAIT_DRAW;

	if (board.areDecksEmpty()) {
		startGuess(player);
	}
}

void GameManager::draw(Player& player, int deckIndex) {

	Card card = board.drawCard(deckIndex);
	card.setJustDrawn(true);
	player.addHand(card);

	addPacket(
		Packet{ PacketCode::GAME_UPDATEDRAW, "/clientgame.updatedraw." + player.getName() + "." + player.serializeHand() }
	);
	addPacket(
		Packet{ PacketCode::GAME_UPDATEDECK, "/clientgame.updatedeck." + to_string(deckIndex) + "." + to_string(board.getDeckSize(deckIndex)) }
	);
	phase = Phase::WAIT_SORT;
}

void GameManager::updateHandifSorted(const string& PlayerName, const string& data) {
	for (Player& player : Players) {
		if (player.getName() == PlayerName) {
			Cards cards = deserializeCards(data);
			if (cards.areCardsSorted()) {
				player.setHand(cards);
				addPacket(
					Packet{ PacketCode::GAME_UPDATESORT, "/clientgame.updatesort." + player.getName() + "." + player.serializeHand() }
				);
			}
			else {
				addPacket(
					Packet{ PacketCode::GAME_TELL, "/clientgame.tell." + player.getName() + "." + "[Game] Cards are not sorted!" }
				);
			}
		}
	}
}

void GameManager::startGuess(const Player& player) {
	addPacket(
		Packet{ PacketCode::GAME_GUESSSTARTED, "/clientgame.guessstarted." + player.getName() }
	);
	phase = Phase::WAIT_GUESS;
}

void GameManager::Guess(Player& player, const std::string& guessedPlayerName, int index, int value) {
	for (Player& guessedPlayer : Players) {
		if (guessedPlayer.getName() == guessedPlayerName) {
			int result = guessedPlayer.checkCard(index, value);
			if (result == -1) {
				addPacket(
					Packet{ PacketCode::GAME_TELL, "/clientgame.tell." + player.getName() + "." + "[Game] Wrong index!" }
				);
			}
			if (result == 0) {
				GuessFailed(player, guessedPlayer, index, value);
			}
			if (result == 1) {
				GuessSucceed(player, guessedPlayer, index, value);
			}
		}
	}
}

void GameManager::GuessSucceed(Player& player, Player& guessedPlayer, int index, int value) {
	addPacket(
		Packet{ PacketCode::GAME_UPDATEGUESSSUCCEED,
		"/clientgame.updateguesssucceed." + player.getName() + "." + guessedPlayer.getName() + "." + std::to_string(index) + "." + std::to_string(value) + "." + guessedPlayer.serializeHand() }
	);

	if (checkGameEnd()) {
		endGame();
		return;
	}
	else {
		addPacket(
			Packet{ PacketCode::GAME_ANOTHERGUESSSTARTED, "/clientgame.anotherguessstarted." + player.getName() }
		);
		phase = Phase::WAIT_AFTERGUESS;
	}
}

void GameManager::GuessFailed(Player& player, Player& guessedPlayer, int index, int value) {
	if (!player.isDrawnCardExisting()) {
		//reveal card
		addPacket(
			Packet{ PacketCode::GAME_UPDATEGUESSREVEALSTARTED,
			"/clientgame.updateguessrevealstarted." + player.getName() + "." + guessedPlayer.getName() + "." + std::to_string(index) + "." + std::to_string(value) }
		);
		phase = Phase::WAIT_REVEAL;
	}
	else {
		player.getDrawnCard().setIsRevealed(true);
		addPacket(
			Packet{ PacketCode::GAME_UPDATEGUESSFAILED,
			"/clientgame.updateguessfailed." + player.getName() + "." + guessedPlayer.getName() + "." + std::to_string(index) + "." + std::to_string(value) + "." + player.serializeHand() }
		);
		endTurn();
	}
}

void GameManager::Reveal(Player& player, int cardIndex) {

	if (!player.isCardExisting(cardIndex)) {
		addPacket(
			Packet{ PacketCode::GAME_TELL, "/clientgame.tell." + player.getName() + "." + "[Game] Wrong index! Card doesn't exist." }
		);
	}
	else {
		Card& card = player.getCardbyIndex(cardIndex);
		if (card.getIsRevealed()) {
			addPacket(
				Packet{ PacketCode::GAME_TELL, "/clientgame.tell." + player.getName() + "." + "[Game] Wrong index! Card is already revealed." }
			);
		}
		else {
			card.setIsRevealed(true);
			addPacket(
				Packet{ PacketCode::GAME_UPDATEREVEAL, "/clientgame.updatereveal." + player.getName() + "." + player.serializeHand() }
			);
			endTurn();
		}
	}
}

void GameManager::endTurn() {

	addPacket(
		Packet{ PacketCode::GAME_TURNENDED, "/clientgame.turnended." + getTurnPlayer().getName() }
	);
	if (getTurnPlayer().isDrawnCardExisting()) {
		getTurnPlayer().getDrawnCard().setJustDrawn(false);

		addPacket(
			Packet{ PacketCode::GAME_UPDATETURNEND, "/clientgame.updateturnended." + getTurnPlayer().getName() + "." + getTurnPlayer().serializeHand() }
		);
	}
	phase = Phase::TURNEND;

	startTurn(getTurnPlayer());
}

bool GameManager::checkGameEnd() {
	int count{ 0 };
	for (const Player& player : Players) {
		if (player.isDead()) {
			count++;
		}
	}
	return count == Players.size() - 1;
}

void GameManager::endGame() {
	phase == Phase::GAMEEND;
	string winner;
	for (const Player& player : Players) {
		if (!player.isDead()) {
			winner = player.getName();
		}
	}
	addPacket(
		Packet{ PacketCode::GAME_END, "/clientgame.end." + winner }
	);
}