package com.example.androidexample.Home.Leaderboard;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardScreen extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LeaderboardAdapter adapter;
    private List<LeaderboardItem> topPlayers;
    private Button backButton;

    private ImageView currentRankPfp;
    private TextView currentRankUsername;
    private TextView currentRankWins;
    private TextView currentRankNumber;





    //---------------------- LINKS  ----------------------//

//     //LINKS TO USE ON MAIN //
//     private static final String TOP5_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/leaderboard/top5";
//     private static final String RANK_URL_BASE = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/leaderboard/rank/";


    // LINKS FOR TESTING //
    private static final String TOP5_URL = "http://10.0.2.2:8080/api/users/leaderboard/top5";
    private static final String RANK_URL_BASE = "http://10.0.2.2:8080/api/users/leaderboard/rank/";

    //---------------------- LINKS  ----------------------//




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_leaderboard);

        recyclerView = findViewById(R.id.leaderboardRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        topPlayers = new ArrayList<>();
        adapter = new LeaderboardAdapter(topPlayers, this);
        recyclerView.setAdapter(adapter);

        currentRankPfp = findViewById(R.id.current_rank_pfp);
        currentRankUsername = findViewById(R.id.current_rank_username);
        currentRankWins = findViewById(R.id.current_rank_wins);
        currentRankNumber = findViewById(R.id.current_rank_number);

        backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());

        fetchTopPlayers();
        fetchCurrentUserRank();
    }

    private void fetchTopPlayers() {
        Volley.newRequestQueue(this).add(new JsonArrayRequest(
                Request.Method.GET, TOP5_URL, null,
                response -> {
                    topPlayers.clear();

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            String username = obj.getString("username");
                            int gamesWon = obj.getInt("gamesWon");
                            String profileImage = obj.optString("profileImage", "pfp_cy");
                            int rank = obj.getInt("rank"); // read the actual rank from server

                            topPlayers.add(new LeaderboardItem(username, profileImage, gamesWon, rank));
                        } catch (JSONException e) {
                            Log.e("Leaderboard", "JSON Parse Error", e);
                        }
                    }

                    adapter.notifyDataSetChanged();
                },
                error -> Log.e("Leaderboard", "Volley Error: ", error)
        ));
    }

    private void fetchCurrentUserRank() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String username = prefs.getString("USERNAME", "");
        if (username.isEmpty()) return;

        String url = RANK_URL_BASE + username;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        int rank = response.getInt("rank");
                        String uname = response.getString("username");
                        String profileImage = response.optString("profileImage", "pfp_cy");
                        int wins = response.getInt("gamesWon");

                        int resId = getResources().getIdentifier(profileImage, "drawable", getPackageName());
                        currentRankPfp.setImageResource(resId);
                        currentRankUsername.setText("@" + uname);
                        currentRankWins.setText("Wins: " + wins);
                        currentRankNumber.setText(String.valueOf(rank));

                    } catch (JSONException e) {
                        Log.e("Leaderboard", "Rank parse error", e);
                    }
                },
                error -> Log.e("Leaderboard", "Rank fetch error", error)
        );

        Volley.newRequestQueue(this).add(request);
    }
}
