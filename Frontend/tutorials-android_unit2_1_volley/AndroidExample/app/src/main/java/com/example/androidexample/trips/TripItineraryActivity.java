
package com.example.androidexample.trips;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.Calendar;
import java.util.ArrayList;

import androidx.appcompat.app.AppCompatActivity;

public class TripItineraryActivity extends AppCompatActivity {

    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);
    private LinearLayout activitiesList;
    private final ArrayList<String> activities = new ArrayList<>();

    private long tripId;
    private long groupId;
    private String tripName;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tripId = getIntent().getLongExtra("tripId", -1);
        groupId = getIntent().getLongExtra("groupId", -1);
        tripName = getIntent().getStringExtra("tripName");

        if (tripId == -1 || groupId == -1) {
            finish();
            return;
        }

        if (tripName == null) {
            tripName = "Trip";
        }

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(sage);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(30), dp(20), dp(30));

        // Page title
        TextView title = new TextView(this);
        title.setText(tripName + " Itinerary");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        layout.addView(title);

        // Section title
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText("Planned Activities");
        sectionTitle.setTextSize(21);
        sectionTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        sectionTitle.setTextColor(cream);
        sectionTitle.setPadding(0, dp(25), 0, dp(15));

        layout.addView(sectionTitle);

        // Container for itinerary activities
        activitiesList = new LinearLayout(this);
        activitiesList.setOrientation(LinearLayout.VERTICAL);
        layout.addView(activitiesList);

        refreshActivities();

        // Add activity button
        Button addButton = new Button(this);
        addButton.setText("ADD ACTIVITY");
        addButton.setTextColor(Color.WHITE);
        addButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));

        addButton.setOnClickListener(v -> showAddActivityDialog());

        layout.addView(addButton);

        // Back button
        Button backButton = new Button(this);
        backButton.setText("BACK");
        backButton.setTextColor(Color.WHITE);
        backButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        backButton.setOnClickListener(v -> finish());

        layout.addView(backButton);

        scrollView.addView(layout);
        setContentView(scrollView);
    }

    private void showAddActivityDialog() {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(10), dp(20), dp(10));

        EditText nameInput = new EditText(this);
        nameInput.setHint("Activity Name");
        form.addView(nameInput);

        EditText dateInput = new EditText(this);
        dateInput.setHint("Select Date");
        dateInput.setFocusable(false);
        dateInput.setClickable(true);
        form.addView(dateInput);

        dateInput.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            DatePickerDialog picker = new DatePickerDialog(this, (view, year, month, day) -> {
                String date = String.format(java.util.Locale.US, "%02d-%02d-%04d", month + 1, day, year);
                        dateInput.setText(date);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            picker.show();
        });

        EditText timeInput = new EditText(this);
        timeInput.setHint("Select Time");
        timeInput.setFocusable(false);
        timeInput.setClickable(true);
        form.addView(timeInput);

        timeInput.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            TimePickerDialog picker = new TimePickerDialog(this, (view, hour, minute) -> {
                        String time = String.format(java.util.Locale.US, "%02d:%02d", hour, minute);
                        timeInput.setText(time);
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    false
            );

            picker.show();
        });

        EditText locationInput = new EditText(this);
        locationInput.setHint("Location");
        form.addView(locationInput);

        EditText descriptionInput = new EditText(this);
        descriptionInput.setHint("Description (optional)");
        form.addView(descriptionInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Itinerary Activity")
                .setView(form)
                .setPositiveButton("SAVE", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(button -> {

                        String name = nameInput.getText().toString().trim();
                        String date = dateInput.getText().toString().trim();
                        String time = timeInput.getText().toString().trim();
                        String location = locationInput.getText().toString().trim();
                        String description = descriptionInput.getText().toString().trim();

                        if (name.isEmpty()) {
                            nameInput.setError("Enter an activity name");
                            return;
                        }

                        if (date.isEmpty()) {
                            Toast.makeText(this, "Select a date", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (time.isEmpty()) {
                            Toast.makeText(this, "Select a time", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (location.isEmpty()) {
                            locationInput.setError("Enter a location");
                            return;
                        }

                        String activity =
                                name + "\n" +
                                        "Date: " + date + "\n" +
                                        "Time: " + time + "\n" +
                                        "Location: " + location +
                                        (description.isEmpty() ? "" : "\n" + description);

                        activities.add(activity);
                        refreshActivities();

                        Toast.makeText(this, "Activity added!", Toast.LENGTH_SHORT).show();

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }


    private void refreshActivities() {

        activitiesList.removeAllViews();

        if (activities.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No activities planned yet.");
            emptyText.setTextSize(16);
            emptyText.setTextColor(Color.WHITE);
            emptyText.setPadding(0, dp(10), 0, dp(20));

            activitiesList.addView(emptyText);
            return;
        }

        for (String activity : activities) {

            TextView activityText = new TextView(this);
            activityText.setText(activity);
            activityText.setTextSize(16);
            activityText.setTextColor(green);
            activityText.setPadding(dp(15), dp(15), dp(15), dp(15));

            activityText.setBackgroundColor(cream);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);

            params.bottomMargin = dp(10);

            activitiesList.addView(activityText, params);
        }
    }

}
