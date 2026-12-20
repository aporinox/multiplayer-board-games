#include <iostream>
#include <boost/asio.hpp>
#include <boost/thread/mutex.hpp>
#include <boost/thread.hpp>
#include <boost/bind.hpp>
#include <boost/shared_ptr.hpp>
#include <string>
#include <vector>
#include "Server.h"


#include "Packet.h"
#include "GameManager.h"

using namespace boost;
using std::cout;
using std::endl;
using std::string;

void Server::runGameManager() {
	GameManager gamemanager;
	cout << "[" << boost::this_thread::get_id() << "]" << " Thread allocated to GameManager" << endl;

	while (true) {

		while (!this->DecryptedPacketQueue.empty()) {
			DecryptedPacket packet = this->DecryptedPacketQueue.front();
			this->DecryptedPacketQueue.pop();
			gamemanager.Update(packet);
			//this_thread::sleep_for(chrono::milliseconds(1));
		}

		while (!gamemanager.PacketQueue.empty()) {
			Packet packet = gamemanager.PacketQueue.front();
			gamemanager.PacketQueue.pop();

			if (packet.packetcode == PacketCode::GAME_TURNENDED) {
				//FOR CLIENTS TO SEE THE TURN RESULT
				boost::this_thread::sleep_for(boost::chrono::milliseconds(3000));
			}

			cout << "[" << boost::this_thread::get_id() << "]"
				<< " Sending packet to all clients : '" << packet.message << "'" << endl;
			this->SendPacketToAll(packet);
			this_thread::sleep_for(chrono::milliseconds(100));
		}

		this_thread::sleep_for(chrono::milliseconds(50));
	}
}

void Server::PacketManager(Session* session) {
	// packet prefix is '/'
	if (session->buf[0] == '/') {
		DecryptedPacket packet = decryptPacket(session->rbuf);

		if (packet.packetcode == PacketCode::INVALID) {
			SendTo(session, "[Server] Invalid command.");
			return;
		}

		if (packet.packetcode == PacketCode::JOIN) {
			Join(session);
			if (session->joined) {
				addDecryptedPacket(packet);
				SendTo(session, "/clientgame.joined." + packet.datas[0]);
			}
			return;
		}

		if (session->joined) {
			if (packet.side == Side::SERVER) {
				addDecryptedPacket(packet);
			}
		}
		else {
			SendTo(session, "[Server] You need to join the game first.");
		}
	}
	else {
		SendTo(session, "[Server] type command by prefix '/'. Use '/join.[name]' to join.");
	}
}

void Server::addDecryptedPacket(const DecryptedPacket& packet) {
	DecryptedPacketQueue.push(packet);
}

void Server::Join(Session* session) {
	if (!session->joined) {
		string temp = session->rbuf.substr(sizeof("/join ") - 1, session->rbuf.length());

		if (temp.empty()) {
			SendTo(session, "[Server] Join falied: Please enter your nickname");
			return;
		}

		for (int i = 0; i < sessions.size(); i++)
		{
			if (temp.compare(sessions[i]->id) == 0)
			{
				SendTo(session, "[Server] Join falied: [" + temp + "] is already using");
				return;
			}
		}
		session->id = temp;
		session->joined = true;
	}
	else {
		SendTo(session, "[Server] You already joined the game");
	}
}

void Server::SendPacketToAll(Packet packet) {
	for (int i = 0; i < sessions.size(); i++) {
		SendTo(sessions[i], packet.message);
	}
}


Server::Server(string ip_address, unsigned short port_num) :
	work(new asio::io_service::work(ios)),
	ep(asio::ip::address::from_string(ip_address), port_num),
	gate(ios, ep.protocol())
{
	//
}

