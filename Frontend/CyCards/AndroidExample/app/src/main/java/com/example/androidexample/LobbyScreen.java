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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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



        invitationCode = getIntent().getStringExtra("invitation_code");
        invitationCodeText = findViewById(R.id.invitation_code_text);
        invitationCodeText.setText("Code: " + invitationCode);

        playersAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, playerNames);
        playersListView.setAdapter(playersAdapter);

        lobbyId = getIntent().getIntExtra("LOBBY_ID", -1);
        playerName = getIntent().getStringExtra("PLAYER_NAME");

        lobbyIdText.setText("Lobby #" + lobbyId);

        // fetchPlayers();

        leaveButton.setOnClickListener(v -> leaveLobby());

        startGameButton.setEnabled(false); // disable initially

        startGameButton.setOnClickListener(v -> {
            if (playerNames.size() == 4) {
                try {
                    JSONObject startMsg = new JSONObject();
                    startMsg.put("action", "start_game");
                    startMsg.put("lobbyId", lobbyId);
                    WebSocketManager_LobbyScreen.getInstance().sendMessage(startMsg.toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                Toast.makeText(this, "Need 4 players to start the game!", Toast.LENGTH_SHORT).show();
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
                        fetchPlayers();
                        JSONArray players = obj.getJSONArray("players");
                        Set<String> uniquePlayers = new LinkedHashSet<>();
                        for (int i = 0; i < players.length(); i++) {
                            uniquePlayers.add(players.getString(i));
                        }

                        playerNames.clear();
                        playerNames.addAll(uniquePlayers);


                        runOnUiThread(() -> {
                            playersAdapter.notifyDataSetChanged();
                            startGameButton.setEnabled(playerNames.size() == 4);
                        });
                    }

                    // ✅ NEW: Handle when game is started by any player
                    else if (type.equals("GAME_STARTED") && obj.getInt("lobbyId") == lobbyId) {
                        runOnUiThread(() -> {
                            Intent intent = new Intent(LobbyScreen.this, GameScreen.class);
                            intent.putExtra("LOBBY_ID", lobbyId);
                            intent.putExtra("PLAYER_NAME", playerName);
                            startActivity(intent);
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
    protected void onResume() {
        super.onResume();
        fetchPlayers(); // Refresh from backend in case we missed a WebSocket update
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager_LobbyScreen.getInstance().disconnectWebSocket();
        WebSocketManager_LobbyScreen.getInstance().removeWebSocketListener();
    }
}


//package com.example.androidexample;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.widget.*;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import org.java_websocket.handshake.ServerHandshake;
//import org.json.*;
//
//import java.util.*;
//
//public class LobbyScreen extends AppCompatActivity {
//
//    private String invitationCode;
//    private TextView invitationCodeText;
//
//    private WebSocketListener lobbyWebSocketListener;
//
//    private TextView lobbyIdText;
//    private ListView playersListView;
//    private Button leaveButton;
//    private Button startGameButton;
//
//    private ArrayAdapter<String> playersAdapter;
//    private List<String> playerNames = new ArrayList<>();
//
//    private int lobbyId;
//    private String playerName;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_lobby);
//
//        lobbyIdText = findViewById(R.id.lobby_id_text);
//        playersListView = findViewById(R.id.players_list);
//        leaveButton = findViewById(R.id.leave_lobby_btn);
//        startGameButton = findViewById(R.id.start_game_btn);
//        invitationCodeText = findViewById(R.id.invitation_code_text);
//
//        invitationCode = getIntent().getStringExtra("invitation_code");
//        invitationCodeText.setText("Code: " + invitationCode);
//
//        playersAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, playerNames);
//        playersListView.setAdapter(playersAdapter);
//
//        lobbyId = getIntent().getIntExtra("LOBBY_ID", -1);
//        playerName = getIntent().getStringExtra("PLAYER_NAME");
//        lobbyIdText.setText("Lobby #" + lobbyId);
//
//        leaveButton.setOnClickListener(v -> leaveLobby());
//
//        startGameButton.setEnabled(false);
//        startGameButton.setOnClickListener(v -> {
//            if (playerNames.size() == 4) {
//                try {
//                    JSONObject startMsg = new JSONObject();
//                    startMsg.put("action", "start_game");
//                    startMsg.put("lobbyId", lobbyId);
//                    WebSocketManager_LobbyScreen.getInstance().sendMessage(startMsg.toString());
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//            } else {
//                Toast.makeText(this, "Need 4 players to start the game!", Toast.LENGTH_SHORT).show();
//            }
//        });
//
//        lobbyWebSocketListener = new WebSocketListener() {
//            @Override
//            public void onWebSocketOpen(ServerHandshake handshakedata) {
//                try {
//                    JSONObject req = new JSONObject();
//                    req.put("action", "subscribe_lobby");
//                    req.put("lobbyId", lobbyId);
//                    Log.d("LobbyScreen", "Subscribing to lobby ID: " + lobbyId);
//
//                    WebSocketManager_LobbyScreen.getInstance().sendMessage(req.toString());
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//
//            @Override
//            public void onWebSocketMessage(String message) {
//                try {
//                    JSONObject obj = new JSONObject(message);
//                    String type = obj.optString("type");
//
//                    if (type.equals("LOBBY_UPDATE") && obj.getInt("lobbyId") == lobbyId) {
//                        JSONArray players = obj.getJSONArray("players");
//                        Set<String> uniquePlayers = new LinkedHashSet<>();
//                        for (int i = 0; i < players.length(); i++) {
//                            uniquePlayers.add(players.getString(i));
//                        }
//
//                        playerNames.clear();
//                        playerNames.addAll(uniquePlayers);
//
//                        runOnUiThread(() -> {
//                            playersAdapter.notifyDataSetChanged();
//                            startGameButton.setEnabled(playerNames.size() == 4);
//                        });
//                    } else if (type.equals("GAME_STARTED") && obj.getInt("lobbyId") == lobbyId) {
//                        runOnUiThread(() -> {
//                            Intent intent = new Intent(LobbyScreen.this, GameScreen.class);
//                            intent.putExtra("LOBBY_ID", lobbyId);
//                            intent.putExtra("PLAYER_NAME", playerName);
//                            startActivity(intent);
//                        });
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//
//            @Override public void onWebSocketClose(int code, String reason, boolean remote) {
//                Log.i("LobbyWebSocket", "Closed: " + reason);
//            }
//
//            @Override public void onWebSocketError(Exception ex) {
//                Log.e("LobbyWebSocket", "Error: " + ex.getMessage());
//            }
//        };
//
//        WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(lobbyWebSocketListener);
//    }
//
//    private void leaveLobby() {
//        try {
//            JSONObject leaveMsg = new JSONObject();
//            leaveMsg.put("action", "leave_lobby");
//            leaveMsg.put("lobbyId", lobbyId);
//            leaveMsg.put("playerName", playerName);
//            WebSocketManager_LobbyScreen.getInstance().sendMessage(leaveMsg.toString());
//
//            WebSocketManager_LobbyScreen.getInstance().removeWebSocketListener();
//            finish();
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        WebSocketManager_LobbyScreen.getInstance().removeWebSocketListener();
//    }
//}
