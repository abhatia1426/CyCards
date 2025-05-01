package com.example.androidexample;


import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;



public class HomeScreen extends AppCompatActivity {

    private TextView homeText;
    private Button usersettingsButton;
    private Button createlobbyButton;
    private Button editUsersButton;
    private Button adminButton;
    private  Button editProfileButton;

    private SharedPreferences sharedPreferences;  // To store username persistently

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_home);

        // SharedPreferences for saving the username
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Retrieve username from Intent or SharedPreferences
        String username = getIntent().getStringExtra("USERNAME");
        if (username == null || username.isEmpty()) {
            username = sharedPreferences.getString("USERNAME", "");
        } else {
            sharedPreferences.edit().putString("USERNAME", username).apply();
        }
        final String finalUsername = username; // Make it effectively final for lambdas

        // UI elements
        homeText = findViewById(R.id.home_screen_txt);
        usersettingsButton = findViewById(R.id.home_settings_btn);
        createlobbyButton = findViewById(R.id.home_lobby_btn);
      //  editUsersButton = findViewById(R.id.edit_user_btn);
        adminButton = findViewById(R.id.admin_btn);
        editProfileButton = findViewById(R.id.edit_profile_btn);

        // Welcome text
        homeText.setText(finalUsername.isEmpty() ? "Welcome!" : "Welcome, " + finalUsername);

        // Admin screen
        adminButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeScreen.this, AdminScreen.class);
            startActivity(intent);
        });

        // Edit profile screen
        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeScreen.this, EditProfileScreen.class);
            intent.putExtra("USERNAME", finalUsername);
            startActivity(intent);
        });

//        // Old EditUser screen (now AdminScreen)
//        editUsersButton.setOnClickListener(v -> {
//            Intent intent = new Intent(HomeScreen.this, AdminScreen.class);
//            intent.putExtra("LOGGED_IN_USER", finalUsername);
//            startActivity(intent);
//        });

        // Lobby screen
        createlobbyButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeScreen.this, LobbyScreen.class);
            intent.putExtra("USERNAME", finalUsername);
            startActivity(intent);
        });
    }

}