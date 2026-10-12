package com.example.androidexample;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //create title
        TextView title = new TextView(this);
        title.setText("TripMate");
        title.setTextSize(36);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 40, 0, 0);

        //create welcome text
        TextView welcomeText = new TextView(this);
        welcomeText.setText("Welcome to TripMate!");
        welcomeText.setTextSize(22);
        welcomeText.setTextColor(Color.rgb(105, 75, 50));
        welcomeText.setGravity(Gravity.CENTER);
        welcomeText.setPadding(0, 15, 0, 20);


        //create announcements section
        LinearLayout announcementsLayout = new LinearLayout(this);
        announcementsLayout.setOrientation(LinearLayout.VERTICAL);
        announcementsLayout.setBackgroundColor(Color.WHITE);
        announcementsLayout.setPadding(25, 15, 25, 15);

        LinearLayout.LayoutParams announcementParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        announcementParams.setMargins(20, 5, 20, 10);
        announcementsLayout.setLayoutParams(announcementParams);

        //announcements title
        TextView announcementsTitle = new TextView(this);
        announcementsTitle.setText("Announcements");
        announcementsTitle.setTextSize(19);
        announcementsTitle.setTextColor(Color.rgb(55, 90, 60));

        //announcement message
        TextView announcementText = new TextView(this);
        announcementText.setText("Welcome to TripMate! Check here for future updates."); //implement backend here later
        announcementText.setTextSize(14);
        announcementText.setTextColor(Color.BLACK);
        announcementText.setPadding(0, 5, 0, 0);

        announcementsLayout.addView(announcementsTitle);
        announcementsLayout.addView(announcementText);

        //temporary empty space for future homepage things like featured trips
        Space space = new Space(this);
        LinearLayout.LayoutParams spaceParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        space.setLayoutParams(spaceParams);

        //create bottom navigation bar
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER);
        bottomBar.setBackgroundColor(Color.WHITE);

        //create trip section
        TextView createTrip = new TextView(this);
        createTrip.setText("CREATE\nTRIP");
        createTrip.setTextSize(14);
        createTrip.setTextColor(Color.BLACK);
        createTrip.setGravity(Gravity.CENTER);
        createTrip.setPadding(0, 25, 0, 25);
        createTrip.setClickable(true);

        //create my trips section
        TextView myTrips = new TextView(this);
        myTrips.setText("MY\nTRIPS");
        myTrips.setTextSize(14);
        myTrips.setTextColor(Color.BLACK);
        myTrips.setGravity(Gravity.CENTER);
        myTrips.setPadding(0, 25, 0, 25);
        myTrips.setClickable(true);

        //create chat section
        TextView chat = new TextView(this);
        chat.setText("CHAT");
        chat.setTextSize(14);
        chat.setTextColor(Color.BLACK);
        chat.setGravity(Gravity.CENTER);
        chat.setPadding(0, 25, 0, 25);
        chat.setClickable(true);

        //create settings section
        TextView settings = new TextView(this);
        settings.setText("SETTINGS");
        settings.setTextSize(14);
        settings.setTextColor(Color.BLACK);
        settings.setGravity(Gravity.CENTER);
        settings.setPadding(0, 25, 0, 25);
        settings.setClickable(true);

        //make all four sections equal width
        LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);

        createTrip.setLayoutParams(navParams);
        myTrips.setLayoutParams(navParams);
        chat.setLayoutParams(navParams);
        settings.setLayoutParams(navParams);

        //add sections to navigation bar
        bottomBar.addView(createTrip);
        bottomBar.addView(myTrips);
        bottomBar.addView(chat);
        bottomBar.addView(settings);

        //add everything to page
        mainLayout.addView(title);
        mainLayout.addView(welcomeText);
        mainLayout.addView(announcementsLayout);
        mainLayout.addView(space);
        mainLayout.addView(bottomBar);

        setContentView(mainLayout);

        //create trip link
        createTrip.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CreateTripActivity.class);
            startActivity(intent);
        });

        //my trips link
        myTrips.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MyTrips.class);
            startActivity(intent);
        });

        //chat
        chat.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
            startActivity(intent);
        });

        //open settings
        settings.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }
}