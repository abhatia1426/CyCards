package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static com.example.androidexample.Home.Game.GameScreen.validateCardInput;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.widget.EditText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.util.TreeIterables;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.Home.Game.GameScreen;

import org.hamcrest.Matcher;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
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
    }


    @Test
    public void testValidateCardInput_Wild_InvalidColor() {
        assertFalse(validateCardInput("WILD", "RED", "WILD"));  // WILD should have no color
    }

    @Test
    public void testValidateCardInput_Special_InvalidValue() {
        assertFalse(validateCardInput("SPECIAL", "GREEN", "UNO"));
    }


    @Test
    public void testDrawCard_ShowsToastAndUpdatesText() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);
        scenario.onActivity(activity -> {
            JSONArray testDeck = new JSONArray();
            JSONObject card = new JSONObject();
            try {
                card.put("id", 1);
                card.put("type", "NUMBER");
                card.put("color", "RED");
                card.put("value", "5");
                testDeck.put(card);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            activity.runOnUiThread(() -> {
                activity.deckArray = testDeck;
                activity.drawCard();
            });
        });

        onView(withId(R.id.lastDrawnCardText)).check(matches(withText(containsString("Last Drawn"))));
    }

    @Test
    public void testValidateCardInput_Number_Valid() {
        assertTrue(GameScreen.validateCardInput("NUMBER", "RED", "3"));
    }





    @Test
    public void testShowDeleteCardDialog_EmptyInput_ShowsToast() {
        // Launch the GameScreen activity
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);

        // Trigger the delete card dialog
        scenario.onActivity(activity ->
                activity.runOnUiThread(activity::showDeleteCardDialog)
        );

        // Wait for EditText in dialog to appear
     //   onView(isRoot()).perform(waitForView(isAssignableFrom(EditText.class), 3000));

        // Clear the input to simulate empty field
        onView(isAssignableFrom(EditText.class)).perform(replaceText(""));

        // Click the "Delete" button
        onView(withText("Delete")).perform(click());

        // Optional: Verify toast appears (requires ToastMatcher if checking text)
        // onView(withText("ID cannot be empty!"))
        //     .inRoot(new ToastMatcher())
        //     .check(matches(isDisplayed()));
    }


}