void Server::Start() {
	cout << "[Server] Start Server" << endl;
	cout << "[Server] Creating Threads" << endl;
	for (int i = 0; i < MAX_CLIENT + 2; i++) // 1 for game manager, 1 for error
		threadGroup.create_thread(bind(&Server::WorkerThread, this));

	// thread 잘 만들어질때까지 잠시 기다리는 부분
	this_thread::sleep_for(chrono::milliseconds(100));
	cout << "[Server] Threads Created" << endl;

	ios.post(bind(&Server::runGameManager, this));

	this_thread::sleep_for(chrono::milliseconds(100));

	ios.post(bind(&Server::OpenGate, this));

	threadGroup.join_all();
}

void Server::WorkerThread() {
	lock.lock();
	cout << "[" << boost::this_thread::get_id() << "]" << " Thread Start" << endl;
	lock.unlock();

	ios.run();

	lock.lock();
	cout << "[" << boost::this_thread::get_id() << "]" << " Thread End" << endl;
	lock.unlock();
}

void Server::OpenGate() {
	system::error_code ec;
	gate.bind(ep, ec);
	if (ec)
	{
		cout << "bind failed: " << ec.message() << endl;
		return;
	}

	gate.listen();
	cout << "[Server] Gate Opened" << endl;

	StartAccept();
	cout << "[" << boost::this_thread::get_id() << "]" << " Start Accepting" << endl;
}

// async Accept
void Server::StartAccept() {
	Session* session = new Session();
	shared_ptr<asio::ip::tcp::socket> sock(new asio::ip::tcp::socket(ios));
	session->sock = sock;
	gate.async_accept(*sock, session->ep, bind(&Server::OnAccept, this, _1, session));
}

void Server::OnAccept(const system::error_code& ec, Session* session) {
	if (ec)
	{
		cout << "accept failed: " << ec.message() << endl;
		return;
	}

	lock.lock();
	sessions.push_back(session);
	cout << "[" << boost::this_thread::get_id() << "]" << " Client Accepted" << endl;
	lock.unlock();

	ios.post(bind(&Server::Receive, this, session, true));

	this_thread::sleep_for(chrono::milliseconds(100));

	if (sessions.size() >= MAX_CLIENT) {
		cout << "[" << boost::this_thread::get_id() << "]" << " Stop Accepting" << endl;
	}
	else {
		StartAccept();
	}
}

// 동기식 Receive (쓰레드가 각각의 세션을 1:1 담당)
void Server::Receive(Session* session, bool isFirst) {

	if (isFirst) {
		cout << "[" << boost::this_thread::get_id() << "]" << " Thread allocated to session" << endl;
	}

	system::error_code ec;
	size_t size;
	size = session->sock->read_some(asio::buffer(session->buf, sizeof(session->buf)), ec);

	if (ec)
	{
		cout << "[" << boost::this_thread::get_id() << "] read failed: " << ec.message() << endl;
		CloseSession(session);
		return;
	}

	if (size == 0)
	{
		cout << "[" << boost::this_thread::get_id() << "] peer wants to end " << endl;
		CloseSession(session);
		return;
	}

	session->buf[size] = '\0';
	session->rbuf = session->buf;
	PacketManager(session);
	cout << "[" << boost::this_thread::get_id() << "] Client sent: '" << session->rbuf << "'" << endl;

	Receive(session, false);
}

void Server::SendTo(Session* session, string message) {
	session->sbuf = message;
	session->sock->async_write_some(asio::buffer(session->sbuf), bind(&Server::OnSend, this, _1));
}

void Server::SendAllExcept(Session* session, string message) {
	for (int i = 0; i < sessions.size(); i++)
	{
		if ((session->sock != sessions[i]->sock))
		{
			SendTo(sessions[i], message);
		}
	}
}

void Server::OnSend(const system::error_code& ec) {
	if (ec)
	{
		cout << "[" << boost::this_thread::get_id() << "] async_write_some failed: " << ec.message() << endl;
		return;
	}
}

void Server::CloseSession(Session* session) {

	// if session ends, close and erase
	for (int i = 0; i < sessions.size(); i++)
	{
		if (sessions[i]->sock == session->sock)
		{
			lock.lock();
			sessions.erase(sessions.begin() + i);
			lock.unlock();
			break;
		}
	}

	string temp = session->id;
	session->sock->close();
	delete session;
}