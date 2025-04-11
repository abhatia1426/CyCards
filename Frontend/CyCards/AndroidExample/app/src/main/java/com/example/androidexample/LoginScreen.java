package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.VolleyError;
import com.android.volley.AuthFailureError;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy; // Import CookiePolicy
import java.util.HashMap;
import java.util.Map;

public class LoginScreen extends AppCompatActivity {

    private Button loginButton;
    private EditText usernameEntered, passwordEntered;

    private static final String LOGIN_URL = "http://10.0.2.2:3001/users/";


   //   private static final String LOGIN_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/login";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_login);

        // --- Add Cookie Handling Setup ---
        if (CookieHandler.getDefault() == null) {
            CookieManager cookieManager = new CookieManager();
            cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ORIGINAL_SERVER);
            CookieHandler.setDefault(cookieManager);
            Log.d("LoginScreen", "Default CookieHandler set.");
        }
        // --- End Cookie Handling Setup ---

        usernameEntered = findViewById(R.id.login_username_edt);
        passwordEntered = findViewById(R.id.login_password_edt);
        loginButton = findViewById(R.id.login_login_btn);

        loginButton.setOnClickListener(v -> {
            String username = usernameEntered.getText().toString().trim();
            String password = passwordEntered.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginScreen.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                return;
            }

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
                        Log.d("Login", "Success: " + response.toString());

                        // Check if cookies are being stored (optional debug)
                        CookieManager manager = (CookieManager) CookieHandler.getDefault();
                        if (manager != null) {
                            Log.d("Cookies", "Stored cookies after login: " + manager.getCookieStore().getCookies());
                        } else {
                            Log.d("Cookies", "CookieManager is null after login.");
                        }


                        Intent intent = new Intent(LoginScreen.this, HomeScreen.class); // Assuming HomeScreen exists
                        intent.putExtra("USERNAME", username); // Pass username if needed
                        startActivity(intent);
                        finish();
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
                    // Cookies should be added automatically by CookieHandler now
                    return headers;
                }

              //   Optional: Override getResponseHeaders to log Set-Cookie if needed for debug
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
