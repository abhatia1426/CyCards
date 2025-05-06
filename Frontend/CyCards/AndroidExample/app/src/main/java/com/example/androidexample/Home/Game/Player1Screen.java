package com.example.androidexample.Home.Game;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.VisibleForTesting;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;

import org.json.JSONArray;
import org.json.JSONObject;

import android.os.CountDownTimer;

import java.util.Arrays;


public class Player1Screen extends AppCompatActivity {
    private static final String P1_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/hands"; //TODO: Update to /player1hand or whatever we call the table
    private static final String CARDS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/cards";
    private static final String DISCARD_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/discard-piles"; //TODO: Make sure this table is created
    private static final String UNO_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/hands/game/1/call-uno";
    private static final String TIMER_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/timerdata";

    private Button playButton, drawButton, unoButton, chatButton;
    private TextView playerLabelText, currentCardText, handLabelText, currentHandText, turnTimerText;
    private JSONArray player1Hand;
    private CountDownTimer turnTimer = null;
    private String username, textPL;
    private boolean reverse, skip, uno;
    public RequestQueue queue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_one_screen);

        queue = Volley.newRequestQueue(this);

        username = getIntent().getStringExtra("USERNAME");
        textPL = "Your Turn, " + username + "!";

        playerLabelText = findViewById(R.id.playerLabelText);
        playerLabelText.setText(textPL);
        currentCardText = findViewById(R.id.currentCardText);
        currentCardText.setText("YELLOW_8"); //TODO: Use a GET to obtain the current card information. Or maybe pass it in
        handLabelText = findViewById(R.id.handLabelText); //Hard coded in the layout, this won't change
        currentHandText = findViewById(R.id.currentHandText);
        currentHandText.setText("1. YELLOW_2\n2. GREEN_8\n3. WILD\n 4. BLUE_7\n5. RED_SKIP"); //TODO: Use a GET to obtain the current hand information.
        turnTimerText = findViewById(R.id.turnTimerText);

        playButton = findViewById(R.id.playButton);
        playButton.setOnClickListener(v -> showPlayCardDialog());
        drawButton = findViewById(R.id.drawButton);
        drawButton.setOnClickListener(v -> drawCardSequence());
        unoButton = findViewById(R.id.unoButton);
        unoButton.setOnClickListener(v -> unoCallout());
        chatButton = findViewById(R.id.chatButton);
        chatButton.setOnClickListener(v -> gotoChat());

        uno = false;

        startTimer();
    }

    private void startTimer() {
        turnTimer = new CountDownTimer(5000, 1000) { //Just set to 2 minutes for now, can be adjusted as desired
            public void onTick(long millisUntilFinished) {
                turnTimerText.setText("Time Remaining: " + (millisUntilFinished / 1000));
            }

            public void onFinish() {
                turnTimerText.setText("Time's Up!"); //TODO: Initiate the "Draw Card" action sequence from here
                timerEndRequest();
                //cancelTimer();
                //drawCardSequence();
            }
        };
        turnTimer.start();
        timerStartRequest();
        //updateHand(false);
    }

    void cancelTimer() {
        if(turnTimer != null) {
            turnTimer.cancel();
        }
    }

    private void timerStartRequest() {
        String starturl = TIMER_URL + "/start-turn";
        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                starturl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        //updateHand(false); //TODO: Maybe remove or comment out if not working
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player1Screen.this, "Error starting timer", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(postRequest);
    }

    private void timerEndRequest() {
        String endurl = TIMER_URL + "/end-turn";
        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                endurl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        //updateHand(true); //TODO: Maybe remove or comment out if not working
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player1Screen.this, "Error stopping timer", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(postRequest);
        cancelTimer();
    }

    public void gotoChat() {
        Intent intent = new Intent(Player1Screen.this, ChatScreen1.class);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
    }

    public void updateHand(boolean EndTurn) { //TODO: Make sure this works with the new link
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                P1_URL,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        player1Hand = response;
                        currentHandText.setText(player1Hand.toString()); //TODO: Check for formatting, maybe change the size of the text or add indenting

                        if (player1Hand.length() == 0) {
                            Toast.makeText(Player1Screen.this, "Hand is empty!", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player1Screen.this, "Error loading hand!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(jsonArrayRequest);

        if(EndTurn) { //TODO: Finish
            if(reverse) {
                if(skip) {
                    //Goto Player 3 screen
                }
                else {
                    //Goto Player 4 screen
                }
            }
            else {
                if(skip) {
                    //Goto Player 3 screen
                }
                else {
                    //Goto Player 2 screen
                }
            }
        }
    }

    public void drawCardSequence() { //TODO: Need to somehow GET just the topmost card from the table
        if(turnTimer != null) {
            turnTimer.cancel();
        }
        JsonObjectRequest getRequest = new JsonObjectRequest( //GET the card from the deck
                Request.Method.GET,
                CARDS_URL,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        postToHand(response); //Move to posting the card
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player1Screen.this, "Error loading card!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });
        queue.add(getRequest);

    }

    public void showPlayCardDialog() { //TODO: See if this works
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Play a Card");

        // Create input field
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Enter Card ID");
        builder.setView(input);

        builder.setPositiveButton("Play", (dialog, which) -> {
            String cardIdStr = input.getText().toString().trim();
            if (!cardIdStr.isEmpty()) {
                try {
                    int cardId = Integer.parseInt(cardIdStr);
                    playCardSequence(cardId);
                } catch (NumberFormatException e) {
                    Toast.makeText(Player1Screen.this, "Invalid ID!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(Player1Screen.this, "ID cannot be empty!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    @VisibleForTesting
    public int lastPlayedCardId = -1;

    public void playCardSequence(int cardId) {
        lastPlayedCardId = cardId; // Test tracking
        String infoURL = P1_URL + "/" + cardId;

        JsonObjectRequest getRequest = new JsonObjectRequest( //GET the card from the user's hand
                Request.Method.GET,
                infoURL,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        clearDiscard(response, cardId); //Move to posting the card, carry card and cardId along through the discard
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player1Screen.this, "Error loading card!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });
        queue.add(getRequest);
    }

    public void unoCallout() {
        uno = true;

        JsonObjectRequest postRequest = new JsonObjectRequest(
                Request.Method.POST,
                UNO_URL,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(Player1Screen.this, "UNO!", Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player1Screen.this, "Error sending uno!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(postRequest);
    }

    public boolean validateCardInput(String type, String color, String value) { //TODO: Probably have to change or get rid of this
        String[] validTypes = {"NUMBER", "SPECIAL", "WILD"};
        String[] validColors = {"RED", "YELLOW", "GREEN", "BLUE", ""}; // Empty for wild cards
        String[] validSpecialValues = {"SKIP", "REVERSE", "DRAW_TWO"};
        String[] validWildValues = {"WILD", "WILD_DRAW_FOUR"};

        if (!Arrays.asList(validTypes).contains(type)) return false;

        if (type.equals("NUMBER")) {
            try {
                int num = Integer.parseInt(value);
                return num >= 0 && num <= 9 && Arrays.asList(validColors).contains(color);
            } catch (NumberFormatException e) {
                return false;
            }
        } else if (type.equals("SPECIAL")) {
            return Arrays.asList(validSpecialValues).contains(value) && Arrays.asList(validColors).contains(color);
        } else if (type.equals("WILD")) {
            return Arrays.asList(validWildValues).contains(value) && color.isEmpty();
        }

        return false;
    }

    public void postToHand(JSONObject newCard) { //TODO: Probably have to change this

            JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST,
                    P1_URL,
                    newCard,
                    response -> {
                        Toast.makeText(Player1Screen.this, "Card added to your hand!", Toast.LENGTH_SHORT).show();
                        deleteFromDeck(1); //Move to deleting card
                    },
                    error -> {
                        if (error.networkResponse != null) {
                            String errorData = new String(error.networkResponse.data);
                            Log.e("API_ERROR", "POST Error: " + error.toString());
                            Log.e("API_ERROR", "Error Response: " + errorData);
                        } else {
                            Log.e("API_ERROR", "POST Error: No response data (Possibly network issue)");
                        }
                        Toast.makeText(Player1Screen.this, "Error adding card!", Toast.LENGTH_SHORT).show();
                    });

            queue.add(postRequest);
    }

    public void postToDiscard(JSONObject card, int cardId) { //TODO: See if this works
            JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST,
                    DISCARD_URL,
                    card,
                    response -> {
                        Toast.makeText(Player1Screen.this, "Played the card!", Toast.LENGTH_SHORT).show();
                        deleteFromHand(cardId); //Move to deleting card
                    },
                    error -> {
                        if (error.networkResponse != null) {
                            String errorData = new String(error.networkResponse.data);
                            Log.e("API_ERROR", "POST Error: " + error.toString());
                            Log.e("API_ERROR", "Error Response: " + errorData);
                        } else {
                            Log.e("API_ERROR", "POST Error: No response data (Possibly network issue)");
                        }
                        Toast.makeText(Player1Screen.this, "Error playing card!", Toast.LENGTH_SHORT).show();
                    });

            queue.add(postRequest);
    }

    public void clearDiscard(JSONObject card, int cardId) { //TODO: See if this works
        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                DISCARD_URL,
                response -> {
                    Toast.makeText(Player1Screen.this, "Discard clear!", Toast.LENGTH_SHORT).show();

                    postToDiscard(card, cardId);
                },
                error -> {
                    Toast.makeText(Player1Screen.this, "Error clearing discard!", Toast.LENGTH_SHORT).show();
                });

        queue.add(deleteRequest);
    }

    public void deleteFromHand(int cardID) { //TODO: See if this works
        String url = P1_URL + "/" + cardID;

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(Player1Screen.this, "Card ID " + cardID + " deleted!", Toast.LENGTH_SHORT).show();

                    //TODO: I deleted a delay here. Hopefully that doesn't screw anything up, but it might
                    updateHand(true); //Refresh player hand and end the turn
                },
                error -> {
                    Toast.makeText(Player1Screen.this, "Error deleting card ID " + cardID + "!", Toast.LENGTH_SHORT).show();
                });

        queue.add(deleteRequest);
    }

    public void deleteFromDeck(int cardID) { //TODO: Probably have to change this. I just need it to delete the top card so maybe don't need ID
        String url = CARDS_URL + "/" + cardID;

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(Player1Screen.this, "Card ID " + cardID + " deleted!", Toast.LENGTH_SHORT).show();

                    updateHand(true); //Update the hand and end the turn. Update is technically superfluous
                },
                error -> {
                    Toast.makeText(Player1Screen.this, "Error deleting card ID " + cardID + "!", Toast.LENGTH_SHORT).show();
                });

        queue.add(deleteRequest);
    }

}
