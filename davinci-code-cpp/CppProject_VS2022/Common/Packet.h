#pragma once
#include <string>

enum PacketCode {

	MESSAGE, //non-packet, [Server] prefix
	INVALID, //invalid command
	JOIN, //client => server

	GAME_MSG, //non-packet, [Game] prefix

	GAME_JOINED, GAME_START, GAME_TELL, GAME_UPDATEINITDRAW, GAME_TURNSTARTED, GAME_UPDATEDRAW, GAME_UPDATEDECK,
	GAME_UPDATESORT, GAME_GUESSSTARTED, GAME_UPDATEGUESSSUCCEED, GAME_UPDATEGUESSFAILED,
	GAME_UPDATEGUESSREVEALSTARTED, GAME_UPDATEREVEAL, GAME_ANOTHERGUESSSTARTED, GAME_UPDATETURNEND, GAME_TURNENDED, GAME_END,	//server => client

	GAME_UPDATE, //for decrypting

	GAME_DRAW, GAME_SORT, GAME_GUESS, GAME_REVEAL, GAME_TURNEND		//client => server

};

enum Side { SERVER, CLIENT };

// To send to client
struct Packet {
	PacketCode packetcode;
	std::string message;
};

// used by gamemanager to update game
struct DecryptedPacket {
	PacketCode packetcode;
	Side side;
	std::vector<std::string> datas;
};

DecryptedPacket decryptPacket(std::string message);