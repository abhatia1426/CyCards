package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

public class LoginScreen extends AppCompatActivity {

    private Button loginButton;
    private EditText usernameEntered, passwordEntered;

    // private String GET_LOGIN = "https://76b398be-6868-4016-a292-be599b488f05.mock.pstmn.io/users";

    private static final String GET_LOGIN = "http://coms-3090-044.class.las.iastate.edu:8080/api/users"; // Update this with the correct API


    private static final String Login_Url = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_login);

        // Initialize UI elements
        usernameEntered = findViewById(R.id.login_username_edt);
        passwordEntered = findViewById(R.id.login_password_edt);
        loginButton = findViewById(R.id.login_login_btn);

        // Set button click listener
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameEntered.getText().toString().trim();
                String password = passwordEntered.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginScreen.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                makeJsonArrayReq(username, password);
            }
        });
    }

    /**
     * Making JSON array request to check login credentials
     */
    private void makeJsonArrayReq(String enteredUsername, String enteredPassword) {
        JsonArrayRequest jsonArrayReq = new JsonArrayRequest(
                Request.Method.GET,
                GET_LOGIN,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());

                        boolean loginSuccess = false;

                        try {
                            // Loop through the JSON array
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject jsonObject = response.getJSONObject(i);

                                String username = jsonObject.getString("username");
                                String password = jsonObject.getString("password");

                                if (enteredUsername.equals(username) && enteredPassword.equals(password)) {
                                    loginSuccess = true;

                                    // Navigate to HomeScreen
                                    Intent intent = new Intent(LoginScreen.this, HomeScreen.class);
                                    intent.putExtra("USERNAME", username);
                                    startActivity(intent);
                                    finish();  // Prevent user from going back to login screen
                                    return;  // Exit function
                                }
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        // If login fails, show error message
                        if (!loginSuccess) {
                            Toast.makeText(LoginScreen.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(LoginScreen.this, "Error connecting to server", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
//                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        // Adding request to request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrayReq);
    }
}