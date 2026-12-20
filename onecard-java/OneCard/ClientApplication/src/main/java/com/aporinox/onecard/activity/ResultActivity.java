package com.aporinox.onecard.activity;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.aporinox.onecard.R;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.game.player.Player;

import java.util.List;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        LinearLayout rankContainer = findViewById(R.id.rank_container);

        List<Player> players = Game.getInstance().getPlayers();
        if (players != null && !players.isEmpty()) {
            for (int i = 0; i < players.size(); i++) {
                String playerName = players.get(i).getUsername();
                int rank = i + 1;

                // 순위 표기: 1st, 2nd, 3rd, 4th ...
                // 간단한 규칙 적용 (영어권 기준)
                String suffix;
                if (rank == 1) {
                    suffix = "st";
                } else if (rank == 2) {
                    suffix = "nd";
                } else if (rank == 3) {
                    suffix = "rd";
                } else {
                    suffix = "th";
                }

                String displayText = rank + suffix + ": " + playerName;

                TextView textView = new TextView(this);
                textView.setTextSize(18f);
                textView.setText(displayText);
                rankContainer.addView(textView);
            }
        }
    }

    // 뒤로가기 키 막기
    @Override
    public void onBackPressed() {
        // super 호출하지 않음으로써 뒤로가기 동작 비활성화
    }
}