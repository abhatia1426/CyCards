package com.example.androidexample;

import android.content.Intent;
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

    private Button createLobbyButton;
    private ListView lobbyListView;
    private TextView lobbyEmptyView;

    private ArrayAdapter<String> lobbyAdapter;
    private List<String> lobbyNames = new ArrayList<>();
    private Map<String, Integer> lobbyNameToId = new HashMap<>();

    private final String WEBSOCKET_URL = "ws://10.0.2.2:3001/lobby-updates";
    private final String GET_LOBBIES_URL = "http://10.0.2.2:3001/lobbies";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_join_lobby);

        createLobbyButton = findViewById(R.id.lobby_create_btn);
        lobbyListView = findViewById(R.id.lobby_list);
        lobbyEmptyView = findViewById(R.id.lobby_empty);

        lobbyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lobbyNames);
        lobbyListView.setAdapter(lobbyAdapter);

        createLobbyButton.setOnClickListener(v -> createLobby());

        lobbyListView.setOnItemClickListener((parent, view, position, id) -> {
            String lobbyDisplayName = lobbyAdapter.getItem(position);
            int lobbyId = lobbyNameToId.get(lobbyDisplayName);

            // Prompt user to enter 6-digit code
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

        fetchLobbies();

        WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(this);
        WebSocketManager_LobbyScreen.getInstance().connectWebSocket(WEBSOCKET_URL);
    }

    private void fetchLobbies() {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                GET_LOBBIES_URL,
                null,
                response -> {
                    lobbyNames.clear();
                    lobbyNameToId.clear();
                    int lobbyCounter = 1;
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            if (obj.getBoolean("isActive")) {
                                int id = obj.getInt("id");
                                int playerCount = obj.getInt("playerCount");

                                String displayName = "lobby" + lobbyCounter++ + " (" + playerCount + "/4)";
                                lobbyNames.add(displayName);
                                lobbyNameToId.put(displayName, id);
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
            lobbyEmptyView.setVisibility(lobbyNames.isEmpty() ? View.VISIBLE : View.GONE);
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

    private void joinLobby(int lobbyId, String code) {
        String url = "http://10.0.2.2:3001/lobby/join";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("JoinLobby", "Joined lobby successfully");
                    Intent intent = new Intent(this, LobbyScreen.class); // actual lobby UI
                    intent.putExtra("LOBBY_ID", lobbyId);
                    intent.putExtra("PLAYER_NAME", "Pookie"); // or get this from login/user input
                    startActivity(intent);
                },
                error -> {
                    Log.e("JoinLobby", "Failed to join lobby: " + error.toString());
                    Toast.makeText(this, "Failed to join lobby", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public byte[] getBody() throws AuthFailureError {
                String jsonBody = String.format("{\"lobbyId\": %d, \"playerName\": \"%s\"}", lobbyId, "Pookie");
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
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        Log.i("WebSocket", "Connected to server");
    }

    @Override
    public void onWebSocketMessage(String message) {
        try {
            JSONObject obj = new JSONObject(message);
            String type = obj.getString("type");

            if (type.equals("LOBBY_CREATED")) {
                int id = obj.getInt("id");
                int playerCount = obj.getInt("playerCount");
                String displayName = "lobby" + (lobbyNames.size() + 1) + " (" + playerCount + "/4)";

                lobbyNames.add(displayName);
                lobbyNameToId.put(displayName, id);
                updateLobbyList();
            } else if (type.equals("LOBBY_STARTED")) {
                // If needed, adjust this part based on your actual JSON structure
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
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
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
//import android.view.View;
//import android.widget.*;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.android.volley.*;
//import com.android.volley.toolbox.JsonArrayRequest;
//import com.android.volley.toolbox.StringRequest;
//
//import org.java_websocket.client.WebSocketClient;
//import org.java_websocket.handshake.ServerHandshake;
//import org.json.*;
//
//import java.net.URI;
//import java.util.*;
//
//public class LobbyScreen extends AppCompatActivity {
//
//    private Button createLobbyButton;
//    private ListView lobbyListView;
//    private TextView lobbyEmptyView;
//
//    private ArrayAdapter<String> lobbyAdapter;
//    private List<String> lobbyNames = new ArrayList<>();
//    private Map<String, Integer> lobbyNameToId = new HashMap<>();
//
//    private WebSocketClient webSocketClient;
//
//    private final String WEBSOCKET_URL = "ws://10.0.2.2:3001/lobby-updates";
//    private final String GET_LOBBIES_URL = "http://10.0.2.2:3001/lobbies";
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_lobby);
//
//        createLobbyButton = findViewById(R.id.lobby_create_btn);
//        lobbyListView = findViewById(R.id.lobby_list);
//        lobbyEmptyView = findViewById(R.id.lobby_empty);
//
//        lobbyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lobbyNames);
//        lobbyListView.setAdapter(lobbyAdapter);
//
//        createLobbyButton.setOnClickListener(v -> createLobby());
//
//        lobbyListView.setOnItemClickListener((parent, view, position, id) -> {
//            String lobbyName = lobbyAdapter.getItem(position);
//            int lobbyId = lobbyNameToId.get(lobbyName);
//            joinLobby(lobbyId);
//        });
//
//        fetchLobbies();
//        connectWebSocket();
//    }
//
//    private void fetchLobbies() {
//        JsonArrayRequest request = new JsonArrayRequest(
//                Request.Method.GET,
//                GET_LOBBIES_URL,
//                null,
//                response -> {
//                    lobbyNames.clear();
//                    lobbyNameToId.clear();
//                    for (int i = 0; i < response.length(); i++) {
//                        try {
//                            JSONObject obj = response.getJSONObject(i);
//                            if (obj.getBoolean("isActive")) {
//                                String name = obj.getString("name");
//                                int id = obj.getInt("id");
//                                lobbyNames.add(name);
//                                lobbyNameToId.put(name, id);
//                            }
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//                    }
//                    updateLobbyList();
//                },
//                error -> Toast.makeText(this, "Failed to fetch lobbies", Toast.LENGTH_SHORT).show()
//        );
//        VolleySingleton.getInstance(this).addToRequestQueue(request);
//    }
//
//    private void updateLobbyList() {
//        runOnUiThread(() -> {
//            lobbyAdapter.notifyDataSetChanged();
//            if (lobbyNames.isEmpty()) {
//                lobbyEmptyView.setVisibility(View.VISIBLE);
//            } else {
//                lobbyEmptyView.setVisibility(View.GONE);
//            }
//        });
//    }
//
//    private void createLobby() {
//        String url = "http://10.0.2.2:3001/lobby/create";
//        StringRequest request = new StringRequest(Request.Method.POST, url,
//                response -> {
//                    Log.d("CreateLobby", "Lobby created: " + response);
//                    Toast.makeText(this, "Lobby Created", Toast.LENGTH_SHORT).show();
//                },
//                error -> {
//                    Log.e("CreateLobby", "Volley error: " + error.toString());
//                    Toast.makeText(this, "Failed to create lobby", Toast.LENGTH_SHORT).show();
//                }) {
//
//            @Override
//            public byte[] getBody() throws AuthFailureError {
//                String jsonBody = "{\"name\":\"Lobby from Android\"}";
//                return jsonBody.getBytes();
//            }
//
//            @Override
//            public String getBodyContentType() {
//                return "application/json";
//            }
//        };
//
//        VolleySingleton.getInstance(this).addToRequestQueue(request);
//    }
//
//    private void joinLobby(int lobbyId) {
//        Intent intent = new Intent(this, GameScreen.class);
//        intent.putExtra("LOBBY_ID", lobbyId);
//        startActivity(intent);
//    }
//
//    private void connectWebSocket() {
//        URI uri = URI.create(WEBSOCKET_URL);
//        webSocketClient = new WebSocketClient(uri) {
//            @Override
//            public void onOpen(ServerHandshake handshakedata) {
//                Log.i("WebSocket", "Connected to server");
//            }
//
//            @Override
//            public void onMessage(String message) {
//                try {
//                    JSONObject obj = new JSONObject(message);
//                    String type = obj.getString("type");
//
//                    if (type.equals("LOBBY_CREATED")) {
//                        String name = obj.getString("name");
//                        int id = obj.getInt("id");
//
//                        lobbyNames.add(name);
//                        lobbyNameToId.put(name, id);
//                        updateLobbyList();
//                    } else if (type.equals("LOBBY_STARTED")) {
//                        String name = obj.getString("name");
//                        lobbyNames.remove(name);
//                        lobbyNameToId.remove(name);
//                        updateLobbyList();
//                    }
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//            }
//
//            @Override
//            public void onClose(int code, String reason, boolean remote) {
//                Log.i("WebSocket", "Closed: " + reason);
//            }
//
//            @Override
//            public void onError(Exception ex) {
//                Log.e("WebSocket", "Error: " + ex.getMessage());
//            }
//        };
//
//        webSocketClient.connect();
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        if (webSocketClient != null) {
//            webSocketClient.close();
//        }
//    }
//}
//
