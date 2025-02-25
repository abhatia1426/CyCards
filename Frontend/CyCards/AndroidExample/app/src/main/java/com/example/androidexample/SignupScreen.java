package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

public class SignupScreen extends AppCompatActivity {

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private EditText confirmEditText;   // define confirm edittext variable
    private Button signupButton;        // define signup button variable

    private static final String Signup_Url = "https://bffb50b0-b279-47f8-b9db-2b43219d56fd.mock.pstmn.io/signup";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_signup);

        /* initialize UI elements */
        usernameEditText = findViewById(R.id.signup_username_edt);  // link to username edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.signup_password_edt);  // link to password edtext in the Signup activity XML
        confirmEditText = findViewById(R.id.signup_confirm_edt);    // link to confirm edtext in the Signup activity XML
        signupButton = findViewById(R.id.signup_signup_btn);  // link to signup button in the Signup activity XML

        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* grab strings from user inputs */
                String username = usernameEditText.getText().toString();
                String password = passwordEditText.getText().toString();
                String confirm = confirmEditText.getText().toString();

                if (password.equals(confirm)){
                    Toast.makeText(getApplicationContext(), "Signing up", Toast.LENGTH_LONG).show();
                    try{
                        JSONObject newUser = new JSONObject();
                        newUser.put("USERNAME", username);
                        newUser.put("PASSWORD", password);
                        makePostRequest(newUser);
                    }
                    catch(JSONException e) {
                        e.printStackTrace();
                    }
                    Intent intent = new Intent(SignupScreen.this, HomeScreen.class);
                    intent.putExtra("USERNAME", username);  // key-value to pass to the MainActivity
                    intent.putExtra("PASSWORD", password);  // key-value to pass to the MainActivity
                    startActivity(intent);  // go to Home Screen with the key-value data
                }
                else {
                    Toast.makeText(getApplicationContext(), "Password doesn't match", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void makePostRequest(JSONObject jsonBody) {
        JsonObjectRequest newUserRequest = new JsonObjectRequest(
                Request.Method.POST,
                Signup_Url,
                jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try{
                            String username = response.getString("USERNAME");
                            String password = response.getString("PASSWORD");
                            Toast.makeText(getApplicationContext(), "Signup successful", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(SignupScreen.this, HomeScreen.class);
                            intent.putExtra("USERNAME", username);  // key-value to pass to the MainActivity
                            intent.putExtra("PASSWORD", password);  // key-value to pass to the MainActivity
                            startActivity(intent);  // go to Home Screen with the key-value data
                        }
                        catch(JSONException e) {
                            e.printStackTrace();
                        }

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(getApplicationContext(), "Signup error, try again", Toast.LENGTH_LONG).show();
                    }
                });
    }
}