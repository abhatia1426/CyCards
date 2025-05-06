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
import static org.junit.Assert.assertTrue;
import static org.hamcrest.Matchers.allOf;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Spannable;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.intent.matcher.IntentMatchers;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.Home.Badges.BadgesScreen;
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
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;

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

}
