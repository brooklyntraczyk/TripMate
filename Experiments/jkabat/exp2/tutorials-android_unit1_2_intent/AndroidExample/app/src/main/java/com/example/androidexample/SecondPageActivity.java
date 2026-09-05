package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
public class SecondPageActivity extends AppCompatActivity{

    private TextView hello_name; //projects user's name

    private TextView end_message; //end message

    private Button home_button; //back to main page

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.second_page_activity); //link to second page activity

        //initialize UI
        hello_name = findViewById(R.id.hello_name);
        end_message = findViewById(R.id.end_message);
        home_button = findViewById(R.id.home_button);

        end_message.setText("Hope you had fun!");


        hello_name.setText("Hello" + FirstPageActivity.name);


        /* click listener on back button pressed */
        home_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when counter button is pressed, use intent to switch to Counter Activity */
                Intent intent = new Intent(SecondPageActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
}
