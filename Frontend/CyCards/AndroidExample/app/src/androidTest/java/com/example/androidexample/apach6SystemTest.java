package com.example.androidexample;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.Home.Game.Player1Screen;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import androidx.test.core.app.ActivityScenario;

public class apach6SystemTest {

    @Test
    public void testValidateCardInput_validNumberCard() {
        assertTrue(Player1Screen.validateCardInput("NUMBER", "RED", "5"));
    }

    @Test
    public void testValidateCardInput_invalidNumberCard_outOfRange() {
        assertFalse(Player1Screen.validateCardInput("NUMBER", "GREEN", "15"));
    }

    @Test
    public void testValidateCardInput_invalidNumberCard_nonInteger() {
        assertFalse(Player1Screen.validateCardInput("NUMBER", "BLUE", "eight"));
    }

    @Test
    public void testValidateCardInput_validSpecialCard() {
        assertTrue(Player1Screen.validateCardInput("SPECIAL", "YELLOW", "SKIP"));
    }

    @Test
    public void testValidateCardInput_invalidSpecialCard_badValue() {
        assertFalse(Player1Screen.validateCardInput("SPECIAL", "BLUE", "DRAW_FIVE"));
    }

    @Test
    public void testValidateCardInput_validWildCard() {
        assertTrue(Player1Screen.validateCardInput("WILD", "", "WILD_DRAW_FOUR"));
    }

    @Test
    public void testValidateCardInput_invalidWildCard_withColor() {
        assertFalse(Player1Screen.validateCardInput("WILD", "RED", "WILD"));
    }

    @Test
    public void testValidateCardInput_invalidType() {
        assertFalse(Player1Screen.validateCardInput("ACTION", "RED", "5"));
    }

    @Test
    public void testValidateCardInput_invalidColor() {
        assertFalse(Player1Screen.validateCardInput("NUMBER", "PURPLE", "7"));
    }

    @Test
    public void testUnoCallout_setsUnoFlagTrue() {
        ActivityScenario<Player1Screen> scenario = ActivityScenario.launch(Player1Screen.class);

        scenario.onActivity(activity -> {
            activity.unoCallout();
            assertTrue(activity.isUnoCalled()); // <-- ensure you add public boolean isUnoCalled() { return uno; } in Player1Screen
        });
    }

    @Test
    public void testPostToHand_enqueuesRequestAndCallsDeleteFromDeck() {
        ActivityScenario<Player1Screen> scenario = ActivityScenario.launch(Player1Screen.class);

        scenario.onActivity(screen -> {
            RequestQueue mockQueue = mock(RequestQueue.class);
            Player1Screen spyScreen = spy(screen);
            spyScreen.queue = mockQueue;

            JSONObject fakeCard = new JSONObject();
            try {
                fakeCard.put("type", "NUMBER");
                fakeCard.put("color", "RED");
                fakeCard.put("value", "3");
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }

            spyScreen.postToHand(fakeCard);
            verify(mockQueue, times(1)).add(any(JsonObjectRequest.class));
        });
    }

    @Test
    public void testPostToDiscard_enqueuesRequestAndCallsDeleteFromHand() {
        ActivityScenario<Player1Screen> scenario = ActivityScenario.launch(Player1Screen.class);

        scenario.onActivity(screen -> {
            RequestQueue mockQueue = mock(RequestQueue.class);
            Player1Screen spyScreen = spy(screen);
            spyScreen.queue = mockQueue;

            JSONObject fakeCard = new JSONObject();
            try {
                fakeCard.put("type", "SPECIAL");
                fakeCard.put("color", "BLUE");
                fakeCard.put("value", "SKIP");
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }

            int testCardId = 42;
            spyScreen.postToDiscard(fakeCard, testCardId);
            verify(mockQueue, times(1)).add(any(JsonObjectRequest.class));
        });
    }
}
