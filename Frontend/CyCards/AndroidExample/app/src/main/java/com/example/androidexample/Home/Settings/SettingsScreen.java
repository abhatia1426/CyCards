package com.example.androidexample.Home.Settings;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;
import com.example.androidexample.Websockets.WebSocketManager_AdminUpdates;
import com.example.androidexample.StartingScreens.WelcomeScreen;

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




            String username = sharedPreferences.getString("USERNAME", "");
            String logoutUrl = "http://10.0.2.2:8080/api/users/logout/" + username;

            JsonObjectRequest logoutRequest = new JsonObjectRequest(
                    Request.Method.PUT,
                    logoutUrl,
                    null,
                    response -> Log.d("Logout", "Logout successful for: " + username),
                    error -> Log.e("Logout", "Logout failed for: " + username)
            );

            Volley.newRequestQueue(this).add(logoutRequest);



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