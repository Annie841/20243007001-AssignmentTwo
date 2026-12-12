package com.example.assignmenttwo;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class LeaderboardActivity extends AppCompatActivity {

    private static final int[] ROW_IDS = {
            R.id.leaderboard_row1,
            R.id.leaderboard_row2,
            R.id.leaderboard_row3,
            R.id.leaderboard_row4,
            R.id.leaderboard_row5
    };

    private static final int[] AVATAR_IDS = {
            R.id.iv_leaderboard_avatar1,
            R.id.iv_leaderboard_avatar2,
            R.id.iv_leaderboard_avatar3,
            R.id.iv_leaderboard_avatar4,
            R.id.iv_leaderboard_avatar5
    };

    private static final int[] NAME_IDS = {
            R.id.tv_leaderboard_name1,
            R.id.tv_leaderboard_name2,
            R.id.tv_leaderboard_name3,
            R.id.tv_leaderboard_name4,
            R.id.tv_leaderboard_name5
    };

    private static final int[] SCORE_IDS = {
            R.id.tv_leaderboard_score1,
            R.id.tv_leaderboard_score2,
            R.id.tv_leaderboard_score3,
            R.id.tv_leaderboard_score4,
            R.id.tv_leaderboard_score5
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leaderboard);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                }
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        Leaderboard leaderboardInstance = Leaderboard.getInstance();
        leaderboardInstance.load(this);
        ArrayList<Player> players = leaderboardInstance.getLeaderboard();

        for (int index = 0; index < ROW_IDS.length; index++) {
            View row = findViewById(ROW_IDS[index]);
            if (index >= players.size()) {
                row.setVisibility(View.GONE);
                continue;
            }

            Player player = players.get(index);
            row.setVisibility(View.VISIBLE);

            ImageView avatar = row.findViewById(AVATAR_IDS[index]);
            TextView name = row.findViewById(NAME_IDS[index]);
            TextView score = row.findViewById(SCORE_IDS[index]);

            avatar.setImageDrawable(player.getPlayerAvatar());
            name.setText(getString(R.string.leaderboard_scored, player.getPlayerName()));
            score.setText(getString(R.string.leaderboard_points, player.getPlayerScore()));
        }
    }
}