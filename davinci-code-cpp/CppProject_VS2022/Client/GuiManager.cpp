#include "raylib.h"
#include "GuiManager.h"

#include "Packet.h"
#include "Player.h"
#include "Card.h"

GuiManager::GuiManager() {
}

void GuiManager::init() {
	InitWindow(800, 450, "CppProject-Client");
	SetTargetFPS(240);
}

bool GuiManager::tick(const std::vector<Player>& Players, int BlackDeckSize, int WhiteDeckSize, Card* selectedCard, Card* guessedCard) {

	this->selectedCard = selectedCard;
	this->guessedCard = guessedCard;

	if (!WindowShouldClose()) {

		update();

		BeginDrawing();
		ClearBackground({ 210, 180, 140, 255 });

		if (phase == Phase::join) {

			keyboardUpdate();
			// 입력창 배경
			Rectangle joinButton = { 200, 300, 400, 40 };
			bool mouseOverJoinButton = CheckCollisionPointRec(GetMousePosition(), joinButton);
			DrawRectangleRec(joinButton, mouseOverJoinButton ? GRAY : LIGHTGRAY);
			DrawText("Join", 400 - int(MeasureText("Join", 35) / 2), 320 - int(35 / 2), 35, BLACK);


			// 입력 텍스트 그리기
			// textBuffer를 가운데 정렬해서 출력
			DrawText(textBuffer, 400 - int(MeasureText(textBuffer, 35) / 2), 210, 35, WHITE);

			// 텍스트 필드 레이블, 가운데 정렬해서
			DrawText("Type nickname:", 400 - int(MeasureText("Type nickname:", 35) / 2), 150, 35, BLACK);

			if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && mouseOverJoinButton) {
				if (textBuffer != "") {
					inputText = textBuffer;
					std::vector<std::string> datas;
					datas.push_back(inputText);
					addEvent(
						Event{ EventType::join, datas }
					);
				}
			}
		}
		else if (phase == Phase::wait) {
			DrawText("Waiting for other players...", 400 - int(MeasureText("Waiting for other players...", 35) / 2), 210, 35, WHITE);
		}
		else if (phase >= 2) { //ingame
			for (const Player& player : Players) {
				drawPlayer(player);
			}
			drawDeck(BlackDeckSize, WhiteDeckSize);
		}

		if (phase == Phase::ingame) {
			drawIngame();
		}
		if (phase == Phase::ingame_init) {
			drawIngameInit();
		}
		if (phase == Phase::ingame_sort || phase == Phase::ingame_initsort) {
			drawSort();
		}
		if (phase == Phase::ingame_draw) {
			drawDraw(BlackDeckSize, WhiteDeckSize);
		}
		if (phase == Phase::ingame_guess) {
			drawGuess();
		}
		if (phase == Phase::ingame_guess_failed) {
			drawGuessFailed();
		}
		if (phase == Phase::ingame_guess_succeed) {
			drawGuessSucceed();
		}
		if (phase == Phase::ingame_guess_failed_reveal) {
			drawGuessFailedReveal();
		}
		if (phase == Phase::ingame_guess_askagain) {
			drawGuessAskAgain();
		}
		if (phase == Phase::ingame_waiting_turnend) {
			DrawText("Waiting...", 400 - int(MeasureText("Waiting...", 30) / 2), 225 - 15, 30, WHITE);
		}
		if (phase == Phase::ingame_end) {
			DrawText((winnerName + " wins!").c_str(), 400 - int(MeasureText((winnerName + " wins!").c_str(), 30) / 2), 225 - 15, 30, WHITE);
		}

		DrawFPS(10, 10);
		EndDrawing();
		return true;
	}
	return false;
}

void GuiManager::joinGame(const std::string& data) {
	PlayerMPName = data;
	phase = Phase::wait;
	SetWindowTitle(("CppProject-Client : " + PlayerMPName).c_str());
}

void GuiManager::startGame() {
	phase = Phase::ingame_init;
}

void GuiManager::startSortHand() {
	phase = Phase::ingame_sort;
}

void GuiManager::startInitSortHand() {
	phase = Phase::ingame_initsort;
}


void GuiManager::stopSortHand() {
	if (phase == Phase::ingame_sort)
		phase = Phase::ingame;
	if (phase == Phase::ingame_initsort)
		phase = Phase::ingame_init;
}

void GuiManager::startTurn(const std::string& PlayerName) {
	phase = Phase::ingame;
	turnPlayerName = PlayerName;
}

void GuiManager::draw() {
	phase = Phase::ingame_draw;
}

void GuiManager::guess() {
	phase = Phase::ingame_guess;
}

