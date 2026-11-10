package com.example.androidexample.admin;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.EditText;
import android.text.TextWatcher;
import android.text.Editable;
import com.android.volley.toolbox.StringRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/** Admin screen for listing, filtering, and deleting trips. */
public class ManageTripsActivity extends AppCompatActivity {
    private static final String BASE_URL = "http://coms-3090-044.class.las.iastate.edu:8080";
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);
    private final int lightSage = Color.rgb(230, 238, 232);
    private LinearLayout tripsContainer;
    private Spinner statusSpinner;
    private EditText searchInput;
    private final ArrayList<JSONObject> allTrips = new ArrayList<>();

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button button(String label) {
        Button view = new Button(this);
        view.setText(label);
        view.setTextColor(cream);
        view.setTextSize(13);
        view.setBackground(roundedBackground(green, 12));
        view.setBackgroundTintList(null);
        return view;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(sage);
        root.setPadding(dp(14), dp(20), dp(14), dp(14));

        TextView heading = text("Manage Trips", 28, Color.WHITE, true);
        root.addView(heading);
        TextView subtitle = text("View and manage all TripMate trips", 14, cream, false);
        subtitle.setPadding(0, dp(3), 0, dp(15));
        root.addView(subtitle);

        // Search and filter all trips, including their homepage featured status.
        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setHint("Search trips by name or location...");
        searchInput.setTextSize(15);
        searchInput.setPadding(dp(12), dp(8), dp(12), dp(8));
        searchInput.setBackground(roundedBackground(cream, 12));
        root.addView(searchInput, new LinearLayout.LayoutParams(-1, dp(50)));

        String[] filters = {"All Trips", "Featured Only", "Not Featured", "Public Only", "Private Only", "Name A-Z", "Name Z-A"};
        statusSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filters);
        statusSpinner.setAdapter(adapter);
        statusSpinner.setBackground(roundedBackground(cream, 12));
        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(-1, dp(50));
        spinnerParams.setMargins(0, dp(8), 0, dp(8));
        root.addView(statusSpinner, spinnerParams);

        Button refreshButton = button("REFRESH TRIPS");
        root.addView(refreshButton, new LinearLayout.LayoutParams(-1, dp(50)));
        refreshButton.setOnClickListener(v -> loadTrips());
        statusSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent,
                                                 android.view.View view, int position, long id) { displayTrips(); }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                displayTrips();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        ScrollView scroll = new ScrollView(this);
        tripsContainer = new LinearLayout(this);
        tripsContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(tripsContainer);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Button backButton = button("BACK TO DASHBOARD");
        root.addView(backButton, new LinearLayout.LayoutParams(-1, dp(50)));
        backButton.setOnClickListener(v -> finish());

        setContentView(root);
        loadTrips();
    }

    private Map<String, String> authHeaders() {
        SharedPreferences preferences = getSharedPreferences("TripMate", MODE_PRIVATE);
        String token = preferences.getString("jwt", "");
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    private void loadTrips() {
        tripsContainer.removeAllViews();
        tripsContainer.addView(text("Loading trips...", 16, Color.WHITE, false));

        // Admin endpoint includes trips that are not public; those cannot be featured.
        String url = BASE_URL + "/admin/trips";
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    JSONArray trips = extractArray(response);
                    if (trips == null) {
                        showMessage("Could not read trips response. Check ApiResponse JSON format.");
                        return;
                    }
                    allTrips.clear();
                    for (int i = 0; i < trips.length(); i++) {
                        JSONObject trip = trips.optJSONObject(i);
                        if (trip != null) allTrips.add(trip);
                    }
                    displayTrips();
                },
                error -> {
                    int code = error.networkResponse == null ? -1 : error.networkResponse.statusCode;
                    showMessage("Could not load trips" + (code == -1 ? " (network error)" : " (HTTP " + code + ")"));
                }) {
            @Override public Map<String, String> getHeaders() throws AuthFailureError {
                return authHeaders();
            }
        };
        request.setShouldCache(false);
        Volley.newRequestQueue(this).add(request);
    }

    // ApiResponse field name needs confirmation from the deployed backend.
    private JSONArray extractArray(JSONObject response) {
        for (String key : new String[]{"data", "result", "content", "trips"}) {
            JSONArray array = response.optJSONArray(key);
            if (array != null) return array;

            JSONObject nested = response.optJSONObject(key);
            if (nested != null) {
                for (String nestedKey : new String[]{"content", "data", "trips"}) {
                    array = nested.optJSONArray(nestedKey);
                    if (array != null) return array;
                }
            }
        }
        return null;
    }

    private void displayTrips() {
        if (tripsContainer == null || searchInput == null || statusSpinner == null) return;
        tripsContainer.removeAllViews();
        String search = searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
        int filter = statusSpinner.getSelectedItemPosition();
        ArrayList<JSONObject> visible = new ArrayList<>();
        for (JSONObject trip : allTrips) {
            String title = firstNonEmpty(trip, "name", "title", "tripName");
            String location = firstNonEmpty(trip, "location", "destination");

            // Search by trip name or location
            if (!title.toLowerCase(Locale.ROOT).contains(search) && !location.toLowerCase(Locale.ROOT).contains(search)) {
                continue;
            }
            // Check featured and privacy status
            boolean featured = trip.optBoolean("featured", false);
            boolean isPrivate = Boolean.parseBoolean(trip.optString("isPrivate", "false"));
            // Apply filters
            if (filter == 1 && !featured) continue;  // Featured Only
            if (filter == 2 && featured) continue;   // Not Featured
            if (filter == 3 && isPrivate) continue;  // Public Only
            if (filter == 4 && !isPrivate) continue; // Private Only

            visible.add(trip);
        }
        // Sort alphabetically
        if (filter == 5 || filter == 6) {
            Collections.sort(visible, Comparator.comparing(t -> firstNonEmpty(t, "name", "title", "tripName"), String.CASE_INSENSITIVE_ORDER));
            if (filter == 6) {
                Collections.reverse(visible);
            }
        }
        // No matching trips
        if (visible.isEmpty()) {
            tripsContainer.addView(text("No matching trips found.", 16, Color.WHITE, false));
            return;
        }
        // Display matching trips
        for (JSONObject trip : visible) {
            addTripCard(trip);
        }
    }

    private void addTripCard(JSONObject trip) {
        long id = trip.optLong("id", -1);
        String title = firstNonEmpty(trip, "name", "title", "tripName");
        if (title.isEmpty()) title = "Trip #" + id;
        final String tripTitle = title;
        boolean featured = trip.optBoolean("featured", false);
        // Check whether the trip is private
        // Handles both string and boolean JSON values
        boolean isPrivate = Boolean.parseBoolean(
                trip.optString("isPrivate", "false")
        );

        // Create trip card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(14), dp(15), dp(14));
        card.setBackground(roundedBackground(cream, 16));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, dp(12));

        // Trip name
        card.addView(text(title, 19, green, true));

        // Trip ID
        if (id != -1) {
            card.addView(text("Trip ID: " + id, 13, Color.DKGRAY, false));
        }

        // Location
        String location = firstNonEmpty(trip, "location", "destination");
        if (!location.isEmpty()) {
            card.addView(text("Location: " + location, 14, green, false));
        }

        // Trip status
        String status = firstNonEmpty(trip, "status", "tripStatus");
        if (!status.isEmpty()) {
            card.addView(text("Status: " + status, 14, green, false));
        }

        // Description
        String description = firstNonEmpty(trip, "description");
        if (!description.isEmpty()) {
            card.addView(text(description, 14, Color.DKGRAY, false));
        }

        // Featured status
        card.addView(text(featured ? "★ Featured on homepage" : "Not featured", 14, green, true
        ));

        // Public or private status
        if (isPrivate) {
            card.addView(text("Private Trip - Cannot Feature", 13, Color.DKGRAY, false
            ));
        } else {
            card.addView(text("Public Trip", 13, green, false));
        }

        // View details button
        Button detailsButton = button("VIEW DETAILS");
        card.addView(detailsButton);

        detailsButton.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Trip details")
                        .setMessage(trip.toString())
                        .setPositiveButton("CLOSE", null)
                        .show()
        );

        if (id != -1) {

            // Only public trips can be featured
            if (!isPrivate) {
                Button featureButton = button(featured ? "REMOVE FROM HOMEPAGE" : "ADD TO HOMEPAGE");

                card.addView(featureButton);

                featureButton.setOnClickListener(v -> {
                    featureButton.setEnabled(false);
                    setFeatured(id, !featured, featureButton);
                });
            }

            // Delete trip button (available for both public and private)
            Button deleteButton = button("DELETE TRIP");
            card.addView(deleteButton);

            deleteButton.setOnClickListener(v ->
                    confirmDelete(id, tripTitle));
        }

        tripsContainer.addView(card, params);
    }


    private void setFeatured(long id, boolean featured, Button featureButton) {
        String url = BASE_URL + "/trip/" + id
                + "/set-is-featured?isFeatured=" + featured;
        StringRequest request = new StringRequest(Request.Method.PATCH, url,
                response -> {
                    Toast.makeText(this, featured ? "Added to homepage" : "Removed from homepage",
                            Toast.LENGTH_SHORT).show();
                    loadTrips();
                },
                error -> {
                    featureButton.setEnabled(true);
                    int code = error.networkResponse == null ? -1 : error.networkResponse.statusCode;
                    Toast.makeText(this, "Could not update featured status" + (code == -1 ? " (network error)" : " (HTTP " + code + ")"),
                            Toast.LENGTH_LONG).show();
                }) {
            @Override public Map<String, String> getHeaders() throws AuthFailureError {
                return authHeaders();
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private String firstNonEmpty(JSONObject object, String... keys) {
        for (String key : keys) {
            String value = object.optString(key, "");
            if (!value.isEmpty() && !"null".equalsIgnoreCase(value)) {
                return value;
            }
        }
        return "";
    }

    private void confirmDelete(long id, String title) {
        new AlertDialog.Builder(this)
                .setTitle("Delete trip?")
                .setMessage("Permanently delete " + title + "? This cannot be undone.")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("DELETE", (dialog, which) -> deleteTrip(id))
                .show();
    }

    private void deleteTrip(long id) {
        String url = BASE_URL + "/admin/trips/" + id;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE, url, null,
                response -> {
                    Toast.makeText(this, "Trip deleted", Toast.LENGTH_SHORT).show();
                    loadTrips();
                },
                error -> {
                    int code = error.networkResponse == null ? -1 : error.networkResponse.statusCode;
                    Toast.makeText(this, "Delete failed" + (code == -1 ? "" : " (HTTP " + code + ")"), Toast.LENGTH_LONG).show();
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return authHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void showMessage(String message) {
        tripsContainer.removeAllViews();
        TextView label = text(message, 15, Color.WHITE, false);
        label.setPadding(dp(8), dp(15), dp(8), dp(15));
        tripsContainer.addView(label);
    }
}