package com.aporinox.onecard.network.clienthandler.ingame;

import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.game.Lobby;
import com.aporinox.onecard.game.player.Player;
import com.aporinox.onecard.network.clienthandler.PacketHandler;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketInitGame;

public class PacketInitGameHandler implements PacketHandler {

    @Override
    public void handle(Packet packet) {
        PacketInitGame p = (PacketInitGame) packet;
        Game.reset();
        Game game = Game.getInstance();
        for (int clientID : p.getClientIDs()) {
            Player player = Lobby.getInstance().getPlayer(clientID);
            if(player == null) {
                continue;
            }
            game.addPlayer(player);
        }
        Game.getInstance().setPlayerMP(Lobby.getInstance().getPlayerMP());
    }

}
