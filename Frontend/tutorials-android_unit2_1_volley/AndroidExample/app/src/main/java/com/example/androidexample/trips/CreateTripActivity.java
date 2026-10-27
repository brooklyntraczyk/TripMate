
package com.example.androidexample.trips;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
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
import com.example.androidexample.HomeActivity;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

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

    //app colors to be more convenient in code
    private final int green = Color.rgb(55, 95, 79);
    private final int background = Color.rgb(150, 170, 160);
    private final int cream = Color.rgb(255, 247, 235);
    private final int orange = Color.rgb(255, 157, 27);


    //rounded background for fields to use
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    //style the input fields
    private void styleInput(EditText input) {
        input.setTextColor(green);
        input.setHintTextColor(Color.rgb(105, 115, 105));
        input.setBackground(roundedBackground(cream, 20));
        input.setPadding(25, 20, 25, 20);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 20);
        input.setLayoutParams(params);
    }

    //POST request
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create scroll view
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(background);

        //create main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(40, 50, 40, 50);
        mainLayout.setBackgroundColor(background);

        //title
        TextView title = new TextView(this);
        title.setText("Create Trip");
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(green);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);

        //trip name
        tripNameInput = new EditText(this);
        tripNameInput.setHint("Trip Name");
        tripNameInput.setTextSize(18);
        tripNameInput.setSingleLine(true);
        styleInput(tripNameInput);

        //location
        locationInput = new EditText(this);
        locationInput.setHint("Location");
        locationInput.setTextSize(18);
        locationInput.setSingleLine(true);
        styleInput(locationInput);

        //start date
        startDateInput = new EditText(this);
        startDateInput.setHint("Start Date");
        startDateInput.setTextSize(18);
        startDateInput.setFocusable(false);
        startDateInput.setClickable(true);
        styleInput(startDateInput);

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
        styleInput(endDateInput);

        //open date picker
        endDateInput.setOnClickListener(v -> {
            showDatePicker(endDateInput);
        });

        //max people
        maxPeopleInput = new EditText(this);
        maxPeopleInput.setHint("Max People");
        maxPeopleInput.setTextSize(18);
        maxPeopleInput.setSingleLine(true);
        styleInput(maxPeopleInput);

        //description
        descriptionInput = new EditText(this);
        descriptionInput.setHint("Description");
        descriptionInput.setTextSize(18);
        styleInput(descriptionInput);

        //activities
        activitiesInput = new EditText(this);
        activitiesInput.setHint("Activities (hiking, swimming, sightseeing)");
        activitiesInput.setTextSize(18);
        styleInput(activitiesInput);

        //private trip checkbox
        privateCheckBox = new CheckBox(this);
        privateCheckBox.setText("Private Trip");
        privateCheckBox.setTextSize(18);
        privateCheckBox.setTextColor(green);
        privateCheckBox.setButtonTintList(ColorStateList.valueOf(green));
        privateCheckBox.setPadding(0, 5, 0, 15);

        //invite code
        inviteCodeInput = new EditText(this);
        inviteCodeInput.setHint("Invite Code");
        inviteCodeInput.setTextSize(18);
        inviteCodeInput.setSingleLine(true);
        styleInput(inviteCodeInput);

        //create trip button
        createButton = new Button(this);
        createButton.setText("CREATE TRIP");
        createButton.setTextSize(18);
        createButton.setTextColor(green);
        createButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        createButton.setBackground(roundedBackground(orange, 50));
        createButton.setBackgroundTintList(null);

        //cancel button
        cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);
        cancelButton.setTextColor(Color.WHITE);
        cancelButton.setBackground(roundedBackground(green, 50));
        cancelButton.setBackgroundTintList(null);

        //status text
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setTextColor(green);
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
        //add spacing above cancel button
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cancelParams.setMargins(0, 50, 0, 0);
        mainLayout.addView(cancelButton, cancelParams);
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
        long groupId = getIntent().getLongExtra("groupId", -1);
        if (groupId == -1) {
            statusText.setText("No group selected.");
            return;
        }
        String URL = "http://coms-3090-044.class.las.iastate.edu:8080/group/" + groupId + "/trip";

        try {
            JSONObject body = new JSONObject();

            //String location
            body.put("location", locationInput.getText().toString());

            //List<String> dates
            JSONArray dates = new JSONArray();
            dates.put(startDateInput.getText().toString());
            dates.put(endDateInput.getText().toString());
            body.put("dates", dates);

            //String tripName
            body.put("tripName", tripNameInput.getText().toString());

            //String maxPeople
            body.put("maxPeople", maxPeopleInput.getText().toString());

            //String description
            body.put("description", descriptionInput.getText().toString());

            //String isPrivate
            body.put("isPrivate", String.valueOf(privateCheckBox.isChecked()));

            //List<String> activities
            JSONArray activities = new JSONArray();
            String activitiesText = activitiesInput.getText().toString();

            if (!activitiesText.isEmpty()) {
                String[] activityList = activitiesText.split(",");

                for (String activity : activityList) {
                    activities.put(activity.trim());
                }
            }

            body.put("activities", activities);

            //create POST request
            JsonObjectRequest createTripRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    URL,
                    body,

                    response -> {
                        Log.d("CREATE TRIP", "POST response: " + response.toString());
                        statusText.setText("Trip created!");

                        //go back to home page after trip is successfully created
                        Intent intent = new Intent(CreateTripActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish();
                    },

                    error -> {
                        if (error.networkResponse != null) {
                            statusText.setText("Create trip failed: " + error.networkResponse.statusCode);
                        }
                        else {
                            statusText.setText("Could not connect to server.");
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();

                    //get saved JWT token
                    String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");

                    Log.d("CREATE TRIP", "JWT matches saved login token: " +
                            token.equals(getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "")));

                    headers.put("Authorization", "Bearer " + token);
                    return headers;
                }
            };


            //send request
            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(createTripRequest);

        }
        catch (JSONException e) {
            statusText.setText("Could not create trip request.");
        }
    }

    private void showDatePicker(EditText dateInput) {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            String date = String.format("%02d/%02d/%04d", selectedMonth + 1, selectedDay, selectedYear);
            dateInput.setText(date);
        }, year, month, day);

        datePicker.show();
    }
}
