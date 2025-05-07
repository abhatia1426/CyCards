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
    public EditText usernameEdit;
    public EditText emailEdit;
    public EditText passwordEdit;
    public EditText customBadgeEdit;
    private TextView tapToChangeText, badgeLabel;
    private ImageView pfpPreview, badgePreview;
    private Button saveButton, backButton;
    public SharedPreferences sharedPreferences;

    private String badgeDrawable;
    private String badgeName;
    public String selectedPfp = "pfp_cy";
    public int userId;


    //---------------------- LINKS  ----------------------//

    //     //LINKS TO USE ON MAIN //
    private static final String USERS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users";


    // LINKS FOR TESTING //
    //private static final String USERS_URL = "http://10.0.2.2:8080/api/users";

    //---------------------- LINKS  ----------------------//



    private final int[] requiredWins = {1, 3, 5, 10, 15, 20, 25, 30, 40, 50};
    private final String[] badgeImageNames = {
            "badge_1", "badge_2", "badge_3", "badge_4", "badge_5",
            "badge_6", "badge_7", "badge_8", "badge_9", "badge_10"
    };
    private final String[] badgeLabels = {
            "Custom", "Cy", "Plant", "Fish", "Bunny",
            "Dog", "Cat", "Gojo", "Roblox", "Golden Cy"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_edit_profile);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = sharedPreferences.getInt("USER_ID", -1);
        selectedPfp = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");

        // UI Bindings
        usernameEdit = findViewById(R.id.edit_profile_username);
        emailEdit = findViewById(R.id.edit_profile_email);
        passwordEdit = findViewById(R.id.edit_profile_password);
        saveButton = findViewById(R.id.edit_profile_save_btn);
        backButton = findViewById(R.id.edit_profile_back_btn);
        pfpPreview = findViewById(R.id.edit_profile_pfp_preview);
        tapToChangeText = findViewById(R.id.pfp_hint_text);
        badgePreview = findViewById(R.id.current_badge_preview);
        badgeLabel = findViewById(R.id.select_badge_area);
        customBadgeEdit = findViewById(R.id.custom_badge_edit);

        // Get initial badge info
        badgeDrawable = sharedPreferences.getString("CURRENT_BADGE_IMAGE", "background_badges");
        badgeName = sharedPreferences.getString("CURRENT_BADGE_NAME", "none");
        int wins = sharedPreferences.getInt("gamesWon", 0);

        // Count how many badges are unlocked
        int unlockedCount = 0;
        for (int required : requiredWins) {
            if (wins >= required) unlockedCount++;
        }

        // Validate badge
        if (wins == 0 || unlockedCount == 0 || badgeDrawable.equals("background_badges") || badgeName.equals("none")) {
            badgePreview.setImageDrawable(null);
            badgeName = "none";
            badgeDrawable = "background_badges";
        } else {
            boolean valid = false;
            for (int i = 0; i < unlockedCount; i++) {
                if (badgeImageNames[i].equals(badgeDrawable)) {
                    badgeName = badgeLabels[i];
                    valid = true;
                    break;
                }
            }
            if (!valid) {
                badgeDrawable = "badge_1";
                badgeName = sharedPreferences.getString("CUSTOM_BADGE_NAME", "ISU");
            }
            int badgeResId = getResources().getIdentifier(badgeDrawable, "drawable", getPackageName());
            badgePreview.setImageResource(badgeResId);
        }

        badgeLabel.setText("Tap to change Badge");

        // Save to shared preferences
        sharedPreferences.edit()
                .putString("CURRENT_BADGE_IMAGE", badgeDrawable)
                .putString("CURRENT_BADGE_NAME", badgeName)
                .apply();

        // Badge Picker
        final int finalUnlockedCount = unlockedCount;
        View.OnClickListener badgeDialogClick = v -> {
            if (finalUnlockedCount == 0) {
                Toast.makeText(this, "You haven't unlocked any badges yet!", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] unlockedBadgeNames = new String[finalUnlockedCount];
            String[] unlockedBadgeLabels = new String[finalUnlockedCount];
            for (int i = 0; i < finalUnlockedCount; i++) {
                unlockedBadgeNames[i] = badgeImageNames[i];
                unlockedBadgeLabels[i] = badgeLabels[i];
            }

            new AlertDialog.Builder(this)
                    .setTitle("Choose Badge to Display")
                    .setItems(unlockedBadgeLabels, (dialog, which) -> {
                        String selectedBadge = unlockedBadgeNames[which];
                        String selectedLabel = unlockedBadgeLabels[which];

                        sharedPreferences.edit()
                                .putString("CURRENT_BADGE_IMAGE", selectedBadge)
                                .putString("CURRENT_BADGE_NAME", selectedLabel)
                                .apply();

                        int selectedResId = getResources().getIdentifier(selectedBadge, "drawable", getPackageName());
                        badgePreview.setImageResource(selectedResId);
                        badgeLabel.setText("Tap to change Badge");

                        if (selectedBadge.equals("badge_1")) {
                            customBadgeEdit.setVisibility(View.VISIBLE);
                            String customName = sharedPreferences.getString("CUSTOM_BADGE_NAME", "ISU");
                            customBadgeEdit.setText(customName);
                        } else {
                            customBadgeEdit.setVisibility(View.GONE);
                        }

                        Toast.makeText(this, "Selected: " + selectedLabel, Toast.LENGTH_SHORT).show();
                    })
                    .show();
        };

        badgePreview.setOnClickListener(badgeDialogClick);
        badgeLabel.setOnClickListener(badgeDialogClick);

        // Profile Picture Picker
        String[] profilePicValues = {"pfp_cy", "pfp_duck", "pfp_gojo", "pfp_mike", "pfp_mitra", "pfp_walter"};
        String[] profilePicLabels = {
                "Cy Cardinal, the OG", "Cutesy lil Duck", "Satoru Gojo in the flesh",
                "Mike Wazowski: Two eyes edition", "Our Beloved Mitra", "Star Wars Walter Doggo"
        };

        int pfpResId = getResources().getIdentifier(selectedPfp, "drawable", getPackageName());
        pfpPreview.setImageResource(pfpResId);

        View.OnClickListener profilePicDialog = v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Choose Profile Picture")
                    .setItems(profilePicLabels, (dialog, which) -> {
                        selectedPfp = profilePicValues[which];
                        int resId = getResources().getIdentifier(selectedPfp, "drawable", getPackageName());
                        pfpPreview.setImageResource(resId);
                        pfpPreview.animate().scaleX(1f).scaleY(1f).setDuration(300).start();
                    })
                    .show();
        };

        pfpPreview.setOnClickListener(profilePicDialog);
        tapToChangeText.setOnClickListener(profilePicDialog);

        // Form Enable/Disable Logic
        saveButton.setEnabled(false);
        saveButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#233d30")));
        saveButton.setTextColor(Color.parseColor("#89b3a0"));

        TextWatcher fieldWatcher = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) {
                boolean enable = !usernameEdit.getText().toString().trim().isEmpty()
                        && !emailEdit.getText().toString().trim().isEmpty()
                        && !passwordEdit.getText().toString().trim().isEmpty();

                saveButton.setEnabled(enable);
                saveButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(enable ? "#89b3a0" : "#233d30")));
                saveButton.setTextColor(Color.parseColor(enable ? "#233d30" : "#89b3a0"));
            }
        };

        usernameEdit.addTextChangedListener(fieldWatcher);
        emailEdit.addTextChangedListener(fieldWatcher);
        passwordEdit.addTextChangedListener(fieldWatcher);

        usernameEdit.setText(sharedPreferences.getString("USERNAME", ""));
        emailEdit.setText(sharedPreferences.getString("EMAIL", ""));
        passwordEdit.setText(sharedPreferences.getString("PASSWORD", ""));

        saveButton.setOnClickListener(v -> saveChanges());
        backButton.setOnClickListener(v -> finish());

        // Fade-in Animation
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
    }

    public void saveChanges() {
        String updatedUsername = usernameEdit.getText().toString();
        String updatedEmail = emailEdit.getText().toString();
        String updatedPassword = passwordEdit.getText().toString();
        int currentWins = sharedPreferences.getInt("gamesWon", 0);

        badgeDrawable = sharedPreferences.getString("CURRENT_BADGE_IMAGE", "badge_1");
        badgeName = sharedPreferences.getString("CURRENT_BADGE_NAME", "Custom");

        int badgeNumber = 1;
        if (badgeDrawable.startsWith("badge_")) {
            try {
                badgeNumber = Integer.parseInt(badgeDrawable.substring(6));
            } catch (NumberFormatException ignored) {}
        }

        if (badgeDrawable.equals("badge_1")) {
            String customBadgeName = customBadgeEdit.getText().toString().trim();
            if (!customBadgeName.isEmpty()) {
                badgeName = customBadgeName.toUpperCase();
            } else {
                badgeName = "ISU";
            }
            sharedPreferences.edit().putString("CUSTOM_BADGE_NAME", badgeName).apply();
        } else {
            for (int i = 0; i < badgeImageNames.length; i++) {
                if (badgeDrawable.equals(badgeImageNames[i])) {
                    badgeName = badgeLabels[i];
                    break;
                }
            }
        }

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("username", updatedUsername);
            jsonBody.put("email", updatedEmail);
            jsonBody.put("password", updatedPassword);
            jsonBody.put("profileImage", selectedPfp);
            jsonBody.put("badgeName", badgeName.equals("none") ? JSONObject.NULL : badgeName);
            jsonBody.put("badgeNumber", badgeName.equals("none") ? JSONObject.NULL : badgeNumber);
            jsonBody.put("gamesWon", currentWins);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String putUrl = USERS_URL + "/" + userId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
                response -> {
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                    applySharedPreferences(updatedUsername, updatedEmail, updatedPassword, selectedPfp, badgeDrawable, badgeName);
                },
                error -> {
                    Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }

    public void applySharedPreferences(String username, String email, String password, String profileImage, String badgeImage, String badgeName) {
        sharedPreferences.edit()
                .putString("USERNAME", username)
                .putString("EMAIL", email)
                .putString("PASSWORD", password)
                .putString("PROFILE_IMAGE", profileImage)
                .putString("CURRENT_BADGE_IMAGE", badgeImage)
                .putString("CURRENT_BADGE_NAME", badgeName)
                .putBoolean("NEEDS_REFRESH", true)
                .apply();
    }






}

