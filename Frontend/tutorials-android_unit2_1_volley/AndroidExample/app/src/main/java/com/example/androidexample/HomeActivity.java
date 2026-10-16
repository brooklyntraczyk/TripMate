
package com.example.androidexample;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);

    //convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    //create rounded background
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.rgb(150, 170, 160));

        //scrollable content
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dp(20), dp(25), dp(20), dp(20));

        //title
        TextView title = new TextView(this);
        title.setText("TripMate");
        title.setTextSize(36);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        //welcome text
        TextView welcomeText = new TextView(this);
        welcomeText.setText("Welcome to TripMate!");
        welcomeText.setTextSize(17);
        welcomeText.setTextColor(cream);
        welcomeText.setGravity(Gravity.CENTER);
        welcomeText.setPadding(0, dp(8), 0, dp(25));

        //announcements card
        LinearLayout announcementsLayout = new LinearLayout(this);
        announcementsLayout.setOrientation(LinearLayout.VERTICAL);
        announcementsLayout.setPadding(dp(20), dp(18), dp(20), dp(18));
        announcementsLayout.setBackground(roundedBackground(cream, 20));

        //announcement title
        TextView announcementsTitle = new TextView(this);
        announcementsTitle.setText("Announcements");
        announcementsTitle.setTextSize(20);
        announcementsTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        announcementsTitle.setTextColor(green);

        //announcement message
        TextView announcementText = new TextView(this);
        announcementText.setText("Welcome to TripMate! Check here for future updates.");
        announcementText.setTextSize(15);
        announcementText.setTextColor(Color.DKGRAY);
        announcementText.setPadding(0, dp(8), 0, 0);

        announcementsLayout.addView(announcementsTitle);
        announcementsLayout.addView(announcementText);

        //add homepage content
        contentLayout.addView(title);
        contentLayout.addView(welcomeText);
        contentLayout.addView(announcementsLayout);

        //featured trips will be added here later

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        //bottom navigation bar
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER);
        bottomBar.setBackgroundColor(cream);
        bottomBar.setPadding(dp(5), dp(15), dp(5), dp(15));

        //navigation buttons
        TextView createTrip = createNavItem("CREATE\nTRIP");
        TextView myTrips = createNavItem("MY\nTRIPS");
        TextView chat = createNavItem("CHAT");
        TextView settings = createNavItem("SETTINGS");

        //make navigation sections equal width
        bottomBar.addView(createTrip, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(myTrips, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(chat, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(settings, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        //add bottom navigation
        mainLayout.addView(bottomBar);

        setContentView(mainLayout);

        //create trip
        createTrip.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CreateTripActivity.class);
            startActivity(intent);
        });

        //my trips
        myTrips.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MyTrips.class);
            startActivity(intent);
        });

        //chat
        chat.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
            startActivity(intent);
        });

        //settings
        settings.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    //create navigation text
    private TextView createNavItem(String text) {
        TextView item = new TextView(this);
        item.setText(text);
        item.setTextSize(13);
        item.setTextColor(green);
        item.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(2), dp(5), dp(2), dp(5));
        item.setClickable(true);
        return item;
    }
}
