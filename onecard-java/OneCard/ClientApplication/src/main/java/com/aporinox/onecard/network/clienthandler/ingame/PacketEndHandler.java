package com.aporinox.onecard.network.clienthandler.ingame;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import com.aporinox.onecard.activity.ResultActivity;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.game.player.Player;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketEnd;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PacketEndHandler implements PacketHandler {

    @Override
    public void handle(Packet packet) {
        PacketEnd p = (PacketEnd) packet;

        List<Player> players = Game.getInstance().getPlayers();
        Map<Integer, Integer> orderMap = new HashMap<>();
        for (int i = 0; i < p.getClientIDs().size(); i++) {
            orderMap.put(p.getClientIDs().get(i), i);
        }
        players.sort(Comparator.comparing(player -> orderMap.get(player.getClientID())));

        new Handler(Looper.getMainLooper()).post(() -> {
            Context context = Game.getInstance().getContext();
            Intent intent = new Intent(context, ResultActivity.class);
            context.startActivity(intent);
        });
    }
}
