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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create the main screen layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(50, 50, 50, 50);

        // Light adventure green background
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        // Create the TripMate title
        TextView title = new TextView(this);
        title.setText("TripMate");
        title.setTextSize(36);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        // Create subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("Plan together. Travel together.\n\n");
        subtitle.setTextSize(18);
        subtitle.setTextColor(Color.rgb(105, 75, 50));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 20, 0, 0);

        // Create login button
        Button loginButton = new Button(this);
        loginButton.setText("Login");
        loginButton.setTextSize(18);
        loginButton.setTextColor(Color.WHITE);
        loginButton.setBackgroundColor(Color.rgb(55, 90, 60));

        // Add views to the screen
        mainLayout.addView(title);
        mainLayout.addView(subtitle);
        mainLayout.addView(loginButton);

        // Display the layout
        setContentView(mainLayout);

        // Open login screen
        loginButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId(); // Get the ID of the clicked button


    }
}
