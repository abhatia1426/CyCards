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
import android.content.SharedPreferences;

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
    private SharedPreferences sharedPreferences;


    private String GET_LOBBY = "http://10.0.2.2:3002/lobby";
    private String POST_LOBBY = "http://10.0.2.2:3002/lobby";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_lobby);

        createLobbyButton = findViewById(R.id.create_lobby_btn);
        joinLobbyButton = findViewById(R.id.join_lobby_btn);
        lobbyCodeInput = findViewById(R.id.lobby_code_input);
        lobbyCodeText = findViewById(R.id.lobby_code_text);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String username = sharedPreferences.getString("USERNAME", "Guest");

        createLobbyButton.setOnClickListener(v -> createLobby(username));
        joinLobbyButton.setOnClickListener(v -> joinLobby(username));
    }

    // Generate a random 4-letter lobby code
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
     * ✅ **Create a New Lobby and Join It**
     */
    private void createLobby(String username) {
        String generatedCode = generateLobbyCode();

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("id", 0);
            jsonBody.put("code", generatedCode);
            JSONArray usersArray = new JSONArray();
            usersArray.put(username);
            jsonBody.put("users", usersArray);
            jsonBody.put("active", true);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, POST_LOBBY, jsonBody,
                response -> {
                    Log.d("POST_RESPONSE", "Lobby Created Successfully: " + response.toString());

                    try {
                        String lobbyCode = response.getString("code");
                        int lobbyId = response.getInt("id");

                        lobbyCodeText.setText("Your Lobby Code: " + lobbyCode);
                        Toast.makeText(LobbyScreen.this, "Lobby Created! Code: " + lobbyCode, Toast.LENGTH_SHORT).show();

                        // Navigate to Lobby Room and pass the created lobby info
                        Intent intent = new Intent(LobbyScreen.this, LobbyRoomScreen.class);
                        intent.putExtra("LOBBY_CODE", lobbyCode);
                        intent.putExtra("USERNAME", username);
                        intent.putExtra("LOBBY_ID", lobbyId);
                        startActivity(intent);
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e("POST_RESPONSE", "Error parsing JSON: " + e.getMessage());
                    }
                },
                error -> {
                    Toast.makeText(LobbyScreen.this, "Error creating lobby!", Toast.LENGTH_SHORT).show();
                    Log.e("POST_ERROR", "Request Failed: " + error.toString());
                });

        queue.add(request);
    }

    private void joinLobby(String username) {
        String enteredCode = lobbyCodeInput.getText().toString().trim().toUpperCase();

        if (enteredCode.isEmpty()) {
            Toast.makeText(this, "Please enter a lobby code", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonArrayRequest jsonArrayReq = new JsonArrayRequest(
                Request.Method.GET,
                GET_LOBBY,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("JOIN_LOBBY", "Response: " + response.toString());

                        boolean lobbyFound = false;

                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject lobby = response.getJSONObject(i);
                                String lobbyCode = lobby.getString("code");
                                String isActive = lobby.getString("active");

                                if (enteredCode.equals(lobbyCode) && isActive.equals("true")) {
                                    lobbyFound = true;

                                    int lobbyId = lobby.getInt("id");
                                    JSONArray usersArray = lobby.getJSONArray("users");

                                    // Add user if not already exists
                                    if (!userAlreadyExists(usersArray, username)) {
                                        usersArray.put(username);
                                    }

                                    JSONObject updatedLobby = new JSONObject();
                                    updatedLobby.put("id", lobbyId);
                                    updatedLobby.put("code", lobbyCode);
                                    updatedLobby.put("users", usersArray);
                                    updatedLobby.put("active", "true");

                                    updateLobbyUsers(lobbyId, updatedLobby, username);
                                    return;
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        if (!lobbyFound) {
                            Toast.makeText(LobbyScreen.this, "Lobby code does not exist or is inactive", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("JOIN_LOBBY", "Volley Error: " + error.toString());
                        Toast.makeText(LobbyScreen.this, "Error connecting to server", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                // If you need headers, add them here (optional)
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrayReq);
    }



    private void updateLobbyUsers(int lobbyId, JSONObject updatedLobby, String username) {
        if (lobbyId < 0) { // Negative ID is invalid, but 0 is valid
            Log.e("PUT_ERROR", "Invalid lobby ID: " + lobbyId);
            Toast.makeText(this, "Invalid lobby ID!", Toast.LENGTH_SHORT).show();
            return;
        }


        String updateUrl = POST_LOBBY + "/" + lobbyId;
        Log.d("PUT_REQUEST", "URL: " + updateUrl);
        Log.d("PUT_REQUEST", "Body: " + updatedLobby.toString());

        JsonObjectRequest putRequest = new JsonObjectRequest(Request.Method.PUT, updateUrl, updatedLobby,
                response -> {
                    Log.d("PUT_RESPONSE", "Lobby Updated Successfully: " + response.toString());
                    Toast.makeText(LobbyScreen.this, username + " joined the lobby!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(LobbyScreen.this, LobbyRoomScreen.class);
                    intent.putExtra("LOBBY_CODE", updatedLobby.optString("code"));
                    intent.putExtra("USERNAME", username);
                    intent.putExtra("LOBBY_ID", lobbyId); // <- Add this!
                    startActivity(intent);

                },
                error -> {
                    Log.e("PUT_ERROR", "Failed to update lobby: " + error.toString());
                    Toast.makeText(LobbyScreen.this, "Error joining lobby!", Toast.LENGTH_SHORT).show();
                });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(putRequest);
    }

    private boolean userAlreadyExists(JSONArray usersArray, String username) {
        for (int j = 0; j < usersArray.length(); j++) {
            try {
                if (usersArray.getString(j).equals(username)) {
                    return true;
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return false;
    }
}
