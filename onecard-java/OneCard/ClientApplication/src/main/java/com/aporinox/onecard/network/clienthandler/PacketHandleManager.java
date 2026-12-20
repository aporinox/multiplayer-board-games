package com.aporinox.onecard.network.clienthandler;

import com.aporinox.onecard.network.clienthandler.ingame.PacketAddCardToPlayerHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketAttackOverHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketEndHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketGameClearHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketGameDeadHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketInitGameHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketPlayedAdditionalCardHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketPlayedCardHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketProcessKHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketRemoveCardFromPlayerHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketStartTurnHandler;
import com.aporinox.onecard.network.clienthandler.ingame.PacketUnderAttackHandler;
import com.aporinox.onecard.network.clienthandler.lobby.PacketPlayerJoinHandler;
import com.aporinox.onecard.network.clienthandler.lobby.PacketPlayerLeaveHandler;
import com.aporinox.onecard.network.clienthandler.lobby.PacketPlayerMPJoinHandler;
import com.aporinox.onecard.network.clienthandler.lobby.PacketPlayerReadyHandler;
import com.aporinox.onecard.network.clienthandler.lobby.PacketStartHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.PacketType;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

public class PacketHandleManager {

    private final BlockingQueue<Packet> receiveQueue;
    private final Map<PacketType, PacketHandler> handlerMap = new HashMap<>();

    public PacketHandleManager(BlockingQueue<Packet> receiveQueue) {
        this.receiveQueue = receiveQueue;
        handlerMap.put(PacketType.PLAYER_JOIN, new PacketPlayerJoinHandler());
        handlerMap.put(PacketType.PLAYERMP_JOIN, new PacketPlayerMPJoinHandler());
        handlerMap.put(PacketType.PLAYER_LEAVE, new PacketPlayerLeaveHandler());
        handlerMap.put(PacketType.PLAYER_READY, new PacketPlayerReadyHandler());
        handlerMap.put(PacketType.START, new PacketStartHandler());

        handlerMap.put(PacketType.INIT_GAME, new PacketInitGameHandler());
        handlerMap.put(PacketType.ADD_CARD_TO_PLAYER, new PacketAddCardToPlayerHandler());
        handlerMap.put(PacketType.REMOVE_CARD_FROM_PLAYER, new PacketRemoveCardFromPlayerHandler());
        handlerMap.put(PacketType.START_TURN, new PacketStartTurnHandler());
        handlerMap.put(PacketType.PLAYED_CARD, new PacketPlayedCardHandler());
        handlerMap.put(PacketType.PLAYED_ADDITIONAL_CARD, new PacketPlayedAdditionalCardHandler());
        handlerMap.put(PacketType.UNDER_ATTACK, new PacketUnderAttackHandler());
        handlerMap.put(PacketType.ATTACK_OVER, new PacketAttackOverHandler());
        handlerMap.put(PacketType.PROCESS_K, new PacketProcessKHandler());
        handlerMap.put(PacketType.GAME_DEAD, new PacketGameDeadHandler());
        handlerMap.put(PacketType.GAME_CLEAR, new PacketGameClearHandler());
        handlerMap.put(PacketType.END, new PacketEndHandler());

        initHandleThread();
    }

    private void initHandleThread() {
        Thread handleThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Packet packet = this.receiveQueue.take();
                    handlePacket(packet);
                }
            } catch (InterruptedException e) {
                // 스레드가 중단되었을 때 처리
                Thread.currentThread().interrupt();
            }
        });
        handleThread.start();
    }

    private void handlePacket(Packet packet) {
        PacketHandler handler = handlerMap.get(packet.getType());
        if (handler != null) {
            handler.handle(packet); // packet handle
        }
        /*
        else {
            Log.e("Packet Handle Error" + "No handler found for packet type: " + packet.getType());
        }
        */
    }


}
