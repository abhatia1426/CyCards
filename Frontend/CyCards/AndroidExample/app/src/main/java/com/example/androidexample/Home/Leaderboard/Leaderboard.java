package com.example.androidexample.Home.Leaderboard;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Leaderboard extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LeaderboardAdapter adapter;
    private List<LeaderboardItem> topPlayers;

    private static final String URL = "http://10.0.2.2:8080/api/users/leaderboard/top5";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_leaderboard);

        recyclerView = findViewById(R.id.leaderboardRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        topPlayers = new ArrayList<>();
        adapter = new LeaderboardAdapter(topPlayers, this);
        recyclerView.setAdapter(adapter);

        fetchTopPlayers();
    }

    private void fetchTopPlayers() {
        Volley.newRequestQueue(this).add(new JsonArrayRequest(
                Request.Method.GET, URL, null,
                response -> {
                    topPlayers.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            String username = obj.getString("username");
                            int gamesWon = obj.getInt("gamesWon");
                            String profileImage = obj.optString("profileImage", "pfp_cy");

                            topPlayers.add(new LeaderboardItem(username, profileImage, gamesWon));
                        } catch (JSONException e) {
                            Log.e("Leaderboard", "JSON Parse Error", e);
                        }
                    }
                    adapter.notifyDataSetChanged();
                },
                error -> Log.e("Leaderboard", "Volley Error: ", error)
        ));
    }
}
