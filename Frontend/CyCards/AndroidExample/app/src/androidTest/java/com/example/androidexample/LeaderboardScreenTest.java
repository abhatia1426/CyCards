package com.example.androidexample;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.Home.Leaderboard.LeaderboardScreen;
import com.example.androidexample.R;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class LeaderboardScreenTest {

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("USERNAME", "testuser");
        editor.apply();
    }

    @Test
    public void testLeaderboardScreen_uiElementsPresent() {
        ActivityScenario<LeaderboardScreen> scenario = ActivityScenario.launch(LeaderboardScreen.class);

        scenario.onActivity(screen -> {
            assertNotNull(screen.findViewById(R.id.leaderboardRecycler));
            assertNotNull(screen.findViewById(R.id.current_rank_pfp));
            assertNotNull(screen.findViewById(R.id.current_rank_username));
            assertNotNull(screen.findViewById(R.id.current_rank_wins));
            assertNotNull(screen.findViewById(R.id.current_rank_number));
            assertNotNull(screen.findViewById(R.id.back_button));
        });
    }

    @Test
    public void testLeaderboardScreen_dataFetchesWithoutCrashing() {
        ActivityScenario<LeaderboardScreen> scenario = ActivityScenario.launch(LeaderboardScreen.class);

        scenario.onActivity(screen -> {
            // Simple confirmation it didn't crash
            assertNotNull(screen);
        });
    }
}
