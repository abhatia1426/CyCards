package com.example.androidexample.Home;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.Home.Badges.BadgesScreen;
import com.example.androidexample.Home.Leaderboard.LeaderboardScreen;
import com.example.androidexample.Home.Lobby.LobbyScreen;
import com.example.androidexample.Home.Game.GameScreen;
import com.example.androidexample.Home.Users.EditProfileScreen;
import com.example.androidexample.Home.Users.ViewUsersScreen;
import com.example.androidexample.R;
import com.example.androidexample.Home.Settings.SettingsScreen;
import com.example.androidexample.Websockets.WebSocketListener;
import com.example.androidexample.Websockets.WebSocketManager_AdminUpdates;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

public class HomeScreen extends AppCompatActivity {
    private TextView homeUsernameView;
    private Button usersettingsButton, createlobbyButton, viewUsersButton, leaderboardButton;
    private ImageView profileImageView, cyLogo;
    private SharedPreferences sharedPreferences;

    //---------------------- LINKS  ----------------------//

//     //LINKS TO USE ON MAIN //
     private static final String USERS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/username/";
     private static final String WS_URL = "ws://coms-3090-044.class.las.iastate.edu:8080/user-updates";

    // LINKS FOR TESTING //
    //private static final String USERS_URL = "http://10.0.2.2:8080/api/users/username/";
    //private static final String WS_URL = "ws://10.0.2.2:8080/user-updates";

    //---------------------- LINKS  ----------------------//

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_home);

        homeUsernameView = findViewById(R.id.home_screen_username);
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Get current user
        String username = getIntent().getStringExtra("USERNAME");
        if (username == null || username.isEmpty()) {
            username = sharedPreferences.getString("USERNAME", "");
        } else {
            sharedPreferences.edit().putString("USERNAME", username).apply();
        }
        final String finalUsername = username;

        profileImageView = findViewById(R.id.home_profile_pfp);
        cyLogo = findViewById(R.id.cy_logo_top_right);
        usersettingsButton = findViewById(R.id.home_settings_btn);
        createlobbyButton = findViewById(R.id.home_lobby_btn);
        viewUsersButton = findViewById(R.id.view_users_btn);
        leaderboardButton = findViewById(R.id.leaderboard_btn);

        TextView badgesHintLabel = findViewById(R.id.badges_hint_label);
        badgesHintLabel.setOnClickListener(v -> {
            startActivity(new Intent(this, BadgesScreen.class));
        });


        // Badge UI elements
        ImageView badgeImage = findViewById(R.id.background_badges); // background circle
        ImageView badgeOverlay = findViewById(R.id.current_badge_icon); // overlayed badge
//        TextView badgeName = findViewById(R.id.current_badge_name);

        // Load badge from preferences
        String badgeDrawable = sharedPreferences.getString("CURRENT_BADGE_IMAGE", "background_badges");
        String badgeTitle = sharedPreferences.getString("CURRENT_BADGE_NAME", "none");
        if (badgeTitle.equalsIgnoreCase("none")) {
            badgeTitle = "Win CyCards to collect Badges!";
        }


