#pragma once
#include <string>
#include <queue>

#include "Packet.h"
#include "Player.h"
#include "Card.h"

enum class EventType {
	join, select, sort, decide, draw, guess, reveal, turnend
};

struct Event {
	EventType eventtype;
	std::vector<std::string> datas;
};

class GuiManager
{

	enum Phase {
		join, wait, ingame, ingame_init, ingame_initsort, ingame_draw, ingame_sort,
		ingame_guess, ingame_guess_failed, ingame_guess_succeed, ingame_guess_failed_reveal, ingame_guess_askagain,
		ingame_waiting_turnend, ingame_end
	};

	Phase phase{ Phase::join };
	std::string PlayerMPName;
	int guessValue{ 0 };

	// 텍스트 입력 변수
	std::string inputText = "";
	char textBuffer[256] = "";  // 사용자 입력을 받을 텍스트 버퍼
	int textLength = 0;  // 텍스트의 길이

public:
	GuiManager();
	void init();
	bool tick(const std::vector<Player>& Players, int BlackDeckSize, int WhiteDeckSize, Card* selectedCard, Card* guessedCard);
	void close();

	void joinGame(const std::string& data);
	void startGame();
	void startSortHand();
	void startInitSortHand();
	void stopSortHand();
	void startTurn(const std::string& PlayerName);
	void draw();
	void guess();
	void guessFailed(int value);
	void guessSucceed(int value);
	void reveal();
	void guessAgain();
	void gameEnd(const std::string& winner);

	std::queue<Event> EventQueue;

private:
	Card* selectedCard{ nullptr };
	Card* guessedCard{ nullptr };
	std::string turnPlayerName;
	int guessedValue{ 0 };
	std::string winnerName;

	void update();
	void keyboardUpdate();
	void guessValueUpdate();
	void addEvent(const Event& event);
	std::string getValueString(int value);

	void drawPlayer(const Player& player);
	void drawCard(const Player& player, const Card& card, float cardX, float cardY, int index);
	void drawSort();
	void drawDeck(int BlackDeckSize, int WhiteDeckSize);

	void drawIngame();
	void drawIngameInit();
	void drawDraw(int BlackDeckSize, int WhiteDeckSize);
	void drawGuess();
	void drawGuessFailed();
	void drawGuessSucceed();
	void drawGuessFailedReveal();
	void drawGuessAskAgain();
};