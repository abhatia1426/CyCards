package com.example.androidexample;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.os.CountDownTimer;

import java.util.Arrays;

public class Player1Screen extends AppCompatActivity {
    private static final String BASE_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/hands";

    private Button playButton, drawButton, unoButton, chatButton;
    private TextView playerLabelText, currentCardText, handLabelText, currentHandText, turnTimerText;
    private JSONArray allCards;
    private JSONArray player1Hand;
    private JSONArray player2Hand;
    private JSONArray player3Hand;
    private JSONArray player4Hand;
    private CountDownTimer turnTimer = null;
    private String username, textPL;
    private RequestQueue queue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_one_screen);

        username = getIntent().getStringExtra("USERNAME");
        textPL = "Your Turn, " + username + "!";

        playerLabelText = findViewById(R.id.playerLabelText);
        playerLabelText.setText(textPL); //TODO: Replace Player 1 with the user's username, either passed in or using a GET
        currentCardText = findViewById(R.id.currentCardText);
        currentCardText.setText("YELLOW_8"); //TODO: Use a GET to obtain the current card information. Or maybe pass it in
        handLabelText = findViewById(R.id.handLabelText); //Hard coded in the layout, this won't change
        currentHandText = findViewById(R.id.currentHandText);
        currentHandText.setText("1. YELLOW_2\n2. GREEN_8\n3. WILD\n 4. BLUE_7\n5. RED_SKIP"); //TODO: Use a GET to obtain the current hand information.
        turnTimerText = findViewById(R.id.turnTimerText);

        playButton = findViewById(R.id.playButton);
        playButton.setOnClickListener(v -> showPlayCardDialog());
        drawButton = findViewById(R.id.drawButton);
        drawButton.setOnClickListener(v -> drawCard());
        unoButton = findViewById(R.id.unoButton);
        unoButton.setOnClickListener(v -> unoCallout());
        chatButton = findViewById(R.id.chatButton);
        chatButton.setOnClickListener(v -> gotoChat());

        queue = Volley.newRequestQueue(this);

        startTimer();
    }

    private void startTimer() {
        turnTimer = new CountDownTimer(120000, 1000) { //Just set to 2 minutes for now, can be adjusted as desired
            public void onTick(long millisUntilFinished) {
                turnTimerText.setText("Time Remaining: " + (millisUntilFinished / 1000));
            }

            public void onFinish() {
                turnTimerText.setText("Time's Up!"); //TODO: Initiate the "Draw Card" action sequence from here
                cancelTimer(); //TODO: Will need to move this to the "Draw Card" action sequence
            }
        };
        turnTimer.start();
    }

    void cancelTimer() {
        if(turnTimer != null) {
            turnTimer.cancel();
        }
    }

    private void gotoChat() {
        Intent intent = new Intent(Player1Screen.this, ChatScreen1.class);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
    }

    private void updateHands() { //TODO: Do I need this?
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                BASE_URL,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        allCards = response;

                        if (allCards.length() == 0) {
                            Toast.makeText(Player1Screen.this, "Deck is empty!", Toast.LENGTH_SHORT).show();
                        }

                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject card = response.getJSONObject(i);
                                String user = card.getString("userNumber");

                                if (user.equals("1")) {
                                    player1Hand.put(card);
                                }
                                if (user.equals("2")) {
                                    player2Hand.put(card);
                                }
                                if (user.equals("3")) {
                                    player3Hand.put(card);
                                }
                                if (user.equals("4")) {
                                    player4Hand.put(card);
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Player1Screen.this, "Error loading deck!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(jsonArrayRequest);
    }

    private void showDrawCardDialog() { //TODO: Probably don't need this?
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Draw a Card");

        // Create a layout for the input fields
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        // Type input
        final EditText typeInput = new EditText(this);
        typeInput.setHint("Type (NUMBER, SPECIAL, WILD)");
        layout.addView(typeInput);

        // Color input
        final EditText colorInput = new EditText(this);
        colorInput.setHint("Color (RED, YELLOW, GREEN, BLUE or empty for WILD)");
        layout.addView(colorInput);

        // Value input
        final EditText valueInput = new EditText(this);
        valueInput.setHint("Value (0-9, SKIP, REVERSE, DRAW_TWO, WILD, WILD_DRAW_FOUR)");
        layout.addView(valueInput);

        // Player to assign it to
        final EditText idInput = new EditText(this);
        idInput.setHint("ID 1-4");
        layout.addView(idInput);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String type = typeInput.getText().toString().trim().toUpperCase();
            String color = colorInput.getText().toString().trim().toUpperCase();
            String value = valueInput.getText().toString().trim().toUpperCase();
            String id = idInput.getText().toString().trim();

            if (validateCardInput(type, color, value)) {
                makePostRequest(type, color, value, id);
            } else {
                Toast.makeText(Player1Screen.this, "Invalid card input!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showPlayCardDialog() { //TODO: OLD VERSION, needs to be changed
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Play a Card");

        // Create input field
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Enter Card ID");
        builder.setView(input);

        builder.setPositiveButton("Delete", (dialog, which) -> {
            String cardIdStr = input.getText().toString().trim();
            if (!cardIdStr.isEmpty()) {
                try {
                    int cardId = Integer.parseInt(cardIdStr);
                    makeDeleteRequest(cardId);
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

    private void drawCard() {

    }

    private void unoCallout() {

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

    private void makePostRequest(String type, String color, String value, String id) { //TODO: Probably have to change or get rid of this
        try {
            JSONObject newCard = new JSONObject();
            newCard.put("type", type);
            newCard.put("color", color.isEmpty() ? JSONObject.NULL : color);
            newCard.put("value", value);
            newCard.put("userNumber", id);

            JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST,
                    BASE_URL,
                    newCard,
                    response -> {
                        Toast.makeText(Player1Screen.this, "Card added to the deck!", Toast.LENGTH_SHORT).show();
                        updateHands(); // Refresh player hands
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
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(Player1Screen.this, "Error creating card JSON!", Toast.LENGTH_SHORT).show();
        }
    }

    private void makeDeleteRequest(int cardID) { //TODO: Probably have to change or get rid of this
        String url = BASE_URL + "/" + cardID;

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(Player1Screen.this, "Card ID " + cardID + " deleted!", Toast.LENGTH_SHORT).show();

                    // Delay refresh to allow server to process the deletion
                    new android.os.Handler().postDelayed(this::updateHands, 1000);
                },
                error -> {
                    Toast.makeText(Player1Screen.this, "Error deleting card ID " + cardID + "!", Toast.LENGTH_SHORT).show();
                });

        queue.add(deleteRequest);
    }

}
