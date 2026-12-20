package com.aporinox.onecard.network;

import com.aporinox.onecard.network.packet.Packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

public class SocketThread extends Thread {

    private final Socket socket;
    private DataInputStream is;
    private DataOutputStream os;
    private final BlockingQueue<Packet> sendQueue;
    private final BlockingQueue<Packet> receiveQueue;
    private boolean running;

    public SocketThread(Socket socket, BlockingQueue<Packet> sendQueue, BlockingQueue<Packet> receiveQueue) {
        this.socket = socket;
        this.sendQueue = sendQueue;
        this.receiveQueue = receiveQueue;
        this.start();
    }

    @Override
    public void run() {
        running = true;

        Thread receiveThread = new Thread(() -> {

            try {
                is = new DataInputStream(socket.getInputStream());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            while (running) {

                if(socket.isClosed())
                    break;

                try{
                    Packet packet = Packet.readPacket(is);

                    if (packet != null) {
                        receiveQueue.put(packet);
                        //DEBUG
                        //Log.d("DEBUG", "[DEBUG] Packet received: " + packet.getType());
                    }
                }
                catch (IOException | InterruptedException e) {
                    //Log.e("Socket Error", "SocketThread read error", e);
                    break;
                }
            }
            this.close();
        });

        Thread sendThread = new Thread(() -> {

            try {
                os = new DataOutputStream(socket.getOutputStream());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            while (running) {

                if(socket.isClosed())
                    break;

                try{
                    Packet packet = sendQueue.take();
                    os.writeInt(packet.getType().ordinal());
                    packet.write(os);
                }
                catch (IOException | InterruptedException e) {
                    //Log.e("Socket Error", "SocketThread read error", e);
                    break;
                }
            }
            this.close();
        });

        receiveThread.start();
        sendThread.start();
    }

    public synchronized void close() {
        if (!running)
            return;
        running = false;
        try {
            is.close();
            os.close();
            socket.close();
        }
        catch (IOException e) {
            //Log.e("Socket Error", "SocketThread error", e);
        }
    }
}
