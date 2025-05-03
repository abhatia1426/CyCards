package com.example.androidexample.Websockets;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class WebSocketManager_ViewUsers {
    private static WebSocketManager_ViewUsers instance;
    private WebSocketClient webSocketClient;
    private WebSocketListener listener;

    public static synchronized WebSocketManager_ViewUsers getInstance() {
        if (instance == null) {
            instance = new WebSocketManager_ViewUsers();
        }
        return instance;
    }

    public void connectWebSocket(String wsUrl) {
        URI uri = URI.create(wsUrl);
        webSocketClient = new WebSocketClient(uri) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                Log.d("WebSocket_ViewUsers", "Connection opened");
                if (listener != null) {
                    listener.onWebSocketOpen(handshakedata);
                }
            }

            @Override
            public void onMessage(String message) {
                Log.d("WebSocket_ViewUsers", "Message received: " + message);
                if (listener != null) {
                    listener.onWebSocketMessage(message);
                }
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                Log.d("WebSocket_ViewUsers", "Connection closed: " + reason);
                if (listener != null) {
                    listener.onWebSocketClose(code, reason, remote);
                }
            }

            @Override
            public void onError(Exception ex) {
                Log.e("WebSocket_ViewUsers", "WebSocket error", ex);
                if (listener != null) {
                    listener.onWebSocketError(ex);
                }
            }
        };
        webSocketClient.connect();
    }

    public void setWebSocketListener(WebSocketListener listener) {
        this.listener = listener;
    }
}
