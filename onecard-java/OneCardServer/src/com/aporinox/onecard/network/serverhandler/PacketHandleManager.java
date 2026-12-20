package com.aporinox.onecard.network.serverhandler;

import com.aporinox.onecard.network.ClientHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;
import com.aporinox.onecard.network.serverhandler.ingame.PacketEndTurnHandler;
import com.aporinox.onecard.network.serverhandler.ingame.PacketPlayAdditionalCardHandler;
import com.aporinox.onecard.network.serverhandler.ingame.PacketPlayCardHandler;
import com.aporinox.onecard.network.serverhandler.ingame.PacketTrashCardHandler;
import com.aporinox.onecard.network.serverhandler.init.PacketUsernameHandler;
import com.aporinox.onecard.network.serverhandler.lobby.PacketPlayerReadyHandler;
import com.aporinox.onecard.network.serverhandler.lobby.PacketStartHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

public class PacketHandleManager {

    private final BlockingQueue<RPacket> receiveQueue;

    private final Map<PacketType, PacketHandler> handlerMap = new HashMap<>();

    public PacketHandleManager(BlockingQueue<RPacket> receiveQueue) {
        this.receiveQueue = receiveQueue;
        handlerMap.put(PacketType.USERNAME, new PacketUsernameHandler());

        handlerMap.put(PacketType.PLAYER_READY, new PacketPlayerReadyHandler());
        handlerMap.put(PacketType.START, new PacketStartHandler());

        handlerMap.put(PacketType.PLAY_CARD, new PacketPlayCardHandler());
        handlerMap.put(PacketType.PLAY_ADDITIONAL_CARD, new PacketPlayAdditionalCardHandler());
        handlerMap.put(PacketType.END_TURN, new PacketEndTurnHandler());
        handlerMap.put(PacketType.TRASH_CARD, new PacketTrashCardHandler());

        initHandleThread();
    }

    private void initHandleThread() {
        Thread handleThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    RPacket rpacket = this.receiveQueue.take();
                    handlePacket(rpacket.getPacket(), rpacket.getClient());
                }
            } catch (InterruptedException e) {
                // 스레드가 중단되었을 때 처리
                Thread.currentThread().interrupt();
                System.err.println("Handler thread interrupted." + e);
            }
        });
        handleThread.start();
    }

    private void handlePacket(Packet packet, ClientHandler client) {

        PacketHandler handler = handlerMap.get(packet.getType());
        if (handler != null) {
            handler.handle(packet, client); // packet handle
        } else {
            System.err.println("No handler found for packet type: " + packet.getType());
        }
    }
}
