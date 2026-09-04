package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.RadioButton;
import android.widget.Button;
import android.widget.TextView;
import com.google.android.material.textfield.TextInputEditText;

public class FirstPageActivity extends AppCompatActivity {

    private TextView name_question; //asks for name

    private TextView color_question; //asks for favorite color

    private Button back_button; //back to start

    private Button next_button; //next page, only when questions are answered

    private TextInputEditText name_input; //name from user input

    private RadioButton red_button; //radio button for color red

    private RadioButton green_button; //radio button for color green

    private RadioButton blue_button; //radio button for color blue

    private RadioButton yellow_button; //radio button for color yellow

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.first_page_activity); // link to First Page activity XML

        //initialize UI elements
        name_question = findViewById(R.id.name_question);
        color_question = findViewById(R.id.color_question);
        back_button = findViewById(R.id.back_button);
        next_button = findViewById(R.id.next_button);
        name_input = findViewById(R.id.name_input);
        red_button = findViewById(R.id.red_button);
        green_button = findViewById(R.id.green_button);
        blue_button = findViewById(R.id.blue_button);
        yellow_button = findViewById(R.id.yellow_button);

        name_question.setText("What is your name?");

        //click listener on next button pressed
        next_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v){
                Intent intent = new Intent(FirstPageActivity.this, SecondPageActivity.class);
                startActivity(intent);
            }
        });
        /* click listener on back button pressed */
        back_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when counter button is pressed, use intent to switch to Counter Activity */
                Intent intent = new Intent(FirstPageActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });


    }
}