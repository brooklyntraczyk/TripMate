package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MyTrips extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create scroll view
        ScrollView scrollView = new ScrollView(this);

        //create main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(60, 60, 60, 60);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //page title
        TextView title = new TextView(this);
        title.setText("My Trips");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);

        //section title
        TextView upcomingTitle = new TextView(this);
        upcomingTitle.setText("Upcoming Trips");
        upcomingTitle.setTextSize(22);
        upcomingTitle.setTextColor(Color.rgb(55, 90, 60));
        upcomingTitle.setPadding(0, 20, 0, 20);

        //temporary message until backend is connected
        TextView noTripsText = new TextView(this);
        noTripsText.setText("No trips to display yet.");
        noTripsText.setTextSize(18);
        noTripsText.setTextColor(Color.DKGRAY);
        noTripsText.setGravity(Gravity.CENTER);
        noTripsText.setPadding(20, 60, 20, 60);
        noTripsText.setBackgroundColor(Color.WHITE);

        //back button
        Button backButton = new Button(this);
        backButton.setText("BACK");
        backButton.setPadding(0, 20, 0, 20);

        //add views
        mainLayout.addView(title);
        mainLayout.addView(upcomingTitle);
        mainLayout.addView(noTripsText);
        mainLayout.addView(backButton);

        scrollView.addView(mainLayout);

        setContentView(scrollView);

        //go back
        backButton.setOnClickListener(v -> {
            finish();
        });
    }
}