package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.Home.Game.GameScreen;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class apach3SystemTest {

    // ---------------- GameScreen Tests ----------------

    @Test
    public void testGameScreen_UIElementsDisplayed() {
        ActivityScenario.launch(GameScreen.class);
        onView(withId(R.id.deckImageView)).check(matches(isDisplayed()));
        onView(withId(R.id.lastDrawnCardText)).check(matches(isDisplayed()));
        onView(withId(R.id.addCardButton)).check(matches(isDisplayed()));
        onView(withId(R.id.editCardButton)).check(matches(isDisplayed()));
        onView(withId(R.id.playerViewButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testGameScreen_ClickAddCardButton_ShowsDialog() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);
        onView(withId(R.id.addCardButton)).perform(click());
        onView(withText("Add a New Card")).check(matches(isDisplayed()));
    }

    @Test
    public void testGameScreen_ClickEditCardButton_ShowsDialog() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);
        onView(withId(R.id.editCardButton)).perform(click());
        onView(withText("Enter Card ID to Edit")).check(matches(isDisplayed()));
    }

    @Test
    public void testGameScreen_ClickPlayerViewButton_StartsActivity() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);
        onView(withId(R.id.playerViewButton)).perform(click());
        // Optional: Use intended() with Espresso Intents for verifying target activity launch
    }
}
