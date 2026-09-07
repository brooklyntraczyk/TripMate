package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.RadioButton;
import android.widget.Button;
import android.widget.TextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

public class FirstPageActivity extends AppCompatActivity {

    private TextView name_question; //asks for name

    private TextView color_question; //asks for favorite color

    private TextView error_message; //tell user they have to answer to continue

    private Button back_button; //back to start

    private Button next_button; //next page, only when questions are answered

    private TextInputEditText name_input; //name from user input

    private RadioGroup color_group; //group of radio buttons for colors

    private String color = null; //color chosen

    private static String name = ""; //name given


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
        color_group = findViewById(R.id.ColorGroup);
        error_message = findViewById(R.id.error_message);

        name_question.setText("What is your name?");
        color_question.setText("What is your favorite color?");


        //click listener on next button pressed
        next_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v){
                Intent intent = new Intent(FirstPageActivity.this, SecondPageActivity.class);

                //Get selected color
                int color_id = color_group.getCheckedRadioButtonId(); //finds id of selected button
                RadioButton selected = findViewById(color_id); //maps id number to the choice
                if (color_id != -1) {
                    color = selected.getText().toString(); //stores chosen color
                }

                //get user's name input
                name = Objects.requireNonNull(name_input.getText()).toString();

                if (color == null || name.isEmpty()){  //do not let proceed if questions haven't been answered
                    error_message.setText("Please fill out form.");
                    error_message.setTextColor(Color.RED);
                } else {
                    intent.putExtra("name", name);
                    intent.putExtra("color", color);
                    startActivity(intent);  //go to last page
                }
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