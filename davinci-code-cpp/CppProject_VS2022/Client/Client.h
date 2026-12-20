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

class Client
{
	asio::io_service ios;
	boost::shared_ptr<asio::io_service::work> work;
	asio::ip::tcp::endpoint ep;
	asio::ip::tcp::socket sock;
	boost::thread_group thread_group;
	boost::mutex lock;
	std::string sbuf;
	std::string sbuf_console;
	std::string rbuf;
	char buf[1024]{};

	std::queue<DecryptedPacket> DecryptedPacketQueue;
	bool isJoinedGame{ false };
	std::string PlayerName;


public:
	Client(string ip_address, unsigned short port_num);
	void Start();



private:
	void WorkerThread();
	void runGameManager();
	void PacketManager(string message);
	void addDecryptedPacket(const DecryptedPacket& packet);
	void TryConnect();
	void OnConnect(const system::error_code& ec);
	void Send(string message);
	void SendConsole();
	void SendPacket(Packet packet);
	void Recieve();
	void SendHandle(const system::error_code& ec);
	void ReceiveHandle(const system::error_code& ec, size_t size);
	void StopAll();
};