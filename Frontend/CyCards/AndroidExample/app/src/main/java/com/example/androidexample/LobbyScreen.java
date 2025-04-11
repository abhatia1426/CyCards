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


//package com.example.androidexample;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.widget.Button;
//import android.widget.TextView;
//
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import org.java_websocket.handshake.ServerHandshake;
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class LobbyScreen extends AppCompatActivity implements WebSocketListener {
//
//    private TextView statusText, lobbyCodeText;
//    private Button startGameButton;
//    private RecyclerView playerRecyclerView;
//    private List<Player> playerList = new ArrayList<>();
//    private PlayerAdapter playerAdapter;
//    private String currentUsername;
//    private String invitationCodeFromIntent;
//
//    private static final int MAX_PLAYERS = 4;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_lobby);
//
//        currentUsername = getIntent().getStringExtra("username");
//        invitationCodeFromIntent = getIntent().getStringExtra("invitation_code");
//
//        statusText = findViewById(R.id.statusText);
//        lobbyCodeText = findViewById(R.id.lobbyCodeText);
//        startGameButton = findViewById(R.id.startGameButton);
//        playerRecyclerView = findViewById(R.id.playerRecyclerView);
//
//        if (invitationCodeFromIntent != null) {
//            lobbyCodeText.setText("Lobby Code: " + invitationCodeFromIntent);
//        }
//
//        playerAdapter = new PlayerAdapter(playerList, currentUsername, player -> {
//            try {
//                JSONObject readyMessage = new JSONObject();
//                readyMessage.put("action", "player_ready");
//                readyMessage.put("username", player.username);
//                readyMessage.put("ready", player.ready);
//                WebSocketManager_LobbyScreen.getInstance().sendMessage(readyMessage.toString());
//            } catch (Exception e) {
//                Log.e("LobbyScreen", "Ready message error: " + e.getMessage());
//            }
//        });
//
//        playerRecyclerView.setLayoutManager(new LinearLayoutManager(this));
//        playerRecyclerView.setAdapter(playerAdapter);
//
//        WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(this);
//
//        startGameButton.setOnClickListener(v -> {
//            try {
//                JSONObject startMsg = new JSONObject();
//                startMsg.put("action", "start_game");
//                startMsg.put("username", currentUsername);
//                WebSocketManager_LobbyScreen.getInstance().sendMessage(startMsg.toString());
//
//                Intent intent = new Intent(LobbyScreen.this, GameScreen.class);
//                startActivity(intent);
//                finish();
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        });
//    }
//
//    @Override
//    public void onWebSocketMessage(String message) {
//        runOnUiThread(() -> {
//            try {
//                Log.d("LOBBY_RAW_MESSAGE", message);
//
//                JSONObject json = new JSONObject(message);
//                String updateType = json.optString("lobby_update", "");
//                String status = json.optString("status", "WAITING");
//                String invitationCode = json.optString("invitation_code", "N/A");
//
//                statusText.setText("Status: " + status);
//                lobbyCodeText.setText("Lobby Code: " + invitationCode);
//
//                switch (status) {
//                    case "WAITING":
//                        statusText.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
//                        break;
//                    case "IN_PROGRESS":
//                        statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
//                        break;
//                    case "COMPLETED":
//                        statusText.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
//                        break;
//                }
//
//                if (updateType.equals("player_joined") || updateType.equals("player_left")
//                        || updateType.equals("player_ready") || updateType.equals("player_ready_toggled")
//                        || updateType.equals("game_started")) {
//
//                    JSONArray playersArray = json.getJSONArray("players");
//                    playerList.clear();
//
//                    int readyCount = 0;
//                    for (int i = 0; i < playersArray.length(); i++) {
//                        JSONObject p = playersArray.getJSONObject(i);
//                        Player player = new Player(
//                                p.getString("username"),
//                                p.getBoolean("ready"),
//                                p.getBoolean("is_host")
//                        );
//                        if (player.ready) readyCount++;
//                        playerList.add(player);
//                    }
//
//                    playerAdapter.notifyDataSetChanged();
//                    startGameButton.setEnabled(playerList.size() == MAX_PLAYERS && readyCount == MAX_PLAYERS);
//                }
//
//            } catch (Exception e) {
//                Log.e("LobbyScreen", "Error parsing: " + e.getMessage());
//            }
//        });
//    }
//
//    @Override protected void onDestroy() {
//        WebSocketManager_LobbyScreen.getInstance().removeWebSocketListener();
//        super.onDestroy();
//    }
//
//    @Override public void onWebSocketOpen(ServerHandshake handshakedata) {}
//    @Override public void onWebSocketClose(int code, String reason, boolean remote) {}
//    @Override public void onWebSocketError(Exception ex) {
//        Log.e("LobbyScreen", "WebSocket error", ex);
//    }
//}
