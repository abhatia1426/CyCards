package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import android.content.SharedPreferences;  // Import SharedPreferences


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class LobbyScreen extends AppCompatActivity {

    private Button createLobbyButton, joinLobbyButton;
    private EditText lobbyCodeInput;
    private TextView lobbyCodeText;
    private SharedPreferences sharedPreferences; // Store username persistently

    private String GET_LOBBY = "https://f4d8bf00-b472-49fe-a0fa-ef836bc49470.mock.pstmn.io/post_lobby";
    private String POST_LOBBY = "https://f4d8bf00-b472-49fe-a0fa-ef836bc49470.mock.pstmn.io/post_lobby";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_lobby);

        createLobbyButton = findViewById(R.id.create_lobby_btn);
        joinLobbyButton = findViewById(R.id.join_lobby_btn);
        lobbyCodeInput = findViewById(R.id.lobby_code_input);
        lobbyCodeText = findViewById(R.id.lobby_code_text);

        // Retrieve username from SharedPreferences (same way as HomeScreen)
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String username = sharedPreferences.getString("USERNAME", "Guest");

        // Handle Create Lobby Button
        createLobbyButton.setOnClickListener(v -> createLobby(username));

        // Handle Join Lobby Button
        joinLobbyButton.setOnClickListener(v -> joinLobby(username));
    }

    // Generate a random 4-letter code
    private String generateLobbyCode() {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random random = new Random();
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 4; i++) {
            code.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }

        return code.toString();
    }

    /**
     * Function to Create a New Lobby
     */
    private void createLobby(String username) {
        String generatedCode = generateLobbyCode();

        // Create JSON object for the new lobby
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("id", 0); // ID is set by the server
            jsonBody.put("code", generatedCode);

            // Add the user creating the lobby
            JSONArray usersArray = new JSONArray();
            usersArray.put(username);
            jsonBody.put("users", usersArray);

            jsonBody.put("active", true);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Log request
        Log.d("POST_REQUEST", "URL: " + POST_LOBBY);
        Log.d("POST_REQUEST", "Body: " + jsonBody.toString());

        // Send POST request
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, POST_LOBBY, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("POST_RESPONSE", "Lobby Created Successfully: " + response.toString());

                        try {
                            String lobbyCode = response.getString("code");

                            // Update UI
                            lobbyCodeText.setText("Your Lobby Code: " + lobbyCode);
                            Toast.makeText(LobbyScreen.this, "Lobby Created! Code: " + lobbyCode, Toast.LENGTH_SHORT).show();

                            // Navigate to Lobby Room
                            Intent intent = new Intent(LobbyScreen.this, LobbyRoomScreen.class);
                            intent.putExtra("LOBBY_CODE", lobbyCode);
                            intent.putExtra("USERNAME", username); // Pass username
                            startActivity(intent);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.e("POST_RESPONSE", "Error parsing JSON: " + e.getMessage());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            String responseData = new String(error.networkResponse.data);
                            Log.e("POST_ERROR", "HTTP Status Code: " + statusCode);
                            Log.e("POST_ERROR", "Response Data: " + responseData);
                        } else {
                            Log.e("POST_ERROR", "No network response");
                        }

                        Toast.makeText(LobbyScreen.this, "Error creating lobby!", Toast.LENGTH_SHORT).show();
                    }
                });

        queue.add(request);
    }


    private void updateLobbyUsers(int lobbyId, JSONObject updatedLobby, String username) {
        String updateUrl = POST_LOBBY + "/" + lobbyId;

        // Log request
        Log.d("PUT_REQUEST", "URL: " + updateUrl);
        Log.d("PUT_REQUEST", "Body: " + updatedLobby.toString());

        JsonObjectRequest putRequest = new JsonObjectRequest(Request.Method.PUT, updateUrl, updatedLobby,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("PUT_RESPONSE", "Lobby Updated Successfully: " + response.toString());

                        Toast.makeText(LobbyScreen.this, username + " joined the lobby!", Toast.LENGTH_SHORT).show();

                        // Navigate to Lobby Room
                        Intent intent = new Intent(LobbyScreen.this, LobbyRoomScreen.class);
                        intent.putExtra("LOBBY_CODE", updatedLobby.optString("code"));
                        intent.putExtra("USERNAME", username);
                        startActivity(intent);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("PUT_ERROR", "Failed to update lobby: " + error.toString());
                        Toast.makeText(LobbyScreen.this, "Error joining lobby!", Toast.LENGTH_SHORT).show();
                    }
                });

        // Add request to queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(putRequest);
    }







    /**
     * Function to Join a Lobby
     */
    private void joinLobby(String username) {
        String enteredCode = lobbyCodeInput.getText().toString().trim().toUpperCase();

        if (enteredCode.length() != 4) {
            Toast.makeText(this, "Enter a valid 4-letter lobby code!", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonArrayRequest jsonArrayReq = new JsonArrayRequest(Request.Method.GET, GET_LOBBY, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        boolean lobbyFound = false;

                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject lobby = response.getJSONObject(i);
                                String lobbyCode = lobby.getString("code");
                                boolean isActive = lobby.getBoolean("active");

                                if (enteredCode.equals(lobbyCode) && isActive) {
                                    lobbyFound = true;

                                    // Get existing users and add new user
                                    JSONArray usersArray = lobby.getJSONArray("users");
                                    usersArray.put(username);

                                    // Prepare updated lobby JSON
                                    JSONObject updatedLobby = new JSONObject();
                                    updatedLobby.put("id", lobby.getInt("id"));
                                    updatedLobby.put("code", enteredCode);
                                    updatedLobby.put("users", usersArray);
                                    updatedLobby.put("active", true);

                                    // Send PUT request to update lobby
                                    updateLobbyUsers(lobby.getInt("id"), updatedLobby, username);
                                    return;
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        if (!lobbyFound) {
                            Toast.makeText(LobbyScreen.this, "Lobby not found or inactive!", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(LobbyScreen.this, "Error connecting to server", Toast.LENGTH_SHORT).show();
                        Log.e("Volley Error", error.toString());
                    }
                });

        // Add request to queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrayReq);
    }
}