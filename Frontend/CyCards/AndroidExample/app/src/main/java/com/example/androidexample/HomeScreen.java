package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class HomeScreen extends AppCompatActivity {

    private TextView homeText;
    private Button joinLobbyButton;
    private Button editUsersButton;
    private SharedPreferences sharedPreferences;

    private Button leaderboardButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_home);

        // Initialize UI elements
        homeText = findViewById(R.id.home_screen_txt);
        joinLobbyButton = findViewById(R.id.home_join_btn);  // Make sure this exists in your layout
        editUsersButton = findViewById(R.id.edit_user_btn);

        leaderboardButton = findViewById(R.id.home_leaderboard_btn);

        leaderboardButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeScreen.this, LeaderboardActivity.class);
            startActivity(intent);
        });



        // SharedPreferences for saving the username
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Retrieve username from Intent or SharedPreferences
        String username = getIntent().getStringExtra("USERNAME");
        if (username == null || username.isEmpty()) {
            username = sharedPreferences.getString("USERNAME", ""); // fallback
        } else {
            sharedPreferences.edit().putString("USERNAME", username).apply();
        }

        // Set welcome message
        homeText.setText(username.isEmpty() ? "Welcome!" : "Welcome, " + username);
        String finalUsername = username;

        // Open Edit Users screen
        editUsersButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeScreen.this, EditUserScreen.class);
            intent.putExtra("LOGGED_IN_USER", finalUsername);
            startActivity(intent);
        });

        // Join Lobby screen
        joinLobbyButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeScreen.this, JoinLobbyScreen.class);
            intent.putExtra("USERNAME", finalUsername); //  You’re passing it here
            startActivity(intent);
        });
    }
}
