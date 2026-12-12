package com.example.assignmenttwo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class GameActivity extends AppCompatActivity {

    private GameLogic gameLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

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

        int[] moleViewIds = {
                R.id.iv_without_mole_01,
                R.id.iv_without_mole_02,
                R.id.iv_without_mole_03,
                R.id.iv_without_mole_04,
                R.id.iv_without_mole_05,
                R.id.iv_without_mole_06,
                R.id.iv_without_mole_07,
                R.id.iv_without_mole_08,
                R.id.iv_without_mole_09
        };

        ArrayList<ImageView> moleViews = new ArrayList<>();
        for (int viewId : moleViewIds) {
            moleViews.add(findViewById(viewId));
        }

        gameLogic = new GameLogic(
                this,
                moleViews,
                findViewById(R.id.tv_score_text),
                findViewById(R.id.tv_timer_text)
        );
    }

    @Override
    protected void onStart() {
        super.onStart();
        gameLogic.startGame();
        gameLogic.startTimer(this::openPlayerScreen);
    }

    @Override
    protected void onStop() {
        gameLogic.stopGame();
        super.onStop();
    }

    private void openPlayerScreen() {
        Intent intent = new Intent(this, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, gameLogic.getCurrentScore());
        startActivity(intent);
        finish();
    }
}