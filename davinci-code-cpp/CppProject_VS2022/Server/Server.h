#pragma once

#include <iostream>
#include <boost/asio.hpp>
#include <boost/thread/mutex.hpp>
#include <boost/thread.hpp>
#include <string>
#include <vector>
#include <queue>

#include "Packet.h"

using namespace boost;
using std::string;

struct Session
{
	shared_ptr<asio::ip::tcp::socket> sock;
	asio::ip::tcp::endpoint ep;
	string id;
	bool joined;

	string sbuf;
	string rbuf;
	char buf[1024];
};

class Server
{
	asio::io_service ios;
	shared_ptr<asio::io_service::work> work;
	asio::ip::tcp::endpoint ep;
	asio::ip::tcp::acceptor gate;
	std::vector<Session*> sessions;
	boost::thread_group threadGroup;
	boost::mutex lock;
	std::vector<int> existingRooms;
	const int MAX_CLIENT = 2;

	std::queue<DecryptedPacket> DecryptedPacketQueue;


public:
	Server(string ip_address, unsigned short port_num);
	void Start();

private:
	void WorkerThread();
	void runGameManager();
	void OpenGate();
	void StartAccept();
	void OnAccept(const system::error_code& ec, Session* session);
	void Receive(Session* session, bool isFirst);
	void PacketManager(Session* session);
	void addDecryptedPacket(const DecryptedPacket& packet);
	void Join(Session* session);
	void SendTo(Session* session, string message);
	void SendAllExcept(Session* session, string message);
	void SendPacketToAll(Packet packet);
	void OnSend(const system::error_code& ec);
	void CloseSession(Session* session);
};