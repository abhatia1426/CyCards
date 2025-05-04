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
//     private static final String USERS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/username/";
//     private static final String WS_URL = "ws://coms-3090-044.class.las.iastate.edu:8080/user-updates";

    // LINKS FOR TESTING //
    private static final String USERS_URL = "http://10.0.2.2:8080/api/users/username/";
    private static final String WS_URL = "ws://10.0.2.2:8080/user-updates";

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


        ImageView badgeImage = findViewById(R.id.background_badges);
        TextView badgeName = findViewById(R.id.current_badge_name);

        String badgeDrawable = sharedPreferences.getString("CURRENT_BADGE_IMAGE", "background_badges");
        String badgeTitle = sharedPreferences.getString("CURRENT_BADGE_NAME", "Win to Earn Badges!");

        int badgeResId = getResources().getIdentifier(badgeDrawable, "drawable", getPackageName());
        badgeImage.setImageResource(badgeResId);
        badgeName.setText(badgeTitle);



        cyLogo.setOnClickListener(v -> {
            Intent intent = new Intent(this, BadgesScreen.class);
            startActivity(intent);
        });


        viewUsersButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViewUsersScreen.class);
            startActivity(intent);
        });

        leaderboardButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, LeaderboardScreen.class);
            startActivity(intent);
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

        // Initial profile load
        updateProfileUI();

        // WebSocket setup for shared updates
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

                    if (!"USER_UPDATED".equals(json.optString("type"))) {
                        Log.d("UserUpdatesWS", "Ignored non-user update message.");
                        return;
                    }

                    String updatedUsername = json.optString("username", "");
                    String currentUsername = sharedPreferences.getString("USERNAME", "");

                    if (!updatedUsername.equals(currentUsername)) {
                        Log.d("UserUpdatesWS", "Update is not for current user: " + currentUsername);
                        return;
                    }

                    Log.d("UserUpdatesWS", "Applying updates to: " + currentUsername);

                    String updatedEmail = json.optString("email", "");
                    String updatedProfileImage = json.optString("profileImage", "pfp_cy");
                    String badgeNameWS = json.optString("badgeName", "Win to Earn Badges!");
                    int badgeNumberWS = json.optInt("badgeNumber", 1);
                    String badgeDrawableWS = "badge_" + badgeNumberWS;

                    runOnUiThread(() -> {
                        homeUsernameView.setText("@" + updatedUsername);

                        int updatedResId = getResources().getIdentifier(updatedProfileImage, "drawable", getPackageName());
                        profileImageView.setImageResource(updatedResId);

                        int badgeResId = getResources().getIdentifier(badgeDrawableWS, "drawable", getPackageName());
                        ImageView badgeImage = findViewById(R.id.background_badges);
                        TextView badgeName = findViewById(R.id.current_badge_name);
                        badgeImage.setImageResource(badgeResId);
                        badgeName.setText(badgeNameWS);

                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("USERNAME", updatedUsername);
                        editor.putString("EMAIL", updatedEmail);
                        editor.putString("PROFILE_IMAGE", updatedProfileImage);
                        editor.putString("CURRENT_BADGE_IMAGE", badgeDrawableWS);
                        editor.putString("CURRENT_BADGE_NAME", badgeNameWS);
                        editor.putBoolean("NEEDS_REFRESH", true); // optional
                        editor.apply();

                        Log.d("UserUpdatesWS", "SharedPreferences updated.");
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


        createlobbyButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, LobbyScreen.class);
            intent.putExtra("USERNAME", finalUsername);
            startActivity(intent);
        });

        usersettingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsScreen.class);
            startActivity(intent);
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
                        homeUsernameView.setText("@" + updatedUsername);

                        // Apply profile image
                        int resId = getResources().getIdentifier(updatedProfileImage, "drawable", getPackageName());
                        profileImageView.setImageResource(resId);

                        sharedPreferences.edit()
                                .putString("USERNAME", updatedUsername)
                                .putString("EMAIL", updatedEmail)
                                .putString("PROFILE_IMAGE", updatedProfileImage)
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
