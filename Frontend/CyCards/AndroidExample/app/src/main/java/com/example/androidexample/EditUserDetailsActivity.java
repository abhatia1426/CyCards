package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

public class EditUserDetailsActivity extends AppCompatActivity {

    private EditText usernameEdit, emailEdit, passwordEdit, deleteEdit;
    private Switch activeSwitch, deleteSwitch;
    private Button saveButton, deleteButton;
    private int userId;
   // private static final String URL = "https://76b398be-6868-4016-a292-be599b488f05.mock.pstmn.io/users"; // Update this with the correct API

    private static final String URL = "http://coms-3090-044.class.las.iastate.edu:8080/api/users"; // Update this with the correct API


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_user);

        usernameEdit = findViewById(R.id.edit_username);
        emailEdit = findViewById(R.id.edit_email);
        passwordEdit = findViewById(R.id.edit_password);
        deleteEdit = findViewById(R.id.edit_delete);
        activeSwitch = findViewById(R.id.switch_active);
        deleteSwitch = findViewById(R.id.switch_delete);
        deleteButton = findViewById(R.id.delete_button);
        saveButton = findViewById(R.id.save_button);

        // Get user data from Intent
        Intent intent = getIntent();
        userId = intent.getIntExtra("id", -1);
        String username = intent.getStringExtra("username");
        String email = intent.getStringExtra("email");
        String password = intent.getStringExtra("password");
        boolean isActive = intent.getBooleanExtra("active", false);

        // Populate fields
        usernameEdit.setText(username);
        emailEdit.setText(email);
        passwordEdit.setText(password);
        activeSwitch.setChecked(isActive);

        // Save button click
        saveButton.setOnClickListener(v -> saveChanges());

        // Delete button click
        deleteButton.setOnClickListener(v -> deleteUser());

        Button backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> {
            finish(); // Closes the current activity and returns to EditUserScreen
        });

    }






    private void saveChanges() {
        String updatedUsername = usernameEdit.getText().toString();
        String updatedEmail = emailEdit.getText().toString();
        String updatedPassword = passwordEdit.getText().toString();
        boolean updatedActive = activeSwitch.isChecked();



        // Create JSON object for the request body
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("id", userId);  // Include ID in request body
            jsonBody.put("username", updatedUsername);
            jsonBody.put("email", updatedEmail);
            jsonBody.put("password", updatedPassword);
            jsonBody.put("active", updatedActive);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Append user ID to the URL
        String putUrl = URL + "/" + userId;


        Log.d("PUT_REQUEST", "URL: " + putUrl);
        Log.d("PUT_REQUEST", "Body: " + jsonBody.toString());

        // Send the PUT request using Volley
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, putUrl, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(EditUserDetailsActivity.this, "User updated successfully!", Toast.LENGTH_SHORT).show();
                        finish();  // Close activity after saving
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(EditUserDetailsActivity.this, "Error updating user: " + error.toString(), Toast.LENGTH_SHORT).show();
                    }
                });

        queue.add(request);
    }

    private void deleteUser() {
        String deleteUserID = deleteEdit.getText().toString();
        String deleteURL = URL + "/" + deleteUserID;
        boolean deleteEnable = deleteSwitch.isChecked();

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest deleteRequest = new JsonObjectRequest(
                Request.Method.DELETE,
                deleteURL,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(getApplicationContext(), "Deletion successful", Toast.LENGTH_LONG).show();
                        finish();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(EditUserDetailsActivity.this, "Error removing user: " + error.toString(), Toast.LENGTH_SHORT).show();
                    }
                }){

            //@Override
            //public Map<String, String> getHeaders() throws AuthFailureError {
                //HashMap<String, String> headers = new HashMap<String, String>();
                //headers.put("Content-Type", "application/json");
                //return headers;
            //}
        };

        queue.add(deleteRequest);
    }
}
