package com.example.androidexample;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class AdminEditUsersScreen extends AppCompatActivity {

    private EditText usernameEdit, emailEdit, passwordEdit;
    private Button saveButton, backButton;

    private static final String URL = "http://10.0.2.2:8080/api/users";
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_edit_profile); // Reuse existing layout

        usernameEdit = findViewById(R.id.edit_profile_username);
        emailEdit = findViewById(R.id.edit_profile_email);
        passwordEdit = findViewById(R.id.edit_profile_password);
        saveButton = findViewById(R.id.edit_profile_save_btn);
        backButton = findViewById(R.id.edit_profile_back_btn);

        userId = getIntent().getIntExtra("USER_ID", -1);
        usernameEdit.setText(getIntent().getStringExtra("USERNAME"));
        emailEdit.setText(getIntent().getStringExtra("EMAIL"));
        passwordEdit.setText(getIntent().getStringExtra("PASSWORD"));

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
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String putUrl = URL + "/" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
                response -> Toast.makeText(this, "User updated!", Toast.LENGTH_SHORT).show(),
                error -> {
                    Log.e("ADMIN_EDIT_ERROR", error.toString());
                    Toast.makeText(this, "Failed to update user", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }
}



//package com.example.androidexample;
//
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.util.Log;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.Switch;
//import android.widget.Toast;
//
//import androidx.annotation.Nullable;
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.android.volley.Request;
//import com.android.volley.toolbox.JsonObjectRequest;
//import com.android.volley.toolbox.Volley;
//
//import org.json.JSONException;
//import org.json.JSONObject;
//
//public class AdminEditUsersScreen extends AppCompatActivity {
//
//    private EditText usernameEdit, emailEdit, passwordEdit;
//    private Switch activeSwitch;
//    private Button saveButton, backButton;
//    private int userId;
//
//    private SharedPreferences sharedPreferences;
//
//    private static final String URL = "http://10.0.2.2:8080/api/users";
//
//    @Override
//    protected void onCreate(@Nullable Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_admin_edit_users);
//
//        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
//
//        userId = sharedPreferences.getInt("EDIT_USER_ID", -1);
//        String username = sharedPreferences.getString("EDIT_USERNAME", "");
//        String email = sharedPreferences.getString("EDIT_EMAIL", "");
//        String password = sharedPreferences.getString("EDIT_PASSWORD", "");
//        boolean isActive = sharedPreferences.getBoolean("EDIT_ACTIVE", false);
//
//        usernameEdit = findViewById(R.id.edit_profile_username);
//        emailEdit = findViewById(R.id.edit_profile_email);
//        passwordEdit = findViewById(R.id.edit_profile_password);
//        saveButton = findViewById(R.id.edit_profile_save_btn);
//        backButton = findViewById(R.id.edit_profile_back_btn);
//        activeSwitch = findViewById(R.id.edit_user_active_switch);
//
//        usernameEdit.setText(username);
//        emailEdit.setText(email);
//        passwordEdit.setText(password);
//        activeSwitch.setChecked(isActive);
//
//        saveButton.setOnClickListener(v -> saveChanges());
//        backButton.setOnClickListener(v -> finish());
//    }
//
//    private void saveChanges() {
//        JSONObject jsonBody = new JSONObject();
//        try {
//            jsonBody.put("username", usernameEdit.getText().toString());
//            jsonBody.put("email", emailEdit.getText().toString());
//            jsonBody.put("password", passwordEdit.getText().toString());
//            jsonBody.put("active", activeSwitch.isChecked());
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
//
//        String putUrl = URL + "/" + userId;
//
//        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
//                response -> {
//                    Toast.makeText(this, "User updated!", Toast.LENGTH_SHORT).show();
//
//                    // Update edited user info in SharedPreferences (optional)
//                    sharedPreferences.edit()
//                            .putString("EDIT_USERNAME", usernameEdit.getText().toString())
//                            .putString("EDIT_EMAIL", emailEdit.getText().toString())
//                            .putString("EDIT_PASSWORD", passwordEdit.getText().toString())
//                            .putBoolean("EDIT_ACTIVE", activeSwitch.isChecked())
//                            .apply();
//
//                    finish();
//                },
//                error -> {
//                    Log.e("ADMIN_EDIT_ERROR", error.toString());
//                    Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
//                });
//
//        Volley.newRequestQueue(this).add(request);
//    }
//}
//
//
////package com.example.androidexample;
////
////
////import android.content.Intent;
////import android.content.SharedPreferences;
////import android.os.Bundle;
////import android.util.Log;
////import android.widget.Button;
////import android.widget.EditText;
////import android.widget.Switch;
////import android.widget.Toast;
////
////import androidx.annotation.Nullable;
////import androidx.appcompat.app.AppCompatActivity;
////
////import com.android.volley.Request;
////import com.android.volley.toolbox.JsonObjectRequest;
////import com.android.volley.toolbox.Volley;
////
////import org.json.JSONException;
////import org.json.JSONObject;
////
////public class AdminEditUsersScreen extends AppCompatActivity {
////
////    private EditText usernameEdit, emailEdit, passwordEdit;
////    private Switch activeSwitch;
////    private Button saveButton, backButton;
////    private int userId;
////
////    private SharedPreferences sharedPreferences;
////
////    private static final String URL = "http://10.0.2.2:8080/api/users"; // Make sure port is correct
////
////    @Override
////    protected void onCreate(@Nullable Bundle savedInstanceState) {
////        super.onCreate(savedInstanceState);
////        setContentView(R.layout.screen_admin_edit_users); // Use updated XML
////
////
////        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
////        int loggedInUserId = sharedPreferences.getInt("USER_ID", -1);
////        String loggedInUsername = sharedPreferences.getString("USERNAME", "");
////
////        usernameEdit = findViewById(R.id.edit_profile_username);
////        emailEdit = findViewById(R.id.edit_profile_email);
////        passwordEdit = findViewById(R.id.edit_profile_password);
////        saveButton = findViewById(R.id.edit_profile_save_btn);
////        backButton = findViewById(R.id.edit_profile_back_btn);
////        activeSwitch = findViewById(R.id.edit_user_active_switch); // Add this to XML
////
////        // Get user data from intent (passed from AdminScreen)
////        Intent intent = getIntent();
////        userId = intent.getIntExtra("id", -1);
////        usernameEdit.setText(intent.getStringExtra("username"));
////        emailEdit.setText(intent.getStringExtra("email"));
////        passwordEdit.setText(intent.getStringExtra("password"));
////        activeSwitch.setChecked(intent.getBooleanExtra("active", false));
////
////        saveButton.setOnClickListener(v -> saveChanges());
////        backButton.setOnClickListener(v -> finish());
////    }
////
////    private void saveChanges() {
////        JSONObject jsonBody = new JSONObject();
////        try {
////            jsonBody.put("username", usernameEdit.getText().toString());
////            jsonBody.put("email", emailEdit.getText().toString());
////            jsonBody.put("password", passwordEdit.getText().toString());
////            jsonBody.put("active", activeSwitch.isChecked());
////        } catch (JSONException e) {
////            e.printStackTrace();
////        }
////
////        String putUrl = URL + "/" + userId;
////
////        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
////                response -> {
////                    Toast.makeText(this, "User updated!", Toast.LENGTH_SHORT).show();
////                    finish();
////                },
////                error -> {
////                    Log.e("ADMIN_EDIT_ERROR", error.toString());
////                    Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
////                });
////
////        Volley.newRequestQueue(this).add(request);
////    }
////}