//        badgeName.setText(badgeTitle);

        // Show or hide overlay depending on badge
        if (badgeDrawable == null || badgeDrawable.equals("background_badges") || badgeDrawable.equalsIgnoreCase("null")) {
            badgeOverlay.setVisibility(View.GONE); // only background visible
        } else {
            int badgeResId = getResources().getIdentifier(badgeDrawable, "drawable", getPackageName());
            badgeOverlay.setVisibility(View.VISIBLE);
            badgeOverlay.setImageResource(badgeResId);

            TextView badgeText = findViewById(R.id.custom_badge_letters);
            if ("badge_1".equals(badgeDrawable)) {
                String customLetters = sharedPreferences.getString("CUSTOM_BADGE_NAME", "ISU");
                badgeText.setText(customLetters);
                badgeText.setVisibility(View.VISIBLE);
            } else {
                badgeText.setVisibility(View.GONE);
            }

        }

        // Button logic
        cyLogo.setOnClickListener(v -> {
            startActivity(new Intent(this, BadgesScreen.class));
        });

        viewUsersButton.setOnClickListener(v -> {
            startActivity(new Intent(this, ViewUsersScreen.class));
        });

        leaderboardButton.setOnClickListener(v -> {
            startActivity(new Intent(this, LeaderboardScreen.class));
        });

        View profileClickArea = findViewById(R.id.profile_click_area);
        TextView editHint = findViewById(R.id.edit_profile_hint);

        View.OnClickListener goToEditProfile = v -> {
            Intent intent = new Intent(this, EditProfileScreen.class);
            intent.putExtra("USERNAME", finalUsername);
            startActivity(intent);
        };

        profileImageView.setOnClickListener(goToEditProfile);
        homeUsernameView.setOnClickListener(goToEditProfile);
        editHint.setOnClickListener(goToEditProfile);
        profileClickArea.setOnClickListener(goToEditProfile);

        updateProfileUI();

        // WebSocket updates
        WebSocketManager_AdminUpdates.getInstance().setWebSocketListener(new WebSocketListener() {
            @Override
            public void onWebSocketOpen(ServerHandshake handshake) {
                Log.d("UserUpdatesWS", "Connected");
            }

            @Override
            public void onWebSocketMessage(String message) {
                Log.d("UserUpdatesWS", "Received message: " + message);

                try {
                    JSONObject json = new JSONObject(message);

                    if (!"USER_UPDATED".equals(json.optString("type"))) return;

                    String updatedUsername = json.optString("username", "");
                    String currentUsername = sharedPreferences.getString("USERNAME", "");
                    if (!updatedUsername.equals(currentUsername)) return;

                    String updatedEmail = json.optString("email", "");
                    String updatedProfileImage = json.optString("profileImage", "pfp_cy");

                    String badgeNameWS = json.isNull("badgeName") ? null : json.optString("badgeName", null);
                    int badgeNumberWS = json.optInt("badgeNumber", 0);

                    boolean hasBadge = badgeNameWS != null && !badgeNameWS.trim().isEmpty() && !badgeNameWS.equalsIgnoreCase("null");
                    String badgeDrawableWS = hasBadge ? "badge_" + badgeNumberWS : "background_badges";

                    runOnUiThread(() -> {
                        homeUsernameView.setText("@" + updatedUsername);
                        int updatedResId = getResources().getIdentifier(updatedProfileImage, "drawable", getPackageName());
                        profileImageView.setImageResource(updatedResId);

                        ImageView badgeOverlay = findViewById(R.id.current_badge_icon);
//                        TextView badgeName = findViewById(R.id.current_badge_name);

                        if (!hasBadge) {
                            badgeOverlay.setVisibility(View.GONE);
//                            badgeName.setText("Win CyCards to collect Badges!");
                        } else {
                            int badgeResId = getResources().getIdentifier(badgeDrawableWS, "drawable", getPackageName());
                            badgeOverlay.setVisibility(View.VISIBLE);
                            badgeOverlay.setImageResource(badgeResId);
//                            badgeName.setText(badgeNameWS);
                        }

                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("USERNAME", updatedUsername);
                        editor.putString("EMAIL", updatedEmail);
                        editor.putString("PROFILE_IMAGE", updatedProfileImage);
                        editor.putString("CURRENT_BADGE_IMAGE", badgeDrawableWS);
                        editor.putString("CURRENT_BADGE_NAME", hasBadge ? badgeNameWS : "Win CyCards to collect Badges!");
                        editor.putBoolean("NEEDS_REFRESH", true);
                        editor.apply();
                    });

                } catch (JSONException e) {
                    Log.e("UserUpdatesWS", "Invalid JSON received", e);
                }
            }

            @Override public void onWebSocketClose(int code, String reason, boolean remote) {}
            @Override public void onWebSocketError(Exception ex) {
                Log.e("UserUpdatesWS", "WebSocket error", ex);
            }
        });

        WebSocketManager_AdminUpdates.getInstance().connectWebSocket(WS_URL);

        createlobbyButton.setOnClickListener(v -> { //TODO: Edited for testing, change back
//            Intent intent = new Intent(this, GameScreen.class);
            Intent intent = new Intent(this, LobbyScreen.class);
            intent.putExtra("USERNAME", finalUsername);
            startActivity(intent);
        });

        usersettingsButton.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsScreen.class));
        });
    }

    private void updateProfileUI() {
        String profileImage = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");
        int resId = getResources().getIdentifier(profileImage, "drawable", getPackageName());
        profileImageView.setImageResource(resId);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (sharedPreferences.getBoolean("NEEDS_REFRESH", false)) {
            sharedPreferences.edit().putBoolean("NEEDS_REFRESH", false).apply();
            recreate(); // Full refresh of UI
        }

        // Load current username (in case it was changed)
        String currentUsername = sharedPreferences.getString("USERNAME", "");
        String url = USERS_URL + currentUsername;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        String updatedUsername = response.getString("username");
                        String updatedEmail = response.getString("email");
                        String updatedProfileImage = response.getString("profileImage");
                        String currentBadge = sharedPreferences.getString("CURRENT_BADGE_IMAGE", "background_badges");
                        TextView badgeText = findViewById(R.id.custom_badge_letters);

                        if ("badge_1".equals(currentBadge)) {
                            String customLetters = sharedPreferences.getString("CUSTOM_BADGE_NAME", "ISU");
                            badgeText.setText(customLetters);
                            badgeText.setVisibility(View.VISIBLE);
                        } else {
                            badgeText.setVisibility(View.GONE);
                        }

                        homeUsernameView.setText("@" + updatedUsername);

                        // Apply profile image
                        int resId = getResources().getIdentifier(updatedProfileImage, "drawable", getPackageName());
                        profileImageView.setImageResource(resId);

                        sharedPreferences.edit()
                                .putString("USERNAME", updatedUsername)
                                .putString("EMAIL", updatedEmail)
                                .putString("PROFILE_IMAGE", updatedProfileImage)
                                .putInt("gamesWon", sharedPreferences.getInt("gamesWon", 0))
                                .apply();
                    } catch (JSONException e) {
                        Log.e("HomeScreen", "Failed to parse user JSON", e);
                    }
                },
                error -> Log.e("HomeScreen", "Failed to fetch user data", error)
        );

        Volley.newRequestQueue(this).add(request);
    }
}
