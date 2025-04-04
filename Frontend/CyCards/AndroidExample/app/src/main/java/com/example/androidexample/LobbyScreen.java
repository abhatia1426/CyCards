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

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.*;

import java.net.URI;
import java.util.*;

public class LobbyScreen extends AppCompatActivity {

    private Button createLobbyButton;
    private ListView lobbyListView;
    private TextView lobbyEmptyView;

    private ArrayAdapter<String> lobbyAdapter;
    private List<String> lobbyNames = new ArrayList<>();
    private Map<String, Integer> lobbyNameToId = new HashMap<>();

    private WebSocketClient webSocketClient;

    private final String WEBSOCKET_URL = "ws://10.0.2.2:3001/lobby-updates";
    private final String GET_LOBBIES_URL = "http://10.0.2.2:3001/lobbies";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_lobby);

        createLobbyButton = findViewById(R.id.lobby_create_btn);
        lobbyListView = findViewById(R.id.lobby_list);
        lobbyEmptyView = findViewById(R.id.lobby_empty);

        lobbyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lobbyNames);
        lobbyListView.setAdapter(lobbyAdapter);

        createLobbyButton.setOnClickListener(v -> createLobby());

        lobbyListView.setOnItemClickListener((parent, view, position, id) -> {
            String lobbyName = lobbyAdapter.getItem(position);
            int lobbyId = lobbyNameToId.get(lobbyName);
            joinLobby(lobbyId);
        });

        fetchLobbies();
        connectWebSocket();
    }

    private void fetchLobbies() {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                GET_LOBBIES_URL,
                null,
                response -> {
                    lobbyNames.clear();
                    lobbyNameToId.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            if (obj.getBoolean("isActive")) {
                                String name = obj.getString("name");
                                int id = obj.getInt("id");
                                lobbyNames.add(name);
                                lobbyNameToId.put(name, id);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    updateLobbyList();
                },
                error -> Toast.makeText(this, "Failed to fetch lobbies", Toast.LENGTH_SHORT).show()
        );
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void updateLobbyList() {
        runOnUiThread(() -> {
            lobbyAdapter.notifyDataSetChanged();
            if (lobbyNames.isEmpty()) {
                lobbyEmptyView.setVisibility(View.VISIBLE);
            } else {
                lobbyEmptyView.setVisibility(View.GONE);
            }
        });
    }

    private void createLobby() {
        String url = "http://10.0.2.2:3001/lobby/create";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("CreateLobby", "Lobby created: " + response);
                    Toast.makeText(this, "Lobby Created", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("CreateLobby", "Volley error: " + error.toString());
                    Toast.makeText(this, "Failed to create lobby", Toast.LENGTH_SHORT).show();
                }) {

            @Override
            public byte[] getBody() throws AuthFailureError {
                String jsonBody = "{\"name\":\"Lobby from Android\"}";
                return jsonBody.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void joinLobby(int lobbyId) {
        Intent intent = new Intent(this, GameScreen.class);
        intent.putExtra("LOBBY_ID", lobbyId);
        startActivity(intent);
    }

    private void connectWebSocket() {
        URI uri = URI.create(WEBSOCKET_URL);
        webSocketClient = new WebSocketClient(uri) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                Log.i("WebSocket", "Connected to server");
            }

            @Override
            public void onMessage(String message) {
                try {
                    JSONObject obj = new JSONObject(message);
                    String type = obj.getString("type");

                    if (type.equals("LOBBY_CREATED")) {
                        String name = obj.getString("name");
                        int id = obj.getInt("id");

                        lobbyNames.add(name);
                        lobbyNameToId.put(name, id);
                        updateLobbyList();
                    } else if (type.equals("LOBBY_STARTED")) {
                        String name = obj.getString("name");
                        lobbyNames.remove(name);
                        lobbyNameToId.remove(name);
                        updateLobbyList();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                Log.i("WebSocket", "Closed: " + reason);
            }

            @Override
            public void onError(Exception ex) {
                Log.e("WebSocket", "Error: " + ex.getMessage());
            }
        };

        webSocketClient.connect();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webSocketClient != null) {
            webSocketClient.close();
        }
    }
}

