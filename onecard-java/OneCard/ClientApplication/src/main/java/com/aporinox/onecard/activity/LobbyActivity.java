package com.aporinox.onecard.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aporinox.onecard.OneCardApplication;
import com.aporinox.onecard.R;
import com.aporinox.onecard.game.Lobby;
import com.aporinox.onecard.game.player.Player;
import com.aporinox.onecard.game.player.PlayerMP;
import com.aporinox.onecard.network.packet.lobby.PacketPlayerReady;
import com.aporinox.onecard.network.packet.lobby.PacketStart;

import java.util.List;

public class LobbyActivity extends AppCompatActivity {

    private Lobby lobby;
    private PlayerAdapter adapter;
    private Button readyButton, startButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby);

        lobby = Lobby.getInstance();
        lobby.setContext(this);

        RecyclerView recyclerView = findViewById(R.id.players_recycler_view);
        readyButton = findViewById(R.id.ready_button);
        startButton = findViewById(R.id.start_button);

        adapter = new PlayerAdapter();
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Observe playersLiveData
        lobby.getPlayersLiveData().observe(this, players -> {
            adapter.setPlayers(players);
            updateStartButtonVisibility(players);
        });

        readyButton.setOnClickListener(view -> {
            OneCardApplication app = (OneCardApplication) getApplication();
            PlayerMP thePlayer = Lobby.getInstance().getPlayerMP();
            if (thePlayer != null)
                app.sendPacket(new PacketPlayerReady(thePlayer.getClientID(), !thePlayer.isReady()));
        });

        startButton.setOnClickListener(v -> {
            OneCardApplication app = (OneCardApplication) getApplication();
            app.sendPacket(new PacketStart());
        });
    }


    @Override
    public void onBackPressed() {
    }

    private void updateStartButtonVisibility(List<Player> players) {
        boolean allReady = players.stream().allMatch(Player::isReady);
        startButton.setVisibility(allReady ? View.VISIBLE : View.GONE);
    }

    public void connectionLost() {
        finish();
    }
}
