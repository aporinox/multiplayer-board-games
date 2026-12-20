#include <string>
#include <vector>
#include <sstream>
#include <iostream>
#include "Packet.h"

using std::string;

DecryptedPacket decryptPacket(string message) {
	DecryptedPacket packet;
	packet.packetcode = PacketCode::INVALID;

	std::vector<std::string> words;
	std::istringstream iss(message.substr(1, message.size()));
	std::string word;
	while (std::getline(iss, word, '.')) {
		words.push_back(word);
	}

	if (words.size() >= 2) {
		if (words[0] == "join") {
			packet.packetcode = PacketCode::JOIN;
			packet.side = Side::SERVER;
			packet.datas.push_back(words[1]);
		}
	}
	//ASSUME THAT ALL COMMANDS ARE VALID
	if (words.size() >= 3) {
		if (words[0] == "clientgame") {
			packet.side = Side::CLIENT;
			packet.datas.push_back(words[2]); //mostly playername
			if (words[1].find("update") != std::string::npos) {
				if (words[1] == "updateguessfailed") {
					packet.packetcode = PacketCode::GAME_UPDATEGUESSFAILED;
					packet.datas.push_back(words[3]); //guessedplayername
					packet.datas.push_back(words[4]); //index
					packet.datas.push_back(words[5]); //value
					packet.datas.push_back(words[6]); //carddata of player
				}
				else if (words[1] == "updateguesssucceed") {
					packet.packetcode = PacketCode::GAME_UPDATEGUESSSUCCEED;
					packet.datas.push_back(words[3]); //guessedplayername
					packet.datas.push_back(words[4]); //index
					packet.datas.push_back(words[5]); //value
					packet.datas.push_back(words[6]); //carddata of guessedplayer
				}
				else if (words[1] == "updateguessrevealstarted") {
					packet.packetcode = PacketCode::GAME_UPDATEGUESSREVEALSTARTED;
					packet.datas.push_back(words[3]); //guessedplayername
					packet.datas.push_back(words[4]); //index
					packet.datas.push_back(words[5]); //value
				}
				else if (words[1] == "updatedeck") {
					packet.packetcode = PacketCode::GAME_UPDATEDECK;
					packet.datas.pop_back(); //remove playername
					packet.datas.push_back(words[2]); //deckindex
					packet.datas.push_back(words[3]); //decksize
				}
				else {
					packet.packetcode = PacketCode::GAME_UPDATE;

					if (words[1] == "updatedraw")
						packet.packetcode = PacketCode::GAME_UPDATEDRAW;
					if (words[1] == "updateinitdraw")
						packet.packetcode = PacketCode::GAME_UPDATEINITDRAW;
					if (words[1] == "updatesort")
						packet.packetcode = PacketCode::GAME_UPDATESORT;

					packet.datas.push_back(words[3]); //carddata
				}
			}
			if (words[1] == "joined") {
				packet.packetcode = PacketCode::GAME_JOINED;
			}
			if (words[1] == "start") {
				packet.packetcode = PacketCode::GAME_START;
				packet.datas.pop_back(); //remove playername
				packet.datas.push_back(words[2]); //PlayerCount
				packet.datas.push_back(words[3]); //PlayerNames (\n separated)
			}
			if (words[1] == "turnstarted") {
				packet.packetcode = PacketCode::GAME_TURNSTARTED;
			}
			if (words[1] == "tell") {
				packet.packetcode = PacketCode::GAME_TELL;
				packet.datas.push_back(words[3]); //message
			}
			if (words[1] == "guessstarted") {
				packet.packetcode = PacketCode::GAME_GUESSSTARTED;
			}
			if (words[1] == "anotherguessstarted") {
				packet.packetcode = PacketCode::GAME_ANOTHERGUESSSTARTED;
			}
			if (words[1] == "turnended") {
				packet.packetcode = PacketCode::GAME_TURNEND;
			}
			if (words[1] == "end") {
				packet.packetcode = PacketCode::GAME_END;
			}
		}
		if (words[0] == "servergame") {
			packet.side = Side::SERVER;
			packet.datas.push_back(words[2]); //playername
			if (words[1] == "draw") {
				packet.packetcode = PacketCode::GAME_DRAW;
				packet.datas.push_back(words[3]); //deckindex
			}
			if (words[1] == "sort") {
				packet.packetcode = PacketCode::GAME_SORT;
				packet.datas.push_back(words[3]); //carddata
			}
			if (words[1] == "guess") {
				packet.packetcode = PacketCode::GAME_GUESS;
				packet.datas.push_back(words[3]); //guessedplayername
				packet.datas.push_back(words[4]); //index
				packet.datas.push_back(words[5]); //value
			}
			if (words[1] == "reveal") {
				packet.packetcode = PacketCode::GAME_REVEAL;
				packet.datas.push_back(words[3]); //cardindex
			}
			if (words[1] == "turnend") {
				packet.packetcode = PacketCode::GAME_TURNEND;
			}
		}
	}
	return packet;
}