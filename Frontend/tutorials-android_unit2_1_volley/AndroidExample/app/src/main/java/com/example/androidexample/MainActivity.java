package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;
import android.widget.Button;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // Declare button variables
    private Button strBtn, jsonObjBtn, jsonArrBtn, imgBtn;

    public static String global_username;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //startActivity(new Intent(MainActivity.this, SignUpActivity.class));

        // Create the main screen layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(50, 50, 50, 50);

        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //create the TripMate title
        TextView title = new TextView(this);
        title.setText("TripMate");
        title.setTextSize(36);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        //create subtitle I randomly came up with
        TextView subtitle = new TextView(this);
        subtitle.setText("Plan together. Travel together.\n\n");
        subtitle.setTextSize(18);
        subtitle.setTextColor(Color.rgb(105, 75, 50));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 20, 0, 0);

        //create a login button
        Button loginButton = new Button(this);
        loginButton.setText("Lets Go!");
        loginButton.setTextSize(18);
        loginButton.setTextColor(Color.WHITE);
        loginButton.setBackgroundColor(Color.rgb(55, 90, 60));

        //add views to the screen
        mainLayout.addView(title);
        mainLayout.addView(subtitle);
        mainLayout.addView(loginButton);

        //display the layout
        setContentView(mainLayout);

        //open login screen
        loginButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    //not much use rn
    @Override
    public void onClick(View v) {
        int id = v.getId(); //get the ID of the clicked button


    }
}
