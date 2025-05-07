package com.example.androidexample.Home.Users;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.FrameLayout;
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
import java.util.List;

public class ViewUsersScreen extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private ArrayList<User> userList = new ArrayList<>();
    private ArrayList<User> fullUserList = new ArrayList<>();
    private SearchView searchView;
    private CardView cardView;



    private int gamesWon;
    private String badgeName;


    //---------------------- LINKS  ----------------------//

    //     //LINKS TO USE ON MAIN //
    private static final String USERS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users";
    private static final String WS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/user-updates";


    // LINKS FOR TESTING //
//    private static final String USERS_URL = "http://10.0.2.2:8080/api/users";
//    private static final String WS_URL = "ws://10.0.2.2:8080/user-updates";

    //---------------------- LINKS  ----------------------//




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

    public void showUserProfile(User user) {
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
        boolean hasBadge = badge != null && !badge.equalsIgnoreCase("none") && !badge.equalsIgnoreCase("no badge") && !badge.equalsIgnoreCase("null");
        badgeText.setText("Badge: " + (hasBadge ? badge : "No badge"));
        badgeText.setTextSize(16);
        badgeText.setPadding(0, 8, 0, 0);

        column.addView(row);
        column.addView(statusText);
        column.addView(emailText);
        column.addView(winsText);
        column.addView(badgeText);

        if (hasBadge) {
            int badgeIndex = getBadgeIndex(badge);
            if (badgeIndex == -1 && badge.length() == 3) {
                badgeIndex = 1; // assume it's a custom badge
            }

            String badgeDrawableName = "badge_" + badgeIndex;
            int badgeResId = getResources().getIdentifier(badgeDrawableName, "drawable", getPackageName());

            if (badgeResId != 0) {
                // Create container for badge image + text overlay
                FrameLayout badgeContainer = new FrameLayout(this);
                badgeContainer.setLayoutParams(new LinearLayout.LayoutParams(450, 450));
                badgeContainer.setPadding(0, 24, 0, 0);
                badgeContainer.setForegroundGravity(android.view.Gravity.CENTER);

                // Badge background image
                ImageView badgeImage = new ImageView(this);
                badgeImage.setImageResource(badgeResId);
                badgeImage.setLayoutParams(new FrameLayout.LayoutParams(450, 450));
                badgeImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                badgeContainer.addView(badgeImage);

                // Overlay badge text only if it's the Custom badge
                if (badgeIndex == 1) {
                    TextView badgeOverlayText = new TextView(this);
                    badgeOverlayText.setText(badge);  // use "HEY", "ISU", etc.
                    badgeOverlayText.setTextColor(Color.parseColor("#FFD966"));
                    badgeOverlayText.setTextSize(32);
                    badgeOverlayText.setTypeface(null, Typeface.BOLD_ITALIC);
                    badgeOverlayText.setGravity(android.view.Gravity.CENTER);
                    badgeOverlayText.setLayoutParams(new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                    ));
                    badgeContainer.addView(badgeOverlayText);
                }


                column.addView(badgeContainer);
            }
        }

        new AlertDialog.Builder(this)
                .setView(column)
                .setPositiveButton("Close", null)
                .show();
    }


    public int getBadgeIndex(String badgeName) {
        String[] badgeLabels = {
                "Custom", "Cy", "Plant", "Fish", "Bunny",
                "Dog", "Cat", "Gojo", "Roblox", "Golden Cy"
        };
        for (int i = 0; i < badgeLabels.length; i++) {
            if (badgeLabels[i].equalsIgnoreCase(badgeName)) {
                return i + 1;
            }
        }
        return -1;
    }


    // ---------------- For Testing ----------------

    public void addTestUsers(List<User> testUsers) {
        this.fullUserList.clear();
        this.fullUserList.addAll(testUsers);
        this.userList.clear();
        this.userList.addAll(testUsers);
        userAdapter.notifyDataSetChanged();
    }

    public void runFilter(String query) {
        filterUsers(query);
    }

    public List<User> getFilteredUsers() {
        return userList;
    }





}
