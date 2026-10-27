
package com.example.androidexample.admin;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import com.example.androidexample.settings.SettingsActivity;
import com.example.androidexample.admin.ManageAnnouncementsActivity;

import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends AppCompatActivity {

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);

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
        mainLayout.setBackgroundColor(sage);

        //scrollable content
        ScrollView scrollView = new ScrollView(this);

        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dp(20), dp(25), dp(20), dp(20));

        //dashboard title
        TextView title = new TextView(this);
        title.setText("Admin Dashboard");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Manage TripMate");
        subtitle.setTextSize(16);
        subtitle.setTextColor(cream);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(5), 0, dp(20));

        contentLayout.addView(title);
        contentLayout.addView(subtitle);

        //dashboard sections
        addSection(contentLayout,
                "Manage Trips",
                "View all trips, feature trips, delete trips, and contact group leaders.",
                "VIEW ALL TRIPS");

        addSection(contentLayout,
                "Manage Announcements",
                "Create announcements and view which admin posted them.",
                "MANAGE ANNOUNCEMENTS");

        addSection(contentLayout,
                "Manage Users",
                "View travelers and guides, and promote users to admin.",
                "MANAGE USERS");

        addSection(contentLayout,
                "Admin Activity",
                "See which admins featured trips or created announcements.",
                "VIEW ACTIVITY");

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        //bottom navigation
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER);
        bottomBar.setBackgroundColor(cream);
        bottomBar.setPadding(dp(10), dp(15), dp(10), dp(15));

        TextView dashboardNav = createNavItem("DASHBOARD");
        TextView tripsNav = createNavItem("ALL TRIPS");
        TextView usersNav = createNavItem("USERS");
        TextView settingsNav = createNavItem("SETTINGS");

        bottomBar.addView(dashboardNav,
                new LinearLayout.LayoutParams(0, -2, 1));
        bottomBar.addView(tripsNav,
                new LinearLayout.LayoutParams(0, -2, 1));
        bottomBar.addView(usersNav,
                new LinearLayout.LayoutParams(0, -2, 1));
        bottomBar.addView(settingsNav,
                new LinearLayout.LayoutParams(0, -2, 1));

        mainLayout.addView(bottomBar);

        setContentView(mainLayout);

        //navigation will be connected as pages are created
        dashboardNav.setOnClickListener(v ->
                Toast.makeText(this, "Admin Dashboard", Toast.LENGTH_SHORT).show());

        tripsNav.setOnClickListener(v ->
                Toast.makeText(this, "Manage Trips coming soon", Toast.LENGTH_SHORT).show());

        usersNav.setOnClickListener(v ->
                Toast.makeText(this, "Manage Users coming soon", Toast.LENGTH_SHORT).show());

        //open settings
        settingsNav.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    //create dashboard section
    private void addSection(LinearLayout parent, String heading,
                            String description, String buttonText) {

        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(16), dp(14), dp(16), dp(14));
        section.setBackground(roundedBackground(cream, 18));

        LinearLayout.LayoutParams sectionParams =
                new LinearLayout.LayoutParams(-1, -2);
        sectionParams.bottomMargin = dp(12);

        TextView headingText = new TextView(this);
        headingText.setText(heading);
        headingText.setTextSize(19);
        headingText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        headingText.setTextColor(green);

        TextView descriptionText = new TextView(this);
        descriptionText.setText(description);
        descriptionText.setTextSize(14);
        descriptionText.setTextColor(Color.DKGRAY);
        descriptionText.setPadding(0, dp(6), 0, dp(10));

        Button actionButton = new Button(this);
        actionButton.setText(buttonText);
        actionButton.setTextSize(13);
        actionButton.setTextColor(cream);
        actionButton.setBackground(roundedBackground(green, 10));

        actionButton.setOnClickListener(v -> {

            if (heading.equals("Manage Announcements")) {
                Intent intent = new Intent(AdminActivity.this, ManageAnnouncementsActivity.class
                );
                startActivity(intent);
            } else {
                Toast.makeText(this, heading + " coming soon", Toast.LENGTH_SHORT).show();
            }

        });

        section.addView(headingText);
        section.addView(descriptionText);
        section.addView(actionButton);

        parent.addView(section, sectionParams);
    }

    //create navigation text
    private TextView createNavItem(String text) {
        TextView item = new TextView(this);
        item.setText(text);
        item.setTextSize(12);
        item.setTextColor(green);
        item.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(2), dp(5), dp(2), dp(5));
        item.setClickable(true);
        return item;
    }
}
