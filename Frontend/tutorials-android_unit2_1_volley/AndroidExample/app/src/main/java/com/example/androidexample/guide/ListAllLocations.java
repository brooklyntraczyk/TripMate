
package com.example.androidexample.guide;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ListAllLocations extends AppCompatActivity {

    private Button back;
    private LinearLayout list;
    private String token;

    private String guideURL =
            "http://coms-3090-044.class.las.iastate.edu:8080/guides";

    private final int darkGreen = Color.rgb(55, 95, 79);
    private final int sage = Color.rgb(150, 170, 160);
    private final int cream = Color.rgb(255, 247, 235);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // JWT stuff
        SharedPreferences prefs =
                getSharedPreferences("TripMate", MODE_PRIVATE);

        token = prefs.getString("jwt", null);

        // Build UI
        buildLocationUI();

        // Display location list
        getAllLocations();

        // Back button
        back.setOnClickListener(view -> {
            Intent intent = new Intent(this, GuideSettings.class);
            startActivity(intent);
            finish();
        });
    }

    private void buildLocationUI() {

        // Main screen
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.rgb(150, 170, 160));

        // Header
        TextView heading = new TextView(this);
        heading.setText("TRIPMATE");
        heading.setTextSize(14);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(darkGreen);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, dp(20), 0, dp(5));

        mainLayout.addView(heading);

        // Page title
        TextView subtitle = new TextView(this);
        subtitle.setText("EXPLORE LOCATIONS");
        subtitle.setTextSize(25);
        subtitle.setTypeface(null, Typeface.BOLD);
        subtitle.setTextColor(darkGreen);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(dp(12), dp(8), dp(12), dp(20));

        mainLayout.addView(subtitle);

        // Scrollable location area
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(false);
        scrollView.setVerticalScrollBarEnabled(true);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(18), dp(5), dp(18), dp(18));

        scrollView.addView(list);

        // Scroll area takes remaining screen space
        LinearLayout.LayoutParams scrollParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1
                );

        mainLayout.addView(scrollView, scrollParams);

        // Back button
        back = new Button(this);
        back.setText("BACK");
        back.setTextSize(15);
        back.setTypeface(null, Typeface.BOLD);
        back.setTextColor(Color.WHITE);
        back.setBackground(makeRoundedBackground(darkGreen, 14));

        LinearLayout.LayoutParams backParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(52)
                );

        backParams.setMargins(dp(18), dp(8), dp(18), dp(18));

        mainLayout.addView(back, backParams);

        setContentView(mainLayout);
    }

    private void addLocationCard(
            String title, String address, String link, int locationId) {

        // Individual location card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));

        card.setBackground(
                makeRoundedBackground(Color.WHITE, 16)
        );

        // Location title
        TextView locationTitle = new TextView(this);
        locationTitle.setText(title);
        locationTitle.setTextSize(21);
        locationTitle.setTypeface(null, Typeface.BOLD);
        locationTitle.setTextColor(darkGreen);

        card.addView(locationTitle);

        // Address label
        TextView addressLabel = new TextView(this);
        addressLabel.setText("ADDRESS");
        addressLabel.setTextSize(12);
        addressLabel.setTypeface(null, Typeface.BOLD);
        addressLabel.setTextColor(sage);
        addressLabel.setPadding(0, dp(14), 0, dp(4));

        card.addView(addressLabel);

        // Address value
        TextView addressText = new TextView(this);
        addressText.setText(address);
        addressText.setTextSize(16);
        addressText.setTextColor(Color.DKGRAY);

        card.addView(addressText);

        // Link label
        TextView linkLabel = new TextView(this);
        linkLabel.setText("LOCATION LINK");
        linkLabel.setTextSize(12);
        linkLabel.setTypeface(null, Typeface.BOLD);
        linkLabel.setTextColor(sage);
        linkLabel.setPadding(0, dp(14), 0, dp(4));

        card.addView(linkLabel);

        // Link value
        TextView linkText = new TextView(this);
        linkText.setText(link);
        linkText.setTextSize(16);
        linkText.setTextColor(darkGreen);

        card.addView(linkText);

        // Clickable location card
        card.setClickable(true);
        card.setFocusable(true);

        card.setOnClickListener(view -> {

            Intent intent = new Intent(
                    ListAllLocations.this,
                    TravellerLocationActivity.class
            );

            intent.putExtra("guideId", locationId);

            startActivity(intent);
        });

        // Card spacing
        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(15));

        list.addView(card, cardParams);
    }

    private void getAllLocations() {

        String req_URL = guideURL;

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,

                response -> {

                    Log.d("GET Response", response);

                    try {

                        JSONObject jsonObject =
                                new JSONObject(response);

                        JSONArray locations =
                                jsonObject.getJSONArray("data");

                        // Remove old cards before adding new ones
                        list.removeAllViews();

                        if (locations.length() == 0) {

                            TextView emptyMessage =
                                    new TextView(this);

                            emptyMessage.setText(
                                    "No locations are available yet."
                            );

                            emptyMessage.setTextSize(18);
                            emptyMessage.setTextColor(darkGreen);
                            emptyMessage.setGravity(Gravity.CENTER);
                            emptyMessage.setPadding(
                                    dp(12), dp(30), dp(12), dp(30)
                            );

                            list.addView(emptyMessage);
                        }

                        // Add each location to the scrollable list
                        for (int i = 0; i < locations.length(); i++) {

                            JSONObject locationObject =
                                    locations.getJSONObject(i);

                            String address =
                                    locationObject.getString("location");

                            String link =
                                    locationObject.getString("link");

                            String title =
                                    locationObject.getString("title");

                            int locationId =
                                    locationObject.getInt("id");

                            addLocationCard(
                                    title,
                                    address,
                                    link,
                                    locationId
                            );
                        }

                    } catch (JSONException e) {

                        Log.e(
                                "JSON Error",
                                "Could not parse map locations",
                                e
                        );
                    }
                },

                error -> {

                    Log.e("GET Error", error.toString());

                    if (error.networkResponse != null) {

                        Log.e(
                                "GET Status Code",
                                String.valueOf(
                                        error.networkResponse.statusCode
                                )
                        );

                        if (error.networkResponse.data != null) {

                            String errorBody =
                                    new String(error.networkResponse.data);

                            Log.e("GET Error Response", errorBody);
                        }
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(getRequest);
    }

    private GradientDrawable makeRoundedBackground(
            int color, int radius) {

        GradientDrawable shape = new GradientDrawable();

        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        shape.setStroke(dp(1), sage);

        return shape;
    }

    private int dp(int value) {

        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    private Map<String, String> getAuthHeaders() {

        Map<String, String> headers = new HashMap<>();

        headers.put("Authorization", "Bearer " + token);

        return headers;
    }
}
