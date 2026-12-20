#include <iostream>
#include <boost/asio.hpp>
#include <boost/thread/mutex.hpp>
#include <boost/thread.hpp>
#include <boost/bind.hpp>
#include <boost/shared_ptr.hpp>
#include <string>
#include <vector>
#include "Client.h"

#include "Packet.h"
#include "GameManager.h"
#include "GuiManager.h"

using namespace boost;
using std::cout;
using std::endl;
using std::string;

Client::Client(std::string ip_address, unsigned short port_num) :
	ep(asio::ip::address::from_string(ip_address), port_num),
	sock(ios, ep.protocol()),
	work(new asio::io_service::work(ios))
{}

void Client::Start()
{

	for (int i = 0; i < 2 + 1; i++)
		thread_group.create_thread(bind(&Client::WorkerThread, this));
	// 2 for WorkerThread, 1 for GameAndGuiManager

	// thread 잘 만들어질때까지 잠시 기다리는 부분
	this_thread::sleep_for(chrono::milliseconds(100));

	ios.post(bind(&Client::runGameManager, this));

	this_thread::sleep_for(chrono::milliseconds(100));

	ios.post(bind(&Client::TryConnect, this));

	thread_group.join_all();
}


void Client::runGameManager() {
	GameManager gamemanager;
	cout << "[" << boost::this_thread::get_id() << "]" << " Thread allocated to Game/Gui Manager" << endl;

	while (true) {

		while (!this->DecryptedPacketQueue.empty()) {
			DecryptedPacket packet = this->DecryptedPacketQueue.front();
			this->DecryptedPacketQueue.pop();
			gamemanager.Update(packet);
			//this_thread::sleep_for(chrono::milliseconds(1));
		}

		if (!gamemanager.GuiUpdate()) {
			gamemanager.GuiClose();
			exit(0);
		}

		while (!gamemanager.PacketQueue.empty()) {
			Packet packet = gamemanager.PacketQueue.front();
			gamemanager.PacketQueue.pop();
			this->SendPacket(packet);
			this_thread::sleep_for(chrono::milliseconds(50));
		}
	}
}

void Client::PacketManager(string message) {
	// packet prefix is '/'
	if (message[0] == '/') {
		DecryptedPacket packet = decryptPacket(message);

		if (packet.packetcode == PacketCode::INVALID) {
			cout << "[Error] invalid packet received: '" + message + "'" << endl;
		}

		if (packet.packetcode == PacketCode::GAME_JOINED) {
			PlayerName = packet.datas[0];
			isJoinedGame = true;
			cout << "[Server] Joined game as: [" + PlayerName + "]" << endl;
		}

		if (packet.side == Side::CLIENT) {
			if (isJoinedGame) {
				addDecryptedPacket(packet);
			}
			else {
				cout << "[Error] Game Packet Received, but you need to join the game first." << endl;
			}
		}
	}
	else { //NOT A PACKET
		cout << message << endl;
	}
	cout << "Debugging all packets: '" + message + "'" << endl;
}

void Client::addDecryptedPacket(const DecryptedPacket& packet) {
	DecryptedPacketQueue.push(packet);
}

void Client::WorkerThread() {
	lock.lock();
	cout << "[" << boost::this_thread::get_id() << "]" << " Thread Start" << endl;
	lock.unlock();

	ios.run();

	lock.lock();
	cout << "[" << boost::this_thread::get_id() << "]" << " Thread End" << endl;
	lock.unlock();
}

void Client::TryConnect() {
	cout << "[" << boost::this_thread::get_id() << "]" << " TryConnect" << endl;

	sock.async_connect(ep, boost::bind(&Client::OnConnect, this, _1));
}

void Client::OnConnect(const system::error_code& ec) {
	cout << "[" << boost::this_thread::get_id() << "]" << " OnConnect" << endl;
	if (ec)
	{
		cout << "connect failed: " << ec.message() << endl;
		StopAll();
		return;
	}
	//ios.post(bind(&Client::SendConsole, this));
	ios.post(bind(&Client::Recieve, this));
}

void Client::Send(string message) {
	sbuf = message;
	sock.async_write_some(asio::buffer(sbuf), bind(&Client::SendHandle, this, _1));
}

void Client::SendConsole() {
	getline(std::cin, sbuf_console);
	Send(sbuf_console);

	//SendConsole();
}

void Client::SendPacket(Packet packet) {
	Send(packet.message);
}

void Client::Recieve() {
	sock.async_read_some(asio::buffer(buf, 80), bind(&Client::ReceiveHandle, this, _1, _2));
}

void Client::SendHandle(const system::error_code& ec) {
	if (ec)
	{
		cout << "async_read_some error: " << ec.message() << endl;
		StopAll();
		return;
	}
}

void Client::ReceiveHandle(const system::error_code& ec, size_t size) {
	if (ec)
	{
		cout << "async_write_some error: " << ec.message() << endl;
		StopAll();
		return;
	}

	if (size == 0)
	{
		cout << "Server wants to close this session" << endl;
		StopAll();
		return;
	}

	buf[size] = '\0';
	rbuf = buf;

	lock.lock();
	PacketManager(rbuf);
	//cout << rbuf << endl;
	lock.unlock();

	Recieve();
}

void Client::StopAll() {
	sock.close();
	work.reset();
}