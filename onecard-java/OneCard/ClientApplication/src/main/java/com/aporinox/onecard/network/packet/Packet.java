package com.aporinox.onecard.network.packet;

import com.aporinox.onecard.network.packet.ingame.PacketAddCardToPlayer;
import com.aporinox.onecard.network.packet.ingame.PacketAttackOver;
import com.aporinox.onecard.network.packet.ingame.PacketEnd;
import com.aporinox.onecard.network.packet.ingame.PacketEndTurn;
import com.aporinox.onecard.network.packet.ingame.PacketGameClear;
import com.aporinox.onecard.network.packet.ingame.PacketGameDead;
import com.aporinox.onecard.network.packet.ingame.PacketInitGame;
import com.aporinox.onecard.network.packet.ingame.PacketPlayAdditionalCard;
import com.aporinox.onecard.network.packet.ingame.PacketPlayCard;
import com.aporinox.onecard.network.packet.ingame.PacketPlayedAdditionalCard;
import com.aporinox.onecard.network.packet.ingame.PacketPlayedCard;
import com.aporinox.onecard.network.packet.ingame.PacketProcessK;
import com.aporinox.onecard.network.packet.ingame.PacketRemoveCardFromPlayer;
import com.aporinox.onecard.network.packet.ingame.PacketStartTurn;
import com.aporinox.onecard.network.packet.ingame.PacketTrashCard;
import com.aporinox.onecard.network.packet.ingame.PacketUnderAttack;
import com.aporinox.onecard.network.packet.init.PacketUsername;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerJoin;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerLeave;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerMPJoin;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerReady;
import com.aporinox.onecard.network.packet.lobby.PacketStart;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public interface Packet {

    void write(DataOutputStream out) throws IOException; // 데이터 직렬화
    void read(DataInputStream in) throws IOException;    // 데이터 역직렬화
    PacketType getType();                                // 패킷 타입 반환

    public static Packet readPacket(DataInputStream in) throws IOException {
        int ordinal = in.readInt();
        if (ordinal < 0 || ordinal >= PacketType.values().length)
            return null;
        PacketType type = PacketType.values()[ordinal];
        Packet packet = createPacket(type);
        if (packet != null)
            packet.read(in);
        return packet;
    }

    public static Packet createPacket(PacketType type) {
        switch (type) {
            case USERNAME:
                return new PacketUsername();
            case PLAYER_JOIN:
                return new PacketPlayerJoin();
            case PLAYERMP_JOIN:
                return new PacketPlayerMPJoin();
            case PLAYER_LEAVE:
                return new PacketPlayerLeave();
            case PLAYER_READY:
                return new PacketPlayerReady();
            case START:
                return new PacketStart();
            case INIT_GAME:
                return new PacketInitGame();
            case ADD_CARD_TO_PLAYER:
                return new PacketAddCardToPlayer();
            case REMOVE_CARD_FROM_PLAYER:
                return new PacketRemoveCardFromPlayer();
            case START_TURN:
                return new PacketStartTurn();
            case PLAY_CARD:
                return new PacketPlayCard();
            case PLAYED_CARD:
                return new PacketPlayedCard();
            case PLAY_ADDITIONAL_CARD:
                return new PacketPlayAdditionalCard();
            case PLAYED_ADDITIONAL_CARD:
                return new PacketPlayedAdditionalCard();
            case END_TURN:
                return new PacketEndTurn();
            case UNDER_ATTACK:
                return new PacketUnderAttack();
            case ATTACK_OVER:
                return new PacketAttackOver();
            case PROCESS_K:
                return new PacketProcessK();
            case GAME_CLEAR:
                return new PacketGameClear();
            case GAME_DEAD:
                return new PacketGameDead();
            case TRASH_CARD:
                return new PacketTrashCard();
            case END:
                return new PacketEnd();
            default:
                return null;
        }
    }

}
