package com.example.androidexample;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class EditProfileScreen extends AppCompatActivity {

    private EditText usernameEdit, emailEdit, passwordEdit;
    private Button saveButton;

    private Button backButton;

    private static final String URL = "http://10.0.2.2:8080/api/users";
    private SharedPreferences sharedPreferences;
    private int userId;  // Assume you store userId when user logs in

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_edit_profile);

        usernameEdit = findViewById(R.id.edit_profile_username);
        emailEdit = findViewById(R.id.edit_profile_email);
        passwordEdit = findViewById(R.id.edit_profile_password);
        saveButton = findViewById(R.id.edit_profile_save_btn);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = sharedPreferences.getInt("USER_ID", -1);

        // Prefill fields from SharedPreferences
        usernameEdit.setText(sharedPreferences.getString("USERNAME", ""));
        emailEdit.setText(sharedPreferences.getString("EMAIL", ""));
        passwordEdit.setText(sharedPreferences.getString("PASSWORD", ""));  // Optional if stored

        saveButton.setOnClickListener(v -> saveChanges());

        backButton = findViewById(R.id.edit_profile_back_btn);
        backButton.setOnClickListener(v -> {
            finish(); // Ends the current activity and goes back to HomeScreen
        });

    }

    private void saveChanges() {
        String updatedUsername = usernameEdit.getText().toString();
        String updatedEmail = emailEdit.getText().toString();
        String updatedPassword = passwordEdit.getText().toString();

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

