package com.example.androidexample.Home.Badges;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.Log;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;

import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

import com.example.androidexample.Home.HomeScreen;


import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

public class BadgesScreen extends AppCompatActivity {

    private final int[] badgeImages = {
            R.drawable.badge_1, R.drawable.badge_2, R.drawable.badge_3,
            R.drawable.badge_4, R.drawable.badge_5, R.drawable.badge_6,
            R.drawable.badge_7, R.drawable.badge_8, R.drawable.badge_9,
            R.drawable.badge_10
    };

    private final int[] requiredWins = {1, 3, 5, 10, 15, 20, 25, 30, 40, 50};

    private final String[] badgeNames = {
            "Custom", "Cy", "Plant", "Fish", "Bunny", "Dog", "Cat", "Gojo", "Roblox", "Golden Cy"
    };

    private GridLayout badgeGrid;
    private TextView winCountView;
    private Button backBtn;

    private SharedPreferences prefs;




    //---------------------- LINKS  ----------------------//

//     //LINKS TO USE ON MAIN //
     private static final String USER_URL_BASE = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/username/";

    // LINKS FOR TESTING //
   // private static final String USER_URL_BASE = "http://10.0.2.2:8080/api/users/username/";

    //---------------------- LINKS  ----------------------//







    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_badges);

        badgeGrid = findViewById(R.id.badge_grid);
        winCountView = findViewById(R.id.badge_win_count);

        backBtn = findViewById(R.id.badge_back_btn);
        backBtn.setOnClickListener(v -> {
            finish();
        });


        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String username = prefs.getString("USERNAME", "");

        if (!username.isEmpty()) {
            fetchWinCountFromBackend(username);
        } else {
            winCountView.setText("User not found");
        }
    }

    private void fetchWinCountFromBackend(String username) {
        String url = USER_URL_BASE + username;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        int wins = response.getInt("gamesWon");

                        // Store in SharedPreferences so other screens can reuse
                        SharedPreferences.Editor editor = getSharedPreferences("UserPrefs", MODE_PRIVATE).edit();
                        editor.putInt("gamesWon", wins);
                        editor.apply();

                        winCountView.setText("You currently have " + wins + " wins!");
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

    public void renderBadges(int wins) {
        badgeGrid.removeAllViews();

        for (int i = 0; i < badgeImages.length; i++) {
            final int index = i;
            boolean isUnlocked = wins >= requiredWins[i];

            // Container for badge + text
            LinearLayout badgeContainer = new LinearLayout(this);
            badgeContainer.setOrientation(LinearLayout.VERTICAL);
            badgeContainer.setPadding(20, 20, 20, 20);




            // Center "Golden Cy" (index 9) in column 1 of the 3-column layout
            GridLayout.LayoutParams gridParams = new GridLayout.LayoutParams();
            if (i == 9) {
                gridParams.columnSpec = GridLayout.spec(1); // center column in 0,1,2
            }
            badgeContainer.setLayoutParams(gridParams);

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

            if (i == 0) {
                SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                String customName = prefs.getString("CUSTOM_BADGE_NAME", "ISU");
                name.setText(customName);
            } else {
                name.setText(badgeNames[i]);
            }

            name.setText(badgeNames[i]);
            name.setTextColor(getResources().getColor(android.R.color.darker_gray));
            name.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            badgeContainer.addView(name);

            // Show alert when badge is tapped
            badgeContainer.setOnClickListener(v -> {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(BadgesScreen.this);

                LinearLayout layout = new LinearLayout(BadgesScreen.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(32, 32, 32, 32);
                layout.setGravity(Gravity.CENTER_HORIZONTAL);

                TextView title = new TextView(BadgesScreen.this);
                title.setText(badgeNames[index]);
                title.setTextSize(25);
                title.setTypeface(null, Typeface.BOLD);
                title.setTextColor(Color.BLACK);
                title.setGravity(Gravity.CENTER);
                layout.addView(title);

                ImageView bigBadge = new ImageView(BadgesScreen.this);
                bigBadge.setImageResource(badgeImages[index]);
                bigBadge.setLayoutParams(new LinearLayout.LayoutParams(600, 600));
                bigBadge.setAlpha(isUnlocked ? 1.0f : 0.3f);
                layout.addView(bigBadge);

                TextView message = new TextView(BadgesScreen.this);
                message.setText("Requires " + requiredWins[index] + " wins to unlock.");
                message.setPadding(0, 24, 0, 0);
                message.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
                message.setTextColor(Color.DKGRAY);
                layout.addView(message);

                builder.setView(layout);


                builder.setNegativeButton("Close", null);
                builder.show();
            });


            badgeGrid.addView(badgeContainer);
        }
    }


}
