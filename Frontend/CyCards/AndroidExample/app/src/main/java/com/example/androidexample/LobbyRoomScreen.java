package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class LobbyRoomScreen extends AppCompatActivity {

    private TextView lobbyCodeText, lobbyIdText, activeStatusText;
    private ListView usersListView;
    private Button refreshButton, startButton, readyButton;
    private String lobbyCode, username;
    private int lobbyId;
    private final String GET_LOBBY = "http://localhost:3002/lobby";

    private ArrayAdapter<String> adapter;
    private ArrayList<String> userList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_lobby_room);

        // UI elements
        lobbyCodeText = findViewById(R.id.lobby_room_code_text);
        lobbyIdText = findViewById(R.id.lobby_room_id_text);
        activeStatusText = findViewById(R.id.lobby_room_active_text);
        usersListView = findViewById(R.id.users_listview);
        refreshButton = findViewById(R.id.refresh_btn);
        startButton = findViewById(R.id.start_game_btn);
        readyButton = findViewById(R.id.ready_btn);

        // Get data from Intent
        Intent intent = getIntent();
        lobbyCode = intent.getStringExtra("LOBBY_CODE");
        username = intent.getStringExtra("USERNAME");
        lobbyId = intent.getIntExtra("LOBBY_ID", -1); // Optional, default -1

        // Adapter
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, userList);
        usersListView.setAdapter(adapter);

        // Initial fetch
        fetchLobbyDetails();

        // Refresh
        refreshButton.setOnClickListener(v -> fetchLobbyDetails());

        // Start Game
        startButton.setOnClickListener(v -> {
            Toast.makeText(this, "Game Started! (Implement Logic)", Toast.LENGTH_SHORT).show();
            // Navigate to game screen here
        });

        // Ready Button
        readyButton.setOnClickListener(v -> setUserReady());
    }

    /**
     * ✅ Fetch lobby details & update UI
     */
    private void fetchLobbyDetails() {
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                GET_LOBBY,
                null,
                response -> {
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject lobby = response.getJSONObject(i);
                            String code = lobby.getString("code");

                            if (code.equalsIgnoreCase(lobbyCode)) {
                                int id = lobby.getInt("id");
                                String active = lobby.getString("active");
                                JSONArray usersArray = lobby.getJSONArray("users");

                                // Set text
                                lobbyCodeText.setText("Lobby Code: " + code);
                                lobbyIdText.setText("Lobby ID: " + id);
                                activeStatusText.setText("Active: " + active);

                                userList.clear();
                                boolean allReady = true;

                                for (int j = 0; j < usersArray.length(); j++) {
                                    JSONObject userObj = usersArray.getJSONObject(j);
                                    String user = userObj.getString("username");
                                    boolean ready = userObj.getBoolean("ready");

                                    String display = user + " - " + (ready ? "✅ Ready" : "❌ Not Ready");
                                    userList.add(display);

                                    if (!ready) {
                                        allReady = false;
                                    }
                                }

                                adapter.notifyDataSetChanged();

                                // Enable Start button only if creator and everyone is ready
                                if (username.equals(usersArray.getJSONObject(0).getString("username")) && allReady) {
                                    startButton.setEnabled(true);
                                } else {
                                    startButton.setEnabled(false);
                                }

                                return;
                            }
                        }
                        Toast.makeText(this, "Lobby not found!", Toast.LENGTH_SHORT).show();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    Log.e("LOBBY_ROOM", "Error fetching lobby: " + error.toString());
                    Toast.makeText(this, "Error loading lobby", Toast.LENGTH_SHORT).show();
                }
        );

        queue.add(request);
    }

    /**
     * ✅ Mark this user as ready
     */
    private void setUserReady() {
        String url = "http://10.0.2.2:3002/lobby/" + lobbyId + "/user/" + username + "/ready";

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject readyBody = new JSONObject();
        try {
            readyBody.put("ready", true);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                readyBody,
                response -> {
                    Toast.makeText(this, "You are Ready!", Toast.LENGTH_SHORT).show();
                    fetchLobbyDetails(); // Refresh lobby info
                },
                error -> {
                    Toast.makeText(this, "Error setting ready status!", Toast.LENGTH_SHORT).show();
                    Log.e("READY_ERROR", "Error: " + error.toString());
                }
        );

        queue.add(request);
    }
}
