package com.example.assignmenttwo;

import android.content.Context;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

public class GameLogic {

    private static final long MOLE_DISPLAY_TIME = 1000L;
    private static final long GAME_DURATION = 30_000L;
    private static final int NO_MOLE = -1;

    private final Context context;
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private final ArrayList<Mole> moles = new ArrayList<>();
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private CountDownTimer gameTimer;
    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex = NO_MOLE;
    private long roundEndTime;
    private boolean isGameRunning;

    private final Runnable moleRunnable = new Runnable() {
        @Override
        public void run() {
            if (!canPlay()) {
                return;
            }

            hideMole();
            showMole(random.nextInt(moles.size()));
            moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
        }
    };

    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        this.context = context;
        scoreTextView = scoreText;
        timerTextView = timerText;

        for (int index = 0; index < moleViews.size(); index++) {
            Mole mole = new Mole(index, moleViews.get(index));
            moles.add(mole);
            mole.getImageView().setOnClickListener(view -> onMoleClicked(mole));
        }
    }

    public void startGame() {
        stopGame();

        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / 1000L);
        roundEndTime = SystemClock.elapsedRealtime() + GAME_DURATION;
        isGameRunning = true;

        updateScoreText();
        updateTimerText();
        startMoleLoop();
    }

    public void startTimer(Runnable onGameFinished) {
        long millisRemaining = roundEndTime - SystemClock.elapsedRealtime();

        gameTimer = new CountDownTimer(millisRemaining, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) ((millisUntilFinished + 999L) / 1000L);
                updateTimerText();
            }

            @Override
            public void onFinish() {
                if (!isGameRunning) {
                    return;
                }

                timeRemaining = 0;
                updateTimerText();
                stopGame();
                onGameFinished.run();
            }
        };

        gameTimer.start();
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public void stopGame() {
        isGameRunning = false;

        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }

        stopMoleLoop();
        hideMole();
    }

    private boolean canPlay() {
        return isGameRunning && SystemClock.elapsedRealtime() < roundEndTime;
    }

    private void startMoleLoop() {
        moleHandler.post(moleRunnable);
    }

    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    private void showMole(int index) {
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    private void hideMole() {
        if (currentMoleIndex != NO_MOLE) {
            moles.get(currentMoleIndex).setVisible(false);
            currentMoleIndex = NO_MOLE;
        }
    }

    private void onMoleClicked(Mole mole) {
        if (!canPlay() || mole.getIndex() != currentMoleIndex || !mole.isVisible()) {
            return;
        }

        currentScore++;
        hideMole();
        updateScoreText();
    }

    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.game_score, currentScore));
    }

    private void updateTimerText() {
        timerTextView.setText(context.getString(R.string.game_time, timeRemaining));
    }
}