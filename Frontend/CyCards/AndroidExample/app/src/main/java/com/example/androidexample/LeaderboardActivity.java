package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    LeaderboardAdapter adapter;
    List<LeaderboardEntry> entries = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        recyclerView = findViewById(R.id.leaderboardRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new LeaderboardAdapter(entries);
        recyclerView.setAdapter(adapter);

        fetchLeaderboardData();

        Button backHomeButton = findViewById(R.id.backHomeButton);
        backHomeButton.setOnClickListener(v -> {
            Intent intent = new Intent(LeaderboardActivity.this, HomeScreen.class);
            startActivity(intent);
            finish(); // Optional: close leaderboard screen
        });

    }


    private void fetchLeaderboardData() {
        String url = "http://10.0.2.2:3001/leaderboard"; // if using emulator

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    entries.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            LeaderboardEntry entry = new LeaderboardEntry(
                                    obj.getInt("id"),
                                    obj.getString("playerId"),
                                    obj.getInt("lobbyId"),
                                    obj.getInt("points"),
                                    obj.getString("timestamp")
                            );
                            entries.add(entry);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    // Sort by points descending
                    Collections.sort(entries, (a, b) -> b.points - a.points);
                    adapter.notifyDataSetChanged();
                },
                error -> Log.e("Leaderboard", "Error fetching data", error)
        );

        Volley.newRequestQueue(this).add(request);
    }




}
