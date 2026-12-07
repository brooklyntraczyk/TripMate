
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

public class GuideLocationActivity extends AppCompatActivity {

    private TextView title;
    private TextView descript;
    private TextView address;
    private TextView link;
    private TextView activities;
    private TextView guides;

    private Button back;
    private Button del_loc;
    private Button del_pin;
    private Button createPin;

    private TextView errmsg;

    private String token;
    private int guideid = -1;
    private int mapid = -1;

    private String guideURL =
            "http://coms-3090-044.class.las.iastate.edu:8080/guides";

    private String mapURL =
            "http://coms-3090-044.class.las.iastate.edu:8080/map-pin";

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

        // Build the UI using Java
        buildGuideUI();

        // Get map pin ID and guide information
        Getid();
        makeGetReq();

        // Back button
        back.setOnClickListener(v -> {
            Intent intent = new Intent(this, GuideSettings.class);
            startActivity(intent);
        });

        // Delete location button
        del_loc.setOnClickListener(view -> {
            deleteLoc();
        });

        // Delete pin button
        del_pin.setOnClickListener(view -> {
            deletePin();
        });

        // Create map pin button
        createPin.setOnClickListener(view -> {
            Intent intent = new Intent(this, CreateMapPin.class);
            startActivity(intent);
        });
    }

    private void buildGuideUI() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(cream);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(20), dp(24), dp(20), dp(24));
        mainLayout.setBackgroundColor(Color.rgb(150, 170, 160));

        scrollView.addView(mainLayout);

        // TripMate heading
        TextView heading = new TextView(this);
        heading.setText("TRIPMATE");
        heading.setTextSize(14);
        heading.setLetterSpacing(0.15f);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(darkGreen);
        heading.setGravity(Gravity.CENTER);

        mainLayout.addView(heading);

        // Page subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR GUIDE LOCATION");
        subtitle.setTextSize(25);
        subtitle.setTypeface(null, Typeface.BOLD);
        subtitle.setTextColor(darkGreen);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(8), 0, dp(20));

        mainLayout.addView(subtitle);

        // Location title card
        LinearLayout titleCard = new LinearLayout(this);
        titleCard.setOrientation(LinearLayout.VERTICAL);
        titleCard.setGravity(Gravity.CENTER);
        titleCard.setPadding(dp(18), dp(24), dp(18), dp(24));

        titleCard.setBackground(
                makeRoundedBackground(Color.WHITE, sage, 20)
        );

        title = createContentText();
        title.setText("Loading your location...");
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(darkGreen);
        title.setGravity(Gravity.CENTER);

        titleCard.addView(title);

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        titleParams.setMargins(0, 0, 0, dp(18));

        mainLayout.addView(titleCard, titleParams);

        // Information text fields
        descript = createContentText();
        address = createContentText();
        activities = createContentText();
        guides = createContentText();
        link = createContentText();

        // Information cards
        mainLayout.addView(
                createInfoCard("ABOUT THIS LOCATION", descript)
        );

        mainLayout.addView(
                createInfoCard("ADDRESS", address)
        );

        mainLayout.addView(
                createInfoCard("ACTIVITIES", activities)
        );

        mainLayout.addView(
                createInfoCard("CURRENT GUIDES", guides)
        );

        mainLayout.addView(
                createInfoCard("WEBSITE / LINK", link)
        );

        // Status and error message
        errmsg = createContentText();
        errmsg.setTextColor(darkGreen);
        errmsg.setGravity(Gravity.CENTER);

        mainLayout.addView(errmsg);

        // Create Pin button
        createPin = createButton(
                "CREATE MAP PIN",
                darkGreen
        );

        // Delete Pin button
        del_pin = createButton(
                "DELETE MAP PIN",
                Color.rgb(170, 65, 65)
        );

        // Delete Location button
        del_loc = createButton(
                "DELETE LOCATION",
                Color.rgb(170, 65, 65)
        );

        // Back button
        back = createButton(
                "BACK",
                darkGreen
        );

        // Add buttons to layout
        addGuideButton(mainLayout, createPin);
        addGuideButton(mainLayout, del_pin);
        addGuideButton(mainLayout, del_loc);
        addGuideButton(mainLayout, back);

        setContentView(scrollView);
    }

    private LinearLayout createInfoCard(
            String heading, TextView content) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));

        card.setBackground(
                makeRoundedBackground(Color.WHITE, sage, 16)
        );

        TextView label = new TextView(this);
        label.setText(heading);
        label.setTextSize(13);
        label.setTypeface(null, Typeface.BOLD);
        label.setTextColor(darkGreen);
        label.setLetterSpacing(0.08f);

        card.addView(label);

        content.setPadding(0, dp(8), 0, 0);

        card.addView(content);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(12));

        card.setLayoutParams(params);

        return card;
    }

    private TextView createContentText() {

        TextView text = new TextView(this);

        text.setTextSize(16);
        text.setTextColor(Color.rgb(55, 55, 55));
        text.setGravity(Gravity.START);
        text.setLineSpacing(dp(4), 1.0f);

        return text;
    }

    private Button createButton(String buttonText, int color) {

        Button button = new Button(this);

        button.setText(buttonText);
        button.setTextSize(15);
        button.setTypeface(null, Typeface.BOLD);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(true);

        button.setBackground(
                makeRoundedBackground(color, color, 14)
        );

        return button;
    }

    private void addGuideButton(
            LinearLayout layout, Button button) {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(52)
                );

        params.setMargins(0, dp(6), 0, dp(6));

        layout.addView(button, params);
    }

    private GradientDrawable makeRoundedBackground(
            int color, int strokeColor, int radius) {

        GradientDrawable shape = new GradientDrawable();

        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        shape.setStroke(dp(1), strokeColor);

        return shape;
    }

    private int dp(int value) {

        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    private void makeGetReq() {

        String req_URL = guideURL + "/me";

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,

                response -> {

                    Log.d("GET Response", response);

                    try {

                        JSONObject jsonObject =
                                new JSONObject(response);

                        // Get guide information
                        JSONObject guide =
                                jsonObject.getJSONObject("data");

                        String setTitle =
                                guide.getString("title");

                        String setAddress =
                                guide.getString("location");

                        String setDescript =
                                guide.getString("description");

                        String setLink =
                                guide.getString("link");

                        String setActivities =
                                guide.getString("activities");

                        guideid = guide.getInt("id");

                        // Get guide users
                        JSONArray guideUsers =
                                guide.getJSONArray("guideUsers");

                        String setGuides = guideUsers.toString();

                        // Display guide information
                        title.setText(setTitle);
                        address.setText(setAddress);
                        descript.setText(setDescript);
                        guides.setText(setGuides);
                        link.setText(setLink);
                        activities.setText(setActivities);

                    } catch (JSONException e) {

                        Log.e("JSON Error", e.toString());

                        title.setText("Location Unavailable");
                        descript.setText(
                                "Could not load your location information."
                        );
                    }
                },

                error -> {

                    Log.e("GET Error", error.toString());

                    descript.setText(
                            "Could not retrieve location information."
                    );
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

    private void Getid() {

        String req_URL = mapURL + "/my-pins";

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,

                response -> {

                    Log.d("GET Response", response);

                    try {

                        JSONObject jsonObject =
                                new JSONObject(response);

                        // Get the data array
                        JSONArray mapArray =
                                jsonObject.getJSONArray("data");

                        // Check if the array has at least one instance
                        if (mapArray.length() > 0) {

                            // Get the first map pin
                            JSONObject map =
                                    mapArray.getJSONObject(0);

                            // Save its ID
                            mapid = map.getInt("id");

                            Log.d("MAP ID",
                                    "First map ID: " + mapid);

                        } else {

                            Log.d("MAP ID", "No map pins found");
                        }

                    } catch (JSONException e) {

                        Log.e("JSON Error", e.toString());
                    }
                },

                error -> {

                    Log.e("GET Error", error.toString());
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

    private Map<String, String> getAuthHeaders() {

        Map<String, String> headers = new HashMap<>();

        headers.put("Authorization", "Bearer " + token);

        return headers;
    }

    private void deletePin() {

        // Make sure the map pin ID has been retrieved
        if (mapid == -1) {
            errmsg.setText("No map pin was found to delete.");
            return;
        }

        // Create DELETE request
        String URL = mapURL + "/" + mapid;

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                URL,

                response -> {
                    errmsg.setText("Pin deleted!");
                    mapid = -1;
                },

                error -> {

                    if (error.networkResponse != null) {

                        errmsg.setText(
                                "Delete failed: " +
                                        error.networkResponse.statusCode
                        );
                    }
                    else {

                        errmsg.setText(
                                "Could not connect to server."
                        );
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        // Send request
        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(deleteRequest);
    }

    private void deleteLoc() {

        // Create DELETE request
        String URL = guideURL + "/me";

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                URL,

                response -> {
                    errmsg.setText("Location deleted!");
                    title.setText("Location Deleted");
                },

                error -> {

                    if (error.networkResponse != null) {

                        errmsg.setText(
                                "Delete failed: " +
                                        error.networkResponse.statusCode
                        );
                    }
                    else {

                        errmsg.setText(
                                "Could not connect to server."
                        );
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        // Send request
        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(deleteRequest);
    }
}
