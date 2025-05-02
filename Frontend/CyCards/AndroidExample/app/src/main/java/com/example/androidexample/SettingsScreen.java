package com.example.androidexample;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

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
        backToHomeButton = findViewById(R.id.back_to_home_btn);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // 🔐 Admin button logic
        adminButton.setOnClickListener(v -> {
            String currentUsername = sharedPreferences.getString("USERNAME", "");
            String storedPassword = sharedPreferences.getString("PASSWORD", "");

            if (!"admin".equalsIgnoreCase(currentUsername)) {
                new AlertDialog.Builder(this)
                        .setTitle("Access Denied")
                        .setMessage("Only admins can access this screen.")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }

            EditText input = new EditText(this);
            input.setHint("Enter Admin Password");
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

            new AlertDialog.Builder(this)
                    .setTitle("Admin Access")
                    .setMessage("Please enter the admin password.")
                    .setView(input)
                    .setPositiveButton("Submit", (dialog, which) -> {
                        String enteredPassword = input.getText().toString().trim();
                        if (enteredPassword.equals(storedPassword)) {
                            startActivity(new Intent(this, AdminScreen.class));
                        } else {
                            Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Logout -> Go back to Welcome screen and clear all prefs
        logoutButton.setOnClickListener(v -> {
            WebSocketManager_AdminUpdates.getInstance().removeWebSocketListener();
            WebSocketManager_AdminUpdates.getInstance().disconnectWebSocket();

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(this, WelcomeScreen.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Back to Home
        backToHomeButton.setOnClickListener(v -> finish());
    }
}


//package com.example.androidexample;
//
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.widget.Button;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//public class SettingsScreen extends AppCompatActivity {
//
//    private Button adminButton, logoutButton, backToHomeButton;
//    private SharedPreferences sharedPreferences;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_settings);
//
//        adminButton = findViewById(R.id.admin_btn_settings);
//        logoutButton = findViewById(R.id.logout_btn_settings);
//
//        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
//
////        adminButton.setOnClickListener(v -> {
////            Intent intent = new Intent(this, AdminScreen.class);
////            startActivity(intent);
////        });
//
//        adminButton.setOnClickListener(v -> {
//            String currentUsername = sharedPreferences.getString("USERNAME", "");
//            String storedPassword = sharedPreferences.getString("PASSWORD", ""); // raw password saved from login
//
//            if (!"admin".equalsIgnoreCase(currentUsername)) {
//                // Not admin
//                new android.app.AlertDialog.Builder(this)
//                        .setTitle("Access Denied")
//                        .setMessage("Only admins can access this screen.")
//                        .setPositiveButton("OK", null)
//                        .show();
//                return;
//            }
//
//            // Prompt for password
//            android.widget.EditText passwordInput = new android.widget.EditText(this);
//            passwordInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
//
//            new android.app.AlertDialog.Builder(this)
//                    .setTitle("Admin Access")
//                    .setMessage("Enter admin password:")
//                    .setView(passwordInput)
//                    .setPositiveButton("Submit", (dialog, which) -> {
//                        String inputPassword = passwordInput.getText().toString().trim();
//                        if (inputPassword.equals(storedPassword)) {
//                            startActivity(new Intent(this, AdminScreen.class));
//                        } else {
//                            new android.app.AlertDialog.Builder(this)
//                                    .setTitle("Incorrect Password")
//                                    .setMessage("The password you entered is incorrect.")
//                                    .setPositiveButton("OK", null)
//                                    .show();
//                        }
//                    })
//                    .setNegativeButton("Cancel", null)
//                    .show();
//        });
//
//
//        logoutButton.setOnClickListener(v -> {
//            WebSocketManager_AdminUpdates.getInstance().removeWebSocketListener();
//            WebSocketManager_AdminUpdates.getInstance().disconnectWebSocket();
//
//            // Clear any saved user info if needed
//            SharedPreferences.Editor editor = sharedPreferences.edit();
//            editor.clear();
//            editor.apply();
//
//            Intent intent = new Intent(this, WelcomeScreen.class);
//            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // clear back stack
//            startActivity(intent);
//        });
//
//
//        backToHomeButton = findViewById(R.id.back_to_home_btn);
//        backToHomeButton.setOnClickListener(v -> {
//            finish(); // Optional: closes the current screen
//        });
//
//    }
//}
