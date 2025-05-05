package com.example.androidexample.Home.Users;

import android.app.AlertDialog;
import android.os.Bundle;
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
import com.example.androidexample.R;
import com.example.androidexample.Websockets.WebSocketListener;
import com.example.androidexample.Websockets.WebSocketManager_ViewUsers;

import org.json.JSONException;
import org.json.JSONObject;
import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;

public class ViewUsersScreen extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private ArrayList<User> userList = new ArrayList<>();
    private ArrayList<User> fullUserList = new ArrayList<>();
    private SearchView searchView;
    private CardView cardView;

    private int gamesWon;
    private String badgeName;


    private static final String USERS_URL = "http://10.0.2.2:8080/api/users";
    private static final String WS_URL = "ws://10.0.2.2:8080/user-updates";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_view_users);

        recyclerView = findViewById(R.id.recyclerViewViewUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(userList, this::showUserProfile);
        recyclerView.setAdapter(userAdapter);

        WebSocketManager_ViewUsers.getInstance().connectWebSocket(WS_URL);
        setupWebSocket();

        cardView = findViewById(R.id.search_card);
        cardView.setOnClickListener(v -> {
            searchView.requestFocus();
            searchView.setIconified(false);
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

    private void setupWebSocket() {
        WebSocketManager_ViewUsers.getInstance().setWebSocketListener(new WebSocketListener() {
            @Override
            public void onWebSocketOpen(ServerHandshake handshake) {
                // Optional logging or UI update
            }

            @Override
            public void onWebSocketMessage(String message) {
                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(message);
                        if (json.getString("type").equals("USER_UPDATED")) {
                            int userId = json.getInt("userId");
                            String username = json.getString("username");
                            String email = json.getString("email");
                            String profileImage = json.optString("profileImage", "pfp_cy");
                            boolean active = json.optBoolean("active", false);

                            for (User user : fullUserList) {
                                if (user.getId() == userId) {
                                    user.setUsername(username);
                                    user.setEmail(email);
                                    user.setProfileImage(profileImage);
                                    user.setActive(active);
                                    break;
                                }
                            }
                            filterUsers(searchView.getQuery().toString());
                            userAdapter.notifyDataSetChanged();

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onWebSocketClose(int code, String reason, boolean remote) {
                // Optional logging
            }

            @Override
            public void onWebSocketError(Exception ex) {
                ex.printStackTrace();
            }
        });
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
                            int gamesWon = userJson.optInt("gamesWon", 0);
                            String badgeName = userJson.optString("badgeName", "none");

                            User user = new User(
                                    userJson.getInt("id"),
                                    userJson.getString("username"),
                                    userJson.getString("email"),
                                    "",  // No password
                                    profileImage,
                                    userJson.optBoolean("active", false),
                                    gamesWon,
                                    badgeName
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
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(32, 32, 32, 32);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        ImageView profilePic = new ImageView(this);
        int resId = getResources().getIdentifier(user.getProfileImage(), "drawable", getPackageName());
        profilePic.setImageResource(resId);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(150, 150);
        imageParams.setMarginEnd(24);
        profilePic.setLayoutParams(imageParams);

        TextView usernameText = new TextView(this);
        usernameText.setText("@" + user.getUsername());
        usernameText.setTextSize(20);
        usernameText.setPadding(0, 40, 0, 0);

        row.addView(profilePic);
        row.addView(usernameText);

        TextView statusText = new TextView(this);
        statusText.setText("Status: " + (user.isActive() ? "Active" : "Offline"));
        statusText.setTextSize(16);
        statusText.setPadding(0, 16, 0, 0);

        TextView emailText = new TextView(this);
        emailText.setText("Email: " + user.getEmail());
        emailText.setTextSize(16);
        emailText.setPadding(0, 8, 0, 0);

        TextView winsText = new TextView(this);
        winsText.setText("Wins: " + user.getGamesWon());
        winsText.setTextSize(16);
        winsText.setPadding(0, 8, 0, 0);

        TextView badgeText = new TextView(this);
        String badge = user.getBadgeName();
        boolean hasBadge = badge != null && !badge.equalsIgnoreCase("none") && !badge.equalsIgnoreCase("No badge");
        badgeText.setText("Badge: " + (hasBadge ? badge : "No badge"));
        badgeText.setTextSize(16);
        badgeText.setPadding(0, 8, 0, 0);

        column.addView(row);
        column.addView(statusText);
        column.addView(emailText);
        column.addView(winsText);
        column.addView(badgeText);

        if (hasBadge) {
            String badgeDrawableName = "badge_" + getBadgeIndex(badge);
            int badgeResId = getResources().getIdentifier(badgeDrawableName, "drawable", getPackageName());
            if (badgeResId != 0) {
                ImageView badgeImage = new ImageView(this);
                badgeImage.setImageResource(badgeResId);

                LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(450, 450);
                badgeParams.setMargins(0, 24, 0, 0);
                badgeParams.gravity = android.view.Gravity.CENTER_HORIZONTAL;
                badgeImage.setLayoutParams(badgeParams);

                badgeImage.setClipToOutline(true);
                badgeImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                column.addView(badgeImage);
            }
        }

        new AlertDialog.Builder(this)
                .setView(column)
                .setPositiveButton("Close", null)
                .show();
    }


    private int getBadgeIndex(String badgeName) {
        String[] badgeLabels = {
                "Custom", "Cy", "Plant", "Fish", "Bunny",
                "Dog", "Cat", "Gojo", "Roblox", "Golden Cy"
        };
        for (int i = 0; i < badgeLabels.length; i++) {
            if (badgeLabels[i].equalsIgnoreCase(badgeName)) {
                return i + 1;
            }
        }
        return 1;
    }



}
