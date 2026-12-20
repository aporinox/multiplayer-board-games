package com.aporinox.onecard.network.clienthandler.ingame;

import android.os.Handler;
import android.os.Looper;

import com.aporinox.onecard.activity.GameActivity;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketStartTurn;

public class PacketStartTurnHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        PacketStartTurn p = (PacketStartTurn) packet;
        if (p.getClientID() == Game.getInstance().getPlayerMP().getClientID()) {
            Game.getInstance().startTurn();
        }
        else {
            Game.getInstance().endTurn();
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            GameActivity context = (GameActivity) Game.getInstance().getContext();
            context.setTurnAlert(p.getClientID());
        });
    }
}
