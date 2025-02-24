package com.example.androidexample;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.app.AlertDialog;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class EditUserScreen extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private ArrayList<User> userList;

    private final String URL_USERS = "https://85f4ff33-2f2d-471b-a988-b3de56824e6f.mock.pstmn.io/helloName";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_edituser);

        recyclerView = findViewById(R.id.userRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userList = new ArrayList<>();
        userAdapter = new UserAdapter(userList);
        recyclerView.setAdapter(userAdapter);

        fetchUsers();
    }

    private void fetchUsers() {
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL_USERS, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        userList.clear();
                        for (int i = 0; i < response.length(); i++) {
                            try {
                                JSONObject obj = response.getJSONObject(i);
                                String username = obj.getString("username");
                                String password = obj.getString("password");
                                userList.add(new User(username, password));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                        userAdapter.notifyDataSetChanged();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley", error.toString());
                        Toast.makeText(EditUserScreen.this, "Error fetching users", Toast.LENGTH_SHORT).show();
                    }
                });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    // RecyclerView Adapter class
    private class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

        private final ArrayList<User> users;

        UserAdapter(ArrayList<User> users) {
            this.users = users;
        }

        @NonNull
        @Override
        public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_user, parent, false);
            return new UserViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
            User user = users.get(position);
            holder.usernameTv.setText(user.getUsername());
            holder.passwordTv.setText("Password: " + user.getPassword());

            holder.itemView.setOnClickListener(v -> editUserDialog(user));
        }

        @Override
        public int getItemCount() {
            return users.size();
        }

        class UserViewHolder extends RecyclerView.ViewHolder {
            TextView usernameTv, passwordTv;

            UserViewHolder(View itemView) {
                super(itemView);
                usernameTv = itemView.findViewById(R.id.usernameTv);
                passwordTv = itemView.findViewById(R.id.passwordTv);
            }
        }
    }

    private void editUserDialog(User user) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_user, null);
        EditText usernameEdit = view.findViewById(R.id.edit_username);
        EditText passwordEdit = view.findViewById(R.id.edit_password);

        usernameEdit.setText(user.getUsername());
        passwordEdit.setText(user.getPassword());

        new AlertDialog.Builder(this)
                .setTitle("Edit User")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String updatedUsername = usernameEdit.getText().toString();
                    String updatedPassword = passwordEdit.getText().toString();

                    user.setUsername(updatedUsername);
                    user.setPassword(updatedPassword);

                    userAdapter.notifyDataSetChanged();
                    Toast.makeText(this, "User updated locally.", Toast.LENGTH_SHORT).show();

                    // TODO: Send updated user back to server via Volley (requires a PUT or POST request)
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
