package com.aporinox.onecard.network.clienthandler.lobby;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import com.aporinox.onecard.activity.GameActivity;
import com.aporinox.onecard.game.Lobby;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;

public class PacketStartHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        new Handler(Looper.getMainLooper()).post(() -> {
            Context context = Lobby.getInstance().getContext();
            Intent intent = new Intent(context, GameActivity.class);
            context.startActivity(intent);
        });
    }
}
