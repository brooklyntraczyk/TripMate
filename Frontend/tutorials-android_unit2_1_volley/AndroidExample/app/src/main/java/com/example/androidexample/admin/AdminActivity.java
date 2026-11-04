
package com.example.androidexample.admin;

import android.content.Intent;
import android.content.SharedPreferences;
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

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.settings.SettingsActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class AdminActivity extends AppCompatActivity {

    private static final String BASE_URL =
            "http://coms-3090-044.class.las.iastate.edu:8080";

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);
    private final int lightSage = Color.rgb(230, 238, 232);

    //statistics text views
    private TextView usersCount;
    private TextView tripsCount;
    private TextView groupsCount;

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

    //create styled text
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

        usersCount = addStatCard(statsRow, "Total Users");
        tripsCount = addStatCard(statsRow, "Total Trips");
        groupsCount = addStatCard(statsRow, "Total Groups");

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

        LinearLayout tripCard = new LinearLayout(this);
        tripCard.setOrientation(LinearLayout.VERTICAL);
        tripCard.setPadding(dp(14), dp(18), dp(14), dp(18));
        tripCard.setBackground(roundedBackground(lightSage, 14));

        TextView tripCardTitle = createText("Trip Management", 18, green, true);

        TextView tripDescription = createText("View all trips, filter by status, and manage trip records.", 14, Color.DKGRAY, false);
        tripDescription.setPadding(0, dp(8), 0, dp(12));

        Button viewTripsButton = createButton("VIEW ALL TRIPS");

        viewTripsButton.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, ManageTripsActivity.class);
            startActivity(intent);
        });

        tripCard.addView(tripCardTitle);
        tripCard.addView(tripDescription);
        tripCard.addView(viewTripsButton);

        tripsSection.addView(tripCard);
        contentLayout.addView(tripsSection, tripsParams);

        //admin tools heading
        TextView toolsTitle = createText("Admin Tools", 21, Color.WHITE, true);
        toolsTitle.setPadding(0, 0, 0, dp(10));
        contentLayout.addView(toolsTitle);

        //two-column admin tools grid
        GridLayout toolsGrid = new GridLayout(this);
        toolsGrid.setColumnCount(2);
        toolsGrid.setRowCount(3);

        addToolCard(toolsGrid, "✉", "Announcements", true);
        addToolCard(toolsGrid, "♙", "Manage Users", true);
        addToolCard(toolsGrid, "♧", "Manage Groups", true);
        addToolCard(toolsGrid, "✉", "Reports", true);
        addToolCard(toolsGrid, "⚲", "Inspect Pins", true); //change to false if not working, will shut it down
        addToolCard(toolsGrid, "⚙", "Settings & Logout", true);

        contentLayout.addView(toolsGrid);

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(mainLayout);
    }

    //create a statistic card and return its number text view
    private TextView addStatCard(LinearLayout parent, String label) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(4), dp(15), dp(4), dp(15));
        card.setBackground(roundedBackground(cream, 14));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(85), 1);
        params.setMargins(dp(3), 0, dp(3), 0);

        TextView numberText = createText("—", 24, green, true);
        numberText.setGravity(Gravity.CENTER);

        TextView labelText = createText(label, 12, green, false);
        labelText.setGravity(Gravity.CENTER);

        card.addView(numberText);
        card.addView(labelText);

        parent.addView(card, params);

        return numberText;
    }

    //create an admin tool card
    private void addToolCard(GridLayout grid, String symbol, String label, boolean available) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(8), dp(15), dp(8), dp(15));

        card.setBackground(roundedBackground(available ? cream : lightSage, 14));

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
                startActivity(new Intent(AdminActivity.this, ManageAnnouncementsActivity.class));
            }
            else if (label.equals("Manage Users")) {
                startActivity(new Intent(AdminActivity.this, ManageUsersActivity.class));
            }
            else if (label.equals("Manage Groups")) {
                startActivity(new Intent(AdminActivity.this, ManageGroupsActivity.class));
            }
            else if (label.equals("Reports")) {
                startActivity(new Intent(AdminActivity.this, ManageReportsActivity.class));
            }
            else if (label.equals("Settings & Logout")) {
                startActivity(new Intent(AdminActivity.this, SettingsActivity.class));
            }
            else if (label.equals("Inspect Pins")) {
                startActivity(new Intent(AdminActivity.this, ManageMapPinsActivity.class));
            }
            else {
                showComingSoon(label);
            }
        });
    }

    //get JWT authorization headers
    private Map<String, String> getAuthHeaders() {
        SharedPreferences preferences = getSharedPreferences("TripMate", MODE_PRIVATE);

        String token = preferences.getString("jwt", "");

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);

        return headers;
    }

    //get the list from the backend response
    private JSONArray extractArray(JSONObject response) {
        String[] keys = {"data", "result", "content"};

        for (String key : keys) {
            JSONArray array = response.optJSONArray(key);

            if (array != null) {
                return array;
            }

            JSONObject nested = response.optJSONObject(key);

            if (nested != null) {
                for (String nestedKey : keys) {
                    array = nested.optJSONArray(nestedKey);

                    if (array != null) {
                        return array;
                    }
                }
            }
        }

        return null;
    }

    //load a statistic from an admin endpoint
    private void loadStat(String endpoint, TextView countView) {

        countView.setText("—");

        String url = BASE_URL + endpoint;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    JSONArray items = extractArray(response);

                    if (items != null) {
                        countView.setText(String.valueOf(items.length()));
                    } else {
                        countView.setText("—");
                    }
                },
                error -> {
                    countView.setText("—");

                    int code = error.networkResponse == null ? -1 : error.networkResponse.statusCode;

                    android.util.Log.w("AdminActivity", "Could not load " + endpoint + " (HTTP " + code + ")");
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return getAuthHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    //refresh dashboard statistics
    private void loadStatistics() {
        loadStat("/admin/users", usersCount);
        loadStat("/admin/trips", tripsCount);
        loadStat("/admin/groups", groupsCount);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    //placeholder message for unfinished tools
    private void showComingSoon(String feature) {
        Toast.makeText(this, feature + " coming soon", Toast.LENGTH_SHORT).show();
    }
}
