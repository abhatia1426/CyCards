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

import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;


public class EditProfileScreen extends AppCompatActivity {
    private EditText usernameEdit, emailEdit, passwordEdit;
    private int userId;  // Assume you store userId when user logs in
    private Button saveButton, backButton;
    private SharedPreferences sharedPreferences;

    private Spinner pfpSpinner;
    private ImageView pfpPreview;
    private String selectedPfp = "pfp_cy"; // default

    //---------------------- LINKS  ----------------------//

//     //LINKS TO USE ON MAIN //
//     private static final String USERS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users";

    // LINKS FOR TESTING //
    private static final String USERS_URL = "http://10.0.2.2:8080/api/users";

    //---------------------- LINKS  ----------------------//




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_edit_profile);

        // Initialize SharedPreferences first
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = sharedPreferences.getInt("USER_ID", -1);
        selectedPfp = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");

        // UI Elements
        usernameEdit = findViewById(R.id.edit_profile_username);
        emailEdit = findViewById(R.id.edit_profile_email);
        passwordEdit = findViewById(R.id.edit_profile_password);
        saveButton = findViewById(R.id.edit_profile_save_btn);
        backButton = findViewById(R.id.edit_profile_back_btn);
        pfpSpinner = findViewById(R.id.edit_profile_pfp_spinner);
        pfpPreview = findViewById(R.id.edit_profile_pfp_preview);

        // Populate spinner
        String[] profilePics = {"pfp_cy", "pfp_duck", "pfp_gojo", "pfp_mike", "pfp_mitra", "pfp_walter"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, profilePics);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pfpSpinner.setAdapter(adapter);

        // Set preview and selection
        pfpPreview.setImageResource(getResources().getIdentifier(selectedPfp, "drawable", getPackageName()));
        pfpSpinner.setSelection(adapter.getPosition(selectedPfp));

        // Spinner selection changes
        pfpSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedPfp = profilePics[position];
                int resId = getResources().getIdentifier(selectedPfp, "drawable", getPackageName());
                pfpPreview.setImageResource(resId);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        // Prefill form
        usernameEdit.setText(sharedPreferences.getString("USERNAME", ""));
        emailEdit.setText(sharedPreferences.getString("EMAIL", ""));
        passwordEdit.setText(sharedPreferences.getString("PASSWORD", ""));

        saveButton.setOnClickListener(v -> saveChanges());
        backButton.setOnClickListener(v -> finish());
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
            jsonBody.put("profileImage", selectedPfp);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        String putUrl = USERS_URL + "/" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
                response -> {
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();

                    // Update local storage
                    sharedPreferences.edit()
                            .putString("USERNAME", updatedUsername)
                            .putString("EMAIL", updatedEmail)
                            .putString("PASSWORD", updatedPassword)
                            .putString("PROFILE_IMAGE", selectedPfp)
                            .putBoolean("NEEDS_REFRESH", true)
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

