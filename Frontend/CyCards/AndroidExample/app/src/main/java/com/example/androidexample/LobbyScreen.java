package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;

public class LobbyScreen extends AppCompatActivity implements WebSocketListener {

    private RecyclerView playersGrid;
    private PlayerGridAdapter gridAdapter;

    private Button startGameButton;
    private TextView lobbyStatus;

    private ArrayList<String> playersList;
    private ArrayAdapter<String> playersAdapter;

    private String username;

    private static final String WS_URL = "ws://10.0.2.2:8080/lobby/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_lobby);

        startGameButton = findViewById(R.id.start_game_button);
        lobbyStatus = findViewById(R.id.lobby_status);

        playersList = new ArrayList<>();
        playersAdapter = new ArrayAdapter<>(this, R.layout.item_player, R.id.player_name, playersList);

        playersGrid = findViewById(R.id.players_grid);
        playersGrid.setLayoutManager(new GridLayoutManager(this, 2));
        gridAdapter = new PlayerGridAdapter(playersList);
        playersGrid.setAdapter(gridAdapter);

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
                        playersList.add(name.trim());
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


//package com.example.androidexample;
//
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.content.ContextCompat;
//import androidx.recyclerview.widget.GridLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.view.View;
//import android.widget.ArrayAdapter;
//import android.widget.Button;
//import android.widget.ListView;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import org.java_websocket.handshake.ServerHandshake;
//
//import java.util.ArrayList;
//
//public class LobbyScreen extends AppCompatActivity implements WebSocketListener {
//
//  //  private ListView playersListView;
//
//    private RecyclerView playersGrid;
//    private PlayerGridAdapter gridAdapter;
//
//    private Button startGameButton;
//
//    private TextView lobbyStatus;
//
//    private ArrayList<String> playersList;
//    private ArrayAdapter<String> playersAdapter;
//
//    private String username;
//
//    //---------------------- LINKS  ----------------------//
//
////     //LINKS TO USE ON MAIN //
////     private static final String WS_URL = "ws://coms-3090-044.class.las.iastate.edu:8080/lobby/";
//
//    // LINKS FOR TESTING //
//    private static final String WS_URL = "ws://10.0.2.2:8080/lobby/";
//
//    //---------------------- LINKS  ----------------------//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.screen_lobby); // Make sure you have this layout!
//
//    //    playersListView = findViewById(R.id.players_list_view);
//        startGameButton = findViewById(R.id.start_game_button);
//        lobbyStatus = findViewById(R.id.lobby_status);
//
//
//        playersList = new ArrayList<>();
//        playersAdapter = new ArrayAdapter<>(this, R.layout.item_player, R.id.player_name, playersList);
//
//        playersList = new ArrayList<>();
//        gridAdapter = new PlayerGridAdapter(playersList);  // Safe now
//        playersGrid.setLayoutManager(new GridLayoutManager(this, 2));
//        playersGrid.setAdapter(gridAdapter);
//
//
//
//
//        startGameButton.setEnabled(false); // Initially disabled
//
//
//     //   playersListView.setAdapter(playersAdapter);
//
//        // Set WebSocket listener
//        WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(this);
//
//        // Get username from SharedPreferences
//        username = getSharedPreferences("UserPrefs", MODE_PRIVATE).getString("USERNAME", "");
//
//        if (username.isEmpty()) {
//            Toast.makeText(this, "No username found", Toast.LENGTH_SHORT).show();
//            finish();
//            return;
//        }
//
//        // Connect to WebSocket server (lobby URL)
//        String websocketUrl = WS_URL + username;
//
//        WebSocketManager_LobbyScreen.getInstance().connectWebSocket(websocketUrl);
//
//        // Start game button logic
//        startGameButton.setOnClickListener(v -> {
//            if (playersList.size() == 4) {
//                // Broadcast to all clients
//                WebSocketManager_LobbyScreen.getInstance().sendMessage("START_GAME");
//            }
//        });
//
//        Button backButton = findViewById(R.id.back_button);
//
//        backButton.setOnClickListener(v -> {
//            // Notify server you're leaving (if needed)
//            WebSocketManager_LobbyScreen.getInstance().sendMessage("LEAVE_LOBBY");
//            WebSocketManager_LobbyScreen.getInstance().disconnectWebSocket();
//
//            // Just go back to the previous screen (e.g., HomeScreen)
//            finish();
//        });
//
//    }
//
//    @Override
//    public void onWebSocketMessage(String message) {
//        runOnUiThread(() -> {
//            Log.d("LobbyScreen", "WebSocket Message: " + message);
//
//            if (message.startsWith("LOBBY_PLAYERS:")) {
//                String list = message.replace("LOBBY_PLAYERS:", "").trim();
//                playersList.clear();
//                if (!list.isEmpty()) {
//                    String[] usernames = list.split(",");
//                    for (String name : usernames) {
//                        playersList.add(name.trim());
//                    }
//                }
//                gridAdapter.notifyDataSetChanged();
//                startGameButton.setEnabled(playersList.size() == 4);
//
//                if (playersList.size() == 4) {
//                    lobbyStatus.setText("Ready to start game!");
//                    lobbyStatus.setBackgroundResource(R.drawable.status_ready);
//                    lobbyStatus.setTextColor(ContextCompat.getColor(this, R.color.lobby_status_ready));
//
//                    startGameButton.setEnabled(true);
//                    startGameButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.start_enabled));
//                    startGameButton.setTextColor(ContextCompat.getColor(this, R.color.start_text_enabled));
//                } else {
//                    lobbyStatus.setText("Waiting for four players to join...");
//                    lobbyStatus.setBackgroundResource(R.drawable.status_waiting);
//                    lobbyStatus.setTextColor(ContextCompat.getColor(this, R.color.lobby_status_waiting));
//
//                    startGameButton.setEnabled(false);
//                    startGameButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.start_disabled));
//                    startGameButton.setTextColor(ContextCompat.getColor(this, R.color.start_text_disabled));
//                }
//            }
//
//            // Start game when message received
//            else if (message.equals("START_GAME")) {
//                Log.d("LobbyScreen", "Game starting!");
//                Intent intent = new Intent(LobbyScreen.this, GameScreen.class);
//                startActivity(intent);
//                finish();
//            }
//        });
//    }
//
//    @Override
//    public void onWebSocketClose(int code, String reason, boolean remote) {
//        // Websocket Closed
//        runOnUiThread(() -> Toast.makeText(LobbyScreen.this, "Left Lobby!" + reason, Toast.LENGTH_SHORT).show());
//    }
//
//    @Override
//    public void onWebSocketOpen(ServerHandshake handshakedata) {
//        runOnUiThread(() -> Log.d("LobbyScreen", "WebSocket Opened"));
//    }
//
//    @Override
//    public void onWebSocketError(Exception ex) {
//        runOnUiThread(() -> Toast.makeText(LobbyScreen.this, "WebSocket Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show());
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        WebSocketManager_LobbyScreen.getInstance().removeWebSocketListener();
//    }
//}
