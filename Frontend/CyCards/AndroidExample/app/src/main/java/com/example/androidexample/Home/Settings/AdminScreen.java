package com.example.androidexample.Home.Settings;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;
import com.example.androidexample.Home.Users.User;
import com.example.androidexample.Home.Users.UserAdapter;
import com.example.androidexample.VolleySingleton;
import com.example.androidexample.Websockets.WebSocketListener;
import com.example.androidexample.Websockets.WebSocketManager_AdminUpdates;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.widget.SearchView;

public class AdminScreen extends AppCompatActivity implements UserAdapter.OnUserClickListener {

    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private ArrayList<User> userList = new ArrayList<>();
    private ArrayList<User> fullUserList = new ArrayList<>();
    private SharedPreferences sharedPreferences;
    private SearchView searchView;
    CardView cardView;
    boolean updatedStatus;
    private Button addUserButton;


    TextView usernameLabel, emailLabel, passwordLabel, statusLabel, pfpLabel;

    //---------------------- LINKS  ----------------------//

//     //LINKS TO USE ON MAIN //
     private static final String USERS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users";
     private static final String SIGNUP_USER_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users/register";
     private static final String WS_URL = "ws://coms-3090-044.class.las.iastate.edu:8080/user-updates";


    // LINKS FOR TESTING //
//    private static final String USERS_URL = "http://10.0.2.2:8080/api/users";
//    private static final String SIGNUP_USER_URL = "http://10.0.2.2:8080/api/users/register"; ;
//    private static final String WS_URL = "ws://10.0.2.2:8080/user-updates";

    //---------------------- LINKS  ----------------------//



    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_admin);

        recyclerView = findViewById(R.id.recyclerViewUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(userList, this);
        recyclerView.setAdapter(userAdapter);
        addUserButton = findViewById(R.id.button_add_user);
        addUserButton.setOnClickListener(v -> showAddUserDialog());

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        fetchUsers();

        cardView = findViewById(R.id.search_card); // Add an ID to your CardView in XML

        cardView.setOnClickListener(v -> {
            searchView.requestFocus();
            searchView.setIconified(false); // Expand the search view
        });


        searchView = findViewById(R.id.search_view);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) { return false; }
            @Override public boolean onQueryTextChange(String newText) {
                filterUsers(newText);
                return true;
            }
        });

        Button backButton = findViewById(R.id.back_button_admin);
        backButton.setOnClickListener(v -> finish());

        setupWebSocket();
        WebSocketManager_AdminUpdates.getInstance().connectWebSocket(WS_URL);
    }


    @Override
    public void onResume() {
        super.onResume();

        // Re-register listener so AdminScreen can receive updates again
        setupWebSocket();

        boolean needsRefresh = sharedPreferences.getBoolean("NEEDS_REFRESH", false);
        if (needsRefresh) {
            fetchUsers();
            sharedPreferences.edit().putBoolean("NEEDS_REFRESH", false).apply();
        }
    }


    private void setupWebSocket() {
        WebSocketManager_AdminUpdates.getInstance().setWebSocketListener(new WebSocketListener() {
            @Override
            public void onWebSocketOpen(org.java_websocket.handshake.ServerHandshake handshake) {
                Log.d("AdminWS", "WebSocket open");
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

                            for (User user : fullUserList) {
                                if (user.getId() == userId) {
                                    user.setUsername(username);
                                    user.setEmail(email);
                                    user.setProfileImage(profileImage);
                                    break;
                                }
                            }
                            filterUsers(searchView.getQuery().toString());
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }



            @Override public void onWebSocketClose(int code, String reason, boolean remote) {}
            @Override public void onWebSocketError(Exception ex) {
                Log.e("AdminWS", "WebSocket error", ex);
            }
        });
    }

    public void filterUsers(String query) {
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
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, USERS_URL, null,
                response -> {
                    userList.clear();
                    fullUserList.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject userJson = response.getJSONObject(i);

                            String profileImage = userJson.optString("profileImage", "pfp_cy");
                            String password = userJson.optString("password", "");
                            int gamesWon = userJson.optInt("gamesWon", 0);
                            String badgeName = userJson.optString("badgeName", "none");

                            User user = new User(
                                    userJson.getInt("id"),
                                    userJson.getString("username"),
                                    userJson.getString("email"),
                                    password,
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
                error -> {
                    Log.e("ADMIN_FETCH_ERROR", error.toString());
                    Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }

    @Override
    public void onUserClick(User user) {
        final EditText usernameInput = new EditText(this);
        usernameInput.setText(user.getUsername());
        usernameInput.setHint("Username");

        final EditText emailInput = new EditText(this);
        emailInput.setText(user.getEmail());
        emailInput.setHint("Email");

        final EditText passwordInput = new EditText(this);
        passwordInput.setHint("New Password");

        final EditText winsInput = new EditText(this);
        winsInput.setHint("Number of wins");
        winsInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        winsInput.setText(String.valueOf(user.getGamesWon()));

        final Spinner pfpSpinner = new Spinner(this);
        final ImageView pfpPreview = new ImageView(this);

        final Spinner statusSpinner = new Spinner(this);
        String[] statusOptions = {"active", "offline"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statusOptions);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);
        statusSpinner.setSelection(user.isActive() ? 0 : 1);

        String[] profilePicValues = {"pfp_cy", "pfp_duck", "pfp_gojo", "pfp_mike", "pfp_mitra", "pfp_walter"};
        String[] profilePicLabels = {"Cy Cardinal, the OG", "Cutesy lil Duck", "Satoru Gojo in the flesh", "Mike Wazowski: Two eyes edition", "Our Beloved Mitra", "Star Wars Walter Doggo"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, profilePicLabels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pfpSpinner.setAdapter(adapter);

        int selectedIndex = 0;
        for (int i = 0; i < profilePicValues.length; i++) {
            if (profilePicValues[i].equals(user.getProfileImage())) {
                selectedIndex = i;
                break;
            }
        }
        pfpSpinner.setSelection(selectedIndex);
        int previewResId = getResources().getIdentifier(user.getProfileImage(), "drawable", getPackageName());
        pfpPreview.setImageResource(previewResId);
        pfpPreview.setLayoutParams(new LinearLayout.LayoutParams(150, 150));

        pfpSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String selected = profilePicValues[position];
                int resId = getResources().getIdentifier(selected, "drawable", getPackageName());
                pfpPreview.setImageResource(resId);
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        layout.addView(new androidx.appcompat.widget.AppCompatTextView(this) {{ setText("Username"); }});
        layout.addView(usernameInput);
        layout.addView(new androidx.appcompat.widget.AppCompatTextView(this) {{ setText("Email"); }});
        layout.addView(emailInput);
        layout.addView(new androidx.appcompat.widget.AppCompatTextView(this) {{ setText("New Password"); }});
        layout.addView(passwordInput);
        layout.addView(new androidx.appcompat.widget.AppCompatTextView(this) {{ setText("Games Won"); }});
        layout.addView(winsInput);
        layout.addView(new androidx.appcompat.widget.AppCompatTextView(this) {{ setText("Status"); }});
        layout.addView(statusSpinner);
        layout.addView(new androidx.appcompat.widget.AppCompatTextView(this) {{ setText("Profile Picture"); }});
        layout.addView(pfpSpinner);
        layout.addView(pfpPreview);

        final Spinner badgeSpinner = new Spinner(this);
        final ImageView badgePreview = new ImageView(this);
        final EditText customBadgeInput = new EditText(this);
        customBadgeInput.setHint("Enter 3-letter badge name");
        customBadgeInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        customBadgeInput.setText("ISU");
        customBadgeInput.setVisibility(View.GONE);

        String[] badgeImageValues = {"none", "badge_1", "badge_2", "badge_3", "badge_4", "badge_5", "badge_6", "badge_7", "badge_8", "badge_9", "badge_10"};
        String[] badgeLabels = {"No Badge", "Custom", "Cy", "Plant", "Fish", "Bunny", "Dog", "Cat", "Gojo", "Roblox", "Golden Cy"};
        ArrayAdapter<String> badgeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, badgeLabels);
        badgeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        badgeSpinner.setAdapter(badgeAdapter);

        String currentBadge = user.getBadgeName();
        int badgeIndex = 0;
        if (currentBadge != null && !currentBadge.trim().isEmpty()) {
            for (int i = 1; i < badgeLabels.length; i++) {
                if (badgeLabels[i].equalsIgnoreCase(currentBadge.trim())) {
                    badgeIndex = i;
                    break;
                }
            }
        }
        badgeSpinner.setSelection(badgeIndex);

        int badgeResId = getResources().getIdentifier(badgeImageValues[badgeIndex], "drawable", getPackageName());
        badgePreview.setImageResource(badgeResId);

        badgeSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                int resId = getResources().getIdentifier(badgeImageValues[position], "drawable", getPackageName());
                badgePreview.setImageResource(resId);
                if (badgeLabels[position].equalsIgnoreCase("Custom")) {
                    customBadgeInput.setVisibility(View.VISIBLE);
                    customBadgeInput.setText("ISU");
                } else {
                    customBadgeInput.setVisibility(View.GONE);
                }
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        layout.addView(new androidx.appcompat.widget.AppCompatTextView(this) {{ setText("Badge"); }});
        layout.addView(badgeSpinner);
        layout.addView(badgePreview);
        layout.addView(new androidx.appcompat.widget.AppCompatTextView(this) {{ setText("Custom Badge Name"); }});
        layout.addView(customBadgeInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit User")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNeutralButton("Delete", (d, w) -> {
                    String deleteUrl = USERS_URL + "/" + user.getId();
                    JsonObjectRequest deleteRequest = new JsonObjectRequest(Request.Method.DELETE, deleteUrl, null,
                            response -> {
                                Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();
                                userList.remove(user);
                                fullUserList.remove(user);
                                userAdapter.notifyDataSetChanged();
                            },
                            error -> {
                                Log.e("DELETE_ERROR", error.toString());
                                Toast.makeText(this, "Failed to delete user", Toast.LENGTH_SHORT).show();
                            });
                    Volley.newRequestQueue(this).add(deleteRequest);
                })
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        saveButton.setOnClickListener(v -> {
            boolean valid = true;
            if (usernameInput.getText().toString().trim().isEmpty()) {
                usernameInput.setError("Username is required");
                valid = false;
            }
            if (emailInput.getText().toString().trim().isEmpty()) {
                emailInput.setError("Email is required");
                valid = false;
            }
            if (passwordInput.getText().toString().trim().isEmpty()) {
                passwordInput.setError("Password is required");
                valid = false;
            }
            if (winsInput.getText().toString().trim().isEmpty()) {
                winsInput.setError("Games won is required");
                valid = false;
            }
            if (!valid) return;

            String updatedUsername = usernameInput.getText().toString().trim();
            String updatedEmail = emailInput.getText().toString().trim();
            String updatedPassword = passwordInput.getText().toString().trim();
            int updatedWins = Integer.parseInt(winsInput.getText().toString().trim());
            String selectedProfileImage = profilePicValues[pfpSpinner.getSelectedItemPosition()];
            int badgePosition = badgeSpinner.getSelectedItemPosition();
            String badgeNameRaw = badgeLabels[badgePosition];
            String selectedBadgeName = badgeNameRaw.equals("No Badge") ? null : badgeNameRaw;
            int selectedBadgeNumber = badgeNameRaw.equals("No Badge") ? 0 : badgePosition;
            boolean updatedStatus = statusSpinner.getSelectedItem().toString().equals("active");

            JSONObject jsonBody = new JSONObject();
            try {
                jsonBody.put("username", updatedUsername);
                jsonBody.put("email", updatedEmail);
                jsonBody.put("password", updatedPassword);
                jsonBody.put("profileImage", selectedProfileImage);
                jsonBody.put("active", updatedStatus);
                jsonBody.put("gamesWon", updatedWins);
                jsonBody.put("badgeName", selectedBadgeName != null ? selectedBadgeName : JSONObject.NULL);
                jsonBody.put("badgeNumber", selectedBadgeNumber);
                if ("Custom".equalsIgnoreCase(selectedBadgeName)) {
                    String customText = customBadgeInput.getText().toString().trim();
                    if (customText.isEmpty()) customText = "ISU";
                    jsonBody.put("customBadgeName", customText);
                }

            } catch (JSONException e) {
                e.printStackTrace();
                return;
            }

            String putUrl = USERS_URL + "/" + user.getId();
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
                    response -> {
                        user.setUsername(updatedUsername);
                        user.setEmail(updatedEmail);
                        user.setProfileImage(selectedProfileImage);
                        user.setActive(updatedStatus);
                        user.setGamesWon(updatedWins);
                        user.setBadgeName(selectedBadgeName);
                        userAdapter.notifyDataSetChanged();
                        fetchUsers();
                        Toast.makeText(this, "User updated!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    },
                    error -> {
                        Log.e("UPDATE_ERROR", error.toString());
                        emailInput.setError("Update failed. Try again.");
                    }) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            Volley.newRequestQueue(this).add(request);
        });
    }

    public void showAddUserDialog() {
        final EditText usernameInput = new EditText(this);
        usernameInput.setHint("Username");

        final EditText emailInput = new EditText(this);
        emailInput.setHint("Email");

        final EditText passwordInput = new EditText(this);
        passwordInput.setHint("Password");

        final EditText confirmPasswordInput = new EditText(this);
        confirmPasswordInput.setHint("Confirm Password");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        layout.addView(usernameInput);
        layout.addView(emailInput);
        layout.addView(passwordInput);
        layout.addView(new AppCompatTextView(this) {{ setText("Confirm Password"); }});
        layout.addView(confirmPasswordInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add New User")
                .setView(layout)
                .setPositiveButton("Create", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button createButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        createButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();
            String confirmPassword = confirmPasswordInput.getText().toString().trim();

            if (!password.equals(confirmPassword)) {
                confirmPasswordInput.setError("Passwords do not match");
                return;
            }

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            JSONObject body = new JSONObject();
            try {
                body.put("username", username);
                body.put("email", email);
                body.put("password", password);
                body.put("profileImage", "pfp_cy");
                body.put("offline", false);
                body.put("gamesWon", 0);
                body.put("badgeName", JSONObject.NULL);
                body.put("badgeNumber", 0);
            } catch (JSONException e) {
                e.printStackTrace();
                return;
            }

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, SIGNUP_USER_URL, body,
                    response -> {
                        fetchUsers();
                        Toast.makeText(this, "User created!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    },
                    error -> {
                        Log.e("CREATE_ERROR", error.toString());
                        Toast.makeText(this, "Failed to create user", Toast.LENGTH_SHORT).show();
                    }) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");

                    SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                    String token = prefs.getString("TOKEN", null);
                    if (token != null) {
                        headers.put("Authorization", "Bearer " + token);
                    }

                    return headers;
                }
            };

            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
        });
    }


    public void addTestUsers(List<User> users) {
        userList.clear();
        fullUserList.clear();
        userList.addAll(users);
        fullUserList.addAll(users);
        runOnUiThread(() -> userAdapter.notifyDataSetChanged());
    }




}
