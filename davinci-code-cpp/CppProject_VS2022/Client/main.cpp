#include "Client.h"

int main(int argc, char* argv[])
{
	std::string ip = "127.0.0.1";
	int port = 3333;

	if (argc >= 2) {
		ip = argv[1];
	}
	if (argc >= 3) {
		port = std::stoi(argv[2]);
	}

	Client client(ip, port);
	client.Start();

	return 0;
}