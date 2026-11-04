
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
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ManageMapPinsActivity extends AppCompatActivity {

    private final String BASE_URL = "http://coms-3090-044.class.las.iastate.edu:8080/map-pin";

    private final int green = Color.rgb(55, 95, 79);
    private final int sage = Color.rgb(150, 170, 160);
    private final int cream = Color.rgb(255, 247, 235);

    private LinearLayout pinsList;
    private TextView statusText;

    //convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    //rounded background
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    //create styled button
    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(15);
        button.setTextColor(Color.WHITE);
        button.setBackground(roundedBackground(green, 12));
        button.setBackgroundTintList(null);
        return button;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(sage);
        mainLayout.setPadding(dp(20), dp(25), dp(20), dp(20));

        //page title
        TextView title = new TextView(this);
        title.setText("Map Pins");
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        mainLayout.addView(title);

        //subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("View all TripMate map pins.");
        subtitle.setTextSize(15);
        subtitle.setTextColor(cream);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(10), 0, dp(20));
        mainLayout.addView(subtitle);

        //status message
        statusText = new TextView(this);
        statusText.setText("Loading map pins...");
        statusText.setTextSize(15);
        statusText.setTextColor(cream);
        statusText.setPadding(0, dp(10), 0, dp(15));
        mainLayout.addView(statusText);

        //scrollable list
        ScrollView scrollView = new ScrollView(this);

        pinsList = new LinearLayout(this);
        pinsList.setOrientation(LinearLayout.VERTICAL);

        scrollView.addView(pinsList);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        //back button
        Button backButton = createButton("BACK");
        backButton.setOnClickListener(v -> finish());
        mainLayout.addView(backButton);

        setContentView(mainLayout);

        loadMapPins();
    }

    //get all map pins from backend
    private void loadMapPins() {

        statusText.setText("Loading map pins...");

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                BASE_URL + "/all",
                null,

                response -> {
                    Log.d("MAP_PINS", "Response: " + response);

                    JSONArray pins = response.optJSONArray("data");

                    if (pins == null) {
                        statusText.setText("Could not read map pins.");
                        return;
                    }

                    displayMapPins(pins);
                },

                error -> {
                    int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                    Log.e("MAP_PINS", "GET failed: " + code, error);

                    statusText.setText("Could not load map pins: " + code);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();

                String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");

                headers.put("Authorization", "Bearer " + token);

                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    //display all map pins
    private void displayMapPins(JSONArray pins) {

        pinsList.removeAllViews();

        if (pins.length() == 0) {
            statusText.setText("No map pins found.");
            return;
        }

        statusText.setText("Total Map Pins: " + pins.length());

        for (int i = 0; i < pins.length(); i++) {

            JSONObject pin = pins.optJSONObject(i);

            if (pin == null) {
                continue;
            }

            //get pin information
            String title = pin.optString("title", "Untitled Pin");
            String description = pin.optString("description", "");
            String category = pin.optString("category", "Uncategorized");

            double latitude = pin.optDouble("latitude", 0);
            double longitude = pin.optDouble("longitude", 0);

            long pinId = pin.optLong("id", -1);

            //create pin card
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(15), dp(15), dp(15), dp(15));
            card.setBackground(roundedBackground(cream, 15));

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.bottomMargin = dp(12);

            //pin title
            TextView pinTitle = new TextView(this);
            pinTitle.setText(title);
            pinTitle.setTextSize(20);
            pinTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            pinTitle.setTextColor(green);
            card.addView(pinTitle);

            //pin details
            TextView pinDetails = new TextView(this);
            pinDetails.setText("Pin ID: " + pinId +
                            "\nCategory: " + category +
                            "\nDescription: " + description +
                            "\nLatitude: " + latitude +
                            "\nLongitude: " + longitude
            );

            pinDetails.setTextSize(14);
            pinDetails.setTextColor(Color.DKGRAY);
            pinDetails.setPadding(0, dp(10), 0, 0);

            card.addView(pinDetails);

            pinsList.addView(card, cardParams);
        }
    }
}
