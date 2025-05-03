package com.example.androidexample.Home.Lobby;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.Home.Game.GameScreen;
import com.example.androidexample.R;
import com.example.androidexample.Websockets.WebSocketListener;
import com.example.androidexample.Websockets.WebSocketManager_LobbyScreen;

import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class LobbyScreen extends AppCompatActivity implements WebSocketListener {

    private RecyclerView playersGrid;
    private PlayerGridAdapter gridAdapter;

    private Button startGameButton;
    private TextView lobbyStatus;

    private Map<String, String> usernameToPfp;


    private ArrayList<String> playersList;

    private String username;

    //---------------------- LINKS  ----------------------//


//     //LINKS TO USE ON MAIN //
//     private static final String USERS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/username/";
//     private static final String WS_URL = "ws://coms-3090-044.class.las.iastate.edu:8080/lobby/";
//


    // LINKS FOR TESTING //
    private static final String USERS_URL = "http://10.0.2.2:8080/api/users/username/";

    private static final String WS_URL = "ws://10.0.2.2:8080/lobby/";

    //---------------------- LINKS  ----------------------//


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_lobby);

        startGameButton = findViewById(R.id.start_game_button);
        lobbyStatus = findViewById(R.id.lobby_status);

        playersList = new ArrayList<>();

        usernameToPfp = new HashMap<>();
        gridAdapter = new PlayerGridAdapter(playersList, usernameToPfp);


        playersGrid = findViewById(R.id.players_grid);
        playersGrid.setLayoutManager(new GridLayoutManager(this, 2));
        playersGrid.setAdapter(gridAdapter);

        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.grid_spacing);
        playersGrid.addItemDecoration(new GridSpacingItemDecoration(spacingInPixels));


        startGameButton.setEnabled(false);

        WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(this);

        username = getSharedPreferences("UserPrefs", MODE_PRIVATE).getString("USERNAME", "");
        if (username.isEmpty()) {
            Toast.makeText(this, "No username found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String websocketUrl = WS_URL + username;
        WebSocketManager_LobbyScreen.getInstance().connectWebSocket(websocketUrl);

        startGameButton.setOnClickListener(v -> {
            if (playersList.size() == 4) {
                WebSocketManager_LobbyScreen.getInstance().sendMessage("START_GAME");
            }
        });

        Button backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> {
            WebSocketManager_LobbyScreen.getInstance().sendMessage("LEAVE_LOBBY");
            WebSocketManager_LobbyScreen.getInstance().disconnectWebSocket();
            finish();
        });
    }

    private void fetchProfileImageForUser(String username) {
        String url = USERS_URL + username;

        Volley.newRequestQueue(this).add(new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    String profileImage = response.optString("profileImage", "pfp_cy");
                    usernameToPfp.put(username, profileImage);
                    gridAdapter.notifyDataSetChanged();  // update view once image is retrieved
                },
                error -> Log.e("LobbyScreen", "Error fetching profile image for " + username + ": " + error.getMessage())
        ));
    }


    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            Log.d("LobbyScreen", "WebSocket Message: " + message);

            if (message.startsWith("LOBBY_PLAYERS:")) {
                String list = message.replace("LOBBY_PLAYERS:", "").trim();
                playersList.clear();
                if (!list.isEmpty()) {
                    String[] usernames = list.split(",");
                    for (String name : usernames) {
                        String trimmedName = name.trim();
                        playersList.add(trimmedName);

                        // Only fetch if not already cached
                        if (!usernameToPfp.containsKey(trimmedName)) {
                            fetchProfileImageForUser(trimmedName);
                        }
                    }

                }
                gridAdapter.notifyDataSetChanged();
                startGameButton.setEnabled(playersList.size() == 4);

                if (playersList.size() == 4) {
                    lobbyStatus.setText("Ready to start game!");
                    lobbyStatus.setBackgroundResource(R.drawable.status_ready);
                    lobbyStatus.setTextColor(ContextCompat.getColor(this, R.color.lobby_status_ready));
                    startGameButton.setEnabled(true);
                    startGameButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.start_enabled));
                    startGameButton.setTextColor(ContextCompat.getColor(this, R.color.start_text_enabled));
                } else {
                    lobbyStatus.setText("Waiting for four players to join...");
                    lobbyStatus.setBackgroundResource(R.drawable.status_waiting);
                    lobbyStatus.setTextColor(ContextCompat.getColor(this, R.color.lobby_status_waiting));
                    startGameButton.setEnabled(false);
                    startGameButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.start_disabled));
                    startGameButton.setTextColor(ContextCompat.getColor(this, R.color.start_text_disabled));
                }
            } else if (message.equals("START_GAME")) {
                Log.d("LobbyScreen", "Game starting!");
                Intent intent = new Intent(LobbyScreen.this, GameScreen.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() -> Toast.makeText(LobbyScreen.this, "Left Lobby! " + reason, Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> Log.d("LobbyScreen", "WebSocket Opened"));
    }

    @Override
    public void onWebSocketError(Exception ex) {
        runOnUiThread(() -> Toast.makeText(LobbyScreen.this, "WebSocket Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager_LobbyScreen.getInstance().removeWebSocketListener();
    }

}

