package com.example.androidexample.Home.Game;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.androidexample.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;



public class AddCardActivity extends AppCompatActivity {

    private EditText typeInput, colorInput, valueInput;
    private Button addCardButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_card);

        typeInput = findViewById(R.id.typeInput);
        colorInput = findViewById(R.id.colorInput);
        valueInput = findViewById(R.id.valueInput);
        addCardButton = findViewById(R.id.addCardButton);

        addCardButton.setOnClickListener(v -> submitCard());
    }



    private void submitCard() {
        String type = typeInput.getText().toString().trim().toUpperCase();
        String color = colorInput.getText().toString().trim().toUpperCase();
        String value = valueInput.getText().toString().trim().toUpperCase();

        if (validateCardInput(type, color, value)) {
            try {
                JSONObject cardJson = new JSONObject();
                cardJson.put("id", -1); // Placeholder ID, as the server might assign it
                cardJson.put("type", type);
                cardJson.put("color", color.equals("NULL") ? JSONObject.NULL : color);
                cardJson.put("value", value);

                Log.d("ADD_CARD_ACTIVITY", "Sending Card JSON: " + cardJson.toString());

                Intent resultIntent = new Intent();
                resultIntent.putExtra("cardJson", cardJson.toString()); // Convert JSON to String
                setResult(RESULT_OK, resultIntent);
                finish();
            } catch (JSONException e) {
                Log.e("ADD_CARD_ACTIVITY", "Error creating JSON object!", e);
                Toast.makeText(AddCardActivity.this, "Error creating JSON object!", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(AddCardActivity.this, "Invalid card input!", Toast.LENGTH_SHORT).show();
        }
    }


    private boolean validateCardInput(String type, String color, String value) {
        String[] validTypes = {"NUMBER", "SPECIAL", "WILD"};
        String[] validColors = {"RED", "YELLOW", "GREEN", "BLUE", "NULL"}; // "NULL" for wild cards
        String[] validSpecialValues = {"SKIP", "REVERSE", "DRAW_TWO"};
        String[] validWildValues = {"WILD", "WILD_DRAW_FOUR"};

        if (!Arrays.asList(validTypes).contains(type)) return false;

        if (type.equals("NUMBER")) {
            try {
                int num = Integer.parseInt(value);
                return num >= 0 && num <= 9 && Arrays.asList(validColors).contains(color);
            } catch (NumberFormatException e) {
                return false;
            }
        } else if (type.equals("SPECIAL")) {
            return Arrays.asList(validSpecialValues).contains(value) && Arrays.asList(validColors).contains(color);
        } else if (type.equals("WILD")) {
            return Arrays.asList(validWildValues).contains(value) && color.equals("NULL");
        }

        return false;
    }



}
