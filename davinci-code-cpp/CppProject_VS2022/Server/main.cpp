#include "Server.h"

int main(int argc, char* argv[])
{
	int port = 3333;
	if (argc >= 2) {
		port = std::stoi(argv[1]);
	}

	Server server(asio::ip::address_v4::any().to_string(), port);
	server.Start();

	return 0;
}