package com.example.androidexample.trips;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import android.graphics.drawable.GradientDrawable;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.text.SimpleDateFormat;
import android.widget.FrameLayout;
import java.util.Date;
import java.util.Locale;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.HomeActivity;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MyTrips extends AppCompatActivity {

    private LinearLayout tripsLayout;
    private Spinner sortSpinner;
    private final ArrayList<JSONObject> allTrips = new ArrayList<>();
    private TextView statusText;
    private Button homeButton;
    private final Set<String> ownedGroupInviteCodes = new HashSet<>();
    private boolean groupsLoaded = false;

    private final String URL = "http://coms-3090-044.class.las.iastate.edu:8080/account/my-trips";
    //GET request

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //main page layout
        LinearLayout pageLayout = new LinearLayout(this);
        pageLayout.setOrientation(LinearLayout.VERTICAL);
        pageLayout.setBackgroundColor(Color.rgb(150, 170, 160));
        pageLayout.setPadding(50, 50, 50, 50);

        //title stays at top
        TextView title = new TextView(this);
        title.setText("My Trips");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(255, 247, 235));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 10);

        //status text
        statusText = new TextView(this);
        statusText.setText("Loading trips...");
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 0, 0, 20);

        //scroll view only for trips
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.rgb(150, 170, 160));

        //make scroll view take remaining screen space
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        scrollView.setLayoutParams(scrollParams);

        //layout that holds trip boxes
        tripsLayout = new LinearLayout(this);
        tripsLayout.setOrientation(LinearLayout.VERTICAL);

        scrollView.addView(tripsLayout);

        //home button stays at bottom
        homeButton = new Button(this);
        homeButton.setText("HOME");
        homeButton.setTextSize(18);
        homeButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(55, 95, 79)));
        homeButton.setTextColor(Color.WHITE);
        homeButton.setAllCaps(false);


        //add fixed title, scrolling trips, and fixed bottom button
        pageLayout.addView(title);

        //sort dropdown
        sortSpinner = new Spinner(this);

        //cream rounded background
        GradientDrawable spinnerBackground = new GradientDrawable();
        spinnerBackground.setColor(Color.rgb(255, 247, 235));
        spinnerBackground.setCornerRadius(18 * getResources().getDisplayMetrics().density);

        //container for spinner and arrow
        FrameLayout spinnerContainer = new FrameLayout(this);
        spinnerContainer.setBackground(spinnerBackground);

        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int) (52 * getResources().getDisplayMetrics().density));
        spinnerParams.setMargins(0, 15, 0, 25);
        spinnerContainer.setLayoutParams(spinnerParams);

        //make spinner fill container
        FrameLayout.LayoutParams spinnerLayoutParams = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);

        sortSpinner.setLayoutParams(spinnerLayoutParams);
        sortSpinner.setBackgroundColor(Color.TRANSPARENT);
        sortSpinner.setPadding(25, 10, 65, 10);

        spinnerContainer.addView(sortSpinner);

        //dropdown arrow so it's more obvious this is a filter
        TextView dropdownArrow = new TextView(this);
        dropdownArrow.setText("▼");
        dropdownArrow.setTextSize(18);
        dropdownArrow.setTextColor(Color.rgb(55, 95, 79));
        dropdownArrow.setGravity(Gravity.CENTER);

        FrameLayout.LayoutParams arrowParams = new FrameLayout.LayoutParams((int) (55 * getResources().getDisplayMetrics().density), FrameLayout.LayoutParams.MATCH_PARENT, Gravity.END);

        dropdownArrow.setLayoutParams(arrowParams);
        dropdownArrow.setOnClickListener(v -> sortSpinner.performClick());
        spinnerContainer.addView(dropdownArrow);

        //sort options
        String[] sortOptions = {
                "Default",
                "Name A-Z",
                "Name Z-A",
                "Date: Earliest First",
                "Date: Latest First"
        };


        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                sortOptions
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        sortSpinner.setAdapter(adapter);
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                if (!allTrips.isEmpty()) {
                    displaySortedTrips();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        pageLayout.addView(spinnerContainer);

        pageLayout.addView(statusText);
        pageLayout.addView(scrollView);
        pageLayout.addView(homeButton);

        setContentView(pageLayout);

        //get trips from database
        makeGetReq();

        //go home
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(MyTrips.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void makeGetReq() {

        //GET all trips
        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                URL,

                response -> {
                    Log.d("TRIP GET", response);

                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        //get trip array from response
                        JSONArray data = jsonObject.getJSONArray("data");

                        statusText.setText("");
                        tripsLayout.removeAllViews();

                        //no trips
                        if (data.length() == 0) {
                            statusText.setText("No trips to display yet.");
                            return;
                        }

                        allTrips.clear();
                        for (int i = 0; i < data.length(); i++) {
                            allTrips.add(data.getJSONObject(i));
                        }
                        displaySortedTrips();

                    } catch (JSONException e) {
                        Log.e("TRIP JSON ERROR", e.toString());
                        statusText.setText("Could not read trips.");
                    }
                },

                error -> {
                    if (error.networkResponse != null) {
                        statusText.setText("Could not load trips: " + error.networkResponse.statusCode);
                    } else {
                        statusText.setText("Could not connect to server.");
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();

                //get saved JWT token
                String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                        .getString("jwt", "");

                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        //send GET request
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(getRequest);
    }

    private void addTripBox(JSONObject trip) {

        try {
            //get trip id
            long tripId = trip.getLong("id");

            //get trip information
            String tripName = trip.optString("tripName", "Unnamed Trip");
            String location = trip.optString("location", "");
            String maxPeople = trip.optString("maxPeople", "");
            String description = trip.optString("description", "");
            String isPrivate = trip.optString("isPrivate", "");

            //get dates
            JSONArray dates = trip.optJSONArray("dates");
            String datesText = "";

            if (dates != null) {
                for (int i = 0; i < dates.length(); i++) {
                    if (i > 0) {
                        datesText += " - ";
                    }
                    datesText += dates.getString(i);
                }
            }

            //get activities
            JSONArray activities = trip.optJSONArray("activities");
            String activitiesText = "";

            if (activities != null) {
                for (int i = 0; i < activities.length(); i++) {
                    if (i > 0) {
                        activitiesText += ", ";
                    }
                    activitiesText += activities.getString(i);
                }
            }

            //create trip box
            LinearLayout tripBox = new LinearLayout(this);
            tripBox.setOrientation(LinearLayout.VERTICAL);
            tripBox.setPadding(35, 30, 35, 30);
            //rounded cream background
            GradientDrawable roundedBox = new GradientDrawable();
            roundedBox.setColor(Color.rgb(255, 247, 235));
            roundedBox.setCornerRadius(20 * getResources().getDisplayMetrics().density); //makes boxes consistent
            tripBox.setBackground(roundedBox);

            //spacing between trip boxes
            LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            boxParams.setMargins(0, 10, 0, 30);
            tripBox.setLayoutParams(boxParams);

            //trip name
            TextView nameText = new TextView(this);
            nameText.setText(tripName);
            nameText.setTextSize(24);
            nameText.setTextColor(Color.rgb(55, 95, 79));
            nameText.setTypeface(null, android.graphics.Typeface.BOLD);

            //location
            TextView locationText = new TextView(this);
            locationText.setText("Location: " + location);
            locationText.setTextSize(17);

            //dates
            TextView dateText = new TextView(this);
            dateText.setText("Dates: " + datesText);
            dateText.setTextSize(17);

            //max people
            TextView peopleText = new TextView(this);
            peopleText.setText("Max People: " + maxPeople);
            peopleText.setTextSize(17);

            //description
            TextView descriptionText = new TextView(this);
            descriptionText.setText("Description: " + description);
            descriptionText.setTextSize(17);

            //activities
            TextView activitiesView = new TextView(this);
            activitiesView.setText("Activities: " + activitiesText);
            activitiesView.setTextSize(17);

            //private status
            TextView privateText = new TextView(this);
            privateText.setText("Private: " + isPrivate);
            privateText.setTextSize(17);

            //edit button
            Button editButton = new Button(this);
            editButton.setText("EDIT TRIP");
            editButton.setTextSize(16);
            editButton.setTextColor(Color.WHITE);
            editButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(55, 95, 79)));

            //open edit trip page
            String finalDatesText = datesText;
            String finalActivitiesText = activitiesText;

            editButton.setOnClickListener(v -> {
                Intent intent = new Intent(MyTrips.this, EditTripActivity.class);
                intent.putExtra("tripId", tripId);
                intent.putExtra("tripName", tripName);
                intent.putExtra("location", location);
                intent.putExtra("maxPeople", maxPeople);
                intent.putExtra("description", description);
                intent.putExtra("isPrivate", isPrivate);
                intent.putExtra("dates", finalDatesText);
                intent.putExtra("activities", finalActivitiesText);
                startActivity(intent);
            });

            //add trip details to box
            tripBox.addView(nameText);
            tripBox.addView(locationText);
            tripBox.addView(dateText);
            tripBox.addView(peopleText);
            tripBox.addView(descriptionText);
            tripBox.addView(activitiesView);
            tripBox.addView(privateText);
            String inviteCode = trip.optString("inviteCode", "");
            boolean isGroupOwner = groupsLoaded && !inviteCode.isEmpty() && ownedGroupInviteCodes.contains(inviteCode);
            if (isGroupOwner) {
                tripBox.addView(editButton);
            }
            //add trip box to page
            tripsLayout.addView(tripBox);

        } catch (JSONException e) {
            Log.e("TRIP DISPLAY ERROR", e.toString());
        }
    }

    private void loadOwnedGroups() {
        String url = "http://coms-3090-044.class.las.iastate.edu:8080/group/my-groups";

        long userId = getSharedPreferences("TripMate", MODE_PRIVATE).getLong("userId", -1);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,

                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONArray groups = json.optJSONArray("data");

                        ownedGroupInviteCodes.clear();

                        if (groups != null && userId != -1) {
                            for (int i = 0; i < groups.length(); i++) {
                                JSONObject group = groups.getJSONObject(i);

                                long ownerId = group.optLong("ownerId", -1);

                                if (ownerId == userId) {
                                    String inviteCode = group.optString("inviteCode", "");

                                    if (!inviteCode.isEmpty()) {
                                        ownedGroupInviteCodes.add(inviteCode);
                                    }
                                }
                            }
                        }

                        groupsLoaded = true;
                        makeGetReq();

                    } catch (JSONException e) {
                        Log.e("GROUP ERROR", "Could not read groups", e);
                        statusText.setText("Could not check group ownership.");
                    }
                },

                error -> {
                    Log.e("GROUP ERROR", "Could not load groups", error);
                    statusText.setText("Could not verify group ownership.");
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

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    private void displaySortedTrips() {

        tripsLayout.removeAllViews();

        ArrayList<JSONObject> sortedTrips = new ArrayList<>(allTrips);

        String selected = sortSpinner.getSelectedItem().toString();

        if (selected.equals("Name A-Z")) {
            sortedTrips.sort((a, b) ->
                    a.optString("tripName", "").compareToIgnoreCase(b.optString("tripName", "")));

        } else if (selected.equals("Name Z-A")) {
            sortedTrips.sort((a, b) ->
                    b.optString("tripName", "").compareToIgnoreCase(a.optString("tripName", "")));

        } else if (selected.equals("Date: Earliest First")) {
            sortedTrips.sort((a, b) ->
                    getTripDate(a).compareTo(getTripDate(b)));

        } else if (selected.equals("Date: Latest First")) {
            sortedTrips.sort((a, b) ->
                    getTripDate(b).compareTo(getTripDate(a)));
        }

        for (JSONObject trip : sortedTrips) {
            addTripBox(trip);
        }
    }

    //helper method for displaysortedtrips()
    private Date getTripDate(JSONObject trip) {
        JSONArray dates = trip.optJSONArray("dates");
        if (dates != null && dates.length() > 0) {
            try {
                SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
                format.setLenient(false);
                return format.parse(dates.getString(0));
            } catch (Exception e) {
                Log.e("DATE SORT", "Could not parse date", e);
            }
        }

        return new Date(Long.MAX_VALUE);
    }
}