package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.*;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.*;

import java.util.ArrayList;
import java.util.List;



public class LobbyScreen extends AppCompatActivity {

    private TextView lobbyIdText;
    private ListView playersListView;
    private Button leaveButton;
    private Button startGameButton;

    private ArrayAdapter<String> playersAdapter;
    private List<String> playerNames = new ArrayList<>();

    private int lobbyId;
    private String playerName;

    private final String GET_PLAYERS_URL_BASE = "http://10.0.2.2:3001/lobby";
    private final String LEAVE_LOBBY_URL = "http://10.0.2.2:3001/lobby/leave";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_lobby);

        lobbyIdText = findViewById(R.id.lobby_id_text);
        playersListView = findViewById(R.id.players_list);
        leaveButton = findViewById(R.id.leave_lobby_btn);
        startGameButton = findViewById(R.id.start_game_btn);

        playersAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, playerNames);
        playersListView.setAdapter(playersAdapter);

        lobbyId = getIntent().getIntExtra("LOBBY_ID", -1);
        playerName = getIntent().getStringExtra("PLAYER_NAME");

        lobbyIdText.setText("Lobby #" + lobbyId);

        fetchPlayers();

        leaveButton.setOnClickListener(v -> leaveLobby());
        startGameButton.setOnClickListener(v -> {
            Toast.makeText(this, "Game starting... (Not implemented yet)", Toast.LENGTH_SHORT).show();
        });
    }

    private void fetchPlayers() {
        String url = GET_PLAYERS_URL_BASE + "/" + lobbyId + "/players";
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    playerNames.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            playerNames.add(response.getString(i));
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    playersAdapter.notifyDataSetChanged();
                },
                error -> Log.e("LobbyScreen", "Error fetching players: " + error.toString())
        );
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void leaveLobby() {
        StringRequest request = new StringRequest(Request.Method.POST, LEAVE_LOBBY_URL,
                response -> {
                    Toast.makeText(this, "Left lobby", Toast.LENGTH_SHORT).show();
                    finish(); // go back to JoinLobbyScreen
                },
                error -> {
                    Log.e("LeaveLobby", "Error: " + error.toString());
                    Toast.makeText(this, "Error leaving lobby", Toast.LENGTH_SHORT).show();
                }) {

            @Override
            public byte[] getBody() throws AuthFailureError {
                String jsonBody = String.format("{\"lobbyId\": %d, \"playerName\": \"%s\"}", lobbyId, playerName);
                return jsonBody.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}
