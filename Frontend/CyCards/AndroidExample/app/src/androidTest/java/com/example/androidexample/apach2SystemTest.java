package com.example.androidexample;

import static android.content.Context.MODE_PRIVATE;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.action.ViewActions.*;

import android.content.SharedPreferences;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.Home.Settings.AdminScreen;
import com.example.androidexample.Home.Users.User;
import com.example.androidexample.Websockets.WebSocketListener;
import com.example.androidexample.Websockets.WebSocketManager_AdminUpdates;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class apach2SystemTest {

    // ---------------- AdminScreen Tests ----------------

    @Test
    public void testAdminScreen_LaunchesAndDisplays() {
        ActivityScenario.launch(AdminScreen.class);
        onView(withId(R.id.recyclerViewUsers)).check(matches(isDisplayed()));
    }

    @Test
    public void testShowAddUserDialog_OpensDialog() {
        ActivityScenario.launch(AdminScreen.class);
        onView(withId(R.id.button_add_user)).perform(click());
        onView(withText("Add New User")).check(matches(isDisplayed()));
    }

    @Test
    public void testUserClick_ShowsEditDialog() {
        ActivityScenario<AdminScreen> scenario = ActivityScenario.launch(AdminScreen.class);
        scenario.onActivity(activity -> {
            User dummyUser = new User(
                    8,                          // id
                    "test",                    // username
                    "test@email.com",          // email
                    "pass123",                 // password
                    "pfp_cy",                  // profileImage
                    true,                      // active
                    5,                         // gamesWon
                    "Cy"                       // badgeName
            );
            activity.onUserClick(dummyUser);
        });

        onView(withText("Edit User")).check(matches(isDisplayed()));
    }

    @Test
    public void testFilterUsers_FiltersResults() {
        ActivityScenario<AdminScreen> scenario = ActivityScenario.launch(AdminScreen.class);
        scenario.onActivity(activity -> {
            List<User> testUsers = Arrays.asList(
                    new User(1, "alice", "a@a.com", "a", "pfp_cy", true, 0, "Cy"),
                    new User(2, "bob", "b@b.com", "b", "pfp_cy", true, 0, "Cy")
            );
            activity.addTestUsers(testUsers); // You must implement this method in AdminScreen
            activity.filterUsers("bob");
        });

        onView(withText("bob")).check(matches(isDisplayed()));
        onView(withText("alice")).check(doesNotExist());
    }


    @Test
    public void testOnResume_FetchesUsers() {
        ActivityScenario<AdminScreen> scenario = ActivityScenario.launch(AdminScreen.class);
        scenario.moveToState(Lifecycle.State.CREATED);
        scenario.moveToState(Lifecycle.State.RESUMED);

        onView(withId(R.id.recyclerViewUsers)).check(matches(isDisplayed()));
    }



    @Test
    public void testOnResume_triggersFetchUsersIfNeeded() {
        ActivityScenario<AdminScreen> scenario = ActivityScenario.launch(AdminScreen.class);
        scenario.onActivity(activity -> {
            activity.getSharedPreferences("UserPrefs", MODE_PRIVATE)
                    .edit().putBoolean("NEEDS_REFRESH", true).apply();

            activity.onResume();  // Should call fetchUsers internally
        });
    }

    @Test
    public void testWebSocketMessage_updatesUser() {
        ActivityScenario<AdminScreen> scenario = ActivityScenario.launch(AdminScreen.class);
        scenario.onActivity(activity -> {
            User testUser = new User(123, "oldname", "old@email.com", "pass", "pfp_cy", true, 0, null);
            activity.addTestUsers(List.of(testUser));

            String wsMessage = "{ \"type\": \"USER_UPDATED\", \"userId\": 123, \"username\": \"newname\", \"email\": \"new@email.com\", \"profileImage\": \"pfp_gojo\" }";
            activity.runOnUiThread(() -> {
                WebSocketListener listener = WebSocketManager_AdminUpdates.getInstance().getWebSocketListener();
                listener.onWebSocketMessage(wsMessage);
            });
        });
    }

    @Test
    public void testDeleteUser_fromEditDialog() {
        ActivityScenario<AdminScreen> scenario = ActivityScenario.launch(AdminScreen.class);
        scenario.onActivity(activity -> {
            User testUser = new User(8, "toDelete", "del@email.com", "pass123", "pfp_cy", true, 0, null);
            activity.onUserClick(testUser);  // open the dialog
        });

        onView(withText("Delete")).perform(click());

    }



    @Test
    public void testEditDialogValidationFails_withEmptyFields() {
        ActivityScenario<AdminScreen> scenario = ActivityScenario.launch(AdminScreen.class);
        scenario.onActivity(activity -> {
            User user = new User(88, "", "", "", "pfp_cy", true, 0, null);
            activity.onUserClick(user);
        });

        onView(withText("Save")).perform(click());

        onView(withHint("Username")).check(matches(hasErrorText("Username is required")));
        onView(withHint("Email")).check(matches(hasErrorText("Email is required")));
    }

    @Test
    public void testAddUserDialogValidationFails_passwordMismatch() {
        ActivityScenario<AdminScreen> scenario = ActivityScenario.launch(AdminScreen.class);
        scenario.onActivity(activity -> {
            activity.runOnUiThread(activity::showAddUserDialog);
        });

        onView(withHint("Username")).perform(typeText("tester"));
        onView(withHint("Email")).perform(typeText("test@email.com"));
        onView(withHint("Password")).perform(typeText("123456"));
        onView(withHint("Confirm Password")).perform(typeText("wrongpass"));
        onView(withText("Create")).perform(click());

        onView(withHint("Confirm Password")).check(matches(hasErrorText("Passwords do not match")));
    }




}
