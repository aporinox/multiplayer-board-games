package com.aporinox.onecard;

import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerLeave;
import com.aporinox.onecard.network.serverhandler.PacketHandleManager;
import com.aporinox.onecard.network.serverhandler.RPacket;
import com.aporinox.onecard.network.serverhandler.SPacket;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {
    private static final int SERVER_DEFAULT_PORT = 8888; // 서버가 열릴 포트
    private static final AtomicInteger clientIdCounter = new AtomicInteger(1); // 클라이언트 ID 생성기
    private static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    public static final BlockingQueue<RPacket> receiveQueue = new ArrayBlockingQueue<>(100);
    public static final BlockingQueue<SPacket> sendQueue = new ArrayBlockingQueue<>(100);

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;

    private static boolean gameStarted = false;

    public static void setGame(boolean started) {
        gameStarted = started;
    }


    public static void removeClient(ClientHandler client) {
        clients.remove(client);
        sendQueue.add(new SPacket(new PacketPlayerLeave(client.getClientID()), client.getClientID()));
    }

    public static List<ClientHandler> getClients() {
        return clients;
    }


    public static void main(String[] args) {
        int port = SERVER_DEFAULT_PORT;

        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number: " + args[0]);
                System.exit(1);
            }
        }

        int finalPort = port;
        PacketHandleManager packetHandleManager = new PacketHandleManager(receiveQueue);
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(finalPort)) {
                System.out.println("Server opened at port " + finalPort + ".");
                while (true) {
                    Socket clientSocket = null;
                    clientSocket = serverSocket.accept();
                    if(!gameStarted) {
                        int clientId = clientIdCounter.getAndIncrement();
                        clients.add(new ClientHandler(clientSocket, clientId));

                        System.out.println("Client [" + clientId + "] connected: " + clientSocket.getInetAddress());
                    }
                    else {
                        clientSocket.close();
                    }
                }
            } catch (IOException e) {
                System.err.println("Server Socket Error" + e);
            }
        }).start();

        new Thread(() -> {
            while (true) {
                try {
                    SPacket spacket = sendQueue.take();
                    spacket.sendPacket(clients);
                } catch (InterruptedException e) {
                    System.err.println("Send Queue Error" + e);
                }
            }
        }).start();
    }
}
