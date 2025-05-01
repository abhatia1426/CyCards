package com.example.androidexample;

import android.content.Intent;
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
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import android.widget.SearchView;


public class AdminScreen extends AppCompatActivity implements UserAdapter.OnUserClickListener {


    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private ArrayList<User> userList = new ArrayList<>();
    private ArrayList<User> fullUserList = new ArrayList<>();
    private SharedPreferences sharedPreferences;
    private SearchView searchView;

    private static final String URL = "http://10.0.2.2:8080/api/users";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_admin);

        recyclerView = findViewById(R.id.recyclerViewUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(userList, this);
        recyclerView.setAdapter(userAdapter);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        fetchUsers();

        searchView = findViewById(R.id.search_view);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterUsers(newText);
                return true;
            }
        });


        Button backButton = findViewById(R.id.back_button_admin);
        backButton.setOnClickListener(v -> finish());
    }

    private void filterUsers(String query) {
        ArrayList<User> filteredList = new ArrayList<>();
        for (User user : fullUserList) {
            if (user.getUsername().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(user);
            }
        }
        userList.clear();
        userList.addAll(filteredList);
        userAdapter.notifyDataSetChanged();
    }


    private void fetchUsers() {
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null,
                response -> {
                    userList.clear();
                    fullUserList.clear();  // <-- Add this

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject userJson = response.getJSONObject(i);
                            User user = new User(
                                    userJson.getInt("id"),
                                    userJson.getString("username"),
                                    userJson.getString("email"),
                                    ""
                                 //   userJson.optString("password", "")
                            );
                            userList.add(user);
                            fullUserList.add(user);  // Inside your for-loop after userList.add(user);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    userAdapter.notifyDataSetChanged();
                },
                error -> {
                    Log.e("ADMIN_FETCH_ERROR", error.toString());
                    Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }

    @Override
    public void onUserClick(User user) {
        sharedPreferences.edit()
                .putInt("EDIT_USER_ID", user.getId())
                .putString("EDIT_USERNAME", user.getUsername())
                .putString("EDIT_EMAIL", user.getEmail())
                .putString("EDIT_PASSWORD", user.getPassword())  // Store raw password
                .apply();

        startActivity(new Intent(this, AdminEditUsersScreen.class));
    }

}
