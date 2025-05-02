package com.example.androidexample;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsScreen extends AppCompatActivity {

    private Button adminButton, logoutButton, backToHomeButton;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_settings);

        adminButton = findViewById(R.id.admin_btn_settings);
        logoutButton = findViewById(R.id.logout_btn_settings);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        adminButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminScreen.class);
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {
            WebSocketManager_AdminUpdates.getInstance().removeWebSocketListener();
            WebSocketManager_AdminUpdates.getInstance().disconnectWebSocket();

            // Clear any saved user info if needed
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(this, WelcomeScreen.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // clear back stack
            startActivity(intent);
        });


        backToHomeButton = findViewById(R.id.back_to_home_btn);
        backToHomeButton.setOnClickListener(v -> {
            finish(); // Optional: closes the current screen
        });

    }
}
