package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CreateTripActivity extends AppCompatActivity {
    private EditText tripNameInput;
    private EditText locationInput;
    private EditText startDateInput;
    private EditText endDateInput;
    private EditText groupSizeInput;
    private EditText descriptionInput;

    private Button createButton;
    private Button cancelButton;

    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create scroll view
        ScrollView scrollView = new ScrollView(this);

        //create main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(60, 60, 60, 60);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //create title
        TextView title = new TextView(this);
        title.setText("Create Trip");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 30);

        //trip name
        tripNameInput = new EditText(this);
        tripNameInput.setHint("Trip Name");

        //location
        locationInput = new EditText(this);
        locationInput.setHint("Location");

        //start date
        startDateInput = new EditText(this);
        startDateInput.setHint("Start Date");

        //end date
        endDateInput = new EditText(this);
        endDateInput.setHint("End Date");

        //group size
        groupSizeInput = new EditText(this);
        groupSizeInput.setHint("Group Size");

        //description
        descriptionInput = new EditText(this);
        descriptionInput.setHint("Description");
        descriptionInput.setMinLines(3);
        descriptionInput.setGravity(Gravity.TOP);

        //create trip button
        createButton = new Button(this);
        createButton.setText("CREATE TRIP");

        //cancel button
        cancelButton = new Button(this);
        cancelButton.setText("CANCEL");

        //status message
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 25, 0, 0);

        //add views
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

        //return to previous page
        cancelButton.setOnClickListener(v -> {
            finish();
        });
    }
}