void GuiManager::guessFailed(int value) {
	phase = Phase::ingame_guess_failed;
	guessedValue = value;
}

void GuiManager::guessSucceed(int value) {
	phase = Phase::ingame_guess_succeed;
	guessedValue = value;
}

void GuiManager::reveal() {
	phase = Phase::ingame_guess_failed_reveal;
}

void GuiManager::guessAgain() {
	phase = Phase::ingame_guess_askagain;
}

void GuiManager::gameEnd(const std::string& winner) {
	phase = Phase::ingame_end;
	winnerName = winner;
}

void GuiManager::addEvent(const Event& event) {
	EventQueue.push(event);
}

void GuiManager::close() {
	CloseWindow();
}

void GuiManager::update() {
	//do update;
}

void GuiManager::keyboardUpdate() {

	if (IsKeyPressed(KEY_BACKSPACE) && textLength > 0) {
		textLength--;
		textBuffer[textLength] = '\0';  // BACKSPACE 처리
	}

	// 다른 키 입력 처리 (영문자 및 숫자)
	for (int key = 32; key <= 126; key++) {
		if (IsKeyPressed(key)) {
			if (textLength < 255) {  // 텍스트 길이 제한
				textBuffer[textLength] = (char)key;
				textLength++;
				textBuffer[textLength] = '\0';  // null terminator
			}
		}
	}
}

void GuiManager::guessValueUpdate() {

	if (IsKeyPressed(KEY_UP)) {
		guessValue++;
		if (guessValue > 11) {
			guessValue = 11;
		}
	}
	if (IsKeyPressed(KEY_DOWN)) {
		guessValue--;
		if (guessValue < -1) {
			guessValue = -1;
		}
	}
}

std::string GuiManager::getValueString(int value) {
	if (value >= 0 && value <= 11)
		return std::to_string(value);
	if (value == -1)
		return "-";
	return "E";
}

void GuiManager::drawPlayer(const Player& player) {

	if (player.getName() == PlayerMPName) {
		DrawText(PlayerMPName.c_str(), 30, 380, 20, BLACK);
	}
	else {
		DrawText(player.getName().c_str(), 30, 50, 20, BLACK);
	}

	//카드들이 가운데로 정렬되도록 카드의 시작 X 위치를 계산
	float cardX = 400 - (player.getHandSize() * 50 + (player.getHandSize() - 1) * 10) / 2;
	float cardY = 50; // 카드의 시작 Y 위치
	int cardSpacing = 10; // 카드 간의 간격
	int cardWidth = 50; // 카드의 너비
	int cardHeight = 70; // 카드의 높이

	if (player.getName() == PlayerMPName) {
		cardY += 280;
	}

	for (int i = 0; i < player.getHandSize(); i++) {
		drawCard(player, player.getCardbyIndex(i), cardX, cardY, i);
		cardX += cardWidth + cardSpacing;
	}
}

void GuiManager::drawCard(const Player& player, const Card& card, float cardX, float cardY, int index) {
	float cardWidth = 50; // 카드의 너비
	float cardHeight = 70; // 카드의 높이
	Color cardColor = DARKBROWN;
	Color textColor = DARKBROWN;
	switch (card.getColor()) {
	case Card::CardBLACK:
		cardColor = BLACK;
		textColor = WHITE;
		break;
	case Card::CardWHITE:
		cardColor = WHITE;
		textColor = BLACK;
		break;
	}

	int cardValue = card.getValue();
	std::string cardName = getValueString(cardValue);

	// 카드 그리기
	DrawRectangle(cardX, cardY, cardWidth, cardHeight, cardColor);
	bool isMouseOverCard = CheckCollisionPointRec(GetMousePosition(), Rectangle{ (float)cardX, (float)cardY, (float)cardWidth, (float)cardHeight });
	if (phase != Phase::ingame_sort) {
		if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && isMouseOverCard) {
			std::vector<std::string> datas;
			datas.push_back(player.getName());
			datas.push_back(std::to_string(index));

			addEvent(
				Event{ EventType::select, datas }
			);
		}
	}

	if (&card == selectedCard) {
		DrawRectangleLinesEx(Rectangle{ cardX, cardY, cardWidth, cardHeight }, 2.5, RED);
	}
	if (card.getJustDrawn()) {
		DrawRectangleLinesEx(Rectangle{ cardX, cardY, cardWidth, cardHeight }, 2.5, BLUE);
	}
	if (&card == guessedCard) {
		DrawRectangleLinesEx(Rectangle{ cardX, cardY, cardWidth, cardHeight }, 2.5, GREEN);
	}
	if (player.getName() == PlayerMPName && !card.getIsRevealed()) {
		DrawText(cardName.c_str(), cardX + cardWidth / 2 - MeasureText(std::to_string(cardValue).c_str(), 20) / 2, cardY + cardHeight / 2 - 10, 20, textColor);
	}
	if (card.getIsRevealed()) {
		DrawText(cardName.c_str(), cardX + cardWidth / 2 - MeasureText(std::to_string(cardValue).c_str(), 20) / 2, cardY + cardHeight / 2 - 10, 20, RED);
	}
}

