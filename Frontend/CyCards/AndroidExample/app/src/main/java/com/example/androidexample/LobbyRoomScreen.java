package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class LobbyRoomScreen extends AppCompatActivity {
    private RecyclerView recyclerView;
    private LobbyAdapter adapter;
    private List<String> userList = new ArrayList<>();
    private Button startGameButton;
    private String lobbyCode;
    private String GET_LOBBY = "https://f4d8bf00-b472-49fe-a0fa-ef836bc49470.mock.pstmn.io/lobby"; // API URL

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby_room);

        recyclerView = findViewById(R.id.recyclerViewLobby);
        startGameButton = findViewById(R.id.startGameButton);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LobbyAdapter(userList);
        recyclerView.setAdapter(adapter);

        // Get the lobby code from the Intent
        lobbyCode = getIntent().getStringExtra("LOBBY_CODE");

        if (lobbyCode == null || lobbyCode.isEmpty()) {
            Toast.makeText(this, "No lobby code provided!", Toast.LENGTH_SHORT).show();
            return;
        }

        fetchLobbies();

        startGameButton.setOnClickListener(v -> {
            Intent intent = new Intent(LobbyRoomScreen.this, GameScreen.class);
            startActivity(intent);
        });
    }

    private void fetchLobbies() {
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, GET_LOBBY, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            boolean lobbyFound = false;

                            for (int i = 0; i < response.length(); i++) {
                                JSONObject lobby = response.getJSONObject(i);
                                String code = lobby.getString("code");

                                if (code.equals(lobbyCode)) {
                                    JSONArray usersArray = lobby.getJSONArray("users");
                                    userList.clear();

                                    for (int j = 0; j < usersArray.length(); j++) {
                                        userList.add(usersArray.getString(j));
                                    }

                                    adapter.notifyDataSetChanged();
                                    lobbyFound = true;
                                    break;
                                }
                            }

                            if (!lobbyFound) {
                                Toast.makeText(LobbyRoomScreen.this, "Lobby not found!", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e("LobbyRoomScreen", "Error parsing JSON", e);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(LobbyRoomScreen.this, "Error fetching lobbies!", Toast.LENGTH_SHORT).show();
                        Log.e("Volley Error", error.toString());
                    }
                });

        queue.add(jsonArrayRequest);
    }
}
