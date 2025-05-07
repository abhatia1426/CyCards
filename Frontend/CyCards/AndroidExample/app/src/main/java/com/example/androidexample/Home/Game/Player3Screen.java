package com.example.androidexample.Home.Game;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.Home.HomeScreen;
import com.example.androidexample.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.Random;


public class Player3Screen extends AppCompatActivity {
    private static final String P3_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/p1hand";
    private static final String CARDS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/cards";
    private static final String UNO_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/hands/game/1/call-uno";
    private static final String TIMER_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/timerdata";

    private Button playButton, drawButton, unoButton, chatButton;
    private TextView playerLabelText, currentCardText, handLabelText, currentHandText, turnTimerText;
    private JSONArray player3Hand;
    private JSONObject currentCard;
    private CountDownTimer turnTimer = null;
    private String username, textPL;
    private boolean reverse, skip, uno;
    private RequestQueue queue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_three_screen);

        queue = Volley.newRequestQueue(this);

        username = getIntent().getStringExtra("USERNAME"); //TODO: Change to pull from table??
        //textPL = "Your Turn, " + username + "!"; TODO: Change
        textPL = "Your Turn, Player 3!";

        playerLabelText = findViewById(R.id.playerLabelText);
        playerLabelText.setText(textPL);
        currentCardText = findViewById(R.id.currentCardText);
        handLabelText = findViewById(R.id.handLabelText); //Hard coded in the layout, this won't change
        currentHandText = findViewById(R.id.currentHandText);
        turnTimerText = findViewById(R.id.turnTimerText);

        playButton = findViewById(R.id.playButton);
        playButton.setOnClickListener(v -> showPlayCardDialog());
        drawButton = findViewById(R.id.drawButton);
        drawButton.setOnClickListener(v -> timerEndRequest());
        unoButton = findViewById(R.id.unoButton);
        unoButton.setOnClickListener(v -> unoCallout());
        chatButton = findViewById(R.id.chatButton);
        chatButton.setOnClickListener(v -> gotoChat());

        reverse = getIntent().getBooleanExtra("REVERSE", false);
        skip = false;
        uno = false;

        startTimer();
    }

    private void startTimer() {
        turnTimer = new CountDownTimer(120000, 1000) { //Just set to 2 minutes for now, can be adjusted as desired
            public void onTick(long millisUntilFinished) {
                turnTimerText.setText("Time Remaining: " + (millisUntilFinished / 1000));
            }

            public void onFinish() {
                turnTimerText.setText("Time's Up!"); //TODO: Initiate the "Draw Card" action sequence from here
                timerEndRequest();
            }
        };
        turnTimer.start();
        timerStartRequest();
    }

    void cancelTimer() {
        if(turnTimer != null) {
            turnTimer.cancel();
        }

        endTurn();
    }

    private void timerStartRequest() {
        String starturl = TIMER_URL + "/start-turn";
        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                starturl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        updateHand(false);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player3Screen.this, "Error starting timer", Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(Player3Screen.this, "Error stopping timer", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(postRequest);
        drawCardSequence();
    }

    private void timerEndNoDraw() {
        String endurl = TIMER_URL + "/end-turn";
        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                endurl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        //updateHand(true);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player3Screen.this, "Error stopping timer", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(postRequest);
        cancelTimer();
    }

    private void gotoChat() {
        Intent intent = new Intent(Player3Screen.this, ChatScreen3.class);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
    }

    private void updateHand(boolean EndTurn) {
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                P3_URL,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        player3Hand = response;
                        currentHandText.setText(player3Hand.toString()); //TODO: Check for formatting, maybe change the size of the text or add indenting

                        if (player3Hand.length() == 0) {
                            Toast.makeText(Player3Screen.this, "Hand is empty!", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player3Screen.this, "Error loading hand!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(jsonArrayRequest);

        if(EndTurn) {
            timerEndNoDraw();
        }
        else {
            Random r = new Random();
            int n = r.nextInt(108) + 217;

            String RAND_URL = CARDS_URL + "/" + n;

            JsonObjectRequest getRequest = new JsonObjectRequest( //GET the card from the deck
                    Request.Method.GET,
                    RAND_URL,
                    null,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            currentCardText.setText(response.toString());
                            currentCard = response;
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(Player3Screen.this, "Error loading compare card!", Toast.LENGTH_SHORT).show();
                            error.printStackTrace();
                        }
                    });
            queue.add(getRequest);
        }
    }

    private void endTurn() { //TODO: Finish
        if(player3Hand.length() == 0) {
            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setTitle("Player 3 Wins!")
                    .setPositiveButton("End", null)
                    .show();

            Button endButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            endButton.setOnClickListener(v -> {
                Intent intent = new Intent(Player3Screen.this, HomeScreen.class);
                startActivity(intent);
            });
        }
        else if(reverse) {
            if(skip) {
                Intent intent = new Intent(Player3Screen.this, Player1Screen.class);
                intent.putExtra("USERNAME", username);
                intent.putExtra("REVERSE", reverse);
                startActivity(intent);
            }
            else {
                Intent intent = new Intent(Player3Screen.this, Player2Screen.class);
                intent.putExtra("USERNAME", username);
                intent.putExtra("REVERSE", reverse);
                startActivity(intent);
            }
        }
        else {
            if(skip) {
                Intent intent = new Intent(Player3Screen.this, Player1Screen.class);
                intent.putExtra("USERNAME", username);
                intent.putExtra("REVERSE", reverse);
                startActivity(intent);
            }
            else {
                Intent intent = new Intent(Player3Screen.this, Player4Screen.class);
                intent.putExtra("USERNAME", username);
                intent.putExtra("REVERSE", reverse);
                startActivity(intent);
            }
        }
    }

    private void drawCardSequence() {
        if(turnTimer != null) {
            turnTimer.cancel();
        }

        Random r = new Random();
        int n = r.nextInt(108) + 217; //Random number from 0 to n-1, offset by 217 for the ids in the table

        String RAND_URL = CARDS_URL + "/" + n;

        JsonObjectRequest getRequest = new JsonObjectRequest( //GET the card from the deck
                Request.Method.GET,
                RAND_URL,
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
                        Toast.makeText(Player3Screen.this, "Error loading card!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });
        queue.add(getRequest);

    }

    private void showPlayCardDialog() {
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
                    Toast.makeText(Player3Screen.this, "Invalid ID!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(Player3Screen.this, "ID cannot be empty!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void playCardSequence(int cardId) {
        String infoURL = P3_URL + "/" + cardId;

        JsonObjectRequest getRequest = new JsonObjectRequest( //GET the card from the user's hand
                Request.Method.GET,
                infoURL,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        //TODO: Check if card is valid play
                        try {
                            if(currentCard.getString("color").equals("WILD") || response.getString("color").equals("WILD")) {
                                if(response.getString("type").equals("SKIP")) {
                                    skip = true;
                                }
                                if(response.getString("type").equals("REVERSE") && !reverse) {
                                    reverse = true;
                                }
                                else if(response.getString("type").equals("REVERSE") && reverse) {
                                    reverse = false;
                                }
                                deleteFromHand(cardId); //Delete the valid card from hand
                            }
                            else if(currentCard.getString("color").equals(response.getString("color"))) {
                                if(response.getString("type").equals("SKIP")) {
                                    skip = true;
                                }
                                if(response.getString("type").equals("REVERSE") && !reverse) {
                                    reverse = true;
                                }
                                else if(response.getString("type").equals("REVERSE") && reverse) {
                                    reverse = false;
                                }
                                deleteFromHand(cardId); //Delete the valid card from hand
                            }
                            else if((currentCard.getString("value").equals(response.getString("value"))) && (!currentCard.getString("value").equals("null"))) {
                                if(response.getString("type").equals("SKIP")) {
                                    skip = true;
                                }
                                if(response.getString("type").equals("REVERSE") && !reverse) {
                                    reverse = true;
                                }
                                else if(response.getString("type").equals("REVERSE") && reverse) {
                                    reverse = false;
                                }
                                deleteFromHand(cardId); //Delete the valid card from hand
                            }
                            else {
                                Toast.makeText(Player3Screen.this, "Not a valid play!", Toast.LENGTH_SHORT).show();
                            }
                        }
                        catch(JSONException e) {

                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player3Screen.this, "Error loading card!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });
        queue.add(getRequest);
    }

    private void unoCallout() {
        uno = true;

        JsonObjectRequest postRequest = new JsonObjectRequest(
                Request.Method.POST,
                UNO_URL,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(Player3Screen.this, "UNO!", Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player3Screen.this, "Error sending uno!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(postRequest);
    }

    private boolean validateCardInput(String type, String color, String value) { //TODO: Probably have to change or get rid of this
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

    private void postToHand(JSONObject newCard) { //TODO: Probably have to change this

            JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST,
                    P3_URL,
                    newCard,
                    response -> {
                        Toast.makeText(Player3Screen.this, "Card added to your hand!", Toast.LENGTH_SHORT).show();
                        updateHand(true); //Refresh player hand and end the turn
                    },
                    error -> {
                        if (error.networkResponse != null) {
                            String errorData = new String(error.networkResponse.data);
                            Log.e("API_ERROR", "POST Error: " + error.toString());
                            Log.e("API_ERROR", "Error Response: " + errorData);
                        } else {
                            Log.e("API_ERROR", "POST Error: No response data (Possibly network issue)");
                        }
                        Toast.makeText(Player3Screen.this, "Error adding card!", Toast.LENGTH_SHORT).show();
                    });

            queue.add(postRequest);
    }

    private void deleteFromHand(int cardID) {
        String url = P3_URL + "/" + cardID;

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(Player3Screen.this, "Card ID " + cardID + " played!", Toast.LENGTH_SHORT).show();

                    //TODO: I deleted a delay here. Hopefully that doesn't screw anything up, but it might
                    updateHand(true); //Refresh player hand and end the turn
                },
                error -> {
                    Toast.makeText(Player3Screen.this, "Error playing card ID " + cardID + "!", Toast.LENGTH_SHORT).show();
                });

        queue.add(deleteRequest);
    }

}
