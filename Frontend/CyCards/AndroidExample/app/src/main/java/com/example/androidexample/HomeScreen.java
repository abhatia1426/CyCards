package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

public class HomeScreen extends AppCompatActivity {

    private TextView homeText;
    private Button usersettingsButton, createlobbyButton, adminButton, editProfileButton, logoutButton;
    private ImageView profileImageView;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_home);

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
        homeText = findViewById(R.id.home_screen_txt);
        usersettingsButton = findViewById(R.id.home_settings_btn);
        createlobbyButton = findViewById(R.id.home_lobby_btn);
        adminButton = findViewById(R.id.admin_btn);
        editProfileButton = findViewById(R.id.edit_profile_btn);
        logoutButton = findViewById(R.id.logout_btn);

        // Initial profile load
        updateProfileUI();

        homeText.setText(finalUsername.isEmpty() ? "Welcome!" : "Welcome, " + finalUsername);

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
                    String updatedProfileImage = json.getString("profileImage");

                    String currentUsername = sharedPreferences.getString("USERNAME", "");
                    if (updatedUsername.equals(currentUsername)) {
                        runOnUiThread(() -> {
                            homeText.setText("Welcome, " + updatedUsername);
                            int updatedResId = getResources().getIdentifier(updatedProfileImage, "drawable", getPackageName());
                            profileImageView.setImageResource(updatedResId);

                            sharedPreferences.edit()
                                    .putString("USERNAME", updatedUsername)
                                    .putString("PROFILE_IMAGE", updatedProfileImage)
                                    .apply();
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

        WebSocketManager_AdminUpdates.getInstance().connectWebSocket("ws://10.0.2.2:8080/user-updates");

        // Navigation
        adminButton.setOnClickListener(v -> startActivity(new Intent(this, AdminScreen.class)));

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

        logoutButton.setOnClickListener(v -> {
            WebSocketManager_AdminUpdates.getInstance().removeWebSocketListener();
            WebSocketManager_AdminUpdates.getInstance().disconnectWebSocket();
            finish();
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

        // Always update from shared preferences first
        updateProfileUI();

        // Fallback: fetch fresh data from backend
        String currentUsername = sharedPreferences.getString("USERNAME", "");
        String url = "http://10.0.2.2:8080/api/users/username/" + currentUsername;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        String profileImage = response.getString("profileImage");
                        int resId = getResources().getIdentifier(profileImage, "drawable", getPackageName());
                        profileImageView.setImageResource(resId);

                        sharedPreferences.edit().putString("PROFILE_IMAGE", profileImage).apply();
                    } catch (JSONException e) {
                        Log.e("HomeScreen", "Failed to parse user JSON", e);
                    }
                },
                error -> Log.e("HomeScreen", "Failed to fetch user data", error)
        );

        Volley.newRequestQueue(this).add(request);
    }

}


//package com.example.androidexample;
//
//import androidx.appcompat.app.AppCompatActivity;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.util.Log;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.TextView;
//
//import org.java_websocket.handshake.ServerHandshake;
//import org.json.JSONException;
//import org.json.JSONObject;
//
//public class HomeScreen extends AppCompatActivity {
//
//    private TextView homeText;
//    private Button usersettingsButton, createlobbyButton, adminButton, editProfileButton, logoutButton;
//    private ImageView profileImageView;
//
//    private SharedPreferences sharedPreferences;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_home);
//
//        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
//
//        // Retrieve username from Intent or SharedPreferences
//        String username = getIntent().getStringExtra("USERNAME");
//        if (username == null || username.isEmpty()) {
//            username = sharedPreferences.getString("USERNAME", "");
//        } else {
//            sharedPreferences.edit().putString("USERNAME", username).apply();
//        }
//        final String finalUsername = username;
//
//        profileImageView = findViewById(R.id.home_profile_pfp);
//        homeText = findViewById(R.id.home_screen_txt);
//        usersettingsButton = findViewById(R.id.home_settings_btn);
//        createlobbyButton = findViewById(R.id.home_lobby_btn);
//        adminButton = findViewById(R.id.admin_btn);
//        editProfileButton = findViewById(R.id.edit_profile_btn);
//        logoutButton = findViewById(R.id.logout_btn);
//
//        // Load initial profile image from shared prefs
//        String profileImage = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");
//        int pfpResId = getResources().getIdentifier(profileImage, "drawable", getPackageName());
//        profileImageView.setImageResource(pfpResId);
//
//        homeText.setText(finalUsername.isEmpty() ? "Welcome!" : "Welcome, " + finalUsername);
//
//        // WebSocket setup
//        WebSocketManager_HomeScreen.getInstance().setWebSocketListener(new WebSocketListener() {
//            @Override
//            public void onWebSocketOpen(ServerHandshake handshakedata) {
//                Log.d("HomeWebSocket", "Connected");
//            }
//
//            @Override
//            public void onWebSocketMessage(String message) {
//                runOnUiThread(() -> {
//                    try {
//                        JSONObject json = new JSONObject(message);
//                        String updatedUsername = json.getString("username");
//                        String updatedProfileImage = json.getString("profileImage");
//
//                        homeText.setText("Welcome, " + updatedUsername);
//                        int updatedResId = getResources().getIdentifier(updatedProfileImage, "drawable", getPackageName());
//                        profileImageView.setImageResource(updatedResId);
//
//                        sharedPreferences.edit()
//                                .putString("USERNAME", updatedUsername)
//                                .putString("PROFILE_IMAGE", updatedProfileImage)
//                                .apply();
//
//                    } catch (JSONException e) {
//                        Log.e("HomeWebSocket", "Invalid JSON", e);
//                    }
//                });
//            }
//
//            @Override public void onWebSocketClose(int code, String reason, boolean remote) {}
//            @Override public void onWebSocketError(Exception ex) {
//                Log.e("HomeWebSocket", "Error", ex);
//            }
//        });
//
//        String wsUrl = "ws://10.0.2.2:8080/home/" + finalUsername;
//        WebSocketManager_HomeScreen.getInstance().connectWebSocket(wsUrl);
//
//        // Button navigation
//        adminButton.setOnClickListener(v -> startActivity(new Intent(HomeScreen.this, AdminScreen.class)));
//
//        editProfileButton.setOnClickListener(v -> {
//            Intent intent = new Intent(HomeScreen.this, EditProfileScreen.class);
//            intent.putExtra("USERNAME", finalUsername);
//            startActivity(intent);
//        });
//
//        createlobbyButton.setOnClickListener(v -> {
//            Intent intent = new Intent(HomeScreen.this, LobbyScreen.class);
//            intent.putExtra("USERNAME", finalUsername);
//            startActivity(intent);
//        });
//
//        logoutButton.setOnClickListener(v -> {
//            WebSocketManager_HomeScreen.getInstance().disconnectWebSocket();
//            finish();
//        });
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        String profileImage = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");
//        int resId = getResources().getIdentifier(profileImage, "drawable", getPackageName());
//        profileImageView.setImageResource(resId);
//    }
//}


