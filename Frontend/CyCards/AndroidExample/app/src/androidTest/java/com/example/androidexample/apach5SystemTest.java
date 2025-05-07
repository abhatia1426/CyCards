package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.Home.Users.EditProfileScreen;
import com.example.androidexample.R;
import com.example.androidexample.StartingScreens.LoginScreen;
import com.example.androidexample.StartingScreens.SignupScreen;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class apach5SystemTest {

    private SharedPreferences sharedPreferences;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        sharedPreferences = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        sharedPreferences.edit()
                .putString("USERNAME", "oldUser")
                .putString("EMAIL", "old@example.com")
                .putString("PASSWORD", "oldpass")
                .putString("PROFILE_IMAGE", "pfp_cy")
                .putString("CURRENT_BADGE_IMAGE", "badge_2")
                .putString("CURRENT_BADGE_NAME", "Cy")
                .putInt("gamesWon", 10)
                .putInt("USER_ID", 999)
                .apply();
    }

    @After
    public void tearDown() {
        sharedPreferences.edit().clear().apply();
    }

    @Test
    public void testApplySharedPreferences_updatesAllFields() {
        ActivityScenario<EditProfileScreen> scenario = ActivityScenario.launch(EditProfileScreen.class);

        scenario.onActivity(activity -> {
            activity.applySharedPreferences(
                    "testUser",
                    "test@example.com",
                    "testpass",
                    "pfp_gojo",
                    "badge_4",
                    "Fish"
            );

            SharedPreferences prefs = ApplicationProvider.getApplicationContext()
                    .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

            assertEquals("testUser", prefs.getString("USERNAME", ""));
            assertEquals("test@example.com", prefs.getString("EMAIL", ""));
            assertEquals("testpass", prefs.getString("PASSWORD", ""));
            assertEquals("pfp_gojo", prefs.getString("PROFILE_IMAGE", ""));
            assertEquals("badge_4", prefs.getString("CURRENT_BADGE_IMAGE", ""));
            assertEquals("Fish", prefs.getString("CURRENT_BADGE_NAME", ""));
            assertTrue(prefs.getBoolean("NEEDS_REFRESH", false));
        });
    }

    @Test
    public void testLoginButton_withValidInput_performsLogin() {
        ActivityScenario.launch(LoginScreen.class);

        // Clear any prefilled text and enter valid credentials
        onView(withId(R.id.login_username_edt)).perform(clearText(), typeText("testuser"), closeSoftKeyboard());
        onView(withId(R.id.login_password_edt)).perform(clearText(), typeText("testpass"), closeSoftKeyboard());

        // Click login button
        onView(withId(R.id.login_login_btn)).perform(click());

        // Optional: verify navigation to HomeScreen or check Toast visibility
    }


}
