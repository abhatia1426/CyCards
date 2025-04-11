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

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import android.content.Intent;


public class LobbyScreen extends AppCompatActivity {

    private String invitationCode;
    private TextView invitationCodeText;

    private WebSocketListener lobbyWebSocketListener;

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

        startGameButton.setEnabled(false); // 🔒 Disable start button initially
        startGameButton.setEnabled(false); // Disabled by default
        startGameButton.setOnClickListener(v -> {
            if (playerNames.size() == 4) {
                Intent intent = new Intent(LobbyScreen.this, GameScreen.class);
                intent.putExtra("LOBBY_ID", lobbyId);
                intent.putExtra("PLAYER_NAME", playerName);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Need 4 players to start the game", Toast.LENGTH_SHORT).show();
            }
        });

        invitationCode = getIntent().getStringExtra("invitation_code");
        invitationCodeText = findViewById(R.id.invitation_code_text);
        invitationCodeText.setText("Code: " + invitationCode);

        playersAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, playerNames);
        playersListView.setAdapter(playersAdapter);

        lobbyId = getIntent().getIntExtra("LOBBY_ID", -1);
        playerName = getIntent().getStringExtra("PLAYER_NAME");

        lobbyIdText.setText("Lobby #" + lobbyId);

        fetchPlayers();

        leaveButton.setOnClickListener(v -> leaveLobby());

        startGameButton.setOnClickListener(v -> {
            if (playerNames.size() < 4) {
                Toast.makeText(this, "Need 4 players to start the game!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Game starting... (Not implemented yet)", Toast.LENGTH_SHORT).show();
                // TODO: Start game logic here
            }
        });

        // WebSocket listener
        lobbyWebSocketListener = new WebSocketListener() {
            @Override
            public void onWebSocketOpen(ServerHandshake handshakedata) {
                Log.i("LobbyWebSocket", "Connected to server");

                try {
                    JSONObject req = new JSONObject();
                    req.put("action", "subscribe_lobby");
                    req.put("lobbyId", lobbyId);
                    WebSocketManager_LobbyScreen.getInstance().sendMessage(req.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onWebSocketMessage(String message) {
                Log.d("LobbyWebSocket", "Received: " + message);
                try {
                    JSONObject obj = new JSONObject(message);
                    String type = obj.optString("type");

                    if (type.equals("LOBBY_UPDATE") && obj.getInt("lobbyId") == lobbyId) {
                        JSONArray players = obj.getJSONArray("players");
                        playerNames.clear();
                        for (int i = 0; i < players.length(); i++) {
                            playerNames.add(players.getString(i));
                        }

                        runOnUiThread(() -> {
                            playersAdapter.notifyDataSetChanged();

                            // 🔁 Always update the Start Game button state with latest player count
                            startGameButton.setEnabled(playerNames.size() == 4);

                            // ✅ Re-bind button with fresh player count check
                            startGameButton.setOnClickListener(v -> {
                                if (playerNames.size() == 4) {
                                    Intent intent = new Intent(LobbyScreen.this, GameScreen.class);
                                    intent.putExtra("LOBBY_ID", lobbyId);
                                    intent.putExtra("PLAYER_NAME", playerName);
                                    startActivity(intent);
                                } else {
                                    Toast.makeText(LobbyScreen.this, "Need 4 players to start the game!", Toast.LENGTH_SHORT).show();
                                }
                            });
                        });

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onWebSocketClose(int code, String reason, boolean remote) {
                Log.i("LobbyWebSocket", "Closed: " + reason);
            }

            @Override
            public void onWebSocketError(Exception ex) {
                Log.e("LobbyWebSocket", "Error: " + ex.getMessage());
            }
        };

        WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(lobbyWebSocketListener);
        WebSocketManager_LobbyScreen.getInstance().connectWebSocket("ws://10.0.2.2:3001/lobby-updates");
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
                    startGameButton.setEnabled(playerNames.size() == 4);
                },
                error -> Log.e("LobbyScreen", "Error fetching players: " + error.toString())
        );
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void leaveLobby() {
        StringRequest request = new StringRequest(Request.Method.POST, LEAVE_LOBBY_URL,
                response -> {
                    Toast.makeText(this, "Left lobby", Toast.LENGTH_SHORT).show();

                    playerNames.clear();
                    playersAdapter.notifyDataSetChanged();
                    WebSocketManager_LobbyScreen.getInstance().disconnectWebSocket();
                    WebSocketManager_LobbyScreen.getInstance().removeWebSocketListener();
                    finish();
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager_LobbyScreen.getInstance().disconnectWebSocket();
        WebSocketManager_LobbyScreen.getInstance().removeWebSocketListener();
    }
}
