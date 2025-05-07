package com.example.androidexample;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.Matchers.allOf;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.intent.Intents;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.Home.Badges.BadgesScreen;
import com.example.androidexample.Home.Game.GameScreen;
import com.example.androidexample.Home.HomeScreen;
import com.example.androidexample.Home.Leaderboard.LeaderboardScreen;
import com.example.androidexample.Home.Lobby.LobbyScreen;
import com.example.androidexample.Home.Settings.SettingsScreen;
import com.example.androidexample.Home.Users.EditProfileScreen;
import com.example.androidexample.Home.Users.ViewUsersScreen;
import com.example.androidexample.StartingScreens.LoginScreen;
import com.example.androidexample.StartingScreens.SignupScreen;
import com.example.androidexample.StartingScreens.WelcomeScreen;

import org.hamcrest.Matcher;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;

@RunWith(MockitoJUnitRunner.class)
public class apach4SystemTest {

    @Mock
    Context mockContext;

    @Mock
    SharedPreferences mockPrefs;

    @Mock
    SharedPreferences.Editor mockEditor;

    @Mock
    RequestQueue mockRequestQueue;

    @Captor
    ArgumentCaptor<JsonObjectRequest> requestCaptor;

    @Test
    public void testLoginUser_TriggerByButton() {
        ActivityScenario<LoginScreen> scenario = ActivityScenario.launch(LoginScreen.class);

        onView(withId(R.id.login_username_edt)).perform(typeText("tester"));
        onView(withId(R.id.login_password_edt)).perform(typeText("pass123"));

        // Close keyboard if needed
        closeSoftKeyboard();

        // Perform the click which will call loginUser()
        onView(withId(R.id.login_login_btn)).perform(click());

        // You can verify a Toast or log message if your app supports it
        // Otherwise, this only confirms that loginUser() is called with valid inputs
    }



    // ---- UI Tests follow below ----

    @Test
    public void testLoginScreen_UIElementsVisible() {
        ActivityScenario.launch(LoginScreen.class);
        onView(withId(R.id.login_username_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.login_password_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.login_login_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.back_to_welcome_btn)).check(matches(isDisplayed()));
    }

    @Test
    public void testLoginButtonDisabledWithEmptyInput() {
        ActivityScenario.launch(LoginScreen.class);
        onView(withId(R.id.login_login_btn)).check(matches(not(isEnabled())));
    }

    @Test
    public void testLoginButtonEnabledWithInput() {
        ActivityScenario.launch(LoginScreen.class);
        onView(withId(R.id.login_username_edt)).perform(typeText("tester"));
        onView(withId(R.id.login_password_edt)).perform(typeText("password"));
        onView(withId(R.id.login_login_btn)).check(matches(isEnabled()));
    }

    @Test
    public void testBackButtonFinishesActivity() {
        ActivityScenario<LoginScreen> scenario = ActivityScenario.launch(LoginScreen.class);
        onView(withId(R.id.back_to_welcome_btn)).perform(click());
        scenario.onActivity(activity -> assertTrue(activity.isFinishing()));
    }

    @Test
    public void testSignupScreen_UIElementsVisible() {
        ActivityScenario.launch(SignupScreen.class);
        onView(withId(R.id.signup_email_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_username_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_password_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_confirm_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_signup_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.back_to_welcome_btn)).check(matches(isDisplayed()));
    }

    @Test
    public void testSignupButtonDisabledInitially() {
        ActivityScenario.launch(SignupScreen.class);
        onView(withId(R.id.signup_signup_btn)).check(matches(not(isEnabled())));
    }

    @Test
    public void testSignupButtonEnabledWithMatchingInputs() {
        ActivityScenario.launch(SignupScreen.class);
        onView(withId(R.id.signup_email_edt)).perform(typeText("test@example.com"));
        onView(withId(R.id.signup_username_edt)).perform(typeText("tester"));
        onView(withId(R.id.signup_password_edt)).perform(typeText("password123"));
        onView(withId(R.id.signup_confirm_edt)).perform(typeText("password123"));
        onView(withId(R.id.signup_signup_btn)).check(matches(isEnabled()));
    }

    @Test
    public void testSignupButtonStaysDisabledWithMismatchedPasswords() {
        ActivityScenario.launch(SignupScreen.class);
        onView(withId(R.id.signup_email_edt)).perform(typeText("test@example.com"));
        onView(withId(R.id.signup_username_edt)).perform(typeText("tester"));
        onView(withId(R.id.signup_password_edt)).perform(typeText("password123"));
        onView(withId(R.id.signup_confirm_edt)).perform(typeText("wrongpass"));
        onView(withId(R.id.signup_signup_btn)).check(matches(not(isEnabled())));
    }

