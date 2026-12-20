package com.aporinox.onecard.network.clienthandler.ingame;

import android.os.Handler;
import android.os.Looper;

import com.aporinox.onecard.activity.GameActivity;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketGameClear;

public class PacketGameClearHandler implements PacketHandler {

    @Override
    public void handle(Packet packet) {

        PacketGameClear p = (PacketGameClear) packet;

        //client side dead effect
        if(p.getClientID() == Game.getInstance().getPlayerMP().getClientID()) {
            return;
        }
        int opponentIndex = Game.getInstance().getPlayer(p.getClientID()).getOpponentIndex();
        new Handler(Looper.getMainLooper()).post(() -> {
            GameActivity context = (GameActivity) Game.getInstance().getContext();
            context.outOfGame(opponentIndex);
        });
    }
}
