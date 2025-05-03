package com.example.androidexample.Home;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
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

    private Button usersettingsButton, createlobbyButton, editProfileButton, viewUsersButton, leaderboardButton;
    private ImageView profileImageView;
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
        usersettingsButton = findViewById(R.id.home_settings_btn);
        createlobbyButton = findViewById(R.id.home_lobby_btn);
        editProfileButton = findViewById(R.id.edit_profile_btn);
        viewUsersButton = findViewById(R.id.view_users_btn);
        leaderboardButton = findViewById(R.id.leaderboard_btn);



        viewUsersButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViewUsersScreen.class);
            startActivity(intent);
        });

        leaderboardButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, LeaderboardScreen.class);
            startActivity(intent);
        });

        profileImageView.setOnClickListener(v -> showUserInfoDialog());
        homeUsernameView.setOnClickListener(v -> showUserInfoDialog());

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
                try {
                    JSONObject json = new JSONObject(message);
                    if (!"USER_UPDATED".equals(json.optString("type"))) return;

                    String updatedUsername = json.getString("username");
                    String updatedEmail = json.optString("email", "");
                    String updatedPassword = json.optString("password", "");
                    String updatedProfileImage = json.getString("profileImage");

                    String currentUsername = sharedPreferences.getString("USERNAME", "");
                    if (updatedUsername.equals(currentUsername)) {
                        runOnUiThread(() -> {
                            homeUsernameView.setText("@" + updatedUsername);

                            int updatedResId = getResources().getIdentifier(updatedProfileImage, "drawable", getPackageName());
                            profileImageView.setImageResource(updatedResId);

                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("USERNAME", updatedUsername);
                            editor.putString("EMAIL", updatedEmail);
                            editor.putString("PASSWORD", updatedPassword);
                            editor.putString("PROFILE_IMAGE", updatedProfileImage);
                            editor.apply();
                        });
                    }
                } catch (JSONException e) {
                    Log.e("UserUpdatesWS", "Invalid JSON", e);
                }
            }

            @Override public void onWebSocketClose(int code, String reason, boolean remote) {}
            @Override public void onWebSocketError(Exception ex) {
                Log.e("UserUpdatesWS", "WebSocket error", ex);
            }
        });

        WebSocketManager_AdminUpdates.getInstance().connectWebSocket(WS_URL);

        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditProfileScreen.class);
            intent.putExtra("USERNAME", finalUsername);
            startActivity(intent);
        });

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

    private void showUserInfoDialog() {
        String username = sharedPreferences.getString("USERNAME", "");
        String profileImage = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");

        // Create horizontal row for pfp + username
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(32, 32, 32, 32);
        row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);

        // Profile Image
        ImageView profilePic = new ImageView(this);
        int resId = getResources().getIdentifier(profileImage, "drawable", getPackageName());
        profilePic.setImageResource(resId);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(150, 150);
        imageParams.setMarginEnd(24);
        profilePic.setLayoutParams(imageParams);

        // Username
        TextView usernameText = new TextView(this);
        usernameText.setText("@" + username);
        usernameText.setTextSize(20);
        usernameText.setTextColor(getResources().getColor(android.R.color.black));

        // Add views to layout
        row.addView(profilePic);
        row.addView(usernameText);

        new android.app.AlertDialog.Builder(this)
                .setView(row)
                .setPositiveButton("Close", null)
                .show();
    }
}
