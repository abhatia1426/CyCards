package com.example.androidexample;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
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

import java.util.Arrays;
import java.util.Random;

public class PlayerScreen extends AppCompatActivity {
    private static final String BASE_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/gamedealing";

    private Button draw1, draw2, draw3, draw4, play1, play2, play3, play4, edit1, edit2, edit3, edit4, statusUpdate;
    private TextView p1Hand, p2Hand, p3Hand, p4Hand;
    private JSONArray allCards;
    private JSONArray player1Hand;
    private JSONArray player2Hand;
    private JSONArray player3Hand;
    private JSONArray player4Hand;
    private RequestQueue queue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_screen);

        draw1 = findViewById(R.id.draw1_btn);
        draw1.setOnClickListener(v -> showDrawCardDialog());

        draw2 = findViewById(R.id.draw2_btn);
        draw2.setOnClickListener(v -> showDrawCardDialog());

        draw3 = findViewById(R.id.draw3_btn);
        draw3.setOnClickListener(v -> showDrawCardDialog());

        draw4 = findViewById(R.id.draw4_btn);
        draw4.setOnClickListener(v -> showDrawCardDialog());

        play1 = findViewById(R.id.play1_btn);
        play1.setOnClickListener(v -> showPlayCardDialog());

        play2 = findViewById(R.id.play2_btn);
        play2.setOnClickListener(v -> showPlayCardDialog());

        play3 = findViewById(R.id.play3_btn);
        play3.setOnClickListener(v -> showPlayCardDialog());

        play4 = findViewById(R.id.play4_btn);
        play4.setOnClickListener(v -> showPlayCardDialog());

        edit1 = findViewById(R.id.edit1_btn);
        edit1.setOnClickListener(v -> showEditCardDialog());

        edit2 = findViewById(R.id.edit2_btn);
        edit2.setOnClickListener(v -> showEditCardDialog());

        edit3 = findViewById(R.id.edit3_btn);
        edit3.setOnClickListener(v -> showEditCardDialog());

        edit4 = findViewById(R.id.edit4_btn);
        edit4.setOnClickListener(v -> showEditCardDialog());

        statusUpdate = findViewById(R.id.update_btn);
        statusUpdate.setOnClickListener(v -> updateHands());

        p1Hand = findViewById(R.id.p1Hand_txt);
        p1Hand.setText(player1Hand.toString());

        p2Hand = findViewById(R.id.p2Hand_txt);
        p2Hand.setText(player2Hand.toString());

        p3Hand = findViewById(R.id.p3Hand_txt);
        p3Hand.setText(player3Hand.toString());

        p4Hand = findViewById(R.id.p4Hand_txt);
        p4Hand.setText(player4Hand.toString());

        queue = Volley.newRequestQueue(this);
        updateHands();
    }

    private void updateHands() {
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                BASE_URL,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        allCards = response;

                        if (allCards.length() == 0) {
                            Toast.makeText(PlayerScreen.this, "Deck is empty!", Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(PlayerScreen.this, "Error loading deck!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                });

        queue.add(jsonArrayRequest);
    }

    private void showDrawCardDialog() {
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
                Toast.makeText(PlayerScreen.this, "Invalid card input!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showPlayCardDialog() {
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
                    Toast.makeText(PlayerScreen.this, "Invalid ID!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(PlayerScreen.this, "ID cannot be empty!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showEditCardDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Card ID to Edit");

        // Input field for card ID
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Enter Card ID");
        builder.setView(input);

        builder.setPositiveButton("Next", (dialog, which) -> {
            String cardIdStr = input.getText().toString().trim();
            if (!cardIdStr.isEmpty()) {
                try {
                    int cardId = Integer.parseInt(cardIdStr);
                    makeGetRequest(cardId);
                } catch (NumberFormatException e) {
                    Toast.makeText(PlayerScreen.this, "Invalid ID!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(PlayerScreen.this, "ID cannot be empty!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showUpdateCardDialog(int cardID, JSONObject cardDetails) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Card ID: " + cardID);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        // Extract current card values
        String currentType = cardDetails.optString("type", "");
        String currentColor = cardDetails.optString("color", "");
        String currentValue = cardDetails.optString("value", "");
        String currentID = cardDetails.optString("userNumber", "");

        // Type input
        final EditText typeInput = new EditText(this);
        typeInput.setHint("Type (NUMBER, SPECIAL, WILD)");
        typeInput.setText(currentType);
        layout.addView(typeInput);

        // Color input
        final EditText colorInput = new EditText(this);
        colorInput.setHint("Color (RED, YELLOW, GREEN, BLUE or empty for WILD)");
        colorInput.setText(currentColor);
        layout.addView(colorInput);

        // Value input
        final EditText valueInput = new EditText(this);
        valueInput.setHint("Value (0-9, SKIP, REVERSE, DRAW_TWO, WILD, WILD_DRAW_FOUR)");
        valueInput.setText(currentValue);
        layout.addView(valueInput);

        final EditText userInput = new EditText(this);
        userInput.setHint("Player Number 1-4");
        userInput.setText(currentID);
        layout.addView(userInput);

        builder.setView(layout);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newType = typeInput.getText().toString().trim().toUpperCase();
            String newColor = colorInput.getText().toString().trim().toUpperCase();
            String newValue = valueInput.getText().toString().trim().toUpperCase();
            String newID = userInput.getText().toString().trim();

            if (validateCardInput(newType, newColor, newValue)) {
                makePutRequest(cardID, newType, newColor, newValue, newID);
            } else {
                Toast.makeText(PlayerScreen.this, "Invalid card input!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private boolean validateCardInput(String type, String color, String value) {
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

    private void makePostRequest(String type, String color, String value, String id) {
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
                        Toast.makeText(PlayerScreen.this, "Card added to the deck!", Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(PlayerScreen.this, "Error adding card!", Toast.LENGTH_SHORT).show();
                    });

            queue.add(postRequest);
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(PlayerScreen.this, "Error creating card JSON!", Toast.LENGTH_SHORT).show();
        }
    }

    private void makeGetRequest(int cardID) {
        String url = BASE_URL + "/" + cardID;

        JsonObjectRequest getRequest = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    showUpdateCardDialog(cardID, response);
                },
                error -> {
                    Toast.makeText(PlayerScreen.this, "Card ID not found!", Toast.LENGTH_SHORT).show();
                });

        queue.add(getRequest);
    }

    private void makeDeleteRequest(int cardID) {
        String url = BASE_URL + "/" + cardID;

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(PlayerScreen.this, "Card ID " + cardID + " deleted!", Toast.LENGTH_SHORT).show();

                    // Delay refresh to allow server to process the deletion
                    new android.os.Handler().postDelayed(this::updateHands, 1000);
                },
                error -> {
                    Toast.makeText(PlayerScreen.this, "Error deleting card ID " + cardID + "!", Toast.LENGTH_SHORT).show();
                });

        queue.add(deleteRequest);
    }

    private void makePutRequest(int cardID, String newType, String newColor, String newValue, String newID) {
        String url = BASE_URL + "/" + cardID;

        JSONObject updatedCard = new JSONObject();
        try {
            updatedCard.put("type", newType);
            updatedCard.put("color", newColor.isEmpty() ? JSONObject.NULL : newColor);
            updatedCard.put("value", newValue);
            updatedCard.put("userNumber", newID);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest putRequest = new JsonObjectRequest(Request.Method.PUT, url, updatedCard,
                response -> {
                    Toast.makeText(PlayerScreen.this, "Card updated!", Toast.LENGTH_SHORT).show();
                    updateHands();
                },
                error -> {
                    Toast.makeText(PlayerScreen.this, "Error updating card!", Toast.LENGTH_SHORT).show();
                });

        queue.add(putRequest);
    }
}
