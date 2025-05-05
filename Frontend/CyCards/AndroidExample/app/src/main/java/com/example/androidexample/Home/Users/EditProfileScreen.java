package com.example.androidexample.Home.Users;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;

import org.json.JSONException;
import org.json.JSONObject;

import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.TextWatcher;
import android.graphics.Color;


public class EditProfileScreen extends AppCompatActivity {
    private EditText usernameEdit, emailEdit, passwordEdit;
    private int userId;
    private Button saveButton, backButton;
    private SharedPreferences sharedPreferences;
    private ImageView pfpPreview;
    private TextView tapToChangeText;

    private String[] badgeImageNames, badgeLabels;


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

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = sharedPreferences.getInt("USER_ID", -1);
        selectedPfp = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");

        usernameEdit = findViewById(R.id.edit_profile_username);
        emailEdit = findViewById(R.id.edit_profile_email);
        passwordEdit = findViewById(R.id.edit_profile_password);
        saveButton = findViewById(R.id.edit_profile_save_btn);
        backButton = findViewById(R.id.edit_profile_back_btn);
        pfpPreview = findViewById(R.id.edit_profile_pfp_preview);
        tapToChangeText = findViewById(R.id.pfp_hint_text);


        badgeImageNames = new String[] {
                "badge_1", "badge_2", "badge_3", "badge_4", "badge_5",
                "badge_6", "badge_7", "badge_8", "badge_9", "badge_10"
        };

        badgeLabels = new String[] {
                "Custom", "Cy", "Plant", "Fish", "Bunny",
                "Dog", "Cat", "Gojo", "Jerry", "Golden Cy"
        };

        View badgeSelect = findViewById(R.id.select_badge_area);
        badgeSelect.setOnClickListener(v -> {
            int wins = sharedPreferences.getInt("gamesWon", 0);

            int[] requiredWins = {1, 3, 5, 10, 15, 20, 25, 30, 40, 50};

            // Count how many badges are unlocked
            int unlockedCount = 0;
            for (int i = 0; i < requiredWins.length; i++) {
                if (wins >= requiredWins[i]) unlockedCount++;
            }

            if (unlockedCount == 0) {
                Toast.makeText(this, "You haven't unlocked any badges yet!", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] unlockedBadgeNames = new String[unlockedCount];
            String[] unlockedBadgeLabels = new String[unlockedCount];

            int index = 0;
            for (int i = 0; i < requiredWins.length; i++) {
                if (wins >= requiredWins[i]) {
                    unlockedBadgeNames[index] = badgeImageNames[i];
                    unlockedBadgeLabels[index] = badgeLabels[i];
                    index++;
                }
            }

            new AlertDialog.Builder(EditProfileScreen.this)
                    .setTitle("Choose Badge to Display")
                    .setItems(unlockedBadgeLabels, (dialog, which) -> {
                        String selectedBadge = unlockedBadgeNames[which];
                        String selectedLabel = unlockedBadgeLabels[which];

                        sharedPreferences.edit()
                                .putString("CURRENT_BADGE_IMAGE", selectedBadge)
                                .putString("CURRENT_BADGE_NAME", selectedLabel)
                                .apply();

                        Toast.makeText(this, "Selected: " + selectedLabel, Toast.LENGTH_SHORT).show();
                    })
                    .show();
        });





        // Initially disable the Save button and style it like the login screen
        saveButton.setEnabled(false);
        saveButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#233d30"))); // dark green
        saveButton.setTextColor(Color.parseColor("#89b3a0")); // muted text color

        TextWatcher fieldWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String username = usernameEdit.getText().toString().trim();
                String email = emailEdit.getText().toString().trim();
                String password = passwordEdit.getText().toString().trim();

                boolean enable = !username.isEmpty() && !email.isEmpty() && !password.isEmpty();

                if (enable && !saveButton.isEnabled()) {
                    saveButton.setEnabled(true);
                    saveButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#89b3a0"))); // active green
                    saveButton.setTextColor(Color.parseColor("#233d30")); // dark text
                } else if (!enable && saveButton.isEnabled()) {
                    saveButton.setEnabled(false);
                    saveButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#233d30"))); // dark green
                    saveButton.setTextColor(Color.parseColor("#89b3a0")); // muted
                }
            }
        };