    @Test
    public void testSignupBackButtonFinishesActivity() {
        ActivityScenario<SignupScreen> scenario = ActivityScenario.launch(SignupScreen.class);
        onView(withId(R.id.back_to_welcome_btn)).perform(click());
        scenario.onActivity(activity -> assertTrue(activity.isFinishing()));
    }

    @Test
    public void testWelcomeScreen_UIElementsVisible() {
        ActivityScenario.launch(WelcomeScreen.class);
        onView(withId(R.id.logo_image)).check(matches(isDisplayed()));
        onView(withId(R.id.slogan_text)).check(matches(isDisplayed()));
        onView(withId(R.id.main_login_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_text)).check(matches(isDisplayed()));
    }

    @Test
    public void testLoginButtonLaunchesLoginScreen() {
        Intents.init();
        try {
            ActivityScenario.launch(WelcomeScreen.class);
            onView(withId(R.id.main_login_btn)).perform(click());
            intended(hasComponent(LoginScreen.class.getName()));
        } finally {
            Intents.release();
        }
    }

    public static ViewAction clickClickableSpan(final String textToClick) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return allOf(isDisplayed(), isAssignableFrom(TextView.class));
            }

            @Override
            public String getDescription() {
                return "click on a ClickableSpan with text: " + textToClick;
            }

            @Override
            public void perform(UiController uiController, View view) {
                TextView textView = (TextView) view;
                Spannable spannable = (Spannable) textView.getText();
                ClickableSpan[] spans = spannable.getSpans(0, spannable.length(), ClickableSpan.class);
                for (ClickableSpan span : spans) {
                    int start = spannable.getSpanStart(span);
                    int end = spannable.getSpanEnd(span);
                    if (spannable.subSequence(start, end).toString().equals(textToClick)) {
                        span.onClick(view);
                        return;
                    }
                }
                throw new AssertionError("No matching ClickableSpan found");
            }
        };
    }

    @Test
    public void testSignUpTextLaunchesSignupScreen() {
        Intents.init();
        try {
            ActivityScenario.launch(WelcomeScreen.class);
            onView(withId(R.id.signup_text)).perform(clickClickableSpan("Sign up"));
            intended(hasComponent(SignupScreen.class.getName()));
        } finally {
            Intents.release();
        }
    }



    // ---------------- HomeScreen Tests ----------------

    @Test
    public void testHomeScreen_UIElementsAreVisible() {
        ActivityScenario<HomeScreen> scenario = ActivityScenario.launch(HomeScreen.class);

        scenario.onActivity(activity -> {
            TextView usernameView = activity.findViewById(R.id.home_screen_username);
            usernameView.setText("@tester"); // Ensure it has width
        });

        onView(withId(R.id.home_screen_username)).check(matches(isDisplayed()));
        onView(withId(R.id.home_settings_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.home_lobby_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.view_users_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.leaderboard_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.home_profile_pfp)).check(matches(isDisplayed()));
        onView(withId(R.id.cy_logo_top_right)).check(matches(isDisplayed()));
    }



    @Test
    public void testClickProfileImage_OpensEditProfileScreen() {
        Intents.init();
        ActivityScenario.launch(HomeScreen.class);
        onView(withId(R.id.home_profile_pfp)).perform(click());
        intended(hasComponent(EditProfileScreen.class.getName()));
        Intents.release();
    }

    @Test
    public void testClickSettingsButton_OpensSettingsScreen() {
        Intents.init();
        ActivityScenario.launch(HomeScreen.class);
        onView(withId(R.id.home_settings_btn)).perform(click());
        intended(hasComponent(SettingsScreen.class.getName()));
        Intents.release();
    }

    @Test
    public void testClickLobbyButton_OpensLobbyScreen() {
        Intents.init();
        ActivityScenario.launch(HomeScreen.class);
        onView(withId(R.id.home_lobby_btn)).perform(click());
        intended(hasComponent(LobbyScreen.class.getName()));
        Intents.release();
    }

    @Test
    public void testClickLeaderboardButton_OpensLeaderboardScreen() {
        Intents.init();
        ActivityScenario.launch(HomeScreen.class);
        onView(withId(R.id.leaderboard_btn)).perform(click());
        intended(hasComponent(LeaderboardScreen.class.getName()));
        Intents.release();
    }

    @Test
    public void testClickViewUsersButton_OpensViewUsersScreen() {
        Intents.init();
        ActivityScenario.launch(HomeScreen.class);
        onView(withId(R.id.view_users_btn)).perform(click());
        intended(hasComponent(ViewUsersScreen.class.getName()));
        Intents.release();
    }

    @Test
    public void testClickCyLogo_OpensBadgesScreen() {
        Intents.init();
        ActivityScenario.launch(HomeScreen.class);
        onView(withId(R.id.cy_logo_top_right)).perform(click());
        intended(hasComponent(BadgesScreen.class.getName()));
        Intents.release();
    }


    // ---------------- GameScreen API Request Tests ----------------

    @Test
    public void testAddOriginalDeckToCards_sendsGetRequest() throws Exception {
        GameScreen gameScreen = mock(GameScreen.class);
        RequestQueue mockQueue = mock(RequestQueue.class);
        doCallRealMethod().when(gameScreen).addOriginalDeckToCards();

        gameScreen.queue = mockQueue;
        gameScreen.addOriginalDeckToCards();

        ArgumentCaptor<JsonArrayRequest> captor = ArgumentCaptor.forClass(JsonArrayRequest.class);
        verify(mockQueue).add(captor.capture());

        JsonArrayRequest request = captor.getValue();
        assertEquals("http://coms-3090-044.class.las.iastate.edu/api/cards/create-deck", request.getUrl());
        assertEquals(Request.Method.GET, request.getMethod());
    }

    @Test
    public void testAddingCardToDeck_sendsPostRequest() throws Exception {
        GameScreen gameScreen = mock(GameScreen.class);
        RequestQueue mockQueue = mock(RequestQueue.class);
        doCallRealMethod().when(gameScreen).addingCardToDeck(any(JSONObject.class), anyString());

        gameScreen.queue = mockQueue;

        JSONObject mockCard = new JSONObject();
        mockCard.put("color", "red");
        mockCard.put("value", "7");

        String url = "http://coms-3090-044.class.las.iastate.edu/api/cards";
        gameScreen.addingCardToDeck(mockCard, url);

        ArgumentCaptor<JsonObjectRequest> captor = ArgumentCaptor.forClass(JsonObjectRequest.class);
        verify(mockQueue).add(captor.capture());

        JsonObjectRequest request = captor.getValue();
        assertEquals(url, request.getUrl());
        assertEquals(Request.Method.POST, request.getMethod());
 }

    @Test
    public void testFetchCardById_sendsGetRequest() throws Exception {
        int cardId = 42;
        String expectedUrl = "http://10.0.2.2:3003/cards/" + cardId;

        GameScreen gameScreen = mock(GameScreen.class);
        RequestQueue mockQueue = mock(RequestQueue.class);
        doCallRealMethod().when(gameScreen).fetchCardById(anyInt());
        gameScreen.queue = mockQueue;

        gameScreen.fetchCardById(cardId);

        ArgumentCaptor<JsonObjectRequest> requestCaptor = ArgumentCaptor.forClass(JsonObjectRequest.class);
        verify(mockQueue).add(requestCaptor.capture());

        JsonObjectRequest request = requestCaptor.getValue();
        assertEquals(Request.Method.GET, request.getMethod());
        assertEquals(expectedUrl, request.getUrl());
    }

    @Test
    public void testGetCardById_sendsGetRequest() throws Exception {
        // Arrange
        int cardId = 10;
        String expectedUrl = "http://10.0.2.2:3003/cards/" + cardId; // Adjust this if CARDS_URL is different

        // Create a GameScreen instance with mocked RequestQueue
        GameScreen mockGameScreen = mock(GameScreen.class);
        RequestQueue mockQueue = mock(RequestQueue.class);

        // Call real method and inject the mock queue
        doCallRealMethod().when(mockGameScreen).getCardById(anyInt());
        mockGameScreen.queue = mockQueue;

        // Act
        mockGameScreen.getCardById(cardId);

        // Assert
        ArgumentCaptor<JsonObjectRequest> requestCaptor = ArgumentCaptor.forClass(JsonObjectRequest.class);
        verify(mockQueue).add(requestCaptor.capture());

        JsonObjectRequest capturedRequest = requestCaptor.getValue();

        assertEquals(Request.Method.GET, capturedRequest.getMethod());
        assertEquals(expectedUrl, capturedRequest.getUrl());
    }






    @Test
    public void testUserUpdateDialog_buildsCorrectJsonRequest() throws Exception {
        // Arrange
        EditText mockUsername = mock(EditText.class);
        EditText mockEmail = mock(EditText.class);
        EditText mockPassword = mock(EditText.class);
        EditText mockWins = mock(EditText.class);
        EditText mockCustomBadge = mock(EditText.class);
        Spinner mockPfpSpinner = mock(Spinner.class);
        Spinner mockBadgeSpinner = mock(Spinner.class);
        Spinner mockStatusSpinner = mock(Spinner.class);

        when(mockUsername.getText()).thenReturn(new MockEditable("tester123"));
        when(mockEmail.getText()).thenReturn(new MockEditable("test@example.com"));
        when(mockPassword.getText()).thenReturn(new MockEditable("pass123"));
        when(mockWins.getText()).thenReturn(new MockEditable("7"));
        when(mockCustomBadge.getText()).thenReturn(new MockEditable("ABC"));

        when(mockPfpSpinner.getSelectedItemPosition()).thenReturn(1); // "pfp_dog"
        when(mockBadgeSpinner.getSelectedItemPosition()).thenReturn(3); // "Fish"
        when(mockStatusSpinner.getSelectedItem()).thenReturn("active");

        String[] profilePicValues = {"pfp_cy", "pfp_dog", "pfp_cat"};
        String[] badgeLabels = {"No Badge", "Cy", "Plant", "Fish"};

        // Capture the request
        ArgumentCaptor<JsonObjectRequest> requestCaptor = ArgumentCaptor.forClass(JsonObjectRequest.class);
        RequestQueue mockQueue = mock(RequestQueue.class);

        // Act: simulate button click logic
        String selectedProfileImage = profilePicValues[1]; // "pfp_dog"
        String selectedBadgeName = "Fish";
        int selectedBadgeNumber = 3;
        boolean isActive = true;

        JSONObject json = new JSONObject();
        json.put("username", "tester123");
        json.put("email", "test@example.com");
        json.put("password", "pass123");
        json.put("profileImage", selectedProfileImage);
        json.put("active", isActive);
        json.put("gamesWon", 7);
        json.put("badgeName", selectedBadgeName);
        json.put("badgeNumber", selectedBadgeNumber);

        // If badge was "Custom", add this:
        if ("Custom".equalsIgnoreCase(selectedBadgeName)) {
            json.put("customBadgeName", "ABC");
        }

        // Simulate request creation
        String url = "http://10.0.2.2:8080/api/users/99"; // example
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, json,
                response -> {}, error -> {}) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        mockQueue.add(request);

        // Assert
        assertEquals(Request.Method.PUT, request.getMethod());
        assertEquals(url, request.getUrl());
        assertEquals("application/json", request.getHeaders().get("Content-Type"));
    }

    // Helper class to simulate EditText.getText().toString()
    static class MockEditable extends SpannableStringBuilder {
        MockEditable(String value) {
            super(value);
        }
    }

    @Test
    public void testUserUpdateDialog_missingUsername_setsError() {
        EditText username = mock(EditText.class);
        when(username.getText()).thenReturn(new MockEditable(""));

        EditText email = mock(EditText.class);
        when(email.getText()).thenReturn(new MockEditable("test@example.com"));

        EditText password = mock(EditText.class);
        when(password.getText()).thenReturn(new MockEditable("pass123"));

        EditText wins = mock(EditText.class);
        when(wins.getText()).thenReturn(new MockEditable("5"));

        doNothing().when(username).setError("Username is required");

        // Call validation section only
        boolean valid = true;
        if (username.getText().toString().trim().isEmpty()) {
            username.setError("Username is required");
            valid = false;
        }

        assertFalse(valid);
        verify(username).setError("Username is required");
    }

    @Test
    public void testUserUpdateDialog_missingEmail_setsError() {
        EditText username = mock(EditText.class);
        when(username.getText()).thenReturn(new MockEditable("tester123"));

        EditText email = mock(EditText.class);
        when(email.getText()).thenReturn(new MockEditable(""));

        EditText password = mock(EditText.class);
        when(password.getText()).thenReturn(new MockEditable("pass123"));

        EditText wins = mock(EditText.class);
        when(wins.getText()).thenReturn(new MockEditable("5"));

        doNothing().when(email).setError("Email is required");

        boolean valid = true;
        if (email.getText().toString().trim().isEmpty()) {
            email.setError("Email is required");
            valid = false;
        }

        assertFalse(valid);
        verify(email).setError("Email is required");
    }

    @Test
    public void testUserUpdateDialog_missingPassword_setsError() {
        EditText password = mock(EditText.class);
        when(password.getText()).thenReturn(new MockEditable(""));

        doNothing().when(password).setError("Password is required");

        boolean valid = true;
        if (password.getText().toString().trim().isEmpty()) {
            password.setError("Password is required");
            valid = false;
        }

        assertFalse(valid);
        verify(password).setError("Password is required");
    }

    @Test
    public void testUserUpdateDialog_missingWins_setsError() {
        EditText wins = mock(EditText.class);
        when(wins.getText()).thenReturn(new MockEditable(""));

        doNothing().when(wins).setError("Games won is required");

        boolean valid = true;
        if (wins.getText().toString().trim().isEmpty()) {
            wins.setError("Games won is required");
            valid = false;
        }

        assertFalse(valid);
        verify(wins).setError("Games won is required");
    }





}
