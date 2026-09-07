package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.graphics.Color;

public class SecondPageActivity extends AppCompatActivity{

    private TextView hello_name; //projects user's name

    private TextView end_message; //end message

    private Button home_button; //back to main page

    private ConstraintLayout background; //background

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.second_page_activity); //link to second page activity

        //initialize UI
        hello_name = findViewById(R.id.hello_name);
        end_message = findViewById(R.id.end_message);
        home_button = findViewById(R.id.home_button);
        background = findViewById(R.id.secondpage_background);

        end_message.setText("Hope you had fun, you should play again!");
        //get name and color Extras
        String name = getIntent().getStringExtra("name");
        String color = getIntent().getStringExtra("color");

        //create name message
        String hello_message = "Hello " + name + "!";
        hello_name.setText(hello_message);
       //set message color
        if ("Red".equals(color)){
            hello_name.setTextColor(Color.RED);
            background.setBackgroundColor(Color.rgb(255,205,210));
        } else if ("Blue".equals(color)){
            hello_name.setTextColor(Color.BLUE);
            background.setBackgroundColor(Color.rgb(187,222,251));
        } else {
            hello_name.setTextColor(Color.GREEN);
            background.setBackgroundColor(Color.rgb(200,230,201));
        };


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
