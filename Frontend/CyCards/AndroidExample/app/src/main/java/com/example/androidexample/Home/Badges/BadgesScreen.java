package com.example.androidexample.Home.Badges;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;

import org.json.JSONException;
import org.json.JSONObject;

public class BadgesScreen extends AppCompatActivity {

    private final int[] badgeImages = {
            R.drawable.badge_1, R.drawable.badge_2, R.drawable.badge_3,
            R.drawable.badge_4, R.drawable.badge_5, R.drawable.badge_6,
            R.drawable.badge_7, R.drawable.badge_8, R.drawable.badge_9,
            R.drawable.badge_10
    };

    private final int[] requiredWins = {1, 3, 5, 10, 15, 20, 25, 30, 40, 50};

    private final String[] badgeNames = {
            "Custom Badge", "Cy", "Plant", "Fish", "Bunny", "Dog", "Cat", "Gojo", "Roblox", "Golden Cy"
    };

    private GridLayout badgeGrid;
    private TextView winCountView;

    private static final String RANK_URL_BASE = "http://10.0.2.2:8080/api/users/leaderboard/rank/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_badges);

        badgeGrid = findViewById(R.id.badge_grid);
        winCountView = findViewById(R.id.badge_win_count);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String username = prefs.getString("USERNAME", "");

        if (!username.isEmpty()) {
            fetchWinCountFromBackend(username);
        } else {
            winCountView.setText("User not found");
        }
    }

    private void fetchWinCountFromBackend(String username) {
        String url = RANK_URL_BASE + username;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        int wins = response.getInt("gamesWon");
                        winCountView.setText("You have " + wins + " wins");
                        renderBadges(wins);
                    } catch (JSONException e) {
                        Log.e("BadgesScreen", "JSON Parse Error", e);
                        winCountView.setText("Error loading wins");
                    }
                },
                error -> {
                    Log.e("BadgesScreen", "Volley Error", error);
                    winCountView.setText("Failed to load wins");
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void renderBadges(int wins) {
        badgeGrid.removeAllViews();

        for (int i = 0; i < badgeImages.length; i++) {
            final int index = i;
            boolean isUnlocked = wins >= requiredWins[i];

            // Container for badge + text
            LinearLayout badgeContainer = new LinearLayout(this);
            badgeContainer.setOrientation(LinearLayout.VERTICAL);
            badgeContainer.setPadding(20, 20, 20, 20);
            badgeContainer.setLayoutParams(new GridLayout.LayoutParams());

            // Badge image
            ImageView badge = new ImageView(this);
            badge.setImageResource(badgeImages[i]);
            badge.setAlpha(isUnlocked ? 1.0f : 0.3f);
            badge.setLayoutParams(new LinearLayout.LayoutParams(200, 200));
            badgeContainer.addView(badge);

            // Status label
            TextView label = new TextView(this);
            label.setText(isUnlocked ? "Unlocked!" : "Locked");
            label.setTextColor(getResources().getColor(android.R.color.white));
            label.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            badgeContainer.addView(label);

            // Badge name
            TextView name = new TextView(this);
            name.setText(badgeNames[i]);
            name.setTextColor(getResources().getColor(android.R.color.darker_gray));
            name.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            badgeContainer.addView(name);

            // Show alert when badge is tapped
                badgeContainer.setOnClickListener(v -> {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(BadgesScreen.this);

                // Custom layout with image and text, all centered
                LinearLayout layout = new LinearLayout(BadgesScreen.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(32, 32, 32, 32);
                layout.setGravity(Gravity.CENTER_HORIZONTAL); // <-- Center horizontally

                // Badge title
                TextView title = new TextView(BadgesScreen.this);
                title.setText(badgeNames[index]);
                title.setTextSize(20);
                title.setTypeface(null, Typeface.BOLD);
                title.setTextColor(Color.BLACK);
                title.setGravity(Gravity.CENTER); // <-- Center title
                layout.addView(title);

                // Badge image
                ImageView bigBadge = new ImageView(BadgesScreen.this);
                bigBadge.setImageResource(badgeImages[index]);
                bigBadge.setLayoutParams(new LinearLayout.LayoutParams(300, 300));
                bigBadge.setAlpha(isUnlocked ? 1.0f : 0.3f);
                layout.addView(bigBadge);

                // Unlock message
                TextView message = new TextView(BadgesScreen.this);
                message.setText("Requires " + requiredWins[index] + " wins to unlock.");
                message.setPadding(0, 24, 0, 0);
                message.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
                message.setTextColor(Color.DKGRAY);
                layout.addView(message);

                builder.setView(layout);
                builder.setPositiveButton("OK", null);
                builder.show();
            });


            badgeGrid.addView(badgeContainer);
        }
    }


}
