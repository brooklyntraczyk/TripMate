package com.example.androidexample;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.Calendar;

public class CreateTripActivity extends AppCompatActivity {

    private EditText tripNameInput;
    private EditText locationInput;
    private EditText startDateInput;
    private EditText endDateInput;
    private EditText groupSizeInput;
    private EditText descriptionInput;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(60, 60, 60, 60);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        TextView title = new TextView(this);
        title.setText("Create Trip");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 30);

        tripNameInput = new EditText(this);
        tripNameInput.setHint("Trip Name");

        locationInput = new EditText(this);
        locationInput.setHint("Location");

        startDateInput = new EditText(this);
        startDateInput.setHint("Start Date");
        startDateInput.setFocusable(false);

        endDateInput = new EditText(this);
        endDateInput.setHint("End Date");
        endDateInput.setFocusable(false);

        groupSizeInput = new EditText(this);
        groupSizeInput.setHint("Group Size");

        descriptionInput = new EditText(this);
        descriptionInput.setHint("Description");
        descriptionInput.setMinLines(3);
        descriptionInput.setGravity(Gravity.TOP);

        Button createButton = new Button(this);
        createButton.setText("CREATE TRIP");

        Button cancelButton = new Button(this);
        cancelButton.setText("CANCEL");

        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 25, 0, 0);

        mainLayout.addView(title);
        mainLayout.addView(tripNameInput);
        mainLayout.addView(locationInput);
        mainLayout.addView(startDateInput);
        mainLayout.addView(endDateInput);
        mainLayout.addView(groupSizeInput);
        mainLayout.addView(descriptionInput);
        mainLayout.addView(createButton);
        mainLayout.addView(cancelButton);
        mainLayout.addView(statusText);

        scrollView.addView(mainLayout);

        setContentView(scrollView);

        startDateInput.setOnClickListener(v -> {
            showDatePicker(startDateInput);
        });

        endDateInput.setOnClickListener(v -> {
            showDatePicker(endDateInput);
        });

        createButton.setOnClickListener(v -> {
            createTrip();
        });

        cancelButton.setOnClickListener(v -> {
            finish();
        });
    }

    private void showDatePicker(EditText input) {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog picker = new DatePickerDialog(
                this,

                (view, selectedYear, selectedMonth, selectedDay) -> {

                    String date =
                            selectedYear + "-"
                                    + String.format("%02d", selectedMonth + 1)
                                    + "-"
                                    + String.format("%02d", selectedDay);

                    input.setText(date);
                },

                year,
                month,
                day
        );

        picker.show();
    }

    private void createTrip() {

        String tripName = tripNameInput.getText().toString();
        String location = locationInput.getText().toString();
        String startDate = startDateInput.getText().toString();
        String endDate = endDateInput.getText().toString();
        String groupSize = groupSizeInput.getText().toString();
        String description = descriptionInput.getText().toString();

        if (tripName.isEmpty()
                || location.isEmpty()
                || startDate.isEmpty()
                || endDate.isEmpty()
                || groupSize.isEmpty()
                || description.isEmpty()) {

            statusText.setText("Please fill out all fields.");
            return;
        }

        String URL =
                "http://coms-3090-044.class.las.iastate.edu:8080/trip";

        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                URL,

                response -> {

                    statusText.setText("Trip created!");

                    Intent intent = new Intent(
                            CreateTripActivity.this,
                            MyTrips.class
                    );

                    startActivity(intent);
                },

                error -> {

                    if (error.networkResponse != null) {

                        int statusCode = error.networkResponse.statusCode;

                        String errorBody = "";

                        if (error.networkResponse.data != null) {
                            errorBody = new String(
                                    error.networkResponse.data,
                                    StandardCharsets.UTF_8
                            );
                        }

                        statusText.setText(
                                "Failed: " + statusCode
                                        + "\n" + errorBody
                        );

                        System.out.println("STATUS CODE: " + statusCode);
                        System.out.println("ERROR BODY: " + errorBody);

                    } else {

                        statusText.setText(
                                "Could not connect to server."
                        );

                        System.out.println(error.toString());
                    }
                }
        ) {

            @Override
            public byte[] getBody() {

                JSONObject body = new JSONObject();

                try {

                    //String
                    body.put("location", location);

                    //List<Date>
                    JSONArray dates = new JSONArray();
                    dates.put(startDate);
                    dates.put(endDate);
                    body.put("dates", dates);

                    //String
                    body.put("tripName", tripName);

                    //int
                    body.put(
                            "maxPeople",
                            Integer.parseInt(groupSize)
                    );

                    //String
                    body.put("description", description);

                    //boolean
                    body.put("isPrivate", false);

                    //String
                    body.put("inviteCode", "");

                    //List<String>
                    JSONArray activities = new JSONArray();
                    body.put("activities", activities);

                } catch (Exception e) {

                    e.printStackTrace();
                }

                return body.toString()
                        .getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {

                return "application/json; charset=UTF-8";
            }
        };

        VolleySingleton
                .getInstance(getApplicationContext())
                .addToRequestQueue(postRequest);
    }
}