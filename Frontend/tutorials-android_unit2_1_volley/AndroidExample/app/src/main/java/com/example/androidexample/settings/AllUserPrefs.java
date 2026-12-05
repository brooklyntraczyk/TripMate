package com.example.androidexample.settings;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;


public class AllUserPrefs extends AppCompatActivity {

    private Button back;
    private ScrollView scrollView;
    private Button search;
    private EditText input;
    private TextView title;

    private String prefsURL = " http://coms-3090-044.class.las.iastate.edu:8080/preferences";

    private LinearLayout pref_list;
    private JSONArray allPreferences = new JSONArray();

    private final int DARK_GREEN = Color.rgb(55, 95, 79);
    private final int SAGE = Color.rgb(150, 170, 160);
    private final int CREAM = Color.rgb(255, 247, 235);
    private final int RED = Color.rgb(170, 65, 65);

    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.all_user_prefs);

        // JWT stuff
        SharedPreferences prefs = getSharedPreferences("TripMate", MODE_PRIVATE);

        token = prefs.getString("jwt", null);

        back = findViewById(R.id.pref_back);
        search = findViewById(R.id.pref_search);
        pref_list = findViewById(R.id.pref_list);
        title = findViewById(R.id.user_pref_title);
        input = findViewById(R.id.pref_input);
        scrollView = findViewById(R.id.scroll_prefs);

        title.setTextSize(25);
        title.setTextColor(Color.rgb(255, 247, 235));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        //back button
        back.setOnClickListener(v -> {
            finish();
        });

        //search button
        search.setOnClickListener(v -> {
            String username = input.getText().toString().trim();

            if (username.isEmpty()) {
                displayAllPreferences();
            } else {
                searchUser(username);
            }
        });

        makeGetReq();
    }

    // GET all user preferences
    private void makeGetReq() {

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                prefsURL,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        allPreferences = jsonObject.getJSONArray("data");

                        displayAllPreferences();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        showMessage("Could not read user preferences.");
                    }
                },
                error -> {
                    error.printStackTrace();
                    showMessage("Could not load user preferences.");
                }
        ){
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

    // Display all users
    private void displayAllPreferences() {

        pref_list.removeAllViews();


        if (allPreferences.length() == 0) {
            showMessage("No user preferences found.");
            return;
        }

        for (int i = 0; i < allPreferences.length(); i++) {

            try {
                JSONObject user = allPreferences.getJSONObject(i);
                addPreferenceCard(user);

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        scrollView.post(() -> scrollView.scrollTo(0, 0));
    }

    // Search for a username locally in the downloaded preferences
    private void searchUser(String username) {

        pref_list.removeAllViews();

        boolean found = false;

        for (int i = 0; i < allPreferences.length(); i++) {

            try {
                JSONObject user = allPreferences.getJSONObject(i);

                String storedUsername = user.optString("username", "");

                if (storedUsername.equalsIgnoreCase(username)) {

                    addPreferenceCard(user);
                    found = true;
                    break;
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        if (found) {
            title.setText("User Preferences: " + username);
        } else {
            title.setText("Search Results");
            showMessage("No preferences found for @" + username);
        }

        scrollView.post(() -> scrollView.scrollTo(0, 0));
    }

    // Create an individual user preference card
    private void addPreferenceCard(JSONObject user) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(35, 30, 35, 30);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(28);
        background.setStroke(2, SAGE);

        card.setBackground(background);
        card.setElevation(6);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(20, 15, 20, 15);
        card.setLayoutParams(cardParams);

        // Username
        String username = user.optString("username", "Unknown User");

        TextView usernameText = new TextView(this);
        usernameText.setText("@" + username);
        usernameText.setTextSize(21);
        usernameText.setTextColor(DARK_GREEN);
        usernameText.setTypeface(null, Typeface.BOLD);

        card.addView(usernameText);

        // User ID
        addField(card, "User ID", user.optString("userId",
                user.optString("id", "N/A")));

        // Display all remaining preference fields
        addDivider(card);

        JSONArray names = user.names();

        if (names != null) {

            for (int i = 0; i < names.length(); i++) {

                String key = names.optString(i);

                if (key.equalsIgnoreCase("username")
                        || key.equalsIgnoreCase("userId")
                        || key.equalsIgnoreCase("id")) {
                    continue;
                }

                Object value = user.opt(key);

                if (value == null || value == JSONObject.NULL) {
                    value = "Not specified";
                } else if (value instanceof JSONArray) {
                    value = ((JSONArray) value).toString();
                } else if (value instanceof JSONObject) {
                    value = ((JSONObject) value).toString();
                }

                addField(card, formatKey(key), value.toString());
            }
        }

        pref_list.addView(card);
    }

    // Add a label and value to a card
    private void addField(LinearLayout card, String label, String value) {

        LinearLayout field = new LinearLayout(this);
        field.setOrientation(LinearLayout.VERTICAL);
        field.setPadding(0, 12, 0, 12);

        TextView labelText = new TextView(this);
        labelText.setText(label);
        labelText.setTextSize(13);
        labelText.setTextColor(SAGE);
        labelText.setTypeface(null, Typeface.BOLD);

        TextView valueText = new TextView(this);
        valueText.setText(value);
        valueText.setTextSize(16);
        valueText.setTextColor(Color.rgb(55, 55, 55));

        field.addView(labelText);
        field.addView(valueText);

        card.addView(field);
    }

    // Small divider between sections
    private void addDivider(LinearLayout card) {

        View divider = new View(this);

        divider.setBackgroundColor(SAGE);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        2
                );

        params.setMargins(0, 15, 0, 10);

        divider.setLayoutParams(params);

        card.addView(divider);
    }

    // Convert preference field names into readable labels
    private String formatKey(String key) {

        String formatted = key.replaceAll("([a-z])([A-Z])", "$1 $2");

        formatted = formatted.replace("_", " ");

        return formatted.substring(0, 1).toUpperCase()
                + formatted.substring(1);
    }

    // Display messages inside the scrollable area
    private void showMessage(String message) {

        pref_list.removeAllViews();

        TextView messageText = new TextView(this);
        messageText.setText(message);
        messageText.setTextSize(17);
        messageText.setTextColor(RED);
        messageText.setGravity(Gravity.CENTER);
        messageText.setPadding(30, 50, 30, 50);

        pref_list.addView(messageText);
    }

}
