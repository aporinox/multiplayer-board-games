package com.aporinox.onecard.game;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.aporinox.onecard.game.player.Player;
import com.aporinox.onecard.game.player.PlayerMP;

import java.util.ArrayList;
import java.util.List;

public class Lobby {

    private Lobby() {}
    private static Lobby instance;
    private PlayerMP thePlayer;
    private Context context;

    public static Lobby getInstance() {
        return instance;
    }

    public static void reset() {
        instance = new Lobby();
    }

    private final List<Player> players = new ArrayList<>();
    private final MutableLiveData<List<Player>> playersLiveData = new MutableLiveData<>(players);

    public synchronized void addPlayer(Player player) {
        players.add(player);
        playersLiveData.postValue(players);
    }

    public synchronized void removePlayer(int clientID) {
        players.removeIf(player -> player.getClientID() == clientID);
        playersLiveData.postValue(players);
    }

    public LiveData<List<Player>> getPlayersLiveData() {
        return playersLiveData;
    }

    public synchronized void setReady(int clientID, boolean isReady) {
        Player player = getPlayer(clientID);
        if (player != null)
            player.setReady(isReady);

        playersLiveData.postValue(players);
    }

    public Player getPlayer(int clientID) {
        for (Player player : players) {
            if (player.getClientID() == clientID) {
                return player;
            }
        }
        return null;
    }

    public PlayerMP getPlayerMP() {
        return thePlayer;
    }

    public void setPlayerMP(PlayerMP player) {
        thePlayer = player;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public Context getContext() {
        return context;
    }

}