// Attach the watcher
        usernameEdit.addTextChangedListener(fieldWatcher);
        emailEdit.addTextChangedListener(fieldWatcher);
        passwordEdit.addTextChangedListener(fieldWatcher);



        // Animation: Fade-in for all layout children
        ViewGroup rootLayout = findViewById(android.R.id.content);
        View content = rootLayout.getChildAt(0);
        if (content instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) content;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                child.setAlpha(0f);
                child.animate().alpha(1f).setDuration(500).setStartDelay(i * 100).start();
            }
        }

        // Profile pic list
        String[] profilePicValues = {"pfp_cy", "pfp_duck", "pfp_gojo", "pfp_mike", "pfp_mitra", "pfp_walter"};
        String[] profilePicLabels = {
                "Cy Cardinal, the OG",
                "Cutesy lil Duck",
                "Satoru Gojo in the flesh",
                "Mike Wazowski: Two eyes edition",
                "Our Beloved Mitra",
                "Star Wars Walter Doggo"
        };

        // Set preview image
        pfpPreview.setImageResource(getResources().getIdentifier(selectedPfp, "drawable", getPackageName()));

        // Tap profile pic to choose from dialog
        pfpPreview.setOnClickListener(v -> {
            new AlertDialog.Builder(EditProfileScreen.this)
                    .setTitle("Choose Profile Picture")
                    .setItems(profilePicLabels, (dialog, which) -> {
                        selectedPfp = profilePicValues[which];
                        int resId = getResources().getIdentifier(selectedPfp, "drawable", getPackageName());
                        pfpPreview.setImageResource(resId);

                        // Animate the profile image
                        pfpPreview.setScaleX(0.9f);
                        pfpPreview.setScaleY(0.9f);
                        pfpPreview.animate().scaleX(1f).scaleY(1f).setDuration(300).start();
                    })
                    .show();
        });

        // Tap "Tap to Change" Text to choose from dialog
        tapToChangeText.setOnClickListener(v -> {
            new AlertDialog.Builder(EditProfileScreen.this)
                    .setTitle("Choose Profile Picture")
                    .setItems(profilePicLabels, (dialog, which) -> {
                        selectedPfp = profilePicValues[which];
                        int resId = getResources().getIdentifier(selectedPfp, "drawable", getPackageName());
                        pfpPreview.setImageResource(resId);

                        // Animate the profile image
                        pfpPreview.setScaleX(0.9f);
                        pfpPreview.setScaleY(0.9f);
                        pfpPreview.animate().scaleX(1f).scaleY(1f).setDuration(300).start();
                    })
                    .show();
        });

        // Prefill form fields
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

        String badgeDrawable = sharedPreferences.getString("CURRENT_BADGE_IMAGE", "badge_1");
        String badgeName = sharedPreferences.getString("CURRENT_BADGE_NAME", "Custom");

        int badgeNumber = 1;
        if (badgeDrawable.startsWith("badge_")) {
            try {
                badgeNumber = Integer.parseInt(badgeDrawable.substring(6));
            } catch (NumberFormatException ignored) {}
        }

        int currentWins = sharedPreferences.getInt("gamesWon", 0);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("username", updatedUsername);
            jsonBody.put("email", updatedEmail);
            jsonBody.put("password", updatedPassword);
            jsonBody.put("profileImage", selectedPfp);
            jsonBody.put("badgeName", badgeName);
            jsonBody.put("badgeNumber", badgeNumber);
            jsonBody.put("gamesWon", currentWins);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String putUrl = USERS_URL + "/" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
                response -> {
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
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

