package com.example.androidexample;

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

    public void connectWebSocket(String serverUrl) {
        try {
            URI uri = URI.create(serverUrl);
            webSocketClient = new WebSocketClient(uri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d("AdminWS", "Connected");
                    if (webSocketListener != null) webSocketListener.onWebSocketOpen(handshakedata);
                }

                @Override
                public void onMessage(String message) {
                    Log.d("AdminWS", "Message: " + message);
                    if (webSocketListener != null) webSocketListener.onWebSocketMessage(message);
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d("AdminWS", "Closed: " + reason);
                    if (webSocketListener != null) webSocketListener.onWebSocketClose(code, reason, remote);
                }

                @Override
                public void onError(Exception ex) {
                    Log.e("AdminWS", "Error: ", ex);
                    if (webSocketListener != null) webSocketListener.onWebSocketError(ex);
                }
            };
            webSocketClient.connect();
        } catch (Exception e) {
            Log.e("AdminWS", "WebSocket error", e);
        }
    }

    public void disconnect() {
        if (webSocketClient != null) webSocketClient.close();
    }

    public boolean isConnected() {
        return webSocketClient != null && webSocketClient.isOpen();
    }
}
