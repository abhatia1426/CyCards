package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class CounterActivity extends AppCompatActivity {

    private TextView numberTxt; // define number textview variable
    private Button increaseBtn; // define increase button variable
    private Button decreaseBtn; // define decrease button variable
    private Button backBtn;     // define back button variable

    private Button multiply_posBtn;     // define a multiply button variable
    private Button divide_posBtn;     // define a divide button variable


    private Button multiply_negBtn;
    private Button divide_negBtn;



    private int counter = 0;    // counter variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counter);

        /* initialize UI elements */
        numberTxt = findViewById(R.id.number);
        increaseBtn = findViewById(R.id.counter_increase_btn);
        decreaseBtn = findViewById(R.id.counter_decrease_btn);
        backBtn = findViewById(R.id.counter_back_btn);

        multiply_posBtn = findViewById(R.id.counter_multiply_pos_btn);
        multiply_negBtn = findViewById(R.id.counter_multiply_neg_btn);

        divide_posBtn = findViewById(R.id.counter_divide_pos_btn);
        divide_negBtn = findViewById(R.id.counter_divide_neg_btn);


        /* when multiply btn is pressed, counter * 2, reset number textview */
        multiply_negBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counter *= (-2);
                numberTxt.setText(String.valueOf(counter));
            }
        });

        /* when divid btn is pressed, counter * (1/2), reset number textview */
        divide_negBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counter /= -2;
                numberTxt.setText(String.valueOf(counter));
            }
        });


        /* when multiply btn is pressed, counter * 2, reset number textview */
        multiply_posBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counter *= 2;
                numberTxt.setText(String.valueOf(counter));
            }
        });

        /* when divid btn is pressed, counter * (1/2), reset number textview */
        divide_posBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counter /= 2;
                numberTxt.setText(String.valueOf(counter));

                numberTxt.setText(String.valueOf(counter));
            }
        });



        /* when increase btn is pressed, counter++, reset number textview */
        increaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counter +=2;
                numberTxt.setText(String.valueOf(counter));
            }
        });

        /* when decrease btn is pressed, counter--, reset number textview */
        decreaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counter -=2;
                numberTxt.setText(String.valueOf(counter));
            }
        });

        /* when back btn is pressed, switch back to MainActivity */
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CounterActivity.this, MainActivity.class);
                intent.putExtra("NUM", String.valueOf(counter));  // key-value to pass to the MainActivity
                startActivity(intent);
            }
        });

    }
}