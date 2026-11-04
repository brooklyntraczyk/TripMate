
package com.example.androidexample.admin;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ManageReportsActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://coms-3090-044.class.las.iastate.edu:8080/admin/reports";

    private final int green = Color.rgb(55, 95, 79);
    private final int sage = Color.rgb(150, 170, 160);
    private final int cream = Color.rgb(255, 247, 235);
    private final int orange = Color.rgb(255, 157, 27);

    private LinearLayout reportsList;
    private TextView statusText;

    //convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    //rounded background
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    //create styled button
    private Button createButton(String text, int color) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(15);
        button.setTextColor(Color.WHITE);
        button.setBackground(roundedBackground(color, 12));
        button.setBackgroundTintList(null);
        return button;
    }

    //JWT authorization headers
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(sage);
        mainLayout.setPadding(dp(20), dp(25), dp(20), dp(20));

        //title
        TextView title = new TextView(this);
        title.setText("Manage Reports");
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        mainLayout.addView(title);

        //subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("View, create, and delete admin reports.");
        subtitle.setTextSize(15);
        subtitle.setTextColor(cream);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(10), 0, dp(20));
        mainLayout.addView(subtitle);

        //create report button
        Button createReportButton = createButton("CREATE REPORT", orange);
        createReportButton.setTextColor(green);
        createReportButton.setOnClickListener(v -> showCreateReportDialog());
        mainLayout.addView(createReportButton);

        //status message
        statusText = new TextView(this);
        statusText.setText("Loading reports...");
        statusText.setTextSize(15);
        statusText.setTextColor(cream);
        statusText.setPadding(0, dp(15), 0, dp(15));
        mainLayout.addView(statusText);

        //scrollable reports list
        ScrollView scrollView = new ScrollView(this);

        reportsList = new LinearLayout(this);
        reportsList.setOrientation(LinearLayout.VERTICAL);

        scrollView.addView(reportsList);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1));

        //back button
        Button backButton = createButton("BACK", green);
        backButton.setOnClickListener(v -> finish());
        mainLayout.addView(backButton);

        setContentView(mainLayout);

        loadReports();
    }

    //GET all reports
    private void loadReports() {
        statusText.setText("Loading reports...");

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                BASE_URL,
                null,

                response -> {
                    Log.d("REPORTS", "GET response: " + response);

                    JSONArray reports = response.optJSONArray("data");

                    if (reports == null) {
                        statusText.setText("Could not read reports.");
                        return;
                    }

                    displayReports(reports);
                },

                error -> showError("Load reports", error)
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    //display reports
    private void displayReports(JSONArray reports) {
        reportsList.removeAllViews();

        if (reports.length() == 0) {
            statusText.setText("No reports found.");
            return;
        }

        statusText.setText("Total Reports: " + reports.length());

        for (int i = 0; i < reports.length(); i++) {
            JSONObject report = reports.optJSONObject(i);

            if (report == null) {
                continue;
            }

            long reportId = report.optLong("id", -1);
            String title = report.optString("title", "Untitled Report");
            String message = report.optString("message", "");

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(15), dp(15), dp(15), dp(15));
            card.setBackground(roundedBackground(cream, 15));

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.bottomMargin = dp(12);

            TextView reportTitle = new TextView(this);
            reportTitle.setText(title);
            reportTitle.setTextSize(20);
            reportTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            reportTitle.setTextColor(green);
            card.addView(reportTitle);

            TextView reportMessage = new TextView(this);
            reportMessage.setText(message);
            reportMessage.setTextSize(14);
            reportMessage.setTextColor(Color.DKGRAY);
            reportMessage.setPadding(0, dp(8), 0, dp(12));
            card.addView(reportMessage);

            Button deleteButton = createButton("DELETE REPORT", green);
            deleteButton.setOnClickListener(v -> {
                if (reportId == -1) {
                    Toast.makeText(this, "Report ID missing.", Toast.LENGTH_SHORT).show();
                    return;
                }

                new AlertDialog.Builder(this)
                        .setTitle("Delete Report")
                        .setMessage("Are you sure you want to delete this report?")
                        .setPositiveButton("DELETE",
                                (dialog, which) -> deleteReport(reportId))
                        .setNegativeButton("CANCEL", null)
                        .show();
            });

            card.addView(deleteButton);
            reportsList.addView(card, cardParams);
        }
    }

    //create report popup
    private void showCreateReportDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(10), dp(20), dp(10));

        EditText titleInput = new EditText(this);
        titleInput.setHint("Report Title");
        layout.addView(titleInput);

        EditText messageInput = new EditText(this);
        messageInput.setHint("Report Message");
        messageInput.setMinLines(3);
        messageInput.setGravity(Gravity.TOP);
        layout.addView(messageInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Create Report")
                .setView(layout)
                .setPositiveButton("CREATE", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(button -> {
                        String title = titleInput.getText().toString().trim();
                        String message = messageInput.getText().toString().trim();

                        if (title.isEmpty() || message.isEmpty()) {
                            Toast.makeText(this, "Please enter a title and message.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        createReport(title, message, dialog);
                    });
        });

        dialog.show();
    }

    //POST create report
    private void createReport(String title, String message,
                              AlertDialog dialog) {
        try {
            JSONObject body = new JSONObject();
            body.put("title", title);
            body.put("message", message);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    BASE_URL,
                    body,

                    response -> {
                        Toast.makeText(this, "Report created!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadReports();
                    },

                    error -> showError("Create report", error)
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    return getAuthHeaders();
                }
            };

            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);

        } catch (Exception e) {
            Log.e("REPORTS", "Could not build report request", e);
            Toast.makeText(this, "Could not create report.", Toast.LENGTH_SHORT).show();
        }
    }

    //DELETE report
    private void deleteReport(long reportId) {
        StringRequest request = new StringRequest(Request.Method.DELETE, BASE_URL + "/" + reportId,

                response -> {
                    Toast.makeText(this, "Report deleted!", Toast.LENGTH_SHORT).show();
                    loadReports();
                },

                error -> showError("Delete report", error)
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    //display backend errors
    private void showError(String action, com.android.volley.VolleyError error) {
        int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

        String details = error.networkResponse != null && error.networkResponse.data != null ? new String(error.networkResponse.data, StandardCharsets.UTF_8)  : error.toString();

        Log.e("REPORTS", action + " failed: HTTP " + code + " " + details, error);

        statusText.setText(action + " failed: HTTP " + code);

        Toast.makeText(this, action + " failed: HTTP " + code, Toast.LENGTH_LONG).show();
    }
}
