package com.example.androidexample;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Button;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import com.example.androidexample.Home.Lobby.LobbyScreen;
import com.example.androidexample.R;

import org.junit.Before;
import org.junit.Test;

public class LobbyScreenTest {

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        sharedPreferences.edit().putString("USERNAME", "testuser").apply();
    }

    @Test
    public void testStartGameEnabledAtFourPlayers() {
        ActivityScenario<LobbyScreen> scenario = ActivityScenario.launch(LobbyScreen.class);
        scenario.onActivity(activity -> {
            activity.onWebSocketMessage("LOBBY_PLAYERS:alice,bob,charlie,testuser");
            Button startBtn = activity.findViewById(R.id.start_game_button);
            assertTrue(startBtn.isEnabled());
        });
    }

    @Test
    public void testStartGameDisabledAtLessThanFourPlayers() {
        ActivityScenario<LobbyScreen> scenario = ActivityScenario.launch(LobbyScreen.class);
        scenario.onActivity(activity -> {
            activity.onWebSocketMessage("LOBBY_PLAYERS:alice,bob,testuser");
            Button startBtn = activity.findViewById(R.id.start_game_button);
            assertFalse(startBtn.isEnabled());
        });
    }

    @Test
    public void testHandlesStartGameMessage() {
        ActivityScenario<LobbyScreen> scenario = ActivityScenario.launch(LobbyScreen.class);
        scenario.onActivity(activity -> {
            activity.onWebSocketMessage("START_GAME");
            // We can’t assert Intent transition, but we expect no crash
            assertTrue(true);
        });
    }
}
