package com.example.androidexample;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.content.Intent;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.Home.Game.ChatScreen1;
import com.example.androidexample.Home.Game.Player1Screen;
import com.example.androidexample.Websockets.WebSocketListener;
import com.example.androidexample.Websockets.WebSocketManager_LobbyScreen;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

@RunWith(AndroidJUnit4.class)
public class apach5SystemTest {

    @Mock
    WebSocketListener mockListener;

    private AutoCloseable closeable;
    private WebSocketManager_LobbyScreen lobbyManager;

    @Rule
    public ActivityTestRule<Player1Screen> activityRule =
            new ActivityTestRule<>(Player1Screen.class, true, false);

    @Before
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        lobbyManager = WebSocketManager_LobbyScreen.getInstance();
        lobbyManager.setWebSocketListener(mockListener);
    }

    @After
    public void tearDown() throws Exception {
        closeable.close();
        lobbyManager.removeWebSocketListener();
        lobbyManager.disconnectWebSocket();
    }

    // ---------- WebSocketManager Tests ----------

    @Test
    public void testSingletonInstance_isSame() {
        WebSocketManager_LobbyScreen anotherInstance = WebSocketManager_LobbyScreen.getInstance();
        assertSame(lobbyManager, anotherInstance);
    }

    @Test
    public void testSetAndRemoveListener_doesNotThrow() {
        lobbyManager.setWebSocketListener(mockListener);
        lobbyManager.removeWebSocketListener();
    }

    @Test
    public void testConnectWithInvalidUrl_doesNotCrash() {
        try {
            lobbyManager.connectWebSocket("invalid-url");
        } catch (Exception e) {
            fail("connectWebSocket should not throw an exception with invalid URL");
        }
    }

    @Test
    public void testSendMessageWithoutConnection_doesNotCrash() {
        try {
            lobbyManager.sendMessage("test");
        } catch (Exception e) {
            fail("sendMessage should not throw when not connected");
        }
    }

    @Test
    public void testDisconnectWithoutConnection_doesNotCrash() {
        try {
            lobbyManager.disconnectWebSocket();
        } catch (Exception e) {
            fail("disconnectWebSocket should not throw an exception");
        }
    }

    // ---------- Player1Screen Tests ----------

    @Test
    public void testUnoCallout_sendsPostRequest() {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        RequestQueue mockQueue = mock(RequestQueue.class);
        activity.queue = mockQueue;

        activity.unoCallout();

        ArgumentCaptor<JsonObjectRequest> captor = ArgumentCaptor.forClass(JsonObjectRequest.class);
        verify(mockQueue, times(1)).add(captor.capture());

        JsonObjectRequest request = captor.getValue();
        assertEquals("http://coms-3090-044.class.las.iastate.edu:8080/api/hands/game/1/call-uno", request.getUrl());
    }

    @Test
    public void testValidateCardInput_valid() {
        Player1Screen activity = activityRule.launchActivity(new Intent().putExtra("USERNAME", "tester"));
        boolean result = activity.validateCardInput("WILD", "", "WILD_DRAW_FOUR");
        assertTrue(result);
    }

    @Test
    public void testValidateCardInput_invalid() {
        Player1Screen activity = activityRule.launchActivity(new Intent().putExtra("USERNAME", "tester"));
        boolean result = activity.validateCardInput("SPECIAL", "RED", "FLIP");
        assertFalse(result);
    }

    @Test
    public void testPostToDiscard_addsJsonObjectRequest() throws JSONException {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        RequestQueue mockQueue = mock(RequestQueue.class);
        activity.queue = mockQueue;

        JSONObject card = new JSONObject();
        card.put("color", "RED");
        card.put("value", "5");

        activity.postToDiscard(card, 123);

        ArgumentCaptor<JsonObjectRequest> captor = ArgumentCaptor.forClass(JsonObjectRequest.class);
        verify(mockQueue, times(1)).add(captor.capture());

        JsonObjectRequest request = captor.getValue();
        assertEquals("http://coms-3090-044.class.las.iastate.edu:8080/api/discard-piles", request.getUrl());
    }

    @Test
    public void testClearDiscard_addsStringRequestAndPostsAfter() throws JSONException {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        RequestQueue mockQueue = mock(RequestQueue.class);
        activity.queue = mockQueue;

        JSONObject card = new JSONObject();
        card.put("color", "BLUE");
        card.put("value", "SKIP");

        activity.clearDiscard(card, 456);

        ArgumentCaptor<StringRequest> captor = ArgumentCaptor.forClass(StringRequest.class);
        verify(mockQueue, times(1)).add(captor.capture());

        StringRequest request = captor.getValue();
        assertEquals("http://coms-3090-044.class.las.iastate.edu:8080/api/discard-piles", request.getUrl());
        assertEquals(Request.Method.DELETE, request.getMethod());
    }


    @Test
    public void testGotoChat_startsChatScreenWithCorrectUsername() {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        // Spy on activity to intercept startActivity()
        Player1Screen spyActivity = spy(activity);
        doNothing().when(spyActivity).startActivity(any(Intent.class));

        spyActivity.gotoChat();

        ArgumentCaptor<Intent> intentCaptor = ArgumentCaptor.forClass(Intent.class);
        verify(spyActivity).startActivity(intentCaptor.capture());

        Intent launchedIntent = intentCaptor.getValue();
        assertEquals(ChatScreen1.class.getName(), launchedIntent.getComponent().getClassName());
        assertEquals("tester", launchedIntent.getStringExtra("USERNAME"));
    }



    @Test
    public void testUpdateHand_sendsGetRequest() {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        RequestQueue mockQueue = mock(RequestQueue.class);
        activity.queue = mockQueue;

        activity.updateHand(false);

        ArgumentCaptor<JsonArrayRequest> captor = ArgumentCaptor.forClass(JsonArrayRequest.class);
        verify(mockQueue).add(captor.capture());

        JsonArrayRequest request = captor.getValue();
        assertEquals("http://coms-3090-044.class.las.iastate.edu:8080/api/hands", request.getUrl());
        assertEquals(Request.Method.GET, request.getMethod());
    }


    @Test
    public void testDrawCardSequence_sendsGetRequestForCard() {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        RequestQueue mockQueue = mock(RequestQueue.class);
        activity.queue = mockQueue;

        activity.drawCardSequence();

        ArgumentCaptor<JsonObjectRequest> captor = ArgumentCaptor.forClass(JsonObjectRequest.class);
        verify(mockQueue).add(captor.capture());

        JsonObjectRequest request = captor.getValue();
        assertEquals("http://coms-3090-044.class.las.iastate.edu:8080/api/cards", request.getUrl());
        assertEquals(Request.Method.GET, request.getMethod());
    }



    @Test
    public void testPlayCardSequence_fetchesCardById() {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        RequestQueue mockQueue = mock(RequestQueue.class);
        activity.queue = mockQueue;

        int testCardId = 42;
        activity.playCardSequence(testCardId);

        ArgumentCaptor<JsonObjectRequest> captor = ArgumentCaptor.forClass(JsonObjectRequest.class);
        verify(mockQueue).add(captor.capture());

        JsonObjectRequest request = captor.getValue();
        assertEquals("http://coms-3090-044.class.las.iastate.edu:8080/api/hands/42", request.getUrl());
        assertEquals(Request.Method.GET, request.getMethod());
    }


    @Test
    public void testPostToHand_addsPostRequestWithCorrectUrlAndBody() throws JSONException {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        RequestQueue mockQueue = mock(RequestQueue.class);
        activity.queue = mockQueue;

        JSONObject newCard = new JSONObject();
        newCard.put("color", "GREEN");
        newCard.put("value", "2");

        activity.postToHand(newCard); // Make sure it's public or @VisibleForTesting

        ArgumentCaptor<JsonObjectRequest> captor = ArgumentCaptor.forClass(JsonObjectRequest.class);
        verify(mockQueue).add(captor.capture());

        JsonObjectRequest request = captor.getValue();
        assertEquals("http://coms-3090-044.class.las.iastate.edu:8080/api/hands", request.getUrl());
        assertEquals(Request.Method.POST, request.getMethod());
    }



    @Test
    public void testShowPlayCardDialog_validInput_callsPlayCardSequence() {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        // Use a partial spy, but make sure the base activity is bound to the UI thread and context
        Player1Screen spyActivity = spy(activity);

        // Replace playCardSequence with a no-op to avoid unintended side effects
        doNothing().when(spyActivity).playCardSequence(42);

        // Now safely trigger the dialog from the real UI thread
        activity.runOnUiThread(() -> {
            spyActivity.showPlayCardDialog();
        });

        // Simulate typing "42" into the dialog input field and clicking "Play"
        Espresso.onView(ViewMatchers.withHint("Enter Card ID"))
                .perform(ViewActions.replaceText("42"));

        Espresso.onView(ViewMatchers.withText("Play"))
                .perform(ViewActions.click());

        // Verify method call
        verify(spyActivity, timeout(1000)).playCardSequence(42);
    }



    @Test
    public void testShowPlayCardDialog_validCardId_triggersPlayCardSequence() {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        activity.runOnUiThread(() -> {
            activity.showPlayCardDialog();
        });

        // Enter "42" and press "Play"
        Espresso.onView(ViewMatchers.withHint("Enter Card ID"))
                .perform(ViewActions.replaceText("42"));
        Espresso.onView(ViewMatchers.withText("Play"))
                .perform(ViewActions.click());

        // Verify card ID was passed
        assertEquals(42, activity.lastPlayedCardId);
    }


    @Test
    public void testDeleteFromHand_addsCorrectDeleteRequest() {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        RequestQueue mockQueue = mock(RequestQueue.class);
        activity.queue = mockQueue;

        int testCardId = 99;
        activity.deleteFromHand(testCardId);

        ArgumentCaptor<StringRequest> captor = ArgumentCaptor.forClass(StringRequest.class);
        verify(mockQueue, times(1)).add(captor.capture());

        StringRequest request = captor.getValue();
        assertEquals(Request.Method.DELETE, request.getMethod());
        assertEquals("http://coms-3090-044.class.las.iastate.edu:8080/api/hands/99", request.getUrl());
    }


    @Test
    public void testDeleteFromDeck_addsCorrectDeleteRequest() {
        Intent intent = new Intent(getInstrumentation().getTargetContext(), Player1Screen.class);
        intent.putExtra("USERNAME", "tester");
        Player1Screen activity = activityRule.launchActivity(intent);

        RequestQueue mockQueue = mock(RequestQueue.class);
        activity.queue = mockQueue;

        int testCardId = 5;
        activity.deleteFromDeck(testCardId);

        ArgumentCaptor<StringRequest> captor = ArgumentCaptor.forClass(StringRequest.class);
        verify(mockQueue, times(1)).add(captor.capture());

        StringRequest request = captor.getValue();
        assertEquals(Request.Method.DELETE, request.getMethod());
        assertEquals("http://coms-3090-044.class.las.iastate.edu:8080/api/cards/5", request.getUrl());
    }




}
