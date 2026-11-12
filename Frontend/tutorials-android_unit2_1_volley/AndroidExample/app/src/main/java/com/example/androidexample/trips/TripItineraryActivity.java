
package com.example.androidexample.trips;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TripItineraryActivity extends AppCompatActivity {

    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);

    private long tripId;
    private long groupId;
    private String tripName;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tripId = getIntent().getLongExtra("tripId", -1);
        groupId = getIntent().getLongExtra("groupId", -1);
        tripName = getIntent().getStringExtra("tripName");

        if (tripId == -1 || groupId == -1) {
            finish();
            return;
        }

        if (tripName == null) {
            tripName = "Trip";
        }

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(sage);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(30), dp(20), dp(30));

        // Page title
        TextView title = new TextView(this);
        title.setText(tripName + " Itinerary");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        layout.addView(title);

        // Section title
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText("Planned Activities");
        sectionTitle.setTextSize(21);
        sectionTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        sectionTitle.setTextColor(cream);
        sectionTitle.setPadding(0, dp(25), 0, dp(15));

        layout.addView(sectionTitle);

        // Placeholder until backend is connected
        TextView emptyText = new TextView(this);
        emptyText.setText("No activities planned yet.");
        emptyText.setTextSize(16);
        emptyText.setTextColor(Color.WHITE);
        emptyText.setPadding(0, dp(10), 0, dp(20));

        layout.addView(emptyText);

        // Add activity button
        Button addButton = new Button(this);
        addButton.setText("ADD ACTIVITY");
        addButton.setTextColor(Color.WHITE);
        addButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));

        addButton.setOnClickListener(v -> {
            android.widget.Toast.makeText(this, "Add activity coming next!", android.widget.Toast.LENGTH_SHORT).show();
        });

        layout.addView(addButton);

        // Back button
        Button backButton = new Button(this);
        backButton.setText("BACK");
        backButton.setTextColor(Color.WHITE);
        backButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        backButton.setOnClickListener(v -> finish());

        layout.addView(backButton);

        scrollView.addView(layout);
        setContentView(scrollView);
    }
}
