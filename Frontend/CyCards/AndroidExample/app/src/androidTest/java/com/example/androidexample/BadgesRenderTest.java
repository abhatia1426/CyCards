package com.example.androidexample;

import android.widget.GridLayout;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.Home.Badges.BadgesScreen;
import com.example.androidexample.R;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class BadgesRenderTest {

    @Test
    public void testRenderBadges_withFiveWins_showsExpectedBadges() {
        ActivityScenario<BadgesScreen> scenario = ActivityScenario.launch(BadgesScreen.class);

        scenario.onActivity(screen -> {
            int simulatedWins = 5;
            screen.renderBadges(simulatedWins);

            GridLayout grid = screen.findViewById(R.id.badge_grid);

            // Confirm 10 badge views added (1 container per badge)
            assertEquals(10, grid.getChildCount());

            // You could inspect one of the child views further if needed
        });
    }
}