void GuiManager::drawDeck(int BlackDeckSize, int WhiteDeckSize) {
	//drawsort의 DECIDE 버튼 왼쪽에는 블랙카드 덱, 오른쪽에는 화이트카드 덱을 그림 (카드보다 조금더 큰 직사각형)_
	//각 덱에는 카드의 수를 표시
	Rectangle BlackDeck = { 180, 175, 70, 100 };
	Rectangle WhiteDeck = { 550, 175, 70, 100 };

	DrawRectangleRec(BlackDeck, BLACK);
	DrawRectangleRec(WhiteDeck, WHITE);

	DrawText(std::to_string(BlackDeckSize).c_str(), 180 + 35 - MeasureText(std::to_string(BlackDeckSize).c_str(), 20) / 2, 175 + 50 - 20 / 2, 20, WHITE);
	DrawText(std::to_string(WhiteDeckSize).c_str(), 550 + 35 - MeasureText(std::to_string(WhiteDeckSize).c_str(), 20) / 2, 175 + 50 - 20 / 2, 20, BLACK);
}

void GuiManager::drawSort() {
	// 왼쪽을 가르키는 삼각형과
			// 오른쪽을 가르키는 삼각형을
			// 가운데에 그려서
			// 각각을 클릭하면 selectedCard가 왼쪽 또는 오른쪽으로 움직이게 하는 event를 eventqueue에 add

	Vector2 leftArrowPos = { 320, 225 };
	Vector2 rightArrowPos = { 480, 225 };
	int arrowSize = 40;

	// 왼쪽 삼각형 그리기

	DrawTriangle(
		{ leftArrowPos.x - arrowSize, leftArrowPos.y },
		{ leftArrowPos.x, leftArrowPos.y + arrowSize },
		{ leftArrowPos.x, leftArrowPos.y - arrowSize },
		GOLD
	);

	// 오른쪽 삼각형 그리기
	DrawTriangle(
		{ rightArrowPos.x, rightArrowPos.y - arrowSize },
		{ rightArrowPos.x, rightArrowPos.y + arrowSize },
		{ rightArrowPos.x + arrowSize, rightArrowPos.y },
		GOLD
	);

	// 왼쪽 삼각형 클릭 이벤트 처리
	if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && CheckCollisionPointTriangle(GetMousePosition(), { leftArrowPos.x, leftArrowPos.y - arrowSize }, { leftArrowPos.x, leftArrowPos.y + arrowSize }, { leftArrowPos.x - arrowSize, leftArrowPos.y })) {
		std::vector<std::string> datas;
		datas.push_back(std::to_string(-1));
		addEvent(
			Event{ EventType::sort, datas }
		);
	}

	// 오른쪽 삼각형 클릭 이벤트 처리
	if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && CheckCollisionPointTriangle(GetMousePosition(), { rightArrowPos.x, rightArrowPos.y - arrowSize }, { rightArrowPos.x, rightArrowPos.y + arrowSize }, { rightArrowPos.x + arrowSize, rightArrowPos.y })) {
		std::vector<std::string> datas;
		datas.push_back(std::to_string(1));
		addEvent(
			Event{ EventType::sort, datas }
		);
	}

	//두 삼각형 사이에 "DECIDE" 버튼을 그림, 버튼 클릭시 이벤트 추가
	Rectangle decideButton = { 340, 200, 120, 50 };
	bool mouseOverDecideButton = CheckCollisionPointRec(GetMousePosition(), decideButton);
	DrawRectangleRec(decideButton, GOLD);
	DrawText("DECIDE", 375 + 25 - int(MeasureText("DECIDE", 20) / 2), 225 - 20 / 2, 20, BLACK);

	if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && mouseOverDecideButton) {
		addEvent(
			Event{ EventType::decide, std::vector<std::string>{ "0" } }
		);
	}
}

