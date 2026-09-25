package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //background
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(60, 60, 60, 60);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //title
        TextView title = new TextView(this);
        title.setText("TripMate");
        title.setTextSize(36);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        //subtitle
        TextView welcomeText = new TextView(this);
        welcomeText.setText("Welcome to TripMate!");
        welcomeText.setTextSize(22);
        welcomeText.setTextColor(Color.rgb(105, 75, 50));
        welcomeText.setGravity(Gravity.CENTER);
        welcomeText.setPadding(0, 20, 0, 50);

        //all the buttons
        Button createTripButton = new Button(this);
        createTripButton.setText("Create Trip");

        Button tripsButton = new Button(this);
        tripsButton.setText("My Trips");

        Button editProfileButton = new Button(this);
        editProfileButton.setText("Edit Profile");
        //listener cause we messed with this one
        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        //add all the things to the home page
        mainLayout.addView(title);
        mainLayout.addView(welcomeText);
        mainLayout.addView(createTripButton);
        mainLayout.addView(tripsButton);
        mainLayout.addView(editProfileButton);

        setContentView(mainLayout);
    }
}