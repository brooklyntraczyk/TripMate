
package com.example.androidexample.admin;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.VolleySingleton;
import com.example.androidexample.WebSocketListener;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Activity that allows TripMate admins to manage announcements.
 * Admins can create, view, edit, and delete announcements.
 * Uses REST API requests and WebSocket connections to keep
 * announcement information updated.
 *
 * @author Brooklyn Traczyk
 */
public class ManageAnnouncementsActivity extends AppCompatActivity {

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);

    private final String announcementUrl =
            "http://coms-3090-044.class.las.iastate.edu:8080/announcement";

    private LinearLayout announcementList;
    private JSONArray announcements = new JSONArray();

    private AnnouncementWebSocketManager announcementWebSocketManager;

    /**
     * Converts density-independent pixels into screen pixels.
     *
     * @param value the measurement in dp
     * @return the converted measurement in pixels
     */
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    /**
     * Creates a rounded background for UI elements.
     *
     * @param color the background color
     * @param radius the corner radius in dp
     * @return a GradientDrawable with the specified color and radius
     */
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }

    /**
     * Creates a button styled with the TripMate color scheme.
     *
     * @param text the text displayed on the button
     * @return a styled Button
     */
    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(cream);
        button.setTextSize(13);
        button.setBackgroundTintList(ColorStateList.valueOf(green));
        return button;
    }

    /**
     * Initializes the Manage Announcements screen and its UI components.
     * Creates buttons for adding announcements and returning to the dashboard.
     * Sets up the announcement list and loads existing announcements.
     *
     * @param savedInstanceState the previously saved activity state, or null if the activity is newly created
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(sage);

        ScrollView scrollView = new ScrollView(this);

        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dp(20), dp(25), dp(20), dp(20));

        //page title
        TextView title = new TextView(this);
        title.setText("Manage Announcements");
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        //page description
        TextView subtitle = new TextView(this);
        subtitle.setText("Create, edit, and delete TripMate announcements.");
        subtitle.setTextSize(15);
        subtitle.setTextColor(cream);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(8), 0, dp(20));

        //create announcement button
        Button createAnnouncementButton = createButton("CREATE ANNOUNCEMENT");

        createAnnouncementButton.setOnClickListener(v ->
                showAnnouncementDialog(null));

        //section heading
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText("Existing Announcements");
        sectionTitle.setTextSize(21);
        sectionTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        sectionTitle.setTextColor(Color.WHITE);
        sectionTitle.setPadding(0, dp(20), 0, dp(12));

        //announcement list
        announcementList = new LinearLayout(this);
        announcementList.setOrientation(LinearLayout.VERTICAL);

        //back button
        Button backButton = createButton("BACK TO DASHBOARD");

        backButton.setOnClickListener(v -> finish());

        contentLayout.addView(title);
        contentLayout.addView(subtitle);
        contentLayout.addView(createAnnouncementButton);
        contentLayout.addView(sectionTitle);
        contentLayout.addView(announcementList);

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        mainLayout.addView(backButton);

        setContentView(mainLayout);

        //load announcements from backend
        loadAnnouncements();
    }

    /**
     * Retrieves the saved JWT token and creates authorization headers.
     * These headers are used to authenticate requests to the backend.
     *
     * @return a map containing the Authorization header
     */
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();

        String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");

        headers.put("Authorization", "Bearer " + token);

        return headers;
    }

    /**
     * Sends a GET request to retrieve all announcements from the backend.
     * Processes the returned JSON data and updates the announcement list.
     * Displays an error message if the request fails.
     */
    private void loadAnnouncements() {

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                announcementUrl + "/all",
                null,

                response -> {
                    Log.d("ADMIN_ANNOUNCEMENTS", "GET: " + response);

                    Object data = response.opt("data");
                    JSONArray result = null;

                    if (data instanceof JSONArray) {
                        result = (JSONArray) data;
                    } else if (data instanceof JSONObject) {
                        JSONObject object = (JSONObject) data;

                        result = object.optJSONArray("announcements");

                        if (result == null) {
                            result = object.optJSONArray("content");
                        }
                    }

                    if (result != null) {
                        announcements = result;
                        displayAnnouncements();
                    } else {
                        Toast.makeText(this,
                                "Could not read announcement list",
                                Toast.LENGTH_SHORT).show();
                    }
                },

                error -> {
                    int code = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    Log.e("ADMIN_ANNOUNCEMENTS", "GET failed: " + code, error);

                    Toast.makeText(this,
                            "Could not load announcements: " + code,
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            /**
             * Provides authorization headers for the GET announcement request.
             *
             * @return a map containing the JWT authorization header
             */
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    /**
     * Displays existing announcements as cards on the screen.
     * Shows each announcement's title, content, and management buttons.
     * Allows admins to edit or delete individual announcements.
     */
    private void displayAnnouncements() {

        announcementList.removeAllViews();

        if (announcements.length() == 0) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No announcements yet.");
            emptyText.setTextSize(16);
            emptyText.setTextColor(cream);

            announcementList.addView(emptyText);
            return;
        }

        //show newest announcements first
        for (int i = announcements.length() - 1; i >= 0; i--) {

            JSONObject announcement = announcements.optJSONObject(i);

            if (announcement == null) {
                continue;
            }

            long id = announcement.optLong("id", -1);
            String title = announcement.optString("title", "");
            String content = announcement.optString("content", "");

            //announcement card
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(15), dp(12), dp(15), dp(12));
            card.setBackground(roundedBackground(cream, 15));

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(-1, -2);

            cardParams.bottomMargin = dp(12);

            //announcement title
            TextView titleText = new TextView(this);
            titleText.setText(title);
            titleText.setTextSize(19);
            titleText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            titleText.setTextColor(green);

            //announcement content
            TextView contentText = new TextView(this);
            contentText.setText(content);
            contentText.setTextSize(15);
            contentText.setTextColor(Color.DKGRAY);
            contentText.setPadding(0, dp(8), 0, dp(10));

            //button row
            LinearLayout buttonRow = new LinearLayout(this);
            buttonRow.setOrientation(LinearLayout.HORIZONTAL);

            Button editButton = createButton("EDIT");
            Button deleteButton = createButton("DELETE");

            LinearLayout.LayoutParams editParams =
                    new LinearLayout.LayoutParams(0, -2, 1);

            LinearLayout.LayoutParams deleteParams =
                    new LinearLayout.LayoutParams(0, -2, 1);

            deleteParams.leftMargin = dp(8);

            buttonRow.addView(editButton, editParams);
            buttonRow.addView(deleteButton, deleteParams);

            card.addView(titleText);
            card.addView(contentText);
            card.addView(buttonRow);

            announcementList.addView(card, cardParams);

            //edit announcement
            editButton.setOnClickListener(v ->
                    showAnnouncementDialog(announcement));

            //delete announcement
            deleteButton.setOnClickListener(v ->
                    confirmDelete(id));
        }
    }

    /**
     * Opens a dialog for creating or editing an announcement.
     * Pre-fills the fields when editing an existing announcement.
     * Validates the title and content before saving.
     *
     * @param existing the announcement to edit, or null when creating a new one
     */
    private void showAnnouncementDialog(JSONObject existing) {

        boolean editing = existing != null;

        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(dp(20), dp(10), dp(20), 0);

        EditText titleInput = new EditText(this);
        titleInput.setHint("Announcement title");
        titleInput.setSingleLine(true);

        EditText contentInput = new EditText(this);
        contentInput.setHint("Announcement content");
        contentInput.setMinLines(3);
        contentInput.setGravity(Gravity.TOP);

        if (editing) {
            titleInput.setText(existing.optString("title", ""));
            contentInput.setText(existing.optString("content", ""));
        }

        dialogLayout.addView(titleInput);
        dialogLayout.addView(contentInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(editing ? "Edit Announcement" : "New Announcement")
                .setView(dialogLayout)
                .setPositiveButton("SAVE", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(v -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(view -> {

                        String title = titleInput.getText().toString().trim();
                        String content = contentInput.getText().toString().trim();

                        if (title.isEmpty() || content.isEmpty()) {
                            Toast.makeText(this,
                                    "Please enter a title and content",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (editing) {
                            long id = existing.optLong("id", -1);

                            if (id == -1) {
                                Toast.makeText(this,
                                        "Missing announcement ID",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            updateAnnouncement(id, title, content, dialog);

                        } else {
                            createAnnouncement(title, content, dialog);
                        }
                    });
        });

        dialog.show();
    }

    /**
     * Sends a POST request to create a new announcement.
     * Includes the announcement title and content in the request body.
     * Refreshes the announcement list after successful creation.
     *
     * @param title the title of the new announcement
     * @param content the content of the new announcement
     * @param dialog the dialog to close after successful creation
     */
    private void createAnnouncement(
            String title,
            String content,
            AlertDialog dialog) {

        try {
            JSONObject body = new JSONObject();
            body.put("title", title);
            body.put("content", content);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    announcementUrl,
                    body,

                    response -> {
                        Toast.makeText(this,
                                "Announcement created!",
                                Toast.LENGTH_SHORT).show();

                        dialog.dismiss();
                        loadAnnouncements();
                    },

                    error -> {
                        int code = error.networkResponse != null
                                ? error.networkResponse.statusCode : -1;

                        Log.e("ADMIN_ANNOUNCEMENTS", "POST failed", error);

                        Toast.makeText(this,
                                "Could not create announcement: " + code,
                                Toast.LENGTH_SHORT).show();
                    }
            ) {
                /**
                 * Provides authorization headers for the POST announcement request.
                 *
                 * @return a map containing the JWT authorization header
                 */
                @Override
                public Map<String, String> getHeaders() {
                    return getAuthHeaders();
                }
            };

            VolleySingleton.getInstance(this).addToRequestQueue(request);

        } catch (JSONException e) {
            Log.e("ADMIN_ANNOUNCEMENTS", "POST JSON error", e);
        }
    }

    /**
     * Sends a PUT request to update an existing announcement.
     * Includes the announcement ID, title, and content in the request body.
     * Refreshes the announcement list after a successful update.
     *
     * @param id the ID of the announcement being updated
     * @param title the updated announcement title
     * @param content the updated announcement content
     * @param dialog the dialog to close after a successful update
     */
    private void updateAnnouncement(
            long id,
            String title,
            String content,
            AlertDialog dialog) {

        try {
            JSONObject body = new JSONObject();

            body.put("id", id);
            body.put("title", title);
            body.put("content", content);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.PUT,
                    announcementUrl,
                    body,

                    response -> {
                        Toast.makeText(this,
                                "Announcement updated!",
                                Toast.LENGTH_SHORT).show();

                        dialog.dismiss();
                        loadAnnouncements();
                    },

                    error -> {
                        int code = error.networkResponse != null
                                ? error.networkResponse.statusCode : -1;

                        Log.e("ADMIN_ANNOUNCEMENTS", "PUT failed", error);

                        Toast.makeText(this, "Could not update announcement: " + code, Toast.LENGTH_SHORT).show();
                    }
            ) {
                /**
                 * Provides authorization headers for the PUT announcement request.
                 *
                 * @return a map containing the JWT authorization header
                 */
                @Override
                public Map<String, String> getHeaders() {
                    return getAuthHeaders();
                }
            };

            VolleySingleton.getInstance(this).addToRequestQueue(request);

        } catch (JSONException e) {
            Log.e("ADMIN_ANNOUNCEMENTS", "PUT JSON error", e);
        }
    }

    /**
     * Displays a confirmation dialog before deleting an announcement.
     * Checks that the announcement ID is valid before continuing.
     *
     * @param id the ID of the announcement to delete
     */
    private void confirmDelete(long id) {

        if (id == -1) {
            Toast.makeText(this,
                    "Missing announcement ID",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Announcement")
                .setMessage("Are you sure you want to delete this announcement?")
                .setPositiveButton("DELETE", (dialog, which) ->
                        deleteAnnouncement(id))
                .setNegativeButton("CANCEL", null)
                .show();
    }

    /**
     * Sends a DELETE request to remove an announcement from the backend.
     * Uses the announcement ID to identify which announcement to delete.
     * Refreshes the announcement list after successful deletion.
     *
     * @param id the ID of the announcement to delete
     */
    private void deleteAnnouncement(long id) {

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                announcementUrl + "/" + id,
                null,

                response -> {
                    Toast.makeText(this,
                            "Announcement deleted!",
                            Toast.LENGTH_SHORT).show();

                    loadAnnouncements();
                },

                error -> {
                    int code = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    Log.e("ADMIN_ANNOUNCEMENTS", "DELETE failed", error);

                    Toast.makeText(this,
                            "Could not delete announcement: " + code,
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            /**
             * Provides authorization headers for the DELETE announcement request.
             *
             * @return a map containing the JWT authorization header
             */
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    /**
     * Starts the WebSocket connection when the activity becomes visible.
     * Uses the saved JWT token to connect to the announcement WebSocket.
     * Registers listeners for connection events and announcement updates.
     */
    @Override
    protected void onStart() {
        super.onStart();

        String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                .getString("jwt", "");

        announcementWebSocketManager =
                new AnnouncementWebSocketManager(new WebSocketListener() {

                    /**
                     * Handles a successful WebSocket connection.
                     * Logs a message when the connection is established.
                     *
                     * @param handshake the server handshake information
                     */
                    @Override
                    public void onWebSocketOpen(ServerHandshake handshake) {
                        Log.d("ADMIN_ANNOUNCEMENTS", "WebSocket connected");
                    }

                    /**
                     * Handles incoming WebSocket messages containing announcement updates.
                     * Processes JSON messages and refreshes the displayed announcements.
                     * Updates the UI on the main thread.
                     *
                     * @param message the message received from the WebSocket server
                     */
                    @Override
                    public void onWebSocketMessage(String message) {
                        try {
                            JSONObject json = new JSONObject(message);

                            runOnUiThread(() -> {
                                String action = json.optString("action");

                                if (action.equals("HISTORY")) {
                                    JSONArray data = json.optJSONArray("data");

                                    if (data != null) {
                                        announcements = data;
                                        displayAnnouncements();
                                    }

                                } else {
                                    loadAnnouncements();
                                }
                            });

                        } catch (JSONException e) {
                            Log.e("ADMIN_ANNOUNCEMENTS",
                                    "WebSocket JSON error", e);
                        }
                    }

                    /**
                     * Handles the closing of the WebSocket connection.
                     * Logs when the connection has been disconnected.
                     *
                     * @param code the WebSocket closing status code
                     * @param reason the reason the connection was closed
                     * @param remote true if the server initiated the close
                     */
                    @Override
                    public void onWebSocketClose(
                            int code,
                            String reason,
                            boolean remote) {

                        Log.d("ADMIN_ANNOUNCEMENTS",
                                "WebSocket disconnected");
                    }

                    /**
                     * Handles errors that occur during WebSocket communication.
                     * Logs the exception for debugging.
                     *
                     * @param ex the exception that caused the WebSocket error
                     */
                    @Override
                    public void onWebSocketError(Exception ex) {
                        Log.e("ADMIN_ANNOUNCEMENTS",
                                "WebSocket error", ex);
                    }
                });

        announcementWebSocketManager.connect(token);
    }

    /**
     * Disconnects the WebSocket when the activity is no longer visible.
     * Releases the WebSocket manager to prevent unnecessary connections.
     */
    @Override
    protected void onStop() {

        if (announcementWebSocketManager != null) {
            announcementWebSocketManager.disconnect();
            announcementWebSocketManager = null;
        }

        super.onStop();
    }
}
