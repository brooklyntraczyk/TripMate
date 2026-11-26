
package com.example.androidexample.guide;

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

public class TravellerLocationActivity extends AppCompatActivity {

    private TextView title;
    private TextView descript;
    private TextView address;
    private TextView link;
    private TextView activities;
    private TextView guides;
    private Button back;
    private String token;
    private TextView errmsg;
    private int guideId;

    private String guideURL =
            "http://coms-3090-044.class.las.iastate.edu:8080/guides";

    private final int darkGreen = Color.rgb(55, 95, 79);
    private final int sage = Color.rgb(150, 170, 160);
    private final int cream = Color.rgb(255, 247, 235);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs =
                getSharedPreferences("TripMate", MODE_PRIVATE);

        token = prefs.getString("jwt", null);
        guideId = getIntent().getIntExtra("guideId", -1);

        buildTravellerUI();

        makeGetReq();

        back.setOnClickListener(v -> finish());
    }

    private void buildTravellerUI() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(cream);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(20), dp(24), dp(20), dp(24));
        mainLayout.setBackgroundColor(Color.rgb(150, 170, 160));

        scrollView.addView(mainLayout);

        // Page heading
        TextView heading = new TextView(this);
        heading.setText("TRIPMATE");
        heading.setTextSize(14);
        heading.setLetterSpacing(0.15f);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(darkGreen);
        heading.setGravity(Gravity.CENTER);

        mainLayout.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("LOCATION GUIDE");
        subtitle.setTextSize(25);
        subtitle.setTypeface(null, Typeface.BOLD);
        subtitle.setTextColor(darkGreen);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(8), 0, dp(20));

        mainLayout.addView(subtitle);

        // Main location title
        LinearLayout titleCard = new LinearLayout(this);
        titleCard.setOrientation(LinearLayout.VERTICAL);
        titleCard.setGravity(Gravity.CENTER);
        titleCard.setPadding(dp(18), dp(24), dp(18), dp(24));
        titleCard.setBackground(makeRoundedBackground(Color.WHITE, sage, 20));

        title = new TextView(this);
        title.setText("Loading location...");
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

        // Location information
        descript = createContentText();
        address = createContentText();
        activities = createContentText();
        guides = createContentText();
        link = createContentText();

        mainLayout.addView(createInfoCard("ABOUT THIS LOCATION", descript));
        mainLayout.addView(createInfoCard("ADDRESS", address));
        mainLayout.addView(createInfoCard("ACTIVITIES", activities));
        mainLayout.addView(createInfoCard("CURRENT GUIDES", guides));
        mainLayout.addView(createInfoCard("WEBSITE / LINK", link));

        // Error or status message
        errmsg = new TextView(this);
        errmsg.setTextSize(14);
        errmsg.setTextColor(darkGreen);
        errmsg.setGravity(Gravity.CENTER);
        errmsg.setPadding(dp(8), dp(8), dp(8), dp(8));

        mainLayout.addView(errmsg);

        // Back button
        back = createButton("BACK", darkGreen);

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(52)
                );

        buttonParams.setMargins(0, dp(12), 0, 0);
        mainLayout.addView(back, buttonParams);

        setContentView(scrollView);
    }

    private LinearLayout createInfoCard(String heading, TextView content) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(makeRoundedBackground(Color.WHITE, sage, 16));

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
        button.setBackground(makeRoundedBackground(color, color, 14));

        return button;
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

        String req_URL = guideURL;

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,
                response -> {

                    Log.d("GET Response", response);

                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        Object guideData = jsonObject.get("data");

                        JSONArray guideArray = new JSONArray();

                        if (guideData instanceof JSONArray) {
                            guideArray = (JSONArray) guideData;
                        }
                        else if (guideData instanceof JSONObject) {
                            guideArray.put((JSONObject) guideData);
                        }
                        else {
                            Log.e("JSON Error",
                                    "The data field is not an array or object.");

                            title.setText("Location Page Unavailable");
                            descript.setText(
                                    "Could not load location information.");

                            return;
                        }

                        boolean found = false;

                        for (int i = 0; i < guideArray.length(); i++) {

                            JSONObject data = guideArray.getJSONObject(i);

                            if (data.getInt("id") == guideId) {

                                String setTitle = data.getString("title");
                                String setAddress = data.getString("location");
                                String setDescript =
                                        data.getString("description");
                                String setGuides =
                                        data.getJSONArray("guideUsers").toString();
                                String setLink = data.getString("link");
                                String setActivities =
                                        data.getString("activities");

                                title.setText(setTitle);
                                address.setText(setAddress);
                                descript.setText(setDescript);
                                guides.setText(setGuides);
                                link.setText(setLink);
                                activities.setText(setActivities);

                                found = true;
                                break;
                            }
                        }

                        if (!found) {
                            title.setText("Location Page Unavailable");
                            descript.setText(
                                    "This guide does not have an available location page.");
                        }

                    } catch (JSONException e) {

                        Log.e("JSON Error",
                                "Could not parse guide response: " + e);

                        descript.setText(
                                "Could not load location information.");
                    }
                },
                error -> {

                    Log.e("GET Error", error.toString());

                    descript.setText(
                            "Could not retrieve location information.");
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
}
