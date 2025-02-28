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
    private SharedPreferences sharedPreferences;  // To store username persistently

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_home);

        // Initialize UI elements
        homeText = findViewById(R.id.home_screen_txt);
        usersettingsButton = findViewById(R.id.home_settings_btn);
        createlobbyButton = findViewById(R.id.home_lobby_btn);
        editUsersButton = findViewById(R.id.edit_user_btn);

        // SharedPreferences for saving the username
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Retrieve username from Intent or SharedPreferences
        String username = getIntent().getStringExtra("USERNAME");
        if (username == null || username.isEmpty()) {
            username = sharedPreferences.getString("USERNAME", ""); // Default to empty if not found
        } else {
            // Save username to SharedPreferences
            sharedPreferences.edit().putString("USERNAME", username).apply();
        }

        // Update welcome text
        homeText.setText(username.isEmpty() ? "Welcome!" : "Welcome, " + username);

        // Open Edit Users screen and pass the saved username
        String finalUsername = username;
        editUsersButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeScreen.this, EditUserScreen.class);
                intent.putExtra("LOGGED_IN_USER", finalUsername);  // Send username to EditUserScreen
                startActivity(intent);
            }
        });
    }
}


//package com.example.androidexample;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.Button;
//import android.widget.TextView;
//
//
//
//public class HomeScreen extends AppCompatActivity {
//
//    private TextView homeText;            // Defines the home screen text
//    private Button usersettingsButton;    // Defines the settings button
//    private Button createlobbyButton;     // Defines the game starting button
//
//    private Button editUsersButton;     // Defines the game starting button
//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_home);
//
//        // Initialize UI elements
//        homeText = findViewById(R.id.home_screen_txt);
//        usersettingsButton = findViewById(R.id.home_settings_btn);
//        createlobbyButton = findViewById(R.id.home_lobby_btn);
//        editUsersButton = findViewById(R.id.edit_user_btn);
//
//
//        Bundle extras = getIntent().getExtras();
//        String username = "";
//        if(extras == null) {
//            homeText.setText("Welcome!");
//        }
//        else {
//            homeText.setText("Welcome, " + extras.getString("USERNAME"));
//        }
//
////        Bundle extras = getIntent().getExtras();
////        if (extras != null) {
////            username = extras.getString("USERNAME", ""); // Default to empty string if null
////        } else {
////            username = "";
////        }
//
//        homeText.setText(username.isEmpty() ? "Welcome!" : "Welcome, " + username);
//
//
//        editUsersButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(HomeScreen.this, EditUserScreen.class);
//                intent.putExtra("LOGGED_IN_USER", username); // Send the logged-in username
//                startActivity(intent);
//            }
//        });
//
//
////        // Set click listener for the Edit Users button
////        editUsersButton.setOnClickListener(new View.OnClickListener() {
////            @Override
////            public void onClick(View v) {
////                // Navigate to EditUsersScreen
////                Intent intent = new Intent(HomeScreen.this, EditUserScreen.class);
////                intent.putExtra("USERNAME", extras.getString("USERNAME"));
////                startActivity(intent);
////                finish();
////            }
////        });

//    }
//}
