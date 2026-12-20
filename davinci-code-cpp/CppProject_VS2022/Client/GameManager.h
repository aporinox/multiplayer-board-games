#ifndef GAMEMANAGER_H
#define GAMEMANAGER_H

#include <string.h>
#include <queue>

#include "Packet.h"
#include "Player.h"
#include "GuiManager.h"

using std::string;

class GameManager {

private:

	GuiManager guimanager;
	std::vector<Player> Players;
	int PlayerCount{ 0 };
	std::string PlayerMPName;
	Player& thePlayer();

	int BlackDeckSize{ 0 };
	int WhiteDeckSize{ 0 };

	void addPacket(const Packet& packet);
	void joinGame(const string& data);
	void startGame(int playercount, const string& data);
	void initPlayers(int playercount, const string& data);
	Player& getPlayer(const string& PlayerName);
	void updateHand(const string& PlayerName, const string& data);
	void updateDeck(int index, int size);
	void startTurn(const string& PlayerName);
	void draw();
	void startSortHand();
	void startInitSortHand();
	void stopSortHand();
	void guess();
	void guessSucceed(const string& PlayerName, const string& guessedPlayerName, int index, int value, const string& carddata);
	void guessFailed(const string& PlayerName, const string& guessedPlayerName, int index, int value, const string& carddata);
	void guessFailedReveal(const string& PlayerName, const string& guessedPlayerName, int index, int value);
	void reveal();
	void guessAgain();
	void endTurn();
	void gameEnd(const string& winner);

	Card* selectedCard{ nullptr };
	Card* guessedCard{ nullptr };
	void selectCard(const string& PlayerName, int index);
	void moveSelectedCard(int offset);
	void guessBySelectedCard(int value);
	void revealBySelectedCard();

public:
	GameManager();

	void Update(const DecryptedPacket& packet);
	std::queue<Packet> PacketQueue;

	bool GuiUpdate();
	void GuiClose();
};

#endif