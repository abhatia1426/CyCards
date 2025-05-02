package com.example.androidexample;


import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ViewUsersScreen extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private ArrayList<User> userList = new ArrayList<>();
    private ArrayList<User> fullUserList = new ArrayList<>();
    private SearchView searchView;

    CardView cardView;


    private static final String USERS_URL = "http://10.0.2.2:8080/api/users";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_view_users);

        recyclerView = findViewById(R.id.recyclerViewViewUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(userList, user -> showUserProfile(user));  // Click handler
        recyclerView.setAdapter(userAdapter);



        cardView = findViewById(R.id.search_card); // Add an ID to your CardView in XML

        cardView.setOnClickListener(v -> {
            searchView.requestFocus();
            searchView.setIconified(false); // Expand the search view
        });


        searchView = findViewById(R.id.search_view_users);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) { return false; }
            @Override public boolean onQueryTextChange(String newText) {
                filterUsers(newText);
                return true;
            }
        });

        findViewById(R.id.back_button_view_users).setOnClickListener(v -> finish());

        fetchUsers();
    }

    private void fetchUsers() {
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, USERS_URL, null,
                response -> {
                    userList.clear();
                    fullUserList.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject userJson = response.getJSONObject(i);
                            String profileImage = userJson.optString("profileImage", "pfp_cy");
                            User user = new User(
                                    userJson.getInt("id"),
                                    userJson.getString("username"),
                                    userJson.getString("email"),
                                    "",  // No password needed
                                    profileImage
                            );
                            userList.add(user);
                            fullUserList.add(user);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    userAdapter.notifyDataSetChanged();
                },
                error -> Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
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

    private void showUserProfile(User user) {
        // Create a horizontal container for pfp + username
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(32, 32, 32, 32);
        row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);

        // Profile Image
        ImageView profilePic = new ImageView(this);
        int resId = getResources().getIdentifier(user.getProfileImage(), "drawable", getPackageName());
        profilePic.setImageResource(resId);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(150, 150);
        imageParams.setMarginEnd(24);
        profilePic.setLayoutParams(imageParams);

        // Username
        TextView usernameText = new TextView(this);
        usernameText.setText("@" + user.getUsername());
        usernameText.setTextSize(20);
        usernameText.setTextColor(Color.parseColor("#0E2F1F"));

        // Add views to layout
        row.addView(profilePic);
        row.addView(usernameText);

        new AlertDialog.Builder(this)
                .setView(row)
                .setPositiveButton("Close", null)
                .show();
    }


//    private void showUserProfile(User user) {
//        ImageView profilePic = new ImageView(this);
//        int resId = getResources().getIdentifier(user.getProfileImage(), "drawable", getPackageName());
//        profilePic.setImageResource(resId);
//        profilePic.setLayoutParams(new LinearLayout.LayoutParams(250, 250));
//
//        TextView usernameText = new TextView(this);
//        usernameText.setText(user.getUsername());
//        usernameText.setTextSize(20);
//        usernameText.setTextColor(Color.parseColor("#89b3a0"));
//        usernameText.setPadding(0, 24, 0, 0);
//
//        LinearLayout layout = new LinearLayout(this);
//        layout.setOrientation(LinearLayout.VERTICAL);
//        layout.setGravity(Gravity.CENTER);
//        layout.addView(profilePic);
//        layout.addView(usernameText);
//
//        new AlertDialog.Builder(this)
//                .setTitle("Player Info")
//                .setView(layout)
//                .setPositiveButton("Close", null)
//                .show();
//    }
}

