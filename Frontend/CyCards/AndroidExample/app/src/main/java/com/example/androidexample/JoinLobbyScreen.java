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

    private Button createLobbyButton;
    private ListView lobbyListView;
    private TextView lobbyEmptyView;

    private ArrayAdapter<String> lobbyAdapter;
    private List<String> lobbyNames = new ArrayList<>();
    private Map<String, Integer> lobbyNameToId = new HashMap<>();

  //  private final String WEBSOCKET_URL = "ws://10.0.2.2:3001/lobby-updates";

    private final String WEBSOCKET_URL = "ws://coms-3090-044.class.las.iastate.edu:8080/game-updates/1";

    private final String GET_LOBBIES_URL = "http://10.0.2.2:3001/lobbies";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_join_lobby);

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String authToken = sharedPreferences.getString("TOKEN", null);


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
        String url = "http://coms-3090-044.class.las.iastate.edu:8080/api/games/create";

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

            // headers
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;  // CookieManager will attach cookies automatically
            }


        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void joinLobby(int lobbyId, String code) {
        String url = "http://coms-3090-044.class.las.iastate.edu:8080/api/games/join";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("JoinLobby", "Joined lobby successfully");
                    Intent intent = new Intent(this, LobbyScreen.class);
                    intent.putExtra("LOBBY_ID", lobbyId);
                    intent.putExtra("PLAYER_NAME", "Pookie");
                    startActivity(intent);
                },
                error -> {
                    Log.e("JoinLobby", "Failed to join lobby: " + error.toString());
                    Toast.makeText(this, "Failed to join lobby", Toast.LENGTH_SHORT).show();
                }) {

            @Override
            public byte[] getBody() throws AuthFailureError {
                String jsonBody = String.format("{\"lobbyId\": %d, \"playerName\": \"%s\"}", lobbyId, "Pookie");
                return jsonBody.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }

            // Added headers
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;  // CookieManager will attach cookies automatically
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
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.util.Log;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import org.java_websocket.handshake.ServerHandshake;
//import org.json.JSONObject;
//
//public class JoinLobbyScreen extends AppCompatActivity {
//
//    private EditText codeInput;
//    private Button joinLobbyBtn, createLobbyBtn;
//    private SharedPreferences sharedPreferences;
//    private String username;
//    private static final String TAG = "JoinLobbyScreen";
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_join_lobby);
//
//        codeInput = findViewById(R.id.join_code_input);
//        joinLobbyBtn = findViewById(R.id.join_lobby_btn);
//        createLobbyBtn = findViewById(R.id.create_lobby_btn);
//
//        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
//        username = sharedPreferences.getString("USERNAME", "Guest");
//
//        createLobbyBtn.setOnClickListener(v -> {
//            WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(new WebSocketListener() {
//                @Override
//                public void onWebSocketOpen(ServerHandshake handshakedata) {
//                    try {
//                        JSONObject createRequest = new JSONObject();
//                        createRequest.put("action", "create_lobby");
//                        createRequest.put("username", username);
//                        WebSocketManager_LobbyScreen.getInstance().sendMessage(createRequest.toString());
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//
//                @Override
//                public void onWebSocketMessage(String message) {
//                    runOnUiThread(() -> {
//                        try {
//                            Log.d(TAG, "Message: " + message);
//                            JSONObject response = new JSONObject(message);
//                            if (response.has("error")) {
//                                Toast.makeText(JoinLobbyScreen.this, response.getString("error"), Toast.LENGTH_SHORT).show();
//                            } else if (response.optString("lobby_update").equals("player_joined")) {
//                                WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(null);
//                                Intent intent = new Intent(JoinLobbyScreen.this, LobbyScreen.class);
//                                intent.putExtra("username", username);
//                                intent.putExtra("invitation_code", response.optString("invitation_code"));
//                                startActivity(intent);
//                                finish();
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    });
//                }
//
//                @Override public void onWebSocketClose(int code, String reason, boolean remote) {}
//                @Override public void onWebSocketError(Exception ex) {}
//            });
//
//            WebSocketManager_LobbyScreen.getInstance().connectWebSocket("ws://10.0.2.2:3001");
//        });
//
//        joinLobbyBtn.setOnClickListener(v -> {
//            String code = codeInput.getText().toString().trim();
//            if (code.length() != 6) {
//                Toast.makeText(this, "Enter a valid 6-digit code", Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(new WebSocketListener() {
//                @Override
//                public void onWebSocketOpen(ServerHandshake handshakedata) {
//                    try {
//                        JSONObject joinRequest = new JSONObject();
//                        joinRequest.put("action", "join_lobby");
//                        joinRequest.put("invitation_code", code);
//                        joinRequest.put("username", username);
//                        WebSocketManager_LobbyScreen.getInstance().sendMessage(joinRequest.toString());
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//
//                @Override
//                public void onWebSocketMessage(String message) {
//                    runOnUiThread(() -> {
//                        try {
//                            Log.d(TAG, "Join message: " + message);
//                            JSONObject response = new JSONObject(message);
//                            if (response.has("error")) {
//                                Toast.makeText(JoinLobbyScreen.this, response.getString("error"), Toast.LENGTH_SHORT).show();
//                            } else if (response.optString("lobby_update").equals("player_joined")) {
//                                WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(null);
//                                Intent intent = new Intent(JoinLobbyScreen.this, LobbyScreen.class);
//                                intent.putExtra("username", username);
//                                intent.putExtra("invitation_code", code);
//                                startActivity(intent);
//                                finish();
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    });
//                }
//
//                @Override public void onWebSocketClose(int code, String reason, boolean remote) {}
//                @Override public void onWebSocketError(Exception ex) {}
//            });
//
//            WebSocketManager_LobbyScreen.getInstance().connectWebSocket("ws://10.0.2.2:3001");
//        });
//    }
//}