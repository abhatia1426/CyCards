package com.example.androidexample;


import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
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



public class AdminScreen extends AppCompatActivity {

    private Button homeButton;
    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private List<User> userList = new ArrayList<>();

    private SharedPreferences sharedPreferences;


    // private static final String URL = "http://10.0.2.2:3001/users";

    private static final String URL = "http://10.0.2.2:8080/api/users";

    //  private static final String URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users"; // Update this with the correct API



    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_admin);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int loggedInUserId = sharedPreferences.getInt("USER_ID", -1);
        String loggedInUsername = sharedPreferences.getString("USERNAME", "");
        Log.d("ADMIN_SCREEN", "Logged in as: " + loggedInUsername + " (ID: " + loggedInUserId + ")");


        homeButton = findViewById(R.id.home_btn);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize adapter
//        userAdapter = new UserAdapter(userList);
        userAdapter = new UserAdapter(this, userList);
        recyclerView.setAdapter(userAdapter);

        // Fetch users from API
        fetchUsers();

//        // Navigate back to HomeScreen
        homeButton.setOnClickListener(v -> {
            finish(); // Closes EditUserScreen and returns to HomeScreen
        });

    }


    private void fetchUsers() {
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        userList.clear(); // Clear old data
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject userObject = response.getJSONObject(i);
                                int id = userObject.getInt("id");
                                String username = userObject.getString("username");

//                                userList.add(new User(id, username)); // Add to list
                                String email = userObject.getString("email");
                                String password = userObject.getString("password");
                                boolean active = userObject.getBoolean("active");

                                userList.add(new User(id, username, email, password, active));

                            }

                            if (userList.isEmpty()) {
                                Toast.makeText(AdminScreen.this, "No users found", Toast.LENGTH_SHORT).show();
                            } else {
                                Log.d("FETCH_USERS", "Users fetched: " + userList.size());
                            }

                            userAdapter.notifyDataSetChanged(); // Force UI update
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(AdminScreen.this, "JSON parsing error", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(AdminScreen.this, "Error fetching data!", Toast.LENGTH_SHORT).show();
                    }
                });

        queue.add(request);
    }


}



