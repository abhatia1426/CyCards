package com.example.androidexample.Home.Game;


import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.content.Intent;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.androidexample.R;
import com.example.androidexample.Websockets.WebSocketListener;
import com.example.androidexample.Websockets.WebSocketManagerChat1;

import org.java_websocket.handshake.ServerHandshake;



public class ChatScreen1 extends AppCompatActivity implements WebSocketListener {
    private Button sendBtn, backBtn;
    private EditText msgEtx;
    private TextView msgTv;
    private String serverUrl = "ws://coms-3090-044.class.las.iastate.edu:8080/chat/game/1/";
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_chat_one);

        /* initialize UI elements */
        sendBtn = (Button) findViewById(R.id.sendBtn);
        backBtn = (Button) findViewById(R.id.backBtn);
        msgEtx = (EditText) findViewById(R.id.msgEdt);
        msgTv = (TextView) findViewById(R.id.tx1);

        username = getIntent().getStringExtra("USERNAME");

        serverUrl += username;

        /* connect this activity to the websocket instance */
        WebSocketManagerChat1.getInstance().connectWebSocket(serverUrl);
        WebSocketManagerChat1.getInstance().setWebSocketListener(ChatScreen1.this);

        /* send button listener */
        sendBtn.setOnClickListener(v -> {
            try {
                // send message
                WebSocketManagerChat1.getInstance().sendMessage(msgEtx.getText().toString());
                Toast.makeText(ChatScreen1.this, "Message Sent!", Toast.LENGTH_SHORT).show();
                msgEtx.getText().clear();
            } catch (Exception e) {
                Log.d("ExceptionSendMessage:", e.getMessage().toString());
            }
        });

        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ChatScreen1.this, Player1Screen.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });
    }

    @Override
    public void onWebSocketMessage(String message) {
        /**
         * In Android, all UI-related operations must be performed on the main UI thread
         * to ensure smooth and responsive user interfaces. The 'runOnUiThread' method
         * is used to post a runnable to the UI thread's message queue, allowing UI updates
         * to occur safely from a background or non-UI thread.
         */
        runOnUiThread(() -> {
            String s = msgTv.getText().toString();
            msgTv.setText(s + "\n"+message);
        });
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        String closedBy = remote ? "server" : "local";
        runOnUiThread(() -> {
            String s = msgTv.getText().toString();
            msgTv.setText(s + "---\nconnection closed by " + closedBy + "\nreason: " + reason);
        });
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {}

    @Override
    public void onWebSocketError(Exception ex) {}
}
