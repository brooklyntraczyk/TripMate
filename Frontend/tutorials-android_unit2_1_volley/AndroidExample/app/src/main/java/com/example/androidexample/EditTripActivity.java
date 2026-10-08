package com.example.androidexample;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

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
        scrollView.setBackgroundColor(Color.rgb(200, 200, 200));

        //main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(50, 50, 50, 50);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //title
        TextView title = new TextView(this);
        title.setText("Edit Trip");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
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

        //private checkbox
        privateCheckBox = new CheckBox(this);
        privateCheckBox.setText("Private Trip");
        privateCheckBox.setChecked(Boolean.parseBoolean(isPrivate));

        //status text
        statusText = new TextView(this);
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 15, 0, 15);

        //save button
        Button saveButton = new Button(this);
        saveButton.setText("SAVE CHANGES");
        saveButton.setTextColor(Color.WHITE);
        saveButton.setBackgroundColor(Color.rgb(55, 90, 60));

        //delete button
        Button deleteButton = new Button(this);
        deleteButton.setText("DELETE TRIP");
        deleteButton.setTextColor(Color.WHITE);
        deleteButton.setBackgroundColor(Color.rgb(105, 75, 50));

        //cancel button
        Button cancelButton = new Button(this);
        cancelButton.setText("CANCEL");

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
        mainLayout.addView(cancelButton);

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
                            statusText.setText("Update failed: " + error.networkResponse.statusCode);
                        } else {
                            statusText.setText("Could not connect to server.");
                        }
                    }
            );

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
        );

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