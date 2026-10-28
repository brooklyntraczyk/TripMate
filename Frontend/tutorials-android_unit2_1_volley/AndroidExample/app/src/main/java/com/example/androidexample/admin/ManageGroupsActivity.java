
package com.example.androidexample.admin;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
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
import java.util.Locale;
import java.util.Map;

public class ManageGroupsActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://coms-3090-044.class.las.iastate.edu:8080";

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);
    private final int lightSage = Color.rgb(230, 238, 232);

    private LinearLayout groupsContainer;
    private Spinner statusSpinner;

    //convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    //rounded background
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }

    //create styled text
    private TextView createText(String value, int size, int color, boolean bold) {
        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);

        if (bold) {
            textView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return textView;
    }

    //create styled button
    private Button createButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(14);
        button.setTextColor(cream);
        button.setBackground(roundedBackground(green, 12));
        button.setBackgroundTintList(null);
        return button;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(sage);
        mainLayout.setPadding(dp(14), dp(20), dp(14), dp(14));

        //page heading
        TextView title = createText("Manage Groups", 28, Color.WHITE, true);

        TextView subtitle = createText(
                "View and manage TripMate groups", 15, cream, false);
        subtitle.setPadding(0, dp(3), 0, dp(18));

        mainLayout.addView(title);
        mainLayout.addView(subtitle);

        //status filter
        String[] filters = {
                "All Groups",
                "Planning",
                "Adventure",
                "Complete"
        };

        statusSpinner = new Spinner(this); //idk but it's cool
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filters);
        statusSpinner.setAdapter(adapter);
        statusSpinner.setBackground(roundedBackground(cream, 12));

        mainLayout.addView(statusSpinner, new LinearLayout.LayoutParams(-1, dp(50)));

        //apply filter button
        Button filterButton = createButton("APPLY FILTER");

        LinearLayout.LayoutParams filterParams = new LinearLayout.LayoutParams(-1, dp(50));
        filterParams.setMargins(0, dp(8), 0, dp(12));

        mainLayout.addView(filterButton, filterParams);

        filterButton.setOnClickListener(v -> loadGroups());

        //scrollable group list
        ScrollView scrollView = new ScrollView(this);

        groupsContainer = new LinearLayout(this);
        groupsContainer.setOrientation(LinearLayout.VERTICAL);

        scrollView.addView(groupsContainer);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1));

        //back button
        Button backButton = createButton("BACK TO DASHBOARD");

        mainLayout.addView(backButton, new LinearLayout.LayoutParams(-1, dp(50)));

        backButton.setOnClickListener(v -> finish());

        setContentView(mainLayout);

        loadGroups();
    }

    //authorization headers
    private Map<String, String> getAuthHeaders() {
        SharedPreferences preferences = getSharedPreferences("TripMate", MODE_PRIVATE);

        String token = preferences.getString("jwt", "");

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);

        return headers;
    }

    //get all groups or filter by status
    private void loadGroups() {
        groupsContainer.removeAllViews();

        groupsContainer.addView(createText("Loading groups...", 16, Color.WHITE, false));

        String status = "";

        if (statusSpinner.getSelectedItemPosition() != 0) {
            status = statusSpinner.getSelectedItem().toString().toLowerCase(Locale.ROOT);
        }

        String url = BASE_URL + "/admin/groups";

        if (!status.isEmpty()) {
            url += "?status=" + status;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    JSONArray groups = extractGroups(response);

                    if (groups != null) {
                        displayGroups(groups);
                    } else {
                        showMessage("Could not read groups response. Check the API response format.");
                    }
                },
                error -> {
                    int code = error.networkResponse == null ? -1 : error.networkResponse.statusCode;

                    showMessage("Could not load groups" + (code == -1 ? " (network error)" : " (HTTP " + code + ")"));
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return getAuthHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    //extract the group array from the API response
    private JSONArray extractGroups(JSONObject response) {
        String[] keys = {"data", "result", "content", "groups"};

        for (String key : keys) {
            JSONArray array = response.optJSONArray(key);

            if (array != null) {
                return array;
            }

            JSONObject nested = response.optJSONObject(key);

            if (nested != null) {
                for (String nestedKey : keys) {
                    array = nested.optJSONArray(nestedKey);

                    if (array != null) {
                        return array;
                    }
                }
            }
        }

        return null;
    }

    //display group cards
    private void displayGroups(JSONArray groups) {
        groupsContainer.removeAllViews();

        if (groups.length() == 0) {
            showMessage("No groups found for this filter.");
            return;
        }

        for (int i = 0; i < groups.length(); i++) {
            JSONObject group = groups.optJSONObject(i);

            if (group == null) {
                continue;
            }

            long id = group.optLong("id", -1);

            String name = firstNonEmpty(
                    group, "name", "groupName", "title"
            );

            if (name.isEmpty()) {
                name = "Group #" + (id == -1 ? i + 1 : id);
            }

            final String groupName = name;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(15), dp(15), dp(15), dp(15));
            card.setBackground(roundedBackground(cream, 16));

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.setMargins(0, 0, 0, dp(12));

            TextView nameText = createText(name, 19, green, true);

            card.addView(nameText);

            if (id != -1) {
                card.addView(createText("Group ID: " + id, 13, Color.DKGRAY, false));
            }

            String status = firstNonEmpty(group, "status");

            if (!status.isEmpty()) {
                card.addView(createText("Status: " + status, 14, green, false));
            }

            String description = firstNonEmpty(
                    group, "description"
            );

            if (!description.isEmpty()) {
                card.addView(createText(description, 14, Color.DKGRAY, false));
            }

            //view group details
            Button detailsButton = createButton("VIEW DETAILS");
            card.addView(detailsButton);

            detailsButton.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Group Details")
                        .setMessage(group.toString())
                        .setPositiveButton("CLOSE", null)
                        .show();
            });

            //delete group
            if (id != -1) {
                Button deleteButton = createButton("DELETE GROUP");
                card.addView(deleteButton);

                deleteButton.setOnClickListener(v ->
                        confirmDelete(id, groupName)
                );
            }

            groupsContainer.addView(card, cardParams);
        }
    }

    //get the first available field
    private String firstNonEmpty(JSONObject object, String... keys) {
        for (String key : keys) {
            String value = object.optString(key, "");

            if (!value.isEmpty() && !"null".equalsIgnoreCase(value)) {
                return value;
            }
        }

        return "";
    }

    //confirm group deletion
    private void confirmDelete(long id, String name) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Group?")
                .setMessage("Are you sure you want to permanently delete " + name + "? This cannot be undone.")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("DELETE", (dialog, which) -> deleteGroup(id))
                .show();
    }

    //delete group request
    private void deleteGroup(long id) {
        String url = BASE_URL + "/admin/groups/" + id;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    Toast.makeText(this, "Group deleted successfully", Toast.LENGTH_SHORT).show();

                    loadGroups();
                },
                error -> {
                    int code = error.networkResponse == null ? -1 : error.networkResponse.statusCode;

                    Toast.makeText(this, "Could not delete group" + (code == -1 ? "" : " (HTTP " + code + ")"), Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return getAuthHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    //display status message
    private void showMessage(String message) {
        groupsContainer.removeAllViews();

        TextView messageText = createText(message, 15, Color.WHITE, false);

        messageText.setPadding(dp(8), dp(15), dp(8), dp(15));

        groupsContainer.addView(messageText);
    }
}
