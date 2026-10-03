package com.example.androidexample;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

public class CreateTripActivity extends AppCompatActivity {

    private EditText tripNameInput;
    private EditText locationInput;
    private EditText startDateInput;
    private EditText endDateInput;
    private EditText maxPeopleInput;
    private EditText descriptionInput;
    private EditText inviteCodeInput;
    private EditText activitiesInput;

    private CheckBox privateCheckBox;

    private Button createButton;
    private Button cancelButton;

    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create scroll view
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.rgb(200, 200, 200));

        //create main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(60, 60, 60, 60);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //title
        TextView title = new TextView(this);
        title.setText("Create Trip");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);

        //trip name
        tripNameInput = new EditText(this);
        tripNameInput.setHint("Trip Name");
        tripNameInput.setTextSize(18);
        tripNameInput.setSingleLine(true);

        //location
        locationInput = new EditText(this);
        locationInput.setHint("Location");
        locationInput.setTextSize(18);
        locationInput.setSingleLine(true);

        //start date
        startDateInput = new EditText(this);
        startDateInput.setHint("Start Date");
        startDateInput.setTextSize(18);
        startDateInput.setFocusable(false);
        startDateInput.setClickable(true);

        //open date picker
        startDateInput.setOnClickListener(v -> {
            showDatePicker(startDateInput);
        });

        //end date
        endDateInput = new EditText(this);
        endDateInput.setHint("End Date");
        endDateInput.setTextSize(18);
        endDateInput.setFocusable(false);
        endDateInput.setClickable(true);

        //open date picker
        endDateInput.setOnClickListener(v -> {
            showDatePicker(endDateInput);
        });

        //max people
        maxPeopleInput = new EditText(this);
        maxPeopleInput.setHint("Max People");
        maxPeopleInput.setTextSize(18);
        maxPeopleInput.setSingleLine(true);

        //description
        descriptionInput = new EditText(this);
        descriptionInput.setHint("Description");
        descriptionInput.setTextSize(18);

        //activities
        activitiesInput = new EditText(this);
        activitiesInput.setHint("Activities (hiking, swimming, sightseeing)");
        activitiesInput.setTextSize(18);

        //private trip checkbox
        privateCheckBox = new CheckBox(this);
        privateCheckBox.setText("Private Trip");
        privateCheckBox.setTextSize(18);

        //invite code
        inviteCodeInput = new EditText(this);
        inviteCodeInput.setHint("Invite Code");
        inviteCodeInput.setTextSize(18);
        inviteCodeInput.setSingleLine(true);

        //create trip button
        createButton = new Button(this);
        createButton.setText("CREATE TRIP");
        createButton.setTextSize(18);
        createButton.setTextColor(Color.WHITE);
        createButton.setBackgroundColor(Color.rgb(55, 90, 60));

        //cancel button
        cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);

        //status text
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setTextColor(Color.rgb(105, 75, 50));
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 0);

        //add everything to layout
        mainLayout.addView(title);
        mainLayout.addView(tripNameInput);
        mainLayout.addView(locationInput);
        mainLayout.addView(startDateInput);
        mainLayout.addView(endDateInput);
        mainLayout.addView(maxPeopleInput);
        mainLayout.addView(descriptionInput);
        mainLayout.addView(activitiesInput);
        mainLayout.addView(privateCheckBox);
        mainLayout.addView(inviteCodeInput);
        mainLayout.addView(createButton);
        mainLayout.addView(cancelButton);
        mainLayout.addView(statusText);

        scrollView.addView(mainLayout);

        setContentView(scrollView);

        //create trip
        createButton.setOnClickListener(v -> {

            //make sure important fields are filled in
            if (tripNameInput.getText().toString().isEmpty()) {
                statusText.setText("Enter a trip name.");
            }
            else if (locationInput.getText().toString().isEmpty()) {
                statusText.setText("Enter a location.");
            }
            else if (startDateInput.getText().toString().isEmpty()) {
                statusText.setText("Select a start date.");
            }
            else if (endDateInput.getText().toString().isEmpty()) {
                statusText.setText("Select an end date.");
            }
            else if (maxPeopleInput.getText().toString().isEmpty()) {
                statusText.setText("Enter the max number of people.");
            }
            else {
                makeCreateTripReq();
            }
        });

        //cancel
        cancelButton.setOnClickListener(v -> {
            finish();
        });
    }

    private void makeCreateTripReq() {

        //POST directly to /trip
        String URL = "http://coms-3090-044.class.las.iastate.edu:8080/trip";

        try {

            JSONObject body = new JSONObject();

            //String location
            body.put(
                    "location",
                    locationInput.getText().toString()
            );

            //List<String> dates
            JSONArray dates = new JSONArray();

            dates.put(
                    startDateInput.getText().toString()
            );

            dates.put(
                    endDateInput.getText().toString()
            );

            body.put("dates", dates);

            //String tripName
            body.put(
                    "tripName",
                    tripNameInput.getText().toString()
            );

            //String maxPeople
            body.put(
                    "maxPeople",
                    maxPeopleInput.getText().toString()
            );

            //String description
            body.put(
                    "description",
                    descriptionInput.getText().toString()
            );

            //String isPrivate
            body.put(
                    "isPrivate",
                    String.valueOf(privateCheckBox.isChecked())
            );

            //String inviteCode
            body.put(
                    "inviteCode",
                    inviteCodeInput.getText().toString()
            );

            //List<String> activities
            JSONArray activities = new JSONArray();

            String activitiesText =
                    activitiesInput.getText().toString();

            if (!activitiesText.isEmpty()) {

                String[] activityList =
                        activitiesText.split(",");

                for (String activity : activityList) {

                    activities.put(
                            activity.trim()
                    );
                }
            }

            body.put("activities", activities);

            //create POST request
            JsonObjectRequest createTripRequest =
                    new JsonObjectRequest(
                            Request.Method.POST,
                            URL,
                            body,

                            response -> {
                                statusText.setText("Trip created!");

                                //go back to home page after trip is successfully created
                                Intent intent = new Intent(CreateTripActivity.this, HomeActivity.class
                                );

                                startActivity(intent);
                                finish();
                            },

                            error -> {

                                if (error.networkResponse != null) {

                                    statusText.setText(
                                            "Create trip failed: "
                                                    + error.networkResponse.statusCode
                                    );
                                }
                                else {

                                    statusText.setText(
                                            "Could not connect to server."
                                    );
                                }
                            }
                    );

            //send request
            VolleySingleton
                    .getInstance(getApplicationContext())
                    .addToRequestQueue(createTripRequest);

        }
        catch (JSONException e) {

            statusText.setText(
                    "Could not create trip request."
            );
        }
    }

    private void showDatePicker(EditText dateInput) {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker =
                new DatePickerDialog(
                        this,

                        (view, selectedYear,
                         selectedMonth,
                         selectedDay) -> {

                            String date =
                                    selectedYear
                                            + "-"
                                            + String.format(
                                            "%02d",
                                            selectedMonth + 1
                                    )
                                            + "-"
                                            + String.format(
                                            "%02d",
                                            selectedDay
                                    );

                            dateInput.setText(date);
                        },

                        year,
                        month,
                        day
                );

        datePicker.show();
    }
}