void GuiManager::drawDraw(int BlackDeckSize, int WhiteDeckSize) {
	//가운데 "Click deck to draw" 텍스트를 그림
	DrawText("Click deck to draw", 400 - int(MeasureText("Click deck to draw", 20) / 2), 210, 20, WHITE);
	Rectangle BlackDeck = { 180, 175, 70, 100 };
	Rectangle WhiteDeck = { 550, 175, 70, 100 };
	//각각 BlackDeck, WhiteDeck을 클릭했는지 판별
	bool mouseOverBlackDeck = CheckCollisionPointRec(GetMousePosition(), BlackDeck) && BlackDeckSize > 0;
	bool mouseOverWhiteDeck = CheckCollisionPointRec(GetMousePosition(), WhiteDeck) && WhiteDeckSize > 0;

	if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && mouseOverBlackDeck) {
		addEvent(
			Event{ EventType::draw, std::vector<std::string>{ "0" } }
		);
	}
	if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && mouseOverWhiteDeck) {
		addEvent(
			Event{ EventType::draw, std::vector<std::string>{ "1" } }
		);
	}

}

void GuiManager::drawIngame() {
	//가운데 "[turnPlayerName]'s turn" 텍스트를 그림
	DrawText((turnPlayerName + "'s turn").c_str(), 400 - int(MeasureText((turnPlayerName + "'s turn").c_str(), 20) / 2), 210, 20, WHITE);
}

void GuiManager::drawIngameInit() {
	//가운데 "Waiting for other players..." 텍스트를 그림
	DrawText("Waiting for other players...", 400 - int(MeasureText("Waiting for other players...", 20) / 2), 210, 20, WHITE);
}

void GuiManager::drawGuess() {
	guessValueUpdate();


	//오른쪽 하단에 guessValue를 표시

	std::string guessValueText = "Guessing Value: " + getValueString(guessValue);
	DrawText(guessValueText.c_str(), 770 - int(MeasureText(guessValueText.c_str(), 20)), 400, 20, BLACK);

	Rectangle guessButton = { 340, 200, 120, 50 };
	bool mouseOverGuessButton = CheckCollisionPointRec(GetMousePosition(), guessButton);
	DrawRectangleRec(guessButton, GOLD);
	DrawText("GUESS", 375 + 25 - int(MeasureText("GUESS", 20) / 2), 225 - 20 / 2, 20, BLACK);


	if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && mouseOverGuessButton) {
		addEvent(
			Event{ EventType::guess, std::vector<std::string>{ std::to_string(guessValue) } }
		);
	}
}

void GuiManager::drawGuessFailed() {
	//가운데 "Guess Failed : getValueString(guesValue)" 텍스트를 그림
	std::string guessValueText = "Guess Failed : was not [" + getValueString(guessedValue) + "]";
	DrawText(guessValueText.c_str(), 400 - int(MeasureText(guessValueText.c_str(), 20) / 2), 210, 20, WHITE);
}

void GuiManager::drawGuessSucceed() {
	//가운데 "Guess Succeed" 텍스트를 그림
	DrawText("Guess Succeed", 400 - int(MeasureText("Guess Succeed", 20) / 2), 210, 20, WHITE);
}

void GuiManager::drawGuessFailedReveal() {
	//reveal button을 그리고 눌렀을 시 이벤트 추가


	Rectangle revealButton = { 340, 200, 120, 50 };
	bool mouseOverRevealButton = CheckCollisionPointRec(GetMousePosition(), revealButton);
	DrawRectangleRec(revealButton, GOLD);
	DrawText("REVEAL", 375 + 25 - int(MeasureText("REVEAL", 20) / 2), 225 - 20 / 2, 20, BLACK);

	if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && mouseOverRevealButton) {
		addEvent(
			Event{ EventType::reveal, std::vector<std::string>{ "0" } }
		);
	}
}

void GuiManager::drawGuessAskAgain() {
	//GUESS와 ENDTURN을 그리고 눌렀을 시 이벤트 추가

	Rectangle guessButton = { 270, 200, 120, 50 };
	bool mouseOverGuessButton = CheckCollisionPointRec(GetMousePosition(), guessButton);
	DrawRectangleRec(guessButton, GOLD);
	DrawText("GUESS", 270 + 120 / 2 - int(MeasureText("GUESS", 20) / 2), 225 - 20 / 2, 20, BLACK);

	if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && mouseOverGuessButton) {
		guess();
	}

	Rectangle endTurnButton = { 410, 200, 120, 50 };
	bool mouseOverEndTurnButton = CheckCollisionPointRec(GetMousePosition(), endTurnButton);
	DrawRectangleRec(endTurnButton, GOLD);
	DrawText("END TURN", 410 + 120 / 2 - int(MeasureText("END TURN", 20) / 2), 225 - 20 / 2, 20, BLACK);


	if (IsMouseButtonPressed(MOUSE_LEFT_BUTTON) && mouseOverEndTurnButton) {
		addEvent(
			Event{ EventType::turnend, std::vector<std::string>{ "0" } }
		);
		phase = Phase::ingame_waiting_turnend;
	}
}