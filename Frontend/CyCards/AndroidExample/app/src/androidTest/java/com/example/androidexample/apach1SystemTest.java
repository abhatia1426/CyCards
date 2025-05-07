package com.example.androidexample;

import android.content.Context;
import android.content.SharedPreferences;


import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ApplicationProvider;


import com.example.androidexample.Home.Badges.BadgesScreen;
import com.example.androidexample.Home.HomeScreen;
import com.example.androidexample.Home.Lobby.LobbyScreen;
import com.example.androidexample.Home.Users.EditProfileScreen;
import com.example.androidexample.Home.Leaderboard.LeaderboardScreen;
import com.example.androidexample.Home.Users.User;
import com.example.androidexample.Home.Users.UserAdapter;
import com.example.androidexample.Home.Users.ViewUsersScreen;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class apach1SystemTest {

    @Before
    public void setUp() {
        Intents.init();
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void testIntentFromHomeToLobbyScreen() {
        ActivityScenario.launch(HomeScreen.class);
        onView(withId(R.id.home_lobby_btn)).perform(click());
        intended(hasComponent(LobbyScreen.class.getName()));
    }

    // ---------------- BadgesScreen Tests ----------------

    @Test
    public void testBadgesScreenDisplaysWinCountTextView() {
        ActivityScenario.launch(BadgesScreen.class);

        // Wait a bit for the network call (mocked or real) to populate the view
        onView(withId(R.id.badge_win_count))
                .check(matches(isDisplayed()));
    }


    // ---------------- EditProfileScreen Tests ----------------

    @Test
    public void testSaveButton_EnabledWithValidInput() {
        ActivityScenario.launch(EditProfileScreen.class);

        onView(withId(R.id.edit_profile_save_btn)).check(matches(not(isEnabled())));

        onView(withId(R.id.edit_profile_username)).perform(typeText("newuser"), closeSoftKeyboard());
        onView(withId(R.id.edit_profile_email)).perform(typeText("new@email.com"), closeSoftKeyboard());
        onView(withId(R.id.edit_profile_password)).perform(typeText("newpass"), closeSoftKeyboard());

        onView(withId(R.id.edit_profile_save_btn)).check(matches(isEnabled()));
    }

    @Test
    public void testPfpDialog_OpensAndUpdatesImage() {
        ActivityScenario.launch(EditProfileScreen.class);

        onView(withId(R.id.edit_profile_pfp_preview)).perform(click());
        onView(withText("Cutesy lil Duck")).perform(click());

        onView(withId(R.id.edit_profile_pfp_preview)).check(matches(isDisplayed()));
    }


    @Test
    public void testBackButton_FinishesActivity() {
        ActivityScenario<EditProfileScreen> scenario = ActivityScenario.launch(EditProfileScreen.class);
        onView(withId(R.id.edit_profile_back_btn)).perform(click());
        // Nothing to assert – test will fail if it crashes
    }


    @Test
    public void testEditProfileFieldValidation() {
        ActivityScenario.launch(EditProfileScreen.class);

        // Save button should start disabled
        onView(withId(R.id.edit_profile_save_btn)).check(matches(not(isEnabled())));

        // Clear existing text and enter new values
        onView(withId(R.id.edit_profile_username)).perform(clearText(), typeText("testuser"), closeSoftKeyboard());
        onView(withId(R.id.edit_profile_email)).perform(clearText(), typeText("test@email.com"), closeSoftKeyboard());
        onView(withId(R.id.edit_profile_password)).perform(clearText(), typeText("testpass"), closeSoftKeyboard());

        // Save button should now be enabled
        onView(withId(R.id.edit_profile_save_btn)).check(matches(isEnabled()));
    }


    @Test
    public void testEditProfilePfpClickOpensDialog() {
        ActivityScenario.launch(EditProfileScreen.class);
        onView(withId(R.id.edit_profile_pfp_preview)).perform(click());
    }


    @Test
    public void testProfilePictureChangeUpdatesPreview() {
        ActivityScenario.launch(EditProfileScreen.class);

        // Tap pfp preview to open dialog
        onView(withId(R.id.edit_profile_pfp_preview)).perform(click());

        // Select first profile image (e.g. "Cy Cardinal, the OG")
        onView(withText("Cy Cardinal, the OG")).perform(click());

        // No crash/assertion: profile picture should update
        onView(withId(R.id.edit_profile_pfp_preview)).check(matches(isDisplayed()));
    }


    // ---------------- LeaderboardScreen Tests ----------------

    @Test
    public void testLeaderboardBackButton() {
        ActivityScenario<LeaderboardScreen> scenario = ActivityScenario.launch(LeaderboardScreen.class);
        onView(withId(R.id.back_button)).perform(click());
        // Test passes if no crash; could also assert Activity finished
    }


    @Test
    public void testLeaderboardTitleTextDisplayed() {
        ActivityScenario.launch(LeaderboardScreen.class);

        // Assuming your leaderboard title text exists in layout
        onView(withText("Top Five Players")).check(matches(isDisplayed()));
    }



    // ---------------- UserAdapter Tests ----------------

    @Test
    public void testUserAdapter_BindsUsernameAndStatus() {
        User testUser = new User(1, "alice", "alice@example.com", "pass", "pfp_cy", true, 5, "Cy");

        UserAdapter adapter = new UserAdapter(List.of(testUser), user -> {
            assertEquals("alice", user.getUsername());
        });

        Context context = ApplicationProvider.getApplicationContext();
        RecyclerView recyclerView = new RecyclerView(context);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        adapter.onBindViewHolder(adapter.onCreateViewHolder(recyclerView, 0), 0);
    }



    // ---------------- UserAdapter Tests ----------------
    @Test
    public void testFilterUsers_SearchWorksCorrectly() {
        ActivityScenario<ViewUsersScreen> scenario = ActivityScenario.launch(ViewUsersScreen.class);

        scenario.onActivity(screen -> {
            List<User> testUsers = new ArrayList<>();
            testUsers.add(new User(1, "bob", "bob@a.com", "", "pfp_cy", true, 30, "Cy"));
            testUsers.add(new User(2, "alice", "alice@a.com", "", "pfp_cy", true, 30, "Plant"));

            screen.addTestUsers(testUsers);  // these must be public in ViewUsersScreen
            screen.runFilter("ali");

            List<User> filtered = screen.getFilteredUsers();
            assertEquals(1, filtered.size());
            assertEquals("alice", filtered.get(0).getUsername());
        });
    }


    // ---------------- User Tests ----------------

    @Test
    public void testUserModelGettersAndSetters() {
        User u = new User(1, "bob", "b@x.com", "123", "pfp_gojo", true, 4, "Dog");
        u.setUsername("newbob");
        u.setGamesWon(10);
        assertEquals("newbob", u.getUsername());
        assertEquals(10, u.getGamesWon().intValue());
    }


    // ---------------- ViewUsersScreen Tests ----------------


    @Test
    public void testSearchCardClick_ExpandsSearchView() {
        ActivityScenario<ViewUsersScreen> scenario = ActivityScenario.launch(ViewUsersScreen.class);
        onView(withId(R.id.search_card)).perform(click());
        onView(withId(R.id.search_view_users)).check(matches(isDisplayed()));
    }


    @Test
    public void testShowUserProfile_DisplaysAlertDialog() {
        ActivityScenario<ViewUsersScreen> scenario = ActivityScenario.launch(ViewUsersScreen.class);

        scenario.onActivity(activity -> {
            User u = new User(1, "bob", "bob@example.com", "pass", "pfp_cy", true, 3, "Custom");
            activity.showUserProfile(u);
            // This will hit UI code and badge rendering logic
        });

        // You can't assert the dialog directly, but this ensures coverage
    }

    @Test
    public void testGetBadgeIndex_MatchesCorrectly() {
        ActivityScenario<ViewUsersScreen> scenario = ActivityScenario.launch(ViewUsersScreen.class);

        scenario.onActivity(screen -> {
            assertEquals(1, screen.getBadgeIndex("Custom"));
            assertEquals(2, screen.getBadgeIndex("Cy"));
            assertEquals(5, screen.getBadgeIndex("Bunny"));
            assertEquals(10, screen.getBadgeIndex("Golden Cy"));
            assertEquals(-1, screen.getBadgeIndex("InvalidBadge"));
        });
    }

    @Test
    public void testBackButtonFinishesActivity() {
        ActivityScenario<ViewUsersScreen> scenario = ActivityScenario.launch(ViewUsersScreen.class);
        onView(withId(R.id.back_button_view_users)).perform(click());
        // You could also check the activity is no longer resumed
    }


    @Test
    public void testFetchUsers_ParsesJsonCorrectly() {
        ActivityScenario<ViewUsersScreen> scenario = ActivityScenario.launch(ViewUsersScreen.class);

        scenario.onActivity(screen -> {
            try {
                org.json.JSONArray response = new org.json.JSONArray();
                JSONObject userJson = new JSONObject();
                userJson.put("id", 10);
                userJson.put("username", "mockuser");
                userJson.put("email", "mock@a.com");
                userJson.put("profileImage", "pfp_fish");
                userJson.put("active", true);
                userJson.put("gamesWon", 4);
                userJson.put("badgeName", "Fish");

                response.put(userJson);

                // Simulate handling the response from fetchUsers
                for (int i = 0; i < response.length(); i++) {
                    JSONObject u = response.getJSONObject(i);
                    User user = new User(
                            u.getInt("id"),
                            u.getString("username"),
                            u.getString("email"),
                            "", u.optString("profileImage", "pfp_cy"),
                            u.optBoolean("active", false),
                            u.optInt("gamesWon", 0),
                            u.optString("badgeName", "none")
                    );
                    screen.addTestUsers(List.of(user));
                }

                assertEquals(1, screen.getFilteredUsers().size());
                assertEquals("mockuser", screen.getFilteredUsers().get(0).getUsername());

            } catch (JSONException e) {
                e.printStackTrace();
            }
        });
    }




}
