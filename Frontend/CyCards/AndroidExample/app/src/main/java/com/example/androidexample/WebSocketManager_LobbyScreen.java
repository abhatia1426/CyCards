package com.example.androidexample;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;



public class WebSocketManager_LobbyScreen {

    private static WebSocketManager_LobbyScreen instance;
    private MyWebSocketClient webSocketClient;
    private WebSocketListener webSocketListener;

    private boolean isConnected = false;

    private WebSocketManager_LobbyScreen() {}

    public static synchronized WebSocketManager_LobbyScreen getInstance() {
        if (instance == null) {
            instance = new WebSocketManager_LobbyScreen();
        }
        return instance;
    }

    public void setWebSocketListener(WebSocketListener listener) {
        this.webSocketListener = listener;
    }

    public void removeWebSocketListener() {
        this.webSocketListener = null;
    }

    public void connectWebSocket(String serverUrl) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            Log.d("WebSocket", "Already connected.");
            return;
        }

        try {
            URI serverUri = URI.create(serverUrl);
            webSocketClient = new MyWebSocketClient(serverUri);
            webSocketClient.connect();
        } catch (Exception e) {
            Log.e("WebSocket", "Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
            Log.d("WebSocket", "Sent message: " + message);
        } else {
            Log.w("WebSocket", "Cannot send message, socket is not open.");
        }
    }

    public void disconnectWebSocket() {
        if (webSocketClient != null) {
            webSocketClient.close();
            isConnected = false;
        }
    }

    public boolean isWebSocketConnected() {
        return isConnected;
    }

    private class MyWebSocketClient extends WebSocketClient {

        private MyWebSocketClient(URI serverUri) {
            super(serverUri);
        }

        @Override
        public void onOpen(ServerHandshake handshakedata) {
            Log.d("WebSocket", "Connected to server.");
            isConnected = true;
            if (webSocketListener != null) {
                webSocketListener.onWebSocketOpen(handshakedata);
            }
        }

        @Override
        public void onMessage(String message) {
            Log.d("WebSocket", "Received message: " + message);
            if (webSocketListener != null) {
                webSocketListener.onWebSocketMessage(message);
            }
        }

        @Override
        public void onClose(int code, String reason, boolean remote) {
            Log.d("WebSocket", "Connection closed. Reason: " + reason + " | Remote: " + remote);
            isConnected = false;
            if (webSocketListener != null) {
                webSocketListener.onWebSocketClose(code, reason, remote);
            }
        }

        @Override
        public void onError(Exception ex) {
            Log.e("WebSocket", "Error: " + ex.getMessage());
            if (webSocketListener != null) {
                webSocketListener.onWebSocketError(ex);
            }
        }
    }
}
