package com.example.androidexample;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class AdminEditUsersScreen extends AppCompatActivity {
    private static final String URL = "http://10.0.2.2:8080/api/users";
    private EditText usernameEdit, emailEdit, passwordEdit;
    private int userId;
    private Button saveButton, backButton;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_admin_edit_users);

        usernameEdit = findViewById(R.id.edit_profile_username);
        emailEdit = findViewById(R.id.edit_profile_email);
        passwordEdit = findViewById(R.id.edit_profile_password);
        saveButton = findViewById(R.id.edit_profile_save_btn);
        backButton = findViewById(R.id.edit_profile_back_btn);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = sharedPreferences.getInt("EDIT_USER_ID", -1);

        // Prefill fields from SharedPreferences
        usernameEdit.setText(sharedPreferences.getString("EDIT_USERNAME", ""));
        emailEdit.setText(sharedPreferences.getString("EDIT_EMAIL", ""));
        passwordEdit.setText(sharedPreferences.getString("EDIT_PASSWORD", ""));  // Optional if stored

        saveButton.setOnClickListener(v -> saveChanges());
        backButton.setOnClickListener(v -> finish());

    }

    private void saveChanges() {
        String updatedUsername = usernameEdit.getText().toString().trim();
        String updatedEmail = emailEdit.getText().toString().trim();
        String updatedPassword = passwordEdit.getText().toString().trim();

        // Check for empty fields
        if (updatedUsername.isEmpty() || updatedEmail.isEmpty() || updatedPassword.isEmpty()) {
            Toast.makeText(this, "No field can be left blank. Try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("username", updatedUsername);
            jsonBody.put("email", updatedEmail);
            jsonBody.put("password", updatedPassword);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String putUrl = URL + "/" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
                response -> {
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();

                    // Update local storage
                    sharedPreferences.edit()
                            .putString("USERNAME", updatedUsername)
                            .putString("EMAIL", updatedEmail)
                            .putString("PASSWORD", updatedPassword)
                            .apply();
                },
                error -> {
                    Log.e("PROFILE_ERROR", error.toString());
                    Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
                });

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
