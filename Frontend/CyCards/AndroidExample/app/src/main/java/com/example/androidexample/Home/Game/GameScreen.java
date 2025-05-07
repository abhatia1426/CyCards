package com.example.androidexample.Home.Game;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.example.androidexample.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;



public class GameScreen extends AppCompatActivity {

//    private static final String CARDS_URL = "http://10.0.2.2:3003/cards";

    private static final String CARDS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/cards";

   // /create-deck
//    private static final String GET_CARDS_URL = BASE_URL;
//    private static final String POST_CARDS_URL = BASE_URL;
//    private static final String PUT_CARDS_URL = BASE_URL;
    private static final String DELETE_CARDS_URL = CARDS_URL + "/";
    private static final String ALL_CARDS_URL = CARDS_URL + "/"; // Fetch all possible UNO cards

    private ImageView deckImageView;
    private TextView lastDrawnCardText;
    private JSONArray deckArray;
    private RequestQueue queue;
    private String username; //TODO: Don't know if necessary

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_screen);

        deckImageView = findViewById(R.id.deckImageView);
        lastDrawnCardText = findViewById(R.id.lastDrawnCardText);

        username = getIntent().getStringExtra("USERNAME"); //TODO: Same as above

     //   Button deleteCardByIdButton = findViewById(R.id.deleteCardByIdButton);
     //   deleteCardByIdButton.setOnClickListener(v -> showDeleteCardDialog());

        Button addCardButton = findViewById(R.id.addCardButton);
        addCardButton.setOnClickListener(v -> addOriginalDeckToCards()); //TODO: Edited for deck reset, change back

        Button editCardButton = findViewById(R.id.editCardButton);
        editCardButton.setOnClickListener(v -> showEditCardDialog());

        Button playerViewButton = findViewById(R.id.playerViewButton);
        playerViewButton.setOnClickListener(v -> gotoPlayerView());

        Button deleteTopCardButton = findViewById(R.id.deleteTopCardButton); //TODO: Added for deck reset, get rid of
        deleteTopCardButton.setOnClickListener(v -> resetDeck());






//        Button deleteAllCardsButton = findViewById(R.id.deleteAllCardsButton);
//        deleteAllCardsButton.setOnClickListener(v -> deleteAllCards());

//        Button addOriginalDeckButton = findViewById(R.id.addOriginalDeckButton);
//        addOriginalDeckButton.setOnClickListener(v -> addOriginalDeckToCards());



        queue = Volley.newRequestQueue(this);

        queue.getCache().clear(); // Clears the request cache
        fetchCards();

        deckImageView.setOnClickListener(v -> drawCard());


    //    Button getCardButton = findViewById(R.id.getCardButton);
    //    EditText cardIdInput = findViewById(R.id.cardIdInput);

    //    getCardButton.setOnClickListener(v -> {
    //        String cardIdStr = cardIdInput.getText().toString().trim();

//            if (!cardIdStr.isEmpty()) {
//                try {
//                    int cardId = Integer.parseInt(cardIdStr); // Convert string to integer safely
//                    getCardById(cardId); // Pass the int ID
//                } catch (NumberFormatException e) {
//                    Toast.makeText(GameScreen.this, "Invalid Card ID! Enter a number.", Toast.LENGTH_SHORT).show();
//                }
//            } else {
//                Toast.makeText(GameScreen.this, "Please enter a Card ID!", Toast.LENGTH_SHORT).show();
//            }
//        });




    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) {
            try {
                String jsonString = data.getStringExtra("cardJson");
                JSONObject cardJson = new JSONObject(jsonString);

                Log.d("GAME_SCREEN", "Received Card JSON: " + cardJson.toString());

                postCardToDeck(cardJson);

            } catch (JSONException e) {
                Log.e("GAME_SCREEN", "Error parsing received card JSON!", e);
                Toast.makeText(GameScreen.this, "Error parsing received card JSON!", Toast.LENGTH_SHORT).show();
            }
        }
    }



    /**
     *  GET: Fetches the deck of UNO cards from the API
     */
    private void fetchCards() {
        Log.d("API_REQUEST", "GET " + CARDS_URL);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, CARDS_URL, null,
                response -> {
                    deckArray = response;
                    Log.d("API_RESPONSE", "Updated Deck After Fetch: " + deckArray.toString());

                    if (deckArray.length() == 0) {
                        Log.w("GAME_LOGIC", "Deck is empty after fetch!");
                        Toast.makeText(GameScreen.this, "Deck is empty!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("API_ERROR", "GET Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Error loading deck!", Toast.LENGTH_SHORT).show();
                });

        queue.add(jsonArrayRequest);
    }

    private void getCardById(int cardId) {
        String url = CARDS_URL + "/" + cardId;

        Log.d("API_REQUEST", "GET " + url);

        JsonObjectRequest getRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("API_RESPONSE", "GET Card Response: " + response.toString());

                    // Extract relevant card details
                    String type = response.optString("type", "Unknown");
                    String color = response.optString("color", "Unknown");
                    String value = response.optString("value", "Unknown");

                    // Display card details in a TextView
            //        TextView cardDetailsText = findViewById(R.id.cardDetailsText);
              //      cardDetailsText.setText("Type: " + type + "\nColor: " + color + "\nValue: " + value);

                },
                error -> {
                    Log.e("API_ERROR", "GET Card Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Card ID not found!", Toast.LENGTH_SHORT).show();
                });

        queue.add(getRequest);
    }

    private void resetDeck() {
        String RES_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/cards/create-deck";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, RES_URL,
                response -> {
            Log.e("String Request", "Request successful");
                },
                error -> {
            Log.e("String Error", "POST Error: " + error.toString());
                });
    }


    private void addOriginalDeckToCards() {
        String originalDeckUrl = "http://coms-3090-044.class.las.iastate.edu:8080/api/cards/create-deck";
        String targetDeckUrl = "http://coms-3090-044.class.las.iastate.edu:8080/api/cards";


        Log.d("API_REQUEST", "Fetching original deck from " + originalDeckUrl);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, originalDeckUrl, null,
                response -> {
                    Log.d("API_RESPONSE", "Fetched original deck: " + response.toString());

                    if (response.length() == 0) {
                        Toast.makeText(GameScreen.this, "Original deck is empty!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject card = response.getJSONObject(i);
                            addingCardToDeck(card, targetDeckUrl);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(GameScreen.this, "Error parsing original deck!", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                error -> {
                    Log.e("API_ERROR", "GET Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Error fetching original deck!", Toast.LENGTH_SHORT).show();
                });

        jsonArrayRequest.setRetryPolicy(new RetryPolicy() {
            @Override
            public int getCurrentTimeout() {
                return 30000;
            }

            @Override
            public int getCurrentRetryCount() {
                return 30000;
            }

            @Override
            public void retry(VolleyError error) throws VolleyError {

            }
        });

        queue.add(jsonArrayRequest);
    }



    private void addingCardToDeck(JSONObject card, String url) {
        Log.d("API_REQUEST", "POST " + url + " Body: " + card.toString());

        JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST, url, card,
                response -> {
                    Log.d("API_RESPONSE", "POST Response: " + response.toString());
                    Toast.makeText(GameScreen.this, "Card added to deck!", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("API_ERROR", "POST Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Error adding card!", Toast.LENGTH_SHORT).show();
                });

        queue.add(postRequest);
    }




    // DELETE /////////////////////////////


    private void showDeleteCardDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete a Card");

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
                    deleteCardById(cardId);
                } catch (NumberFormatException e) {
                    Toast.makeText(GameScreen.this, "Invalid ID!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(GameScreen.this, "ID cannot be empty!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void deleteCardById(int cardId) {
        String url = DELETE_CARDS_URL + cardId;

        Log.d("API_REQUEST", "DELETE " + url);

        StringRequest deleteRequest = new StringRequest(Request.Method.DELETE, url,
                response -> {
                    Log.d("API_RESPONSE", "DELETE Response: " + response);
                    Toast.makeText(GameScreen.this, "Card ID " + cardId + " deleted!", Toast.LENGTH_SHORT).show();

                    // Delay refresh to allow server to process the deletion
                    new android.os.Handler().postDelayed(this::fetchCards, 1000);
                },
                error -> {
                    Log.e("API_ERROR", "DELETE Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Error deleting card ID " + cardId + "!", Toast.LENGTH_SHORT).show();
                });

        queue.add(deleteRequest);
    }

    private void deleteAllCards() {
        Log.d("API_REQUEST", "Fetching all cards before deletion...");

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, CARDS_URL, null,
                response -> {
                    Log.d("API_RESPONSE", "Fetched deck for deletion: " + response.toString());

                    if (response.length() == 0) {
                        Toast.makeText(GameScreen.this, "Deck is already empty!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject card = response.getJSONObject(i);
                            int cardId = card.getInt("id");
                            deleteCardById(cardId);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(GameScreen.this, "Error parsing deck cards!", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                error -> {
                    Log.e("API_ERROR", "GET Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Error fetching deck!", Toast.LENGTH_SHORT).show();
                });

        queue.add(jsonArrayRequest);
    }





    // POST /////////////////////////////

    private void showAddCardDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add a New Card");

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

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String type = typeInput.getText().toString().trim().toUpperCase();
            String color = colorInput.getText().toString().trim().toUpperCase();
            String value = valueInput.getText().toString().trim().toUpperCase();

            if (validateCardInput(type, color, value)) {
                addCardToDeck(type, color, value);
            } else {
                Toast.makeText(GameScreen.this, "Invalid card input!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void addCardToDeck(String type, String color, String value) {
        try {
            JSONObject newCard = new JSONObject();
            newCard.put("type", type);
            newCard.put("color", color.isEmpty() ? JSONObject.NULL : color);
            newCard.put("value", value);

            Log.d("API_REQUEST", "POST " + CARDS_URL + " Body: " + newCard.toString());

            JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST, CARDS_URL, newCard,
                    response -> {
                        Log.d("API_RESPONSE", "POST Response: " + response.toString());
                        Toast.makeText(GameScreen.this, "Card added to the deck!", Toast.LENGTH_SHORT).show();

                        fetchCards(); // Refresh deck
                    },
                    error -> {
                        if (error.networkResponse != null) {
                            String errorData = new String(error.networkResponse.data);
                            Log.e("API_ERROR", "POST Error: " + error.toString());
                            Log.e("API_ERROR", "Error Response: " + errorData);
                        } else {
                            Log.e("API_ERROR", "POST Error: No response data (Possibly network issue)");
                        }
                        Toast.makeText(GameScreen.this, "Error adding card!", Toast.LENGTH_SHORT).show();
                    });

            queue.add(postRequest);
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(GameScreen.this, "Error creating card JSON!", Toast.LENGTH_SHORT).show();
        }
    }



    private void postCardToDeck(JSONObject cardJson) {
        Log.d("API_REQUEST", "POST " + CARDS_URL + " Body: " + cardJson.toString());

        JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST, CARDS_URL, cardJson,
                response -> {
                    Log.d("API_RESPONSE", "POST Response: " + response.toString());
                    Toast.makeText(GameScreen.this, "Card added to the deck!", Toast.LENGTH_SHORT).show();
                    fetchCards();
                },
                error -> {
                    Log.e("API_ERROR", "POST Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Error adding card!", Toast.LENGTH_SHORT).show();
                });

        queue.add(postRequest);
    }


    // PUT /////////////////////////////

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
                    fetchCardById(cardId);
                } catch (NumberFormatException e) {
                    Toast.makeText(GameScreen.this, "Invalid ID!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(GameScreen.this, "ID cannot be empty!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }


    private void updateCard(int cardId, String newType, String newColor, String newValue) {
        String url = CARDS_URL + "/" + cardId;

        JSONObject updatedCard = new JSONObject();
        try {
            updatedCard.put("type", newType);
            updatedCard.put("color", newColor.isEmpty() ? JSONObject.NULL : newColor);
            updatedCard.put("value", newValue);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        Log.d("API_REQUEST", "PUT " + url + " Body: " + updatedCard.toString());

        JsonObjectRequest putRequest = new JsonObjectRequest(Request.Method.PUT, url, updatedCard,
                response -> {
                    Log.d("API_RESPONSE", "PUT Response: " + response.toString());
                    Toast.makeText(GameScreen.this, "Card updated!", Toast.LENGTH_SHORT).show();
                    fetchCards();
                },
                error -> {
                    Log.e("API_ERROR", "PUT Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Error updating card!", Toast.LENGTH_SHORT).show();
                });

        queue.add(putRequest);
    }


    private void fetchCardById(int cardId) {
        String url = CARDS_URL + "/" + cardId;

        Log.d("API_REQUEST", "GET " + url);

        JsonObjectRequest getRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("API_RESPONSE", "GET Card Response: " + response.toString());
                    showUpdateCardDialog(cardId, response);
                },
                error -> {
                    Log.e("API_ERROR", "GET Card Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Card ID not found!", Toast.LENGTH_SHORT).show();
                });

        queue.add(getRequest);
    }


    private void showUpdateCardDialog(int cardId, JSONObject cardDetails) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Card ID: " + cardId);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        // Extract current card values
        String currentType = cardDetails.optString("type", "");
        String currentColor = cardDetails.optString("color", "");
        String currentValue = cardDetails.optString("value", "");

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

        builder.setView(layout);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newType = typeInput.getText().toString().trim().toUpperCase();
            String newColor = colorInput.getText().toString().trim().toUpperCase();
            String newValue = valueInput.getText().toString().trim().toUpperCase();

            if (validateCardInput(newType, newColor, newValue)) {
                updateCard(cardId, newType, newColor, newValue);
            } else {
                Toast.makeText(GameScreen.this, "Invalid card input!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }


    /////////////////////////////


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

    private void drawCard() {
        if (deckArray == null || deckArray.length() == 0) {
            Toast.makeText(this, "Deck is empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject drawnCard = deckArray.getJSONObject(0);

            String cardText = formatCardText(drawnCard);
            lastDrawnCardText.setText("Last Drawn: " + cardText);

            Log.d("GAME_ACTION", "Card Drawn (Top of Deck): " + cardText);

            Toast.makeText(this, "You drew: " + cardText, Toast.LENGTH_SHORT).show();

            int drawnCardId = drawnCard.getInt("id");

            removeCard(drawnCardId);

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error drawing card!", Toast.LENGTH_SHORT).show();
        }
    }

    private void removeCard(int cardId) {
        String url = DELETE_CARDS_URL + cardId;

        Log.d("API_REQUEST", "DELETE " + url);

        StringRequest deleteRequest = new StringRequest(Request.Method.DELETE, url,
                response -> {
                    Log.d("API_RESPONSE", "DELETE Response: " + response);
                    Toast.makeText(GameScreen.this, "Card removed from deck!", Toast.LENGTH_SHORT).show();
                    fetchCards(); // Refresh the deck after deletion
                },
                error -> {
                    Log.e("API_ERROR", "DELETE Error: " + error.toString());
                    Toast.makeText(GameScreen.this, "Error removing card!", Toast.LENGTH_SHORT).show();
                });

        queue.add(deleteRequest);
    }

    private String formatCardText(JSONObject card) throws JSONException {
        String type = card.getString("type");
        String color = card.getString("color");
        String value = card.getString("value");

        if (type.equals("wild") || type.equals("draw4")) {
            return type.toUpperCase();
        } else if (type.equals("draw2") || type.equals("skip") || type.equals("reverse")) {
            return color.toUpperCase() + " " + type.toUpperCase();
        } else {
            return color.toUpperCase() + " " + value;
        }
    }

    protected void gotoPlayerView() {
        Intent intent = new Intent(GameScreen.this, Player1Screen.class);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
    }
}
