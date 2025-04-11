package com.example.androidexample;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class WebSocketManager_LobbyScreen {

    private static WebSocketManager_LobbyScreen instance;
    private WebSocketClient webSocketClient;
    private WebSocketListener listener;

    private boolean isConnected = false;

    private WebSocketManager_LobbyScreen() {}

    public static synchronized WebSocketManager_LobbyScreen getInstance() {
        if (instance == null) {
            instance = new WebSocketManager_LobbyScreen();
        }
        return instance;
    }

    public void connectWebSocket(String serverUri) {
        if (isConnected || webSocketClient != null && webSocketClient.isOpen()) {
            return;
        }

        try {
            URI uri = new URI(serverUri);

            webSocketClient = new WebSocketClient(uri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    isConnected = true;
                    if (listener != null) listener.onWebSocketOpen(handshakedata);
                }

                @Override
                public void onMessage(String message) {
                    if (listener != null) listener.onWebSocketMessage(message);
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    isConnected = false;
                    if (listener != null) listener.onWebSocketClose(code, reason, remote);
                }

                @Override
                public void onError(Exception ex) {
                    isConnected = false;
                    if (listener != null) listener.onWebSocketError(ex);
                }
            };

            webSocketClient.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void disconnectWebSocket() {
        if (webSocketClient != null) {
            webSocketClient.close();
            webSocketClient = null;
            isConnected = false;
        }
    }

    public void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
        }
    }

    public void setWebSocketListener(WebSocketListener listener) {
        this.listener = listener;
    }

    public void removeWebSocketListener() {
        this.listener = null;
    }

    public boolean isConnected() {
        return isConnected;
    }
}
