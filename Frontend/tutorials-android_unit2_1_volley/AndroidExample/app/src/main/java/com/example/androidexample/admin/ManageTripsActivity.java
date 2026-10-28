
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

        String[] filters = {"All Trips", "Planning", "Adventure", "Complete"};
        statusSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filters);
        statusSpinner.setAdapter(adapter);
        statusSpinner.setBackground(roundedBackground(cream, 12));
        root.addView(statusSpinner, new LinearLayout.LayoutParams(-1, dp(50)));

        Button filterButton = button("APPLY FILTER");
        LinearLayout.LayoutParams filterParams = new LinearLayout.LayoutParams(-1, dp(50));
        filterParams.setMargins(0, dp(8), 0, dp(12));
        root.addView(filterButton, filterParams);
        filterButton.setOnClickListener(v -> loadTrips());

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

        String status = statusSpinner.getSelectedItemPosition() == 0 ? "" : statusSpinner.getSelectedItem().toString().toLowerCase(java.util.Locale.ROOT);

        String url = BASE_URL + "/admin/trips" + (status.isEmpty() ? "" : "?status=" + status);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    JSONArray trips = extractArray(response);
                    if (trips == null) {
                        showMessage("Could not read trips response. Check ApiResponse JSON format.");
                        return;
                    }
                    displayTrips(trips);
                },
                error -> {
                    int code = error.networkResponse == null ? -1 : error.networkResponse.statusCode;
                    showMessage("Could not load trips" + (code == -1 ? " (network error)" : " (HTTP " + code + ")"));
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return authHeaders();
            }
        };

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

    private void displayTrips(JSONArray trips) {
        tripsContainer.removeAllViews();

        if (trips.length() == 0) {
            tripsContainer.addView(text("No trips found for this filter.", 16, Color.WHITE, false));
            return;
        }

        for (int i = 0; i < trips.length(); i++) {
            JSONObject trip = trips.optJSONObject(i);
            if (trip == null) continue;

            long id = trip.optLong("id", -1);
            String title = firstNonEmpty(trip, "name", "title", "tripName");
            if (title.isEmpty()) {
                title = "Trip #" + (id == -1 ? (i + 1) : id);
            }
            final String tripTitle = title;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(15), dp(14), dp(15), dp(14));
            card.setBackground(roundedBackground(cream, 16));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(0, 0, 0, dp(12));

            card.addView(text(title, 19, green, true));

            if (id != -1) {
                card.addView(text("Trip ID: " + id, 13, Color.DKGRAY, false));
            }

            String status = firstNonEmpty(trip, "status", "tripStatus");
            if (!status.isEmpty()) {
                card.addView(text("Status: " + status, 14, green, false));
            }

            String description = firstNonEmpty(trip, "description", "destination");
            if (!description.isEmpty()) {
                card.addView(text(description, 14, Color.DKGRAY, false));
            }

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
                Button deleteButton = button("DELETE TRIP");
                card.addView(deleteButton);
                deleteButton.setOnClickListener(v ->
                        confirmDelete(id, tripTitle));
            }

            tripsContainer.addView(card, params);
        }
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
