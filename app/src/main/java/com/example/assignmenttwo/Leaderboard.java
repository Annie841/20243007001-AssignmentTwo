package com.example.assignmenttwo;

import android.content.Context;
import android.util.Log;

import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;

public class Leaderboard {

    private static final int MAX_LEADERBOARD_SIZE = 5;
    private static final String PREFERENCES_NAME = "leaderboard";
    private static final String SCORES_KEY = "scores";

    private static final Leaderboard leaderboardInstance = new Leaderboard();

    private final ArrayList<Player> leaderboard = new ArrayList<>();
    private boolean loaded;

    private Leaderboard() {
    }

    public static Leaderboard getInstance() {
        return leaderboardInstance;
    }

    public void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);
        leaderboard.sort(Comparator.comparingInt(Player::getPlayerScore).reversed());

        if (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(MAX_LEADERBOARD_SIZE);
        }
    }

    public ArrayList<Player> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }

    public void load(Context context) {
        if (loaded) {
            return;
        }
        loaded = true;

        String savedScores = context.getSharedPreferences(
                PREFERENCES_NAME, Context.MODE_PRIVATE
        ).getString(SCORES_KEY, "[]");

        try {
            JSONArray entries = new JSONArray(savedScores);

            for (int index = 0; index < entries.length(); index++) {
                JSONObject entry = entries.optJSONObject(index);
                if (entry == null) {
                    continue;
                }

                String name = entry.optString("name");
                int score = entry.optInt("score", -1);
                String avatarName = entry.optString("avatar");
                int avatarId = context.getResources().getIdentifier(
                        avatarName, "drawable", context.getPackageName()
                );

                if (name.isEmpty() || score < 0 || avatarId == 0) {
                    continue;
                }

                updateLeaderboard(new Player(
                        name,
                        ContextCompat.getDrawable(context, avatarId),
                        score,
                        avatarId
                ));
            }
        } catch (JSONException error) {
            Log.w("Leaderboard", "Could not read saved scores", error);
        }
    }

    public void save(Context context) {
        JSONArray entries = new JSONArray();

        try {
            for (Player player : leaderboard) {
                int avatarId = player.getAvatarResourceId();
                if (avatarId == 0) {
                    continue;
                }

                JSONObject entry = new JSONObject();
                entry.put("name", player.getPlayerName());
                entry.put("score", player.getPlayerScore());
                entry.put("avatar", context.getResources().getResourceEntryName(avatarId));
                entries.put(entry);
            }

            context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(SCORES_KEY, entries.toString())
                    .apply();
        } catch (JSONException error) {
            Log.e("Leaderboard", "Could not save scores", error);
        }
    }
}