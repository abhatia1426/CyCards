package com.example.androidexample.StartingScreens;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.Home.HomeScreen;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;



public class SignupScreen extends AppCompatActivity {

    private EditText emailEditText;
    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private EditText confirmEditText;   // define confirm edittext variable
    private Button signupButton, backButton;
    private String email;
    private String username;
    private String password;

    //---------------------- LINKS  ----------------------//

//     //LINKS TO USE ON MAIN //
//     private static final String SIGNUP_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/register"";

    // LINKS FOR TESTING //
    //private static final String SIGNUP_URL = "http://10.0.2.2:8080/api/users/register";

    private static final String SIGNUP_URL = "https://31830d77-a633-4131-b0d4-a37f707edc94.mock.pstmn.io/Signup";

    //---------------------- LINKS  ----------------------//




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_signup);

        /* initialize UI elements */
        emailEditText = findViewById(R.id.signup_email_edt);
        usernameEditText = findViewById(R.id.signup_username_edt);  // link to username edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.signup_password_edt);  // link to password edtext in the Signup activity XML
        confirmEditText = findViewById(R.id.signup_confirm_edt);    // link to confirm edtext in the Signup activity XML
        signupButton = findViewById(R.id.signup_signup_btn);  // link to signup button in the Signup activity XML


        backButton = findViewById(R.id.back_to_welcome_btn);
        backButton.setOnClickListener(v -> {
            finish(); // Optional: so user can’t return with back press
        });

        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* grab strings from user inputs */
                email = emailEditText.getText().toString();
                username = usernameEditText.getText().toString();
                password = passwordEditText.getText().toString();
                String confirm = confirmEditText.getText().toString();

                if (password.equals(confirm)){
                    Toast.makeText(getApplicationContext(), "Signing up", Toast.LENGTH_LONG).show();
                    try{
                        JSONObject newUser = new JSONObject();
                        newUser.put("email", email);
                        newUser.put("username", username);
                        newUser.put("password", password);
                        makePostRequest(newUser);
                    }
                    catch(JSONException e) {
                        e.printStackTrace();
                    }
                }
                else {
                    Toast.makeText(getApplicationContext(), "Password doesn't match", Toast.LENGTH_LONG).show();
                }
            }
        });


        signupButton.setEnabled(false);
        signupButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#233d30")));
        signupButton.setTextColor(Color.parseColor("#89b3a0"));

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String email = emailEditText.getText().toString().trim();
                String username = usernameEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();
                String confirm = confirmEditText.getText().toString().trim();

                boolean enable = !email.isEmpty() && !username.isEmpty() && !password.isEmpty()
                        && password.equals(confirm);

                if (enable && !signupButton.isEnabled()) {
                    signupButton.setEnabled(true);
                    signupButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#89b3a0")));
                    signupButton.setTextColor(Color.parseColor("#233d30"));
                } else if (!enable && signupButton.isEnabled()) {
                    signupButton.setEnabled(false);
                    signupButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#233d30")));
                    signupButton.setTextColor(Color.parseColor("#89b3a0"));
                }
            }
        };

        emailEditText.addTextChangedListener(watcher);
        usernameEditText.addTextChangedListener(watcher);
        passwordEditText.addTextChangedListener(watcher);
        confirmEditText.addTextChangedListener(watcher);

    }

    private void makePostRequest(JSONObject jsonBody) {
        JsonObjectRequest newUserRequest = new JsonObjectRequest(
                Request.Method.POST,
                SIGNUP_URL,
                jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(getApplicationContext(), "Signup successful", Toast.LENGTH_LONG).show();

                        try {
                            int userId = response.getInt("userId");  // 👈 must be returned from backend
                            String returnedUsername = response.getString("username");
                            String returnedEmail = response.getString("email");

                            // 🔐 Save to SharedPreferences
                            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putInt("USER_ID", userId);
                            editor.putString("USERNAME", returnedUsername);
                            editor.putString("EMAIL", returnedEmail);
                            editor.putString("PASSWORD", password);  // already have it
                            editor.apply();

                            // 🎯 Launch HomeScreen with username
                            Intent intent = new Intent(SignupScreen.this, HomeScreen.class);
                            intent.putExtra("USERNAME", returnedUsername);
                            startActivity(intent);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(SignupScreen.this, "Signup succeeded but parsing failed.", Toast.LENGTH_LONG).show();
                        }
                    }

                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Signup error, try again", Toast.LENGTH_LONG).show();
                    }
                })
        {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<String, String>();
                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            public Map<String, String> getParams() {
                HashMap<String, String> params = new HashMap<String, String>();
                params.put("email", email);
                params.put("username", username);
                params.put("password", password);
                return params;
            }
        };
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(newUserRequest);
    }
}