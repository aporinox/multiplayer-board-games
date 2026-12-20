package com.aporinox.onecard.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.aporinox.onecard.OneCardApplication;
import com.aporinox.onecard.R;
import com.aporinox.onecard.game.Lobby;
import com.aporinox.onecard.network.packet.init.PacketUsername;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        EditText editTextIp = findViewById(R.id.editTextIp);
        EditText editTextPort = findViewById(R.id.editTextPort);
        EditText editTextUsername = findViewById(R.id.editTextUsername);
        Button buttonJoin = findViewById(R.id.buttonJoin);

        buttonJoin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String ip = editTextIp.getText().toString().trim();
                String portString = editTextPort.getText().toString().trim();
                String username = editTextUsername.getText().toString().trim();

                // 입력값 유효성 검사
                if (ip.isEmpty() || portString.isEmpty() || username.isEmpty()) {
                    Toast.makeText(MainActivity.this, "모든 필드를 입력해주세요.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!isUsernameValid(username)) {
                    Toast.makeText(MainActivity.this, "유저네임은 3~12자의 영문자, 숫자, 밑줄로만 구성되어야 합니다.", Toast.LENGTH_SHORT).show();
                    return;
                }

                int port = Integer.parseInt(portString);

                joinServer(ip, port, username);

            }
        });

        //DEBUGGING
        //joinServer("127.0.0.1", 8888, Build.MODEL);
    }

    private boolean isUsernameValid(String username) {
        return username.length() >= 3 && username.length() <= 8 && username.matches("^[a-zA-Z0-9_]+$");
    }

    private void joinServer(String ip, int port, String username) {
        OneCardApplication app = (OneCardApplication) getApplicationContext();
        if (app.joinServer(ip, port)) {
            Lobby.reset();
            app.sendPacket(new PacketUsername(username));
            Intent intent = new Intent(MainActivity.this, LobbyActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(MainActivity.this, "서버에 연결할 수 없습니다.", Toast.LENGTH_SHORT).show();
        }
    }
}