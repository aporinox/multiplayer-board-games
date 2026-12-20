#ifndef GAMEMANAGER_H
#define GAMEMANAGER_H

#include <string.h>
#include <queue>

#include "Board.h"
#include "Packet.h"
#include "Player.h"


enum Phase {
	INIT, WAIT_SORTALL, TURNSTART, WAIT_DRAW, WAIT_SORT, WAIT_GUESS, WAIT_REVEAL, WAIT_AFTERGUESS, TURNEND, GAMEEND
};


class GameManager {

private:
	Phase phase{ Phase::INIT };
	Board board;
	int turnPlayer{ 0 };
	std::vector<Player> Players;

	void addPacket(const Packet& packet);
	void addPlayer(const std::string& name);
	bool waitGame();
	void startGame();
	void initPlayers(std::vector<Player>& Players);
	bool checkGameEnd();
	void endGame();
	Player& getTurnPlayer();
	Player& getPlayer(const std::string& PlayerName);
	void startTurn(const Player& player);
	void draw(Player& player, int deckIndex);
	void updateHandifSorted(const std::string& PlayerName, const std::string& data);
	void startGuess(const Player& player);
	void Guess(Player& player, const std::string& guessedPlayerName, int index, int value);
	void GuessSucceed(Player& player, Player& guessedPlayer, int index, int value);
	void GuessFailed(Player& player, Player& guessedPlayer, int index, int value);
	void Reveal(Player& player, int cardIndex);
	void endTurn();



public:
	GameManager();

	void Update(const DecryptedPacket& packet);
	std::queue<Packet> PacketQueue;
};

#endif