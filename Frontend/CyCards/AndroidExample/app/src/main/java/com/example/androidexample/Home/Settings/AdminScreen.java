package com.example.androidexample.Home.Settings;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import com.example.androidexample.Websockets.WebSocketListener;
import com.example.androidexample.Websockets.WebSocketManager_AdminUpdates;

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
    CardView cardView;

    boolean updatedStatus;

    TextView usernameLabel, emailLabel, passwordLabel, statusLabel, pfpLabel;

    //---------------------- LINKS  ----------------------//

//     //LINKS TO USE ON MAIN //
//     private static final String USERS_URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users";
//     private static final String WS_URL = "ws://coms-3090-044.class.las.iastate.edu:8080/user-updates";


    // LINKS FOR TESTING //
    private static final String USERS_URL = "http://10.0.2.2:8080/api/users";
    private static final String WS_URL = "ws://10.0.2.2:8080/user-updates";

    //---------------------- LINKS  ----------------------//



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
    protected void onResume() {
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
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, USERS_URL, null,
                response -> {
                    userList.clear();
                    fullUserList.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject userJson = response.getJSONObject(i);
                            String profileImage = "pfp_cy"; // fallback
                            if (userJson.has("profileImage")) {
                                profileImage = userJson.getString("profileImage");
                            }

                            String password = userJson.optString("password", ""); // Optional: use "" as fallback

                            User user = new User(
                                    userJson.getInt("id"),
                                    userJson.getString("username"),
                                    userJson.getString("email"),
                                    password,
                                    profileImage,
                                    userJson.optBoolean("active", false)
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
        // Create UI elements
        final EditText usernameInput = new EditText(this);
        usernameInput.setText(user.getUsername());
        usernameInput.setHint("Username");

        final EditText emailInput = new EditText(this);
        emailInput.setText(user.getEmail());
        emailInput.setHint("Email");

        final EditText passwordInput = new EditText(this);
        passwordInput.setHint("New Password");

        final Spinner pfpSpinner = new Spinner(this);
        final ImageView pfpPreview = new ImageView(this);

        // Status Spinner
        final Spinner statusSpinner = new Spinner(this);
        String[] statusOptions = {"active", "offline"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statusOptions);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);

        // Set current user status
        statusSpinner.setSelection(user.isActive() ? 0 : 1);




        // Setup profile pic options
        String[] profilePicValues = {"pfp_cy", "pfp_duck", "pfp_gojo", "pfp_mike", "pfp_mitra", "pfp_walter"};
        String[] profilePicLabels = {"Cy Cardinal, the OG", "Cutesy lil Duck", "Satoru Gojo in the flesh", "Mike Wazowski: Two eyes edition", "Our Beloved Mitra", "Star Wars Walter Doggo"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, profilePicLabels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pfpSpinner.setAdapter(adapter);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pfpSpinner.setAdapter(adapter);

        // Set initial selected image
        String initialPfp = user.getProfileImage();
        int selectedIndex = adapter.getPosition(initialPfp);
        if (selectedIndex == -1) selectedIndex = 0;
        pfpSpinner.setSelection(selectedIndex);
        int previewResId = getResources().getIdentifier(initialPfp, "drawable", getPackageName());
        pfpPreview.setImageResource(previewResId);
        pfpPreview.setLayoutParams(new LinearLayout.LayoutParams(150, 150));

        // Spinner change listener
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

        // Create the layout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // Username label + input
        usernameLabel = new TextView(this);
        usernameLabel.setText("Username");
        layout.addView(usernameLabel);
        layout.addView(usernameInput);

        // Email label + input
        emailLabel = new TextView(this);
        emailLabel.setText("Email");
        layout.addView(emailLabel);
        layout.addView(emailInput);

        // Password label + input
        passwordLabel = new TextView(this);
        passwordLabel.setText("New Password");
        layout.addView(passwordLabel);
        layout.addView(passwordInput);

        // Status label + spinner
        statusLabel = new TextView(this);
        statusLabel.setText("Status");
        layout.addView(statusLabel);
        layout.addView(statusSpinner);

        // Profile picture label + spinner
        pfpLabel = new TextView(this);
        pfpLabel.setText("Profile Picture");
        layout.addView(pfpLabel);
        layout.addView(pfpSpinner);
        layout.addView(pfpPreview);



        new AlertDialog.Builder(this)
                .setTitle("Edit User")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String updatedUsername = usernameInput.getText().toString().trim();
                    String updatedEmail = emailInput.getText().toString().trim();
                    String updatedPassword = passwordInput.getText().toString().trim();
                    String selectedProfileImage = profilePicValues[pfpSpinner.getSelectedItemPosition()];

                    if (updatedUsername.isEmpty() || updatedEmail.isEmpty() || updatedPassword.isEmpty()) {
                        Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Build JSON
                    JSONObject jsonBody = new JSONObject();
                    try {
                        jsonBody.put("username", updatedUsername);
                        jsonBody.put("email", updatedEmail);
                        jsonBody.put("password", updatedPassword);
                        jsonBody.put("profileImage", selectedProfileImage);
                        updatedStatus = statusSpinner.getSelectedItem().toString().equals("active");
                        jsonBody.put("active", updatedStatus);
                    } catch (JSONException e) {
                        e.printStackTrace();
                        return;
                    }

                    String putUrl = USERS_URL + "/" + user.getId();

                    JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
                            response -> {
                                Toast.makeText(this, "User updated!", Toast.LENGTH_SHORT).show();
                                user.setUsername(updatedUsername);
                                user.setEmail(updatedEmail);
                                user.setProfileImage(selectedProfileImage);
                                userAdapter.notifyDataSetChanged();
                                user.setActive(updatedStatus);  // <-- Add this line
                                fetchUsers();

                            },
                            error -> {
                                Log.e("UPDATE_ERROR", error.toString());
                                Toast.makeText(this, "Failed to update user", Toast.LENGTH_SHORT).show();
                            });

                    Volley.newRequestQueue(this).add(request);
                })
                .setNeutralButton("Delete", (dialog, which) -> {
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
                .show();
    }

}
