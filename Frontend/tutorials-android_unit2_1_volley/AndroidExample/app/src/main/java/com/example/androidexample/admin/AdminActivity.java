
package com.example.androidexample.admin;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.androidexample.settings.SettingsActivity;

public class AdminActivity extends AppCompatActivity {

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);
    private final int lightSage = Color.rgb(230, 238, 232);

    //convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    //rounded background
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }

    //create text
    private TextView createText(String text, int size, int color, boolean bold) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(size);
        textView.setTextColor(color);

        if (bold) {
            textView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return textView;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(sage);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dp(14), dp(20), dp(14), dp(20));

        //dashboard heading
        TextView title = createText("Admin Dashboard", 28, Color.WHITE, true);
        TextView subtitle = createText("TripMate Management", 15, cream, false);
        subtitle.setPadding(0, dp(3), 0, dp(18));

        contentLayout.addView(title);
        contentLayout.addView(subtitle);

        //statistics row
        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);

        addStatCard(statsRow, "—", "Total Trips");
        addStatCard(statsRow, "—", "Featured");
        addStatCard(statsRow, "—", "Admins");

        contentLayout.addView(statsRow);

        //manage trips section
        LinearLayout tripsSection = new LinearLayout(this);
        tripsSection.setOrientation(LinearLayout.VERTICAL);
        tripsSection.setPadding(dp(15), dp(15), dp(15), dp(15));
        tripsSection.setBackground(roundedBackground(cream, 18));

        LinearLayout.LayoutParams tripsParams = new LinearLayout.LayoutParams(-1, -2);
        tripsParams.setMargins(0, dp(15), 0, dp(15));

        TextView tripsTitle = createText("Manage Trips", 21, green, true);
        tripsTitle.setPadding(0, 0, 0, dp(12));
        tripsSection.addView(tripsTitle);

        //placeholder until admin trip endpoints are available
        LinearLayout placeholder = new LinearLayout(this);
        placeholder.setOrientation(LinearLayout.VERTICAL);
        placeholder.setPadding(dp(14), dp(18), dp(14), dp(18));
        placeholder.setBackground(roundedBackground(lightSage, 14));

        TextView placeholderTitle = createText("Trip Management", 18, green, true);

        TextView placeholderDescription = createText("Trip listings, featured trips, and management controls will appear here.", 14, Color.DKGRAY, false);
        placeholderDescription.setPadding(0, dp(8), 0, dp(12));

        Button viewTripsButton = createButton("VIEW ALL TRIPS");
        viewTripsButton.setOnClickListener(v ->
                showComingSoon("Manage Trips"));

        placeholder.addView(placeholderTitle);
        placeholder.addView(placeholderDescription);
        placeholder.addView(viewTripsButton);

        tripsSection.addView(placeholder);
        contentLayout.addView(tripsSection, tripsParams);

        //admin tools heading
        TextView toolsTitle = createText("Admin Tools", 21, Color.WHITE, true);
        toolsTitle.setPadding(0, 0, 0, dp(10));
        contentLayout.addView(toolsTitle);

        //two-column admin tools grid
        GridLayout toolsGrid = new GridLayout(this);
        toolsGrid.setColumnCount(2);
        toolsGrid.setRowCount(2);

        toolsGrid.setRowCount(3);

        addToolCard(toolsGrid, "✉", "Announcements", true);
        addToolCard(toolsGrid, "📍", "Manage Map", false);
        addToolCard(toolsGrid, "♙", "Manage Users", false);
        addToolCard(toolsGrid, "◷", "Admin Activity", false);
        addToolCard(toolsGrid, "⚑", "Reports", false);
        addToolCard(toolsGrid, "⚙", "Settings & Logout", true);

        contentLayout.addView(toolsGrid);

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1));


        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(-1, dp(50));
        backParams.setMargins(dp(14), dp(5), dp(14), dp(12));


        setContentView(mainLayout);
    }

    //statistic card for something fun at the top to track
    private void addStatCard(LinearLayout parent, String value, String label) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(4), dp(15), dp(4), dp(15));
        card.setBackground(roundedBackground(cream, 14));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(85), 1);
        params.setMargins(dp(3), 0, dp(3), 0);

        TextView numberText = createText(value, 24, green, true);
        numberText.setGravity(Gravity.CENTER);

        TextView labelText = createText(label, 12, green, false);
        labelText.setGravity(Gravity.CENTER);

        card.addView(numberText);
        card.addView(labelText);

        parent.addView(card, params);
    }

    //admin tool card, using grid cause
    private void addToolCard(GridLayout grid, String symbol, String label, boolean available) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(8), dp(15), dp(8), dp(15));
        card.setBackground(roundedBackground(cream, 14));

        TextView iconText = createText(symbol, 25, green, true);
        iconText.setGravity(Gravity.CENTER);

        TextView labelText = createText(label, 14, green, true);
        labelText.setGravity(Gravity.CENTER);
        labelText.setPadding(0, dp(6), 0, 0);

        card.addView(iconText);
        card.addView(labelText);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = dp(105);
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(dp(3), dp(3), dp(3), dp(3));

        grid.addView(card, params);

        card.setClickable(true);

        card.setOnClickListener(v -> {
            if (label.equals("Announcements")) {
                Intent intent = new Intent(AdminActivity.this, ManageAnnouncementsActivity.class);
                startActivity(intent);
            }
            else if (label.equals("Settings & Logout")) {
                Intent intent = new Intent(AdminActivity.this, SettingsActivity.class);
                startActivity(intent);

            } else {
                showComingSoon(label);
            }
        });
    }

    //styled button
    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(14);
        button.setTextColor(cream);
        button.setBackground(roundedBackground(green, 12));
        button.setBackgroundTintList(null);
        return button;
    }

    //placeholder message
    private void showComingSoon(String feature) {
        Toast.makeText(this, feature + " coming soon", Toast.LENGTH_SHORT).show();
    }
}
