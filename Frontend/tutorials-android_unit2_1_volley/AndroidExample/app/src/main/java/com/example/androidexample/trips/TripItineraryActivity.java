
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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.graphics.drawable.GradientDrawable;
import android.widget.PopupMenu;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.util.Log;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;


public class TripItineraryActivity extends AppCompatActivity {

    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);
    private LinearLayout activitiesList;
    private final ArrayList<String[]> activities = new ArrayList<>();

    private long tripId;
    private long groupId;
    private String tripName;
    private final String BASE_URL = "http://coms-3090-044.class.las.iastate.edu:8080";

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private String formatDate(String date) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("MM-dd-yyyy", Locale.US);
            SimpleDateFormat output = new SimpleDateFormat("EEEE, MMMM d", Locale.US);
            Date parsedDate = input.parse(date);
            return output.format(parsedDate);
        }
        catch (Exception e) {
            return date;
        }
    }
    private String formatTime(String time) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("HH:mm", Locale.US);
            SimpleDateFormat output = new SimpleDateFormat("h:mm a", Locale.US);
            return output.format(input.parse(time));
        }
        catch (Exception e) {
            return time;
        }
    }


    private Map<String, String> getAuthHeaders() {
        SharedPreferences preferences = getSharedPreferences("TripMate", MODE_PRIVATE);
        String token = preferences.getString("jwt", "");
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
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

        // Section header
        LinearLayout sectionHeader = new LinearLayout(this);
        sectionHeader.setOrientation(LinearLayout.HORIZONTAL);
        sectionHeader.setGravity(Gravity.CENTER_VERTICAL);
        sectionHeader.setPadding(0, dp(25), 0, dp(5));

        // Section title
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText("Planned Activities");
        sectionTitle.setTextSize(21);
        sectionTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        sectionTitle.setTextColor(cream);

        sectionHeader.addView(sectionTitle, new LinearLayout.LayoutParams(0, -2, 1));

        // New activity button
        Button newButton = new Button(this);
        newButton.setText("+ NEW");
        newButton.setTextSize(13);
        newButton.setTextColor(Color.WHITE);
        newButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));

        newButton.setOnClickListener(v -> showAddActivityDialog());

        sectionHeader.addView(newButton);
        layout.addView(sectionHeader);


        // Container for itinerary activities
        activitiesList = new LinearLayout(this);
        activitiesList.setOrientation(LinearLayout.VERTICAL);
        layout.addView(activitiesList);

        loadActivities();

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

                        createActivity(name, date, time, location, description, dialog);
                    });
        });

        dialog.show();
    }


    private void createActivity(String name, String date, String time, String location, String description, AlertDialog dialog) {
        String url = BASE_URL + "/trip/" + tripId + "/itinerary";
        JSONObject body = new JSONObject();

        try {
            body.put("title", name);
            body.put("date", date);
            body.put("time", time);
            body.put("location", location);
            body.put("description", description);
        } catch (Exception e) {
            Toast.makeText(this, "Could not create request", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                body,

                response -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Activity added!", Toast.LENGTH_SHORT).show();
                    loadActivities();
                },

                error -> {
                    Toast.makeText(this, "Could not add activity", Toast.LENGTH_SHORT).show();
                    Log.e("ITINERARY", "Could not add activity", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    private void loadActivities() {

        String url = BASE_URL + "/trip/" + tripId + "/itinerary";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    JSONArray items = response.optJSONArray("data");

                    if (items == null) {
                        Toast.makeText(this, "Invalid itinerary response", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    activities.clear();

                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.optJSONObject(i);
                        if (item == null) {
                            continue;
                        }

                        activities.add(new String[]{
                                item.optString("title", ""),
                                item.optString("date", ""),
                                item.optString("time", ""),
                                item.optString("location", ""),
                                item.isNull("description") ? "" : item.optString("description", ""),
                                item.optString("id", "")
                        });
                    }

                    refreshActivities();
                },

                error -> {
                    Toast.makeText(this, "Could not load itinerary",
                            Toast.LENGTH_SHORT).show();

                    Log.e("ITINERARY", "Could not load activities", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        request.setShouldCache(false);

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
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


        String previousDate = "";

        for (int i = 0; i < activities.size(); i++) {

            String[] activity = activities.get(i);
            final int index = i;

            // Add a heading when a new date starts
            if (!activity[1].equals(previousDate)) {

                TextView dateHeading = new TextView(this);
                dateHeading.setText(formatDate(activity[1]));
                dateHeading.setTextSize(19);
                dateHeading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                dateHeading.setTextColor(Color.WHITE);
                dateHeading.setPadding(0, dp(15), 0, dp(10));

                activitiesList.addView(dateHeading);

                previousDate = activity[1];
            }

            LinearLayout activityCard = new LinearLayout(this);
            activityCard.setOrientation(LinearLayout.VERTICAL);
            activityCard.setPadding(dp(15), dp(15), dp(15), dp(15));
            GradientDrawable background = new GradientDrawable();
            background.setColor(cream);
            background.setCornerRadius(dp(15));

            activityCard.setBackground(background);

            // Activity time
            TextView timeText = new TextView(this);
            timeText.setText(formatTime(activity[2]));
            timeText.setTextSize(14);
            timeText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            timeText.setTextColor(green);


            // Header containing time and management menu
            LinearLayout cardHeader = new LinearLayout(this);
            cardHeader.setOrientation(LinearLayout.HORIZONTAL);
            cardHeader.setGravity(Gravity.CENTER_VERTICAL);

            cardHeader.addView(timeText,
                    new LinearLayout.LayoutParams(0, -2, 1));

            // Three-dot menu
            TextView menuButton = new TextView(this);
            menuButton.setText("⋯");
            menuButton.setTextSize(28);
            menuButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            menuButton.setTextColor(green);
            menuButton.setPadding(dp(10), 0, dp(5), 0);
            menuButton.setContentDescription("Activity options");

            menuButton.setOnClickListener(v -> {

                PopupMenu popup = new PopupMenu(this, menuButton);

                popup.getMenu().add("Edit Activity");
                popup.getMenu().add("Delete Activity");

                popup.setOnMenuItemClickListener(item -> {

                    if (item.getTitle().equals("Edit Activity")) {
                        showEditActivityDialog(index);
                    } else if (item.getTitle().equals("Delete Activity")) {
                        showDeleteActivityDialog(index);
                    }

                    return true;
                });

                popup.show();
            });

            cardHeader.addView(menuButton);
            activityCard.addView(cardHeader);


            // Activity title
            TextView activityTitle = new TextView(this);
            activityTitle.setText(activity[0]);
            activityTitle.setTextSize(21);
            activityTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            activityTitle.setTextColor(green);
            activityTitle.setPadding(0, dp(5), 0, dp(5));

            activityCard.addView(activityTitle);

            // Activity location
            TextView locationText = new TextView(this);
            locationText.setText("📍 " + activity[3]);
            locationText.setTextSize(15);
            locationText.setTextColor(green);

            activityCard.addView(locationText);

            // Optional description
            if (!activity[4].isEmpty()) {

                TextView descriptionText = new TextView(this);
                descriptionText.setText(activity[4]);
                descriptionText.setTextSize(14);
                descriptionText.setTextColor(Color.DKGRAY);
                descriptionText.setPadding(0, dp(8), 0, dp(5));

                activityCard.addView(descriptionText);
            }

//            Button editButton = new Button(this);
//            editButton.setText("EDIT ACTIVITY");
//            editButton.setTextColor(Color.WHITE);
//            editButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
//
//            editButton.setOnClickListener(v -> showEditActivityDialog(index));
//
//            activityCard.addView(editButton);
//
//            // Delete activity button
//            Button deleteButton = new Button(this);
//            deleteButton.setText("DELETE ACTIVITY");
//            deleteButton.setTextColor(Color.WHITE);
//            deleteButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.RED));
//
//            deleteButton.setOnClickListener(v -> {
//                showDeleteActivityDialog(index);
//            });
//
//            activityCard.addView(deleteButton);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);

            params.bottomMargin = dp(10);

            activitiesList.addView(activityCard, params);
        }
    }


    private void showEditActivityDialog(int index) {

        String[] activity = activities.get(index);

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(10), dp(20), dp(10));

        EditText nameInput = new EditText(this);
        nameInput.setHint("Activity Name");
        nameInput.setText(activity[0]);
        form.addView(nameInput);

        EditText dateInput = new EditText(this);
        dateInput.setHint("Select Date");
        dateInput.setText(activity[1]);
        dateInput.setFocusable(false);
        dateInput.setClickable(true);
        form.addView(dateInput);

        dateInput.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            // Use the activity's existing date
            try {
                String[] parts = activity[1].split("-");
                calendar.set(
                        Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[0]) - 1,
                        Integer.parseInt(parts[1])
                );
            } catch (Exception ignored) {
            }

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
        timeInput.setText(activity[2]);
        timeInput.setFocusable(false);
        timeInput.setClickable(true);
        form.addView(timeInput);

        timeInput.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            try {
                String[] parts = activity[2].split(":");
                calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
                calendar.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
            } catch (Exception ignored) {
            }

            TimePickerDialog picker = new TimePickerDialog(
                    this,
                    (view, hour, minute) -> {
                        String time = String.format(
                                java.util.Locale.US,
                                "%02d:%02d",
                                hour, minute
                        );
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
        locationInput.setText(activity[3]);
        form.addView(locationInput);

        EditText descriptionInput = new EditText(this);
        descriptionInput.setHint("Description (optional)");
        descriptionInput.setText(activity[4]);
        form.addView(descriptionInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Itinerary Activity")
                .setView(form)
                .setPositiveButton("SAVE CHANGES", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {

                        String name = nameInput.getText().toString().trim();
                        String date = dateInput.getText().toString().trim();
                        String time = timeInput.getText().toString().trim();
                        String location = locationInput.getText().toString().trim();
                        String description = descriptionInput.getText().toString().trim();

                        if (name.isEmpty()) {
                            nameInput.setError("Enter an activity name");
                            return;
                        }

                        if (date.isEmpty() || time.isEmpty()) {
                            Toast.makeText(this, "Select a date and time", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (location.isEmpty()) {
                            locationInput.setError("Enter a location");
                            return;
                        }


                updateActivity(activity[5], name, date, time, location, description, dialog);

            });
        });

        dialog.show();
    }


    private void showDeleteActivityDialog(int index) {
        String[] activity = activities.get(index);
        new AlertDialog.Builder(this)
                .setTitle("Delete Activity")
                .setMessage("Are you sure you want to delete \"" + activity[0] + "\" from the itinerary?")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("DELETE", (dialog, which) -> {
                    deleteActivity(activity[5]);
                })
                .show();
    }

    private void updateActivity(String itemId, String name, String date, String time, String location, String description, AlertDialog dialog) {
        String url = BASE_URL + "/trip/" + tripId + "/itinerary/" + itemId;
        JSONObject body = new JSONObject();

        try {
            body.put("title", name);
            body.put("date", date);
            body.put("time", time);
            body.put("location", location);
            body.put("description", description);
        } catch (Exception e) {
            Toast.makeText(this, "Could not create request", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                body,

                response -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Activity updated!", Toast.LENGTH_SHORT).show();
                    loadActivities();
                },

                error -> {
                    Toast.makeText(this, "Could not update activity", Toast.LENGTH_SHORT).show();
                    Log.e("ITINERARY", "Could not update activity", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    private void deleteActivity(String itemId) {
        String url = BASE_URL + "/trip/" + tripId + "/itinerary/" + itemId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,

                response -> {
                    Toast.makeText(this, "Activity deleted!", Toast.LENGTH_SHORT).show();
                    loadActivities();
                },

                error -> {
                    Toast.makeText(this, "Could not delete activity", Toast.LENGTH_SHORT).show();
                    Log.e("ITINERARY", "Could not delete activity", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

}
