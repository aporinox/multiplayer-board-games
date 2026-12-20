package com.aporinox.onecard.network.clienthandler.ingame;

import android.os.Handler;
import android.os.Looper;

import com.aporinox.onecard.activity.GameActivity;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;

public class PacketAttackOverHandler implements PacketHandler {
    @Override
    public void handle(Packet packet) {
        Game.getInstance().setUnderAttack(false);

        new Handler(Looper.getMainLooper()).post(() -> {
            GameActivity context = (GameActivity) Game.getInstance().getContext();
            context.setDamageAlert(0);
        });
    }
}
