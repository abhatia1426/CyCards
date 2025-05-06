package com.example.androidexample.Websockets;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class WebSocketManager_AdminUpdates {

    private static WebSocketManager_AdminUpdates instance;
    private WebSocketClient webSocketClient;
    private WebSocketListener webSocketListener;

    private WebSocketManager_AdminUpdates() {}

    public static synchronized WebSocketManager_AdminUpdates getInstance() {
        if (instance == null) {
            instance = new WebSocketManager_AdminUpdates();
        }
        return instance;
    }

    public void setWebSocketListener(WebSocketListener listener) {
        this.webSocketListener = listener;
    }

    public void removeWebSocketListener() {
        this.webSocketListener = null;
    }

    public WebSocketListener getWebSocketListener() {
        return this.webSocketListener;
    }

    public void connectWebSocket(String serverUrl) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            Log.d("AdminWS", "WebSocket already connected.");
            return;
        }

        try {
            URI uri = URI.create(serverUrl);
            webSocketClient = new WebSocketClient(uri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d("AdminWS", "WebSocket connected");
                    if (webSocketListener != null) {
                        webSocketListener.onWebSocketOpen(handshakedata);
                    }
                }

                @Override
                public void onMessage(String message) {
                    Log.d("AdminWS", "Received: " + message);
                    if (webSocketListener != null) {
                        webSocketListener.onWebSocketMessage(message);
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d("AdminWS", "Closed: " + reason);
                    if (webSocketListener != null) {
                        webSocketListener.onWebSocketClose(code, reason, remote);
                    }
                }

                @Override
                public void onError(Exception ex) {
                    Log.e("AdminWS", "WebSocket error", ex);
                    if (webSocketListener != null) {
                        webSocketListener.onWebSocketError(ex);
                    }
                }
            };

            webSocketClient.connect();
        } catch (Exception e) {
            Log.e("AdminWS", "Failed to connect WebSocket", e);
        }
    }

    public void disconnectWebSocket() {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.close();
        }
    }

    public boolean isConnected() {
        return webSocketClient != null && webSocketClient.isOpen();
    }

    public void sendMessage(String message) {
        if (isConnected()) {
            webSocketClient.send(message);
        } else {
            Log.w("AdminWS", "Attempted to send message while WebSocket was not open.");
        }
    }
}
