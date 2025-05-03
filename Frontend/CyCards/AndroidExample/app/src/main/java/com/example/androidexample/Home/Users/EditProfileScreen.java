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

public class EditProfileScreen extends AppCompatActivity {
    private EditText usernameEdit, emailEdit, passwordEdit;
    private int userId;
    private Button saveButton, backButton;
    private SharedPreferences sharedPreferences;
    private ImageView pfpPreview;
    private TextView tapToChangeText;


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



//package com.example.androidexample;
//
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.util.Log;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.android.volley.Request;
//import com.android.volley.RequestQueue;
//import com.android.volley.toolbox.JsonObjectRequest;
//import com.android.volley.toolbox.Volley;
//
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import android.widget.ImageView;
//import android.widget.Spinner;
//import android.widget.ArrayAdapter;
//
//
//public class EditProfileScreen extends AppCompatActivity {
//    private EditText usernameEdit, emailEdit, passwordEdit;
//    private int userId;  // Assume you store userId when user logs in
//    private Button saveButton, backButton;
//    private SharedPreferences sharedPreferences;
//
//    //private Spinner pfpSpinner;
//    private ImageView pfpPreview;
//    private String selectedPfp = "pfp_cy"; // default
//
//    //---------------------- LINKS  ----------------------//
//
////     //LINKS TO USE ON MAIN //
////     private static final String USERS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users";
//
//    // LINKS FOR TESTING //
//    private static final String USERS_URL = "http://10.0.2.2:8080/api/users";
//
//    //---------------------- LINKS  ----------------------//
//
//
//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_edit_profile);
//
//        // Initialize SharedPreferences first
//        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
//        userId = sharedPreferences.getInt("USER_ID", -1);
//        selectedPfp = sharedPreferences.getString("PROFILE_IMAGE", "pfp_cy");
//
//        // UI Elements
//        usernameEdit = findViewById(R.id.edit_profile_username);
//        emailEdit = findViewById(R.id.edit_profile_email);
//        passwordEdit = findViewById(R.id.edit_profile_password);
//        saveButton = findViewById(R.id.edit_profile_save_btn);
//        backButton = findViewById(R.id.edit_profile_back_btn);
//      //  pfpSpinner = findViewById(R.id.edit_profile_pfp_spinner);
//        pfpPreview = findViewById(R.id.edit_profile_pfp_preview);
//
//        // Fade-in animation for all children of the root layout
//        ViewGroup rootLayout = findViewById(android.R.id.content);
//        View content = rootLayout.getChildAt(0);
//        if (content instanceof ViewGroup) {
//            ViewGroup vg = (ViewGroup) content;
//            for (int i = 0; i < vg.getChildCount(); i++) {
//                View child = vg.getChildAt(i);
//                child.setAlpha(0f);
//                child.animate().alpha(1f).setDuration(500).setStartDelay(i * 100).start(); // Staggered fade-in
//            }
//        }
//
//
//        // Populate spinner
//        String[] profilePicValues = {"pfp_cy", "pfp_duck", "pfp_gojo", "pfp_mike", "pfp_mitra", "pfp_walter"};
//        String[] profilePicLabels = {
//                "Cy Cardinal, the OG",
//                "Cutesy lil Duck",
//                "Satoru Gojo in the flesh",
//                "Mike Wazowski: Two eyes edition",
//                "Our Beloved Mitra",
//                "Star Wars Walter Doggo"
//        };
//        // Adapter uses labels
//        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, profilePicLabels);
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//   //     pfpSpinner.setAdapter(adapter);
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//     //   pfpSpinner.setAdapter(adapter);
//
//        // Set preview and selection
//        pfpPreview.setImageResource(getResources().getIdentifier(selectedPfp, "drawable", getPackageName()));
//        //pfpSpinner.setSelection(adapter.getPosition(selectedPfp));
//        int selectedIndex = 0;
//        for (int i = 0; i < profilePicValues.length; i++) {
//            if (profilePicValues[i].equals(selectedPfp)) {
//                selectedIndex = i;
//                break;
//            }
//        }
//   //     pfpSpinner.setSelection(selectedIndex);
//
//
//        // Spinner selection changes
//
//     //   pfpSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
//                selectedPfp = profilePicValues[position];
//                int resId = getResources().getIdentifier(selectedPfp, "drawable", getPackageName());
//                pfpPreview.setImageResource(resId);
//
//                // Add scale animation on selection
//                pfpPreview.setScaleX(0.9f);
//                pfpPreview.setScaleY(0.9f);
//                pfpPreview.animate().scaleX(1f).scaleY(1f).setDuration(300).start();
//            }
//
//            @Override
//            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
//        });
//
////        pfpSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
////            @Override
////            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
////                selectedPfp = profilePicValues[position];
////                int resId = getResources().getIdentifier(selectedPfp, "drawable", getPackageName());
////                pfpPreview.setImageResource(resId);
////            }
////
////            @Override
////            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
////        });
//
//        // Prefill form
//        usernameEdit.setText(sharedPreferences.getString("USERNAME", ""));
//        emailEdit.setText(sharedPreferences.getString("EMAIL", ""));
//        passwordEdit.setText(sharedPreferences.getString("PASSWORD", ""));
//
//        saveButton.setOnClickListener(v -> saveChanges());
//        backButton.setOnClickListener(v -> finish());
//    }
//
//    private void saveChanges() {
//        String updatedUsername = usernameEdit.getText().toString();
//        String updatedEmail = emailEdit.getText().toString();
//        String updatedPassword = passwordEdit.getText().toString();
//
//        JSONObject jsonBody = new JSONObject();
//        try {
//            jsonBody.put("username", updatedUsername);
//            jsonBody.put("email", updatedEmail);
//            jsonBody.put("password", updatedPassword);
//            jsonBody.put("profileImage", selectedPfp);
//
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
//
//        String putUrl = USERS_URL + "/" + userId;
//
//        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
//                response -> {
//                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
//
//                    // Update local storage
//                    sharedPreferences.edit()
//                            .putString("USERNAME", updatedUsername)
//                            .putString("EMAIL", updatedEmail)
//                            .putString("PASSWORD", updatedPassword)
//                            .putString("PROFILE_IMAGE", selectedPfp)
//                            .putBoolean("NEEDS_REFRESH", true)
//                            .apply();
//
//                },
//                error -> {
//                    Log.e("PROFILE_ERROR", error.toString());
//                    Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
//                });
//
//        RequestQueue queue = Volley.newRequestQueue(this);
//        queue.add(request);
//    }
//}
//
