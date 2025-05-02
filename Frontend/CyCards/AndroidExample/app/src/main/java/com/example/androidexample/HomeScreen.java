package com.example.androidexample;


import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;



public class HomeScreen extends AppCompatActivity {

    private TextView homeText;
    private Button usersettingsButton, createlobbyButton, adminButton, editProfileButton, logoutButton;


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

        ImageView profileImageView = findViewById(R.id.home_profile_pfp);

        // Load selected profile image from SharedPreferences
        String profileImage = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");

        // Convert string to drawable resource ID
        int pfpResId = getResources().getIdentifier(profileImage, "drawable", getPackageName());

// Set the image
        profileImageView.setImageResource(pfpResId);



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

        // Lobby screen
        createlobbyButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeScreen.this, LobbyScreen.class);
            intent.putExtra("USERNAME", finalUsername);
            startActivity(intent);
        });



        logoutButton = findViewById(R.id.logout_btn);

        logoutButton.setOnClickListener(v -> {
            // Clear all user data
            sharedPreferences.edit().clear().apply();

            // Navigate back to Login screen
            Intent intent = new Intent(HomeScreen.this, LoginScreen.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Prevent back button returning
            startActivity(intent);
            finish(); // Kill current activity
        });

    }



    @Override
    protected void onResume() {
        super.onResume();
        String profileImage = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");
        int resId = getResources().getIdentifier(profileImage, "drawable", getPackageName());
        ImageView profileImageView = findViewById(R.id.home_profile_pfp);
        profileImageView.setImageResource(resId);
    }

    



}