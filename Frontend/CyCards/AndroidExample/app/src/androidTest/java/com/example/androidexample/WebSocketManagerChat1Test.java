package com.example.androidexample;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.util.Log;

import com.example.androidexample.Websockets.WebSocketListener;
import com.example.androidexample.Websockets.WebSocketManagerChat1;

import org.java_websocket.handshake.ServerHandshake;
import org.junit.Before;
import org.junit.Test;

public class WebSocketManagerChat1Test {

    private WebSocketManagerChat1 manager;
    private WebSocketListener mockListener;

    @Before
    public void setUp() {
        manager = WebSocketManagerChat1.getInstance();
        mockListener = mock(WebSocketListener.class);
        manager.setWebSocketListener(mockListener);
    }

    @Test
    public void testSetWebSocketListener_assignsCorrectly() {
        manager.setWebSocketListener(mockListener);
        // Not directly verifiable, but we avoid NPEs on listener usage
        manager.removeWebSocketListener(); // cleanup
    }

    @Test
    public void testRemoveWebSocketListener_setsToNull() {
        manager.removeWebSocketListener();
        manager.sendMessage("Test"); // Should not throw even though listener is null
    }

    @Test
    public void testSendMessage_beforeConnection_doesNotCrash() {
        manager.sendMessage("Test message without connection"); // Should be safely ignored
    }

    @Test
    public void testDisconnectWebSocket_beforeConnection_doesNotCrash() {
        manager.disconnectWebSocket(); // Should be safely ignored
    }

    @Test
    public void testSingleton_returnsSameInstance() {
        WebSocketManagerChat1 instance1 = WebSocketManagerChat1.getInstance();
        WebSocketManagerChat1 instance2 = WebSocketManagerChat1.getInstance();
        assertSame(instance1, instance2);
    }
}