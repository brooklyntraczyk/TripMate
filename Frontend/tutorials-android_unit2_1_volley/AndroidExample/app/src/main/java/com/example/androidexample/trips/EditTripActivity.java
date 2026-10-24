package com.example.androidexample.trips;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.util.HashMap;
import java.util.Map;
import android.util.Base64;
import java.nio.charset.StandardCharsets;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

public class EditTripActivity extends AppCompatActivity {

    private EditText tripNameInput;
    private EditText locationInput;
    private EditText startDateInput;
    private EditText endDateInput;
    private EditText maxPeopleInput;
    private EditText descriptionInput;
    private EditText inviteCodeInput;
    private EditText activitiesInput;
    private CheckBox privateCheckBox;
    private TextView statusText;

    private long tripId;

    //app theme colors
    private final int green = Color.rgb(55, 95, 79);
    private final int background = Color.rgb(150, 170, 160);
    private final int cream = Color.rgb(255, 247, 235);
    private final int orange = Color.rgb(255, 157, 27);

    //rounded background for fields
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    //style input fields
    private void styleInput(EditText input) {
        input.setTextSize(18);
        input.setTextColor(green);
        input.setHintTextColor(Color.rgb(105, 115, 105));
        input.setBackground(roundedBackground(cream, 20));
        input.setPadding(25, 20, 25, 20);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 20);
        input.setLayoutParams(params);
    }

    //PUT and DELETE requests
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //get information passed from MyTrips
        tripId = getIntent().getLongExtra("tripId", -1);
        String tripName = getIntent().getStringExtra("tripName");
        String location = getIntent().getStringExtra("location");
        String maxPeople = getIntent().getStringExtra("maxPeople");
        String description = getIntent().getStringExtra("description");
        String isPrivate = getIntent().getStringExtra("isPrivate");
        String inviteCode = getIntent().getStringExtra("inviteCode");
        String dates = getIntent().getStringExtra("dates");
        String activities = getIntent().getStringExtra("activities");

        //split start and end dates
        String startDate = "";
        String endDate = "";

        if (dates != null && dates.contains(" - ")) {
            String[] dateList = dates.split(" - ");
            startDate = dateList[0];
            if (dateList.length > 1) {
                endDate = dateList[1];
            }
        }

        //main scroll view
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(background);

        //main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(50, 50, 50, 50);
        mainLayout.setBackgroundColor(background);

        //title
        TextView title = new TextView(this);
        title.setText("Edit Trip");
        title.setTextSize(32);
        title.setTextColor(green);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 30);

        //trip name
        tripNameInput = new EditText(this);
        tripNameInput.setHint("Trip Name");
        tripNameInput.setText(tripName);

        //location
        locationInput = new EditText(this);
        locationInput.setHint("Location");
        locationInput.setText(location);

        //start date
        startDateInput = new EditText(this);
        startDateInput.setHint("Start Date");
        startDateInput.setText(startDate);
        startDateInput.setFocusable(false);
        startDateInput.setOnClickListener(v -> showDatePicker(startDateInput));

        //end date
        endDateInput = new EditText(this);
        endDateInput.setHint("End Date");
        endDateInput.setText(endDate);
        endDateInput.setFocusable(false);
        endDateInput.setOnClickListener(v -> showDatePicker(endDateInput));

        //max people
        maxPeopleInput = new EditText(this);
        maxPeopleInput.setHint("Max People");
        maxPeopleInput.setText(maxPeople);
        maxPeopleInput.setInputType(InputType.TYPE_CLASS_NUMBER);

        //description
        descriptionInput = new EditText(this);
        descriptionInput.setHint("Description");
        descriptionInput.setText(description);

        //activities
        activitiesInput = new EditText(this);
        activitiesInput.setHint("Activities separated by commas");
        activitiesInput.setText(activities);

        //invite code
        inviteCodeInput = new EditText(this);
        inviteCodeInput.setHint("Invite Code");
        inviteCodeInput.setText(inviteCode);

        //apply theme to all input fields
        styleInput(tripNameInput);
        styleInput(locationInput);
        styleInput(startDateInput);
        styleInput(endDateInput);
        styleInput(maxPeopleInput);
        styleInput(descriptionInput);
        styleInput(activitiesInput);
        styleInput(inviteCodeInput);

        //private checkbox
        privateCheckBox = new CheckBox(this);
        privateCheckBox.setText("Private Trip");
        privateCheckBox.setChecked(Boolean.parseBoolean(isPrivate));
        privateCheckBox.setTextSize(18);
        privateCheckBox.setTextColor(green);
        privateCheckBox.setButtonTintList(ColorStateList.valueOf(green));
        privateCheckBox.setPadding(0, 5, 0, 15);

        //status text
        statusText = new TextView(this);
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 15, 0, 15);

        //save button
        Button saveButton = new Button(this);
        saveButton.setText("SAVE CHANGES");
        saveButton.setTextSize(18);
        saveButton.setTextColor(green);
        saveButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        saveButton.setBackground(roundedBackground(orange, 50));
        saveButton.setBackgroundTintList(null);

        //delete button
        Button deleteButton = new Button(this);
        deleteButton.setText("DELETE TRIP");
        deleteButton.setTextSize(18);
        deleteButton.setTextColor(green);
        deleteButton.setBackground(roundedBackground(cream, 30));
        deleteButton.setBackgroundTintList(null);

        //cancel button
        Button cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);
        cancelButton.setTextColor(green);
        cancelButton.setBackground(roundedBackground(cream, 30));
        cancelButton.setBackgroundTintList(null);

        //add everything
        mainLayout.addView(title);
        mainLayout.addView(tripNameInput);
        mainLayout.addView(locationInput);
        mainLayout.addView(startDateInput);
        mainLayout.addView(endDateInput);
        mainLayout.addView(maxPeopleInput);
        mainLayout.addView(descriptionInput);
        mainLayout.addView(activitiesInput);
        mainLayout.addView(inviteCodeInput);
        mainLayout.addView(privateCheckBox);
        mainLayout.addView(statusText);
        mainLayout.addView(saveButton);
        mainLayout.addView(deleteButton);
        //add spacing above cancel button
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cancelParams.setMargins(0, 50, 0, 0);
        mainLayout.addView(cancelButton, cancelParams);

        scrollView.addView(mainLayout);
        setContentView(scrollView);

        //save edited trip
        saveButton.setOnClickListener(v -> updateTrip());

        //delete trip
        deleteButton.setOnClickListener(v -> deleteTrip());

        //return without changing anything
        cancelButton.setOnClickListener(v -> finish());
    }

    private void updateTrip() {

        //make sure important fields are filled out
        if (tripNameInput.getText().toString().isEmpty() || locationInput.getText().toString().isEmpty() || startDateInput.getText().toString().isEmpty() || endDateInput.getText().toString().isEmpty() || maxPeopleInput.getText().toString().isEmpty()) {
            statusText.setText("Please fill out all required fields.");
            return;
        }

        String URL = "http://coms-3090-044.class.las.iastate.edu:8080/trip/" + tripId;
        Log.d("EDIT TRIP", "Updating trip ID: " + tripId);

        try {
            JSONObject body = new JSONObject();

            body.put("location", locationInput.getText().toString());

            JSONArray dates = new JSONArray();
            dates.put(startDateInput.getText().toString());
            dates.put(endDateInput.getText().toString());
            body.put("dates", dates);

            body.put("tripName", tripNameInput.getText().toString());
            body.put("maxPeople", maxPeopleInput.getText().toString());
            body.put("description", descriptionInput.getText().toString());
            body.put("isPrivate", String.valueOf(privateCheckBox.isChecked()));
            body.put("inviteCode", inviteCodeInput.getText().toString());

            //turn comma separated activities into array
            JSONArray activities = new JSONArray();
            String activitiesText = activitiesInput.getText().toString();

            if (!activitiesText.isEmpty()) {
                String[] activityList = activitiesText.split(",");
                for (String activity : activityList) {
                    activities.put(activity.trim());
                }
            }

            body.put("activities", activities);

            //send PUT request
            JsonObjectRequest updateRequest = new JsonObjectRequest(
                    Request.Method.PUT,
                    URL,
                    body,

                    response -> {
                        Intent intent = new Intent(EditTripActivity.this, MyTrips.class);
                        startActivity(intent);
                        finish();
                    },

                    error -> {
                        if (error.networkResponse != null) {
                            int code = error.networkResponse.statusCode;
                            String errorBody = error.networkResponse.data == null ? "" : new String(error.networkResponse.data, java.nio.charset.StandardCharsets.UTF_8);

                            Log.e("EDIT TRIP", "HTTP " + code + " response: " + errorBody);
                            statusText.setText("Update failed: " + code);
                        } else {
                            statusText.setText("Could not connect to server.");
                            Log.e("EDIT TRIP", "Request error", error);
                        }
                    }
            ) {
                @Override //jwt stuff
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();

                    //get saved JWT token
                    String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                            .getString("jwt", "");

                    try {
                        String[] parts = token.split("\\.");

                        if (parts.length >= 2) {
                            byte[] decoded = Base64.decode(
                                    parts[1],
                                    Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING
                            );

                            JSONObject payload = new JSONObject(
                                    new String(decoded, StandardCharsets.UTF_8)
                            );

                            Log.d("EDIT TRIP", "JWT subject: " + payload.optString("sub"));
                            Log.d("EDIT TRIP", "JWT expiration: " + payload.optString("exp"));
                        }
                    } catch (Exception e) {
                        Log.e("EDIT TRIP", "Could not decode JWT payload", e);
                    }

                    headers.put("Authorization", "Bearer " + token);
                    return headers;
                }
            };

            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(updateRequest);

        } catch (Exception e) {
            statusText.setText("Could not update trip.");
        }
    }

    private void deleteTrip() {

        String URL = "http://coms-3090-044.class.las.iastate.edu:8080/trip/" + tripId;

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                URL,

                response -> {
                    Intent intent = new Intent(EditTripActivity.this, MyTrips.class);
                    startActivity(intent);
                    finish();
                },

                error -> {
                    if (error.networkResponse != null) {
                        statusText.setText("Delete failed: " + error.networkResponse.statusCode);
                    } else {
                        statusText.setText("Could not connect to server.");
                    }
                }
        ) {
            @Override //jwt stuff again
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();

                //get saved JWT token
                String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                        .getString("jwt", "");

                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(deleteRequest);
    }

    private void showDatePicker(EditText dateInput) {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            String date = selectedYear + "-" + String.format("%02d", selectedMonth + 1) + "-" + String.format("%02d", selectedDay);
            dateInput.setText(date);
        }, year, month, day);

        datePicker.show();
    }
}