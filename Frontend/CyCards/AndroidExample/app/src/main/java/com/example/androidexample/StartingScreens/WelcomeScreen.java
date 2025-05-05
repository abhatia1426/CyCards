package com.example.androidexample.StartingScreens;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.TextPaint;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.example.androidexample.R;

public class WelcomeScreen extends AppCompatActivity {

    private Button loginButton;
    private TextView signupText;  // new clickable text view

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_welcome);

        // Initialize UI elements
        loginButton = findViewById(R.id.main_login_btn);
        signupText = findViewById(R.id.signup_text);  // find new TextView

        // Login button listener
        loginButton.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeScreen.this, LoginScreen.class);
            startActivity(intent);
        });

        // Make "Sign up" part of the sentence clickable and white
        SpannableString ss = new SpannableString("Don't have an account? Sign up");

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(WelcomeScreen.this, SignupScreen.class);
                startActivity(intent);
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(Color.parseColor("#89b3a0")); // Use Color.parseColor for hex colors
                ds.setUnderlineText(true); // Optional underline
                ds.setFakeBoldText(true);  // This makes the text appear bold
            }
        };

        ss.setSpan(clickableSpan, 23, 30, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        signupText.setText(ss);
        signupText.setMovementMethod(LinkMovementMethod.getInstance());
        signupText.setHighlightColor(Color.TRANSPARENT);
    }
}