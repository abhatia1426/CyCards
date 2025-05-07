package com.example.androidexample.Home.Game;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.VolleyError;
import com.example.androidexample.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;


public class GameScreen extends AppCompatActivity {

//    private static final String CARDS_URL = "http://10.0.2.2:3003/cards";

    private static final String CARDS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/cards";
    private static final String HAND_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/p1hand";

   // /create-deck
//    private static final String GET_CARDS_URL = BASE_URL;
//    private static final String POST_CARDS_URL = BASE_URL;
//    private static final String PUT_CARDS_URL = BASE_URL;
    private static final String DELETE_CARDS_URL = CARDS_URL + "/";
    private static final String ALL_CARDS_URL = CARDS_URL + "/"; // Fetch all possible UNO cards

    private ImageView deckImageView;
    private TextView lastDrawnCardText;
    private JSONArray deckArray, handArray;
    private JSONObject addCard;
    private RequestQueue queue;
    private String username; //TODO: Don't know if necessary

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_screen);

        deckImageView = findViewById(R.id.deckImageView);
        lastDrawnCardText = findViewById(R.id.lastDrawnCardText);

        username = getIntent().getStringExtra("USERNAME"); //TODO: Same as above

        //Button playerViewButton = findViewById(R.id.playerViewButton);
        //playerViewButton.setOnClickListener(v -> gotoPlayerView());

        queue = Volley.newRequestQueue(this);

        queue.getCache().clear(); // Clears the request cache
        try {
            fetchCards();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    /**
     *  GET: Fetches the deck of UNO cards from the API
     */
    private void fetchCards() throws InterruptedException {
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
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<String, String>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        queue.add(jsonArrayRequest);

        fetchHand();
    }

    private void fetchHand() throws InterruptedException {
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                HAND_URL,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        handArray = response;
                        try {
                            prepGame();
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(GameScreen.this, "Error loading hand!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<String, String>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        queue.add(jsonArrayRequest);
    }

    private void prepGame() throws InterruptedException {
        int i = 0;
        Random r = new Random();

        if(handArray.length() < 5) {
            int add = 5 - handArray.length();

            for(i = 0; i < add; i++) {

                int n = r.nextInt(108) + 217;

                String RAND_URL = CARDS_URL + "/" + n;

                JsonObjectRequest getRequest = new JsonObjectRequest( //GET the card from the deck
                        Request.Method.GET,
                        RAND_URL,
                        null,
                        new Response.Listener<JSONObject>() {
                            @Override
                            public void onResponse(JSONObject response) {
                                addCard = response;

                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                Toast.makeText(GameScreen.this, "Error adding cards!", Toast.LENGTH_SHORT).show();
                                error.printStackTrace();
                            }
                        });
                queue.add(getRequest);
                postCardToHand(addCard);
            }
        }

        gotoPlayerView();

    }

    private void postCardToHand(JSONObject newCard) {

        JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST,
                HAND_URL,
                newCard,
                response -> {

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
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<String, String>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        queue.add(postRequest);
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
        intent.putExtra("REVERSE", false);
        startActivity(intent);
    }
}
