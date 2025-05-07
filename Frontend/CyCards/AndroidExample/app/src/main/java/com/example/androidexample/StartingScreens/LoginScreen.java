package com.example.androidexample.StartingScreens;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.Home.HomeScreen;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginScreen extends AppCompatActivity {

    private Button loginButton, backButton;
    private EditText usernameEntered, passwordEntered;

    //---------------------- LINKS  ----------------------//

//     //LINKS TO USE ON MAIN //
    private static final String LOGIN_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/login";

    // LINKS FOR TESTING //
    //private final String LOGIN_URL = "http://10.0.2.2:8080/api/users/login";

    //---------------------- LINKS  ----------------------//


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_login);

        // Initialize views
        usernameEntered = findViewById(R.id.login_username_edt);
        passwordEntered = findViewById(R.id.login_password_edt);
        loginButton = findViewById(R.id.login_login_btn);

        backButton = findViewById(R.id.back_to_welcome_btn);
        backButton.setOnClickListener(v -> {
            finish(); // Optional: so user can’t return with back press
        });

        // Initially disable the login button and set default color
        loginButton.setEnabled(false);
        loginButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#233d30"))); // dark green
        loginButton.setTextColor(Color.parseColor("#89b3a0")); // makes text unreadable initially

        TextWatcher inputWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Do nothing here — wait until afterTextChanged to evaluate input
            }

            @Override
            public void afterTextChanged(Editable s) {
                String username = usernameEntered.getText().toString().trim();
                String password = passwordEntered.getText().toString().trim();
                boolean enable = !username.isEmpty() && !password.isEmpty();

                if (enable && !loginButton.isEnabled()) {
                    // Enable and style the button
                    loginButton.setEnabled(true);
                    loginButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#89b3a0"))); // bright yellow
                    loginButton.setTextColor(Color.parseColor("#233d30")); // dark green text
                } else if (!enable && loginButton.isEnabled()) {
                    // Disable and revert style
                    loginButton.setEnabled(false);
                    loginButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#233d30"))); // dark green background
                    loginButton.setTextColor(Color.parseColor("#89b3a0")); //
                }
            }

        };

        usernameEntered.addTextChangedListener(inputWatcher);
        passwordEntered.addTextChangedListener(inputWatcher);

        loginButton.setOnClickListener(v -> {
            String username = usernameEntered.getText().toString().trim();
            String password = passwordEntered.getText().toString().trim();
            loginUser(username, password);
        });
    }

    private void loginUser(String username, String password) {
        try {
            JSONObject body = new JSONObject();
            body.put("username", username);
            body.put("password", password);

            JsonObjectRequest loginRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    LOGIN_URL,
                    body,
                    response -> {
                        Log.d("Login", "Response: " + response.toString());
                        try {
                            // Optional: extract more fields from the response
                            String user = response.getString("username");
                            String email = response.getString("email");
                            int userId = response.getInt("userId");
                            String profileImage = response.optString("profileImage", "pfp_cy");  // fallback if null


                            String badgeName = response.isNull("badgeName") ? null : response.optString("badgeName", null);
                            int badgeNumber = response.optInt("badgeNumber", 0);

                            String badgeDrawable = (badgeName == null || badgeName.equalsIgnoreCase("null") || badgeName.trim().isEmpty())
                                    ? "background_badges" : "badge_" + badgeNumber;



                            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                            Log.d("EditProfile", "Updating userId = " + userId);

                            String customBadgeName = response.optString("customBadgeName", "ISU");


                            int gamesWon = response.optInt("gamesWon", 0);

                            sharedPreferences.edit()
                                    .putInt("USER_ID", userId)
                                    .putString("USERNAME", user)
                                    .putString("EMAIL", email)
                                    .putString("PASSWORD", password)
                                    .putString("PROFILE_IMAGE", profileImage)
                                    .putInt("gamesWon", gamesWon)
                                    .putString("CURRENT_BADGE_NAME", badgeName != null ? badgeName : "none")
                                    .putString("CURRENT_BADGE_IMAGE", badgeDrawable)
                                    .putString("CUSTOM_BADGE_NAME", customBadgeName)
                                    .apply();

                            // go to home screen
                            Intent intent = new Intent(LoginScreen.this, HomeScreen.class);
                            intent.putExtra("USERNAME", user);
                            intent.putExtra("EMAIL", email);
                            startActivity(intent);
                            finish();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.d("Login test", "Raw JSON: " + response.toString());

                            Toast.makeText(LoginScreen.this, "Error parsing user data.", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        Log.e("Login", "Login failed: " + error.toString());
                        if (error.networkResponse != null) {
                            Log.e("Login", "Status Code: " + error.networkResponse.statusCode);
                            Log.e("Login", "Response Data: " + new String(error.networkResponse.data));
                        }
                        Toast.makeText(LoginScreen.this, "Login failed. Check credentials or server connection.", Toast.LENGTH_LONG).show();
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    HashMap<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }

                @Override
                protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                    Log.d("LoginResponseHeaders", "Headers: " + response.headers);
                    return super.parseNetworkResponse(response);
                }
            };

            VolleySingleton.getInstance(this).addToRequestQueue(loginRequest);

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(LoginScreen.this, "Error creating login request.", Toast.LENGTH_SHORT).show();
        }
    }

}