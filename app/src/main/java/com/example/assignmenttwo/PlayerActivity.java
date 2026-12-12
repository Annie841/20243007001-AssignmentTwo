package com.example.assignmenttwo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PlayerActivity extends AppCompatActivity {

    public static final String EXTRA_FINAL_SCORE =
            "com.example.assignmenttwo.extra.FINAL_SCORE";

    private int finalScore;
    private EditText playerName;
    private RadioGroup avatarGroup;
    private Leaderboard leaderboardInstance;
    private boolean submitted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_player);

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

        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        TextView playerScore = findViewById(R.id.tv_playerscore);
        playerScore.setText(getString(R.string.game_score, finalScore));

        playerName = findViewById(R.id.et_playername);
        avatarGroup = findViewById(R.id.rg_avatar);

        leaderboardInstance = Leaderboard.getInstance();
        leaderboardInstance.load(this);
    }

    public void onclickSubmit(View view) {
        if (submitted) {
            return;
        }

        String name = playerName.getText().toString().trim();
        if (name.isEmpty()) {
            playerName.setError(getString(R.string.player_name_required));
            playerName.requestFocus();
            return;
        }

        int avatar = getSelectedAvatar();
        if (avatar == 0) {
            Toast.makeText(this, R.string.player_avatar_required, Toast.LENGTH_SHORT).show();
            return;
        }

        submitted = true;
        view.setEnabled(false);

        Player player = new Player(
                name,
                ContextCompat.getDrawable(this, avatar),
                finalScore,
                avatar
        );
        leaderboardInstance.updateLeaderboard(player);
        leaderboardInstance.save(this);

        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }

    private int getSelectedAvatar() {
        int checkedId = avatarGroup.getCheckedRadioButtonId();

        int[] radioIds = {
                R.id.rb_avatar_grey,
                R.id.rb_avatar_blue,
                R.id.rb_avatar_orange,
                R.id.rb_avatar_green,
                R.id.rb_avatar_purple,
                R.id.rb_avatar_pink
        };

        int[] avatarIds = {
                R.drawable.img_grey_mole,
                R.drawable.img_blue_mole,
                R.drawable.img_orange_mole,
                R.drawable.img_green_mole,
                R.drawable.img_purple_mole,
                R.drawable.img_pink_mole
        };

        for (int index = 0; index < radioIds.length; index++) {
            if (checkedId == radioIds[index]) {
                return avatarIds[index];
            }
        }

        return 0;
    }
}