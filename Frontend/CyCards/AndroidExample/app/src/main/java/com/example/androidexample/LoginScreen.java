package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.util.HashMap;
import java.util.Map;

public class LoginScreen extends AppCompatActivity {

    private Button loginButton;
    private EditText usernameEntered, passwordEntered;

    private String LOGIN_URL = "http://10.0.2.2:8080/api/users/login";
      //private String LOGIN_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/login";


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
                        Log.d("Login", "Response: " + response.toString());
                        try {
                            // Optional: extract more fields from the response
                            String user = response.getString("username");
                            String email = response.getString("email");
                            int userId = response.getInt("userId");

                            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                            sharedPreferences.edit()
                                    .putInt("USER_ID", userId)
                                    .putString("USERNAME", user)
                                    .putString("EMAIL", email)
                                    .putString("PASSWORD", password) // optional
                                    .apply();

                            // go to home screen
                            Intent intent = new Intent(LoginScreen.this, HomeScreen.class);
                            intent.putExtra("USERNAME", user);
                            intent.putExtra("EMAIL", email);
                            startActivity(intent);
                            finish();
                        } catch (JSONException e) {
                            e.printStackTrace();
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


//    private void loginUser(String username, String password) {
//        try {
//            JSONObject body = new JSONObject();
//            body.put("username", username);
//            body.put("password", password);
//
//            JsonObjectRequest loginRequest = new JsonObjectRequest(
//                    Request.Method.POST,
//                    LOGIN_URL,
//                    body,
//                    response -> {
//                        Log.d("Login", "Response: " + response.toString());
//                        try {
//                            String message = response.getString("message");
//
//                            if (message.equalsIgnoreCase("success")) {
//                                // Only proceed if message is "success"
//                                Intent intent = new Intent(LoginScreen.this, HomeScreen.class);
//                                intent.putExtra("USERNAME", username);
//                                startActivity(intent);
//                                finish();
//                            } else {
//                                // Show failure if message is not "success"
//                                Toast.makeText(LoginScreen.this, "Login failed. Please check your credentials.", Toast.LENGTH_SHORT).show();
//                            }
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            Toast.makeText(LoginScreen.this, "Error parsing server response.", Toast.LENGTH_SHORT).show();
//                        }
//                    },
//                    error -> {
//                        Log.e("Login", "Login failed: " + error.toString());
//                        if (error.networkResponse != null) {
//                            Log.e("Login", "Status Code: " + error.networkResponse.statusCode);
//                        }
//                        Toast.makeText(LoginScreen.this, "Login failed. Check server connection.", Toast.LENGTH_LONG).show();
//                    }
//            ) {
//                @Override
//                public Map<String, String> getHeaders() throws AuthFailureError {
//                    HashMap<String, String> headers = new HashMap<>();
//                    headers.put("Content-Type", "application/json");
//                    return headers;
//                }
//
//                @Override
//                protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
//                    Log.d("LoginResponseHeaders", "Headers: " + response.headers);
//                    return super.parseNetworkResponse(response);
//                }
//            };
//
//            VolleySingleton.getInstance(this).addToRequestQueue(loginRequest);
//
//        } catch (JSONException e) {
//            e.printStackTrace();
//            Toast.makeText(LoginScreen.this, "Error creating login request.", Toast.LENGTH_SHORT).show();
//        }
//    }
}


//package com.example.androidexample;
//
//import androidx.appcompat.app.AppCompatActivity;
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.Toast;
//
//import com.android.volley.AuthFailureError;
//import com.android.volley.Request;
//import com.android.volley.Response;
//import com.android.volley.VolleyError;
//import com.android.volley.toolbox.JsonArrayRequest;
//
//import org.json.JSONArray;
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.net.CookieHandler;
//import java.net.CookieManager;
//import java.net.CookiePolicy;
//import java.util.HashMap;
//import java.util.Map;
//
//import com.android.volley.AuthFailureError;
//import com.android.volley.NetworkResponse;
//import com.android.volley.Request;
//import com.android.volley.Response;
//import com.android.volley.VolleyError;
//import com.android.volley.VolleyLog;
//import com.android.volley.toolbox.HttpHeaderParser;
//import com.android.volley.toolbox.JsonObjectRequest;
//import com.android.volley.toolbox.StringRequest;
//
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.io.UnsupportedEncodingException;
//import java.util.HashMap;
//import java.util.Map;
//
//
//
//public class LoginScreen extends AppCompatActivity {
//
//    private Button loginButton;
//    private EditText usernameEntered, passwordEntered;
//
//  //   private String LOGIN_URL = "http://10.0.2.2:3001/users";
//
//    private String LOGIN_URL = "http://10.0.2.2:8080/api/users/login";
//
//
//
//    //   private static final String GET_LOGIN = "http://coms-3090-044.class.las.iastate.edu:8080/api/users"; // Update this with the correct API
//
//
//  //  private static final String Login_Url = "";
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_login);
//
//        // --- Add Cookie Handling Setup ---
//        if (CookieHandler.getDefault() == null) {
//            CookieManager cookieManager = new CookieManager();
//            cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ORIGINAL_SERVER);
//            CookieHandler.setDefault(cookieManager);
//            Log.d("LoginScreen", "Default CookieHandler set.");
//        }
//        // --- End Cookie Handling Setup ---
//
//        usernameEntered = findViewById(R.id.login_username_edt);
//        passwordEntered = findViewById(R.id.login_password_edt);
//        loginButton = findViewById(R.id.login_login_btn);
//
//        loginButton.setOnClickListener(v -> {
//            String username = usernameEntered.getText().toString().trim();
//            String password = passwordEntered.getText().toString().trim();
//
//            if (username.isEmpty() || password.isEmpty()) {
//                Toast.makeText(LoginScreen.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            loginUser(username, password);
//        });
//    }
//
//    private void loginUser(String username, String password) {
//        try {
//            JSONObject body = new JSONObject();
//            body.put("username", username);
//            body.put("password", password);
//
//            JsonObjectRequest loginRequest = new JsonObjectRequest(
//                    Request.Method.POST,
//                    LOGIN_URL,
//                    body,
//                    response -> {
//                        Log.d("Login", "Success: " + response.toString());
//
//                        // Check if cookies are being stored (optional debug)
//                        CookieManager manager = (CookieManager) CookieHandler.getDefault();
//                        if (manager != null) {
//                            Log.d("Cookies", "Stored cookies after login: " + manager.getCookieStore().getCookies());
//                        } else {
//                            Log.d("Cookies", "CookieManager is null after login.");
//                        }
//
//
//                        Intent intent = new Intent(LoginScreen.this, HomeScreen.class); // Assuming HomeScreen exists
//                        intent.putExtra("USERNAME", username); // Pass username if needed
//                        startActivity(intent);
//                        finish();
//                    },
//                    error -> {
//                        Log.e("Login", "Login failed: " + error.toString());
//                        if (error.networkResponse != null) {
//                            Log.e("Login", "Status Code: " + error.networkResponse.statusCode);
//                            Log.e("Login", "Response Data: " + new String(error.networkResponse.data));
//                        }
//                        Toast.makeText(LoginScreen.this, "Login failed. Check credentials or server connection.", Toast.LENGTH_LONG).show();
//                    }
//            ) {
//                @Override
//                public Map<String, String> getHeaders() throws AuthFailureError {
//                    HashMap<String, String> headers = new HashMap<>();
//                    headers.put("Content-Type", "application/json");
//                    // Cookies should be added automatically by CookieHandler now
//                    return headers;
//                }
//
//                //   Optional: Override getResponseHeaders to log Set-Cookie if needed for debug
//                @Override
//                protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
//                    Log.d("LoginResponseHeaders", "Headers: " + response.headers);
//                    return super.parseNetworkResponse(response);
//                }
//            };
//
//            VolleySingleton.getInstance(this).addToRequestQueue(loginRequest);
//
//        } catch (JSONException e) {
//            e.printStackTrace();
//            Toast.makeText(LoginScreen.this, "Error creating login request.", Toast.LENGTH_SHORT).show();
//        }
//    }
//
//
//
///*    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_login);
//
//        // Initialize UI elements
//        usernameEntered = findViewById(R.id.login_username_edt);
//        passwordEntered = findViewById(R.id.login_password_edt);
//        loginButton = findViewById(R.id.login_login_btn);
//
//        // Set button click listener
//        loginButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                String username = usernameEntered.getText().toString().trim();
//                String password = passwordEntered.getText().toString().trim();
//
//                if (username.isEmpty() || password.isEmpty()) {
//                    Toast.makeText(LoginScreen.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
//                    return;
//                }
//
//                makeJsonArrayReq(username, password);
//            }
//        });
//    }
//
//    *//**
//     * Making JSON array request to check login credentials
//     *//*
//    private void makeJsonArrayReq(String enteredUsername, String enteredPassword) {
//        JsonArrayRequest jsonArrayReq = new JsonArrayRequest(
//                Request.Method.GET,
//                GET_LOGIN,
//                null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        Log.d("Volley Response", response.toString());
//
//                        boolean loginSuccess = false;
//
//                        try {
//                            // Loop through the JSON array
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject jsonObject = response.getJSONObject(i);
//
//                                String username = jsonObject.getString("username");
//                                String password = jsonObject.getString("password");
//
//                                if (enteredUsername.equals(username) && enteredPassword.equals(password)) {
//                                    loginSuccess = true;
//
//                                    // Navigate to HomeScreen
//                                    Intent intent = new Intent(LoginScreen.this, HomeScreen.class);
//                                    intent.putExtra("USERNAME", username);
//                                    startActivity(intent);
//                                    finish();  // Prevent user from going back to login screen
//                                    return;  // Exit function
//                                }
//                            }
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//
//                        // If login fails, show error message
//                        if (!loginSuccess) {
//                            Toast.makeText(LoginScreen.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("Volley Error", error.toString());
//                        Toast.makeText(LoginScreen.this, "Error connecting to server", Toast.LENGTH_SHORT).show();
//                    }
//                }
//        ) {
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                HashMap<String, String> headers = new HashMap<>();
////                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
////                headers.put("Content-Type", "application/json");
//                return headers;
//            }
//        };
//
//        // Adding request to request queue
//        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrayReq);
//    }
//    */
//
//}