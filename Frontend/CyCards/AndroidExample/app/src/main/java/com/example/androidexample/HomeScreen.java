package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;



public class HomeScreen extends AppCompatActivity {

    private TextView homeText;            // Defines the home screen text
    private Button usersettingsButton;    // Defines the settings button
    private Button createlobbyButton;     // Defines the game starting button

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_home);

        // Initialize UI elements
        homeText = findViewById(R.id.home_screen_txt);
        usersettingsButton = findViewById(R.id.home_settings_btn);
        createlobbyButton = findViewById(R.id.home_lobby_btn);

        Bundle extras = getIntent().getExtras();
        if(extras == null) {
            homeText.setText("Welcome!");
        }
        else {
            homeText.setText("Welcome, " + extras.getString("USERNAME"));
        }

    }
}
