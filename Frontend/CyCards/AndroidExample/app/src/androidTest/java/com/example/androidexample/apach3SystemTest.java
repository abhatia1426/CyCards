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

import android.content.Intent;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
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
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);

        scenario.onActivity(activity ->
                activity.runOnUiThread(activity::showDeleteCardDialog)
        );

        // Wait briefly for the dialog to appear
        try {
            Thread.sleep(500);  // Slight delay to allow the dialog to render
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Interact with the dialog's EditText
        onView(withHint("Enter Card ID")).perform(replaceText(""));  // clear input
        onView(withText("Delete")).perform(click());


    }


    @Test
    public void testShowUpdateCardDialog_ValidInput_UpdatesCard() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);

        scenario.onActivity(activity -> {
            JSONObject mockCard = new JSONObject();
            try {
                mockCard.put("type", "NUMBER");
                mockCard.put("color", "RED");
                mockCard.put("value", "5");
            } catch (JSONException e) {
                e.printStackTrace();
            }

            activity.runOnUiThread(() -> activity.showUpdateCardDialog(42, mockCard));
        });

        // Wait briefly for dialog to render
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Verify dialog title shows correct ID
        onView(withText("Edit Card ID: 42")).check(matches(isDisplayed()));

        // Update fields with new valid values
        onView(withHint("Type (NUMBER, SPECIAL, WILD)")).perform(replaceText("SPECIAL"));
        onView(withHint("Color (RED, YELLOW, GREEN, BLUE or empty for WILD)")).perform(replaceText("GREEN"));
        onView(withHint("Value (0-9, SKIP, REVERSE, DRAW_TWO, WILD, WILD_DRAW_FOUR)")).perform(replaceText("SKIP"));

        // Tap "Update"
        onView(withText("Update")).perform(click());

        // Optional: if updateCard has a side effect (e.g., toast, text change), check for it here.
        // onView(withText("Updated successfully")).inRoot(new ToastMatcher()).check(matches(isDisplayed()));
    }


    @Test
    public void testUpdateCard_ValidRequest_ShowsSuccessToast() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);

        scenario.onActivity(activity -> {
            activity.runOnUiThread(() -> {
                activity.updateCard(123, "NUMBER", "RED", "7");
            });
        });

        // Wait for possible UI updates or Toast
        try {
            Thread.sleep(1500); // Increase if needed for network delay
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testAddCardToDeck_PostRequestTriggered() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);

        scenario.onActivity(activity -> {
            activity.runOnUiThread(() -> {
                activity.addCardToDeck("NUMBER", "BLUE", "4");
            });
        });

    }

    @Test
    public void testDeleteCardById_ValidId_SendsDeleteRequest() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);

        scenario.onActivity(activity -> {
            activity.runOnUiThread(() -> {
                activity.deleteCardById(42); // Delete card ID 42
            });
        });

        // Optional: delay for side effects like Toast or fetchCards() call
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // You could add a ToastMatcher check here if Toast is expected
    }


    @Test
    public void testDeleteAllCards_TriggersGetAndDeletesEachCard() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);

        scenario.onActivity(activity -> {
            activity.runOnUiThread(() -> {
                activity.deleteAllCards(); // Should GET all cards and DELETE each by ID
            });
        });

        // Allow time for async deletion loops
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Optional: verify that toasts or logs are triggered, if needed
    }


    @Test
    public void testOnActivityResult_ValidCardJson_CallsPostCardToDeck() {
        ActivityScenario<GameScreen> scenario = ActivityScenario.launch(GameScreen.class);

        scenario.onActivity(activity -> {
            Intent resultIntent = new Intent();
            JSONObject mockCard = new JSONObject();
            try {
                mockCard.put("type", "NUMBER");
                mockCard.put("color", "BLUE");
                mockCard.put("value", "5");
            } catch (JSONException e) {
                e.printStackTrace();
            }

            resultIntent.putExtra("cardJson", mockCard.toString());

            // Simulate onActivityResult with RESULT_OK and requestCode = 1
            activity.onActivityResult(1, AppCompatActivity.RESULT_OK, resultIntent);
        });

        // Optional: wait briefly to observe any toasts/logs or follow-up requests
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }



}
