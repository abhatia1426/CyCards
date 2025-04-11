package com.example.androidexample;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.*;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;

import org.java_websocket.handshake.ServerHandshake;
import org.json.*;

import java.util.*;

public class JoinLobbyScreen extends AppCompatActivity implements WebSocketListener {

    // At the top of the class:
    private String username;
    private Button createLobbyButton;
    private ListView lobbyListView;
    private TextView lobbyEmptyView;

    private Button backButton;


    private ArrayAdapter<String> lobbyAdapter;
    private List<String> lobbyNames = new ArrayList<>();
    private Map<String, Integer> lobbyNameToId = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_join_lobby);

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        // Get username from intent or fallback to SharedPreferences
        username = getIntent().getStringExtra("USERNAME");
        if (username == null || username.isEmpty()) {
            username = sharedPreferences.getString("USERNAME", "Guest");
        } else {
            sharedPreferences.edit().putString("USERNAME", username).apply(); // save for later use
        }

        createLobbyButton = findViewById(R.id.lobby_create_btn);
        lobbyListView = findViewById(R.id.lobby_list);
        lobbyEmptyView = findViewById(R.id.lobby_empty);

        backButton = findViewById(R.id.back_btn);
        backButton.setOnClickListener(v -> {
            finish(); //  Go back to the previous screen
        });



        lobbyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lobbyNames);
        lobbyListView.setAdapter(lobbyAdapter);

        // connect WebSocket
        WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(this);
        //  WebSocketManager_LobbyScreen.getInstance().connectWebSocket("ws://coms-3090-044.class.las.iastate.edu:8080/lobby-updates");
        WebSocketManager_LobbyScreen.getInstance().connectWebSocket("ws://10.0.2.2:3001/lobby-updates");




        createLobbyButton.setOnClickListener(v -> createLobby());

        lobbyListView.setOnItemClickListener((parent, view, position, id) -> {
            String lobbyDisplayName = lobbyAdapter.getItem(position);
            int lobbyId = lobbyNameToId.get(lobbyDisplayName);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Enter 6-digit lobby code");

            final EditText input = new EditText(this);
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
            input.setHint("123456");
            builder.setView(input);

            builder.setPositiveButton("Join", (dialog, which) -> {
                String code = input.getText().toString().trim();
                if (code.length() == 6) {
                    joinLobby(lobbyId, code);
                } else {
                    Toast.makeText(this, "Invalid code", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
            builder.show();
        });
    }

    private void fetchLobbies() {
        try {
            JSONObject request = new JSONObject();
            request.put("action", "get_lobbies");

            WebSocketManager_LobbyScreen.getInstance().sendMessage(request.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void updateLobbyList() {
        runOnUiThread(() -> {
            lobbyAdapter.notifyDataSetChanged();
            lobbyEmptyView.setVisibility(lobbyNames.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void createLobby() {
        try {
            JSONObject request = new JSONObject();
            request.put("action", "create_lobby");
            request.put("username", username);

            WebSocketManager_LobbyScreen.getInstance().sendMessage(request.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void joinLobby(int lobbyId, String code) {
        try {
            JSONObject request = new JSONObject();
            request.put("action", "join_lobby");
            request.put("lobbyId", lobbyId);
            request.put("invitation_code", code);
            request.put("username", username);

            WebSocketManager_LobbyScreen.getInstance().sendMessage(request.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        Log.i("WebSocket", "Connected to server");
        fetchLobbies();
    }


    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            try {
                JSONObject obj = new JSONObject(message);
                String type = obj.optString("type");

                if (type.equals("LOBBY_LIST")) {
                    lobbyNames.clear();
                    lobbyNameToId.clear();
                    JSONArray lobbies = obj.getJSONArray("lobbies");

                    int lobbyCounter = 1;
                    for (int i = 0; i < lobbies.length(); i++) {
                        JSONObject lobby = lobbies.getJSONObject(i);
                        int id = lobby.getInt("id");
                        int playerCount = lobby.getInt("playerCount");

                        String displayName = "lobby" + lobbyCounter++ + " (" + playerCount + "/4)";
                        lobbyNames.add(displayName);
                        lobbyNameToId.put(displayName, id);
                    }
                    updateLobbyList();

                } else if (type.equals("LOBBY_CREATED")) {
                    String code = obj.optString("invitation_code");
                    Log.d("JoinLobbyScreen", "Lobby created with code: " + code); // ✅ Add this line
                    Toast.makeText(this, "Lobby Created\nCode: " + code, Toast.LENGTH_LONG).show();
                    fetchLobbies();
                }
                else if (type.equals("PLAYER_JOINED")) {
                    int lobbyId = obj.getInt("lobbyId");
                    String code = obj.optString("invitation_code");
                    Log.d("JoinLobbyScreen", "Joining lobby with code: " + code); // ✅ Add this line

                    Intent intent = new Intent(this, LobbyScreen.class);
                    intent.putExtra("LOBBY_ID", lobbyId);
                    intent.putExtra("PLAYER_NAME", username);
                    intent.putExtra("invitation_code", code);
                    startActivity(intent);

                } else if (type.equals("LOBBY_STARTED")) {
                    int id = obj.getInt("id");

                    Iterator<Map.Entry<String, Integer>> iterator = lobbyNameToId.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry<String, Integer> entry = iterator.next();
                        if (entry.getValue() == id) {
                            lobbyNames.remove(entry.getKey());
                            iterator.remove();
                            break;
                        }
                    }
                    updateLobbyList();
                } else if (obj.has("error")) {
                    Toast.makeText(this, obj.getString("error"), Toast.LENGTH_SHORT).show();
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        Log.i("WebSocket", "Closed: " + reason);
    }

    @Override
    public void onWebSocketError(Exception ex) {
        Log.e("WebSocket", "Error: " + ex.getMessage());
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchLobbies(); // refresh lobbies every time screen is shown again
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager_LobbyScreen.getInstance().disconnectWebSocket();
        WebSocketManager_LobbyScreen.getInstance().removeWebSocketListener();
    }
}

