package com.aporinox.onecard.network;

import com.aporinox.onecard.Server;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.serverhandler.RPacket;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientHandler {

    private final Socket socket;
    private DataInputStream is;
    private DataOutputStream os;
    private final int clientID;
    private String username;
    private boolean running;


    public ClientHandler(Socket socket, int clientID) {
        this.socket = socket;
        this.clientID = clientID;

        try {
            os = new DataOutputStream(socket.getOutputStream());
        }
        catch (IOException e) {
            System.err.println("SocketThread error\n" + e);
        }

        initThread();
    }

    private void initThread() {
        Thread receiveThread = new Thread( () -> {
            running = true;
            try {
                is = new DataInputStream(socket.getInputStream());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            while (running) {

                if (socket.isClosed())
                    break;

                try {
                    Packet packet = Packet.readPacket(is);

                    if (packet != null) {
                        Server.receiveQueue.put(new RPacket(packet, this));
                        //DEBUG
                        //System.out.println("[DEBUG] Packet received: " + packet.getType());
                    }
                } catch (IOException | InterruptedException e) {
                    System.err.println("SocketThread read error\n" + e);
                    this.close();
                }
            }
            this.close();
        });
        receiveThread.start();
    }

    public void close() {
        if (!running)
            return;
        running = false;
        try {
            socket.close();
        }
        catch (IOException e) {
            System.err.println("SocketThread error\n" + e);
        }
        Server.removeClient(this);
        System.out.println("Client [" + this.clientID + "] disconnected: " + socket.getInetAddress());
    }

    public void sendPacket(Packet packet) {
        if(!socket.isClosed()) {
            try{
                os.writeInt(packet.getType().ordinal());
                packet.write(os);
                //DEBUG
                //System.out.println("[DEBUG] Packet sent: " + packet.getType());
            }
            catch (IOException e) {
                System.err.println("SocketThread write error\n" + e);
                this.close();
            }
        }
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getClientID() {
        return clientID;
    }

    public String getUsername() {
        return username;
    }
}
