package com.aporinox.onecard;

import android.app.Application;

import com.aporinox.onecard.network.SocketThread;
import com.aporinox.onecard.network.clienthandler.PacketHandleManager;
import com.aporinox.onecard.network.packet.Packet;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class OneCardApplication extends Application {

    private final BlockingQueue<Packet> sendQueue = new ArrayBlockingQueue<>(100);
    private final BlockingQueue<Packet> receiveQueue = new ArrayBlockingQueue<>(100);
    private final PacketHandleManager packetHandleManager = new PacketHandleManager(receiveQueue);
    private SocketThread socketThread;

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        if(socketThread != null) {
            socketThread.close();
        }
    }

    public void sendPacket(Packet packet) {
        sendQueue.add(packet);
    }

    public boolean joinServer(String ip, int port) {

        if(socketThread != null) {
            return false;
        }

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Socket> future = executor.submit(() -> {
            try {
                Socket socket = new Socket();
                socket.connect(new InetSocketAddress(ip, port), 2000);
                return socket;
            } catch (IOException e) {
                //Log.e("Socket Error", "Socket Connection error", e);
                return null;
            }
        });
        Socket socket = null;
        try {
            socket = future.get(3, TimeUnit.SECONDS);
        } catch (ExecutionException | TimeoutException | InterruptedException e) {
            //Log.e("Socket Error", "Connection error", e);
        } finally {
            executor.shutdown();
        }

        if (socket != null && socket.isConnected()) {
            socketThread = new SocketThread(socket, sendQueue, receiveQueue);
            return true;
        }
        return false;
    }

    public void leaveServer() {
        if(socketThread != null) {
            socketThread.close();
            socketThread = null;
        }
    }
}
