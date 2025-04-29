package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;

public class LobbyScreen extends AppCompatActivity implements WebSocketListener {

    private ListView playersListView;
    private Button startGameButton;

    private ArrayList<String> playersList;
    private ArrayAdapter<String> playersAdapter;

    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_lobby); // Make sure you have this layout!

        playersListView = findViewById(R.id.players_list_view);
        startGameButton = findViewById(R.id.start_game_button);

        startGameButton.setEnabled(false); // Initially disabled

        playersList = new ArrayList<>();
        playersAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, playersList);
        playersListView.setAdapter(playersAdapter);

        // Set WebSocket listener
        WebSocketManager_LobbyScreen.getInstance().setWebSocketListener(this);

        // Get username from SharedPreferences
        username = getSharedPreferences("UserPrefs", MODE_PRIVATE).getString("USERNAME", "");

        if (username.isEmpty()) {
            Toast.makeText(this, "No username found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Connect to WebSocket server (lobby URL)
        String websocketUrl = "ws://10.0.2.2:8080/chat/" + username;
        WebSocketManager_LobbyScreen.getInstance().connectWebSocket(websocketUrl);

        // Start game button logic
        startGameButton.setOnClickListener(v -> {
            // Start the game only if 4 players are there
            if (playersList.size() == 4) {
                Intent intent = new Intent(LobbyScreen.this, GameScreen.class); // or your game screen
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            Log.d("LobbyScreen", "WebSocket Message: " + message);

            if (message.startsWith("User: ")) {
                // Someone joined
                String joinedUsername = message.replace("User: ", "").replace(" has Joined the Chat", "").trim();
                if (!playersList.contains(joinedUsername)) {
                    playersList.add(joinedUsername);
                    playersAdapter.notifyDataSetChanged();
                }
            } else if (message.endsWith("disconnected")) {
                // Someone left
                String disconnectedUsername = message.replace(" disconnected", "").trim();
                playersList.remove(disconnectedUsername);
                playersAdapter.notifyDataSetChanged();
            }

            // Enable start button if exactly 4 players
            startGameButton.setEnabled(playersList.size() == 4);
        });
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() -> Toast.makeText(LobbyScreen.this, "WebSocket closed: " + reason, Toast.LENGTH_SHORT).show());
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