//package com.example.androidexample;
//
//
//import androidx.appcompat.app.AppCompatActivity;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.TextView;
//
//
//
//public class HomeScreen extends AppCompatActivity {
//
//    private TextView homeText;
//    private Button usersettingsButton, createlobbyButton, adminButton, editProfileButton, logoutButton;
//
//
//    private SharedPreferences sharedPreferences;  // To store username persistently
//
//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_home);
//
//        // SharedPreferences for saving the username
//        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
//
//        // Retrieve username from Intent or SharedPreferences
//        String username = getIntent().getStringExtra("USERNAME");
//        if (username == null || username.isEmpty()) {
//            username = sharedPreferences.getString("USERNAME", "");
//        } else {
//            sharedPreferences.edit().putString("USERNAME", username).apply();
//        }
//        final String finalUsername = username; // Make it effectively final for lambdas
//
//        ImageView profileImageView = findViewById(R.id.home_profile_pfp);
//
//        // Load selected profile image from SharedPreferences
//        String profileImage = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");
//
//        // Convert string to drawable resource ID
//        int pfpResId = getResources().getIdentifier(profileImage, "drawable", getPackageName());
//
//// Set the image
//        profileImageView.setImageResource(pfpResId);
//
//
//
//        // UI elements
//        homeText = findViewById(R.id.home_screen_txt);
//        usersettingsButton = findViewById(R.id.home_settings_btn);
//        createlobbyButton = findViewById(R.id.home_lobby_btn);
//      //  editUsersButton = findViewById(R.id.edit_user_btn);
//        adminButton = findViewById(R.id.admin_btn);
//        editProfileButton = findViewById(R.id.edit_profile_btn);
//
//        // Welcome text
//        homeText.setText(finalUsername.isEmpty() ? "Welcome!" : "Welcome, " + finalUsername);
//
//        // Admin screen
//        adminButton.setOnClickListener(v -> {
//            Intent intent = new Intent(HomeScreen.this, AdminScreen.class);
//            startActivity(intent);
//        });
//
//        // Edit profile screen
//        editProfileButton.setOnClickListener(v -> {
//            Intent intent = new Intent(HomeScreen.this, EditProfileScreen.class);
//            intent.putExtra("USERNAME", finalUsername);
//            startActivity(intent);
//        });
//
//        // Lobby screen
//        createlobbyButton.setOnClickListener(v -> {
//            Intent intent = new Intent(HomeScreen.this, LobbyScreen.class);
//            intent.putExtra("USERNAME", finalUsername);
//            startActivity(intent);
//        });
//
//
//
//        logoutButton = findViewById(R.id.logout_btn);
//
//        logoutButton.setOnClickListener(v -> {
//            finish();
//        });
//
//    }
//
//
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        String profileImage = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");
//        int resId = getResources().getIdentifier(profileImage, "drawable", getPackageName());
//        ImageView profileImageView = findViewById(R.id.home_profile_pfp);
//        profileImageView.setImageResource(resId);
//    }
//
//
//
//
//
//}