
package com.example.androidexample;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.androidexample.settings.SettingsActivity;
import com.example.androidexample.trips.CreateTripActivity;
import com.example.androidexample.trips.MyTrips;

import android.util.Log;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class HomeActivity extends AppCompatActivity {

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    //announcement UI
    private LinearLayout announcementList;
    private JSONArray announcements = new JSONArray();
    private boolean showOlderAnnouncements = false;
    private final String announcementUrl = "http://coms-3090-044.class.las.iastate.edu:8080/announcement";
    private AnnouncementWebSocketManager announcementWebSocketManager;


    //convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    //create rounded background
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.rgb(150, 170, 160));

        //scrollable content
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dp(20), dp(25), dp(20), dp(20));

        //title
        TextView title = new TextView(this);
        title.setText("TripMate");
        title.setTextSize(36);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        //welcome text
        TextView welcomeText = new TextView(this);
        welcomeText.setText("Welcome to TripMate!");
        welcomeText.setTextSize(17);
        welcomeText.setTextColor(cream);
        welcomeText.setGravity(Gravity.CENTER);
        welcomeText.setPadding(0, dp(5), 0, dp(8));

        //announcements card
        LinearLayout announcementsLayout = new LinearLayout(this);
        announcementsLayout.setOrientation(LinearLayout.VERTICAL);
        announcementsLayout.setPadding(dp(15), dp(6), dp(15), dp(8));
        announcementsLayout.setBackground(roundedBackground(cream, 20));

        //announcement title
        TextView announcementsTitle = new TextView(this);
        announcementsTitle.setText("Announcements");
        announcementsTitle.setTextSize(18);
        announcementsTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        announcementsTitle.setTextColor(green);


        //announcement add button
        Button addAnnouncement = new Button(this);
        addAnnouncement.setText("+");
        addAnnouncement.setTextSize(20);
        addAnnouncement.setTextColor(cream);
        addAnnouncement.setGravity(Gravity.CENTER);
        addAnnouncement.setIncludeFontPadding(false);
        addAnnouncement.setPadding(0, 0, 0, 0);
        addAnnouncement.setMinWidth(0);
        addAnnouncement.setMinHeight(0);
        addAnnouncement.setMinimumWidth(0);
        addAnnouncement.setMinimumHeight(0);
        addAnnouncement.setBackground(roundedBackground(green, 10));

        LinearLayout announcementHeader = new LinearLayout(this);
        announcementHeader.setOrientation(LinearLayout.HORIZONTAL);
        announcementHeader.setGravity(Gravity.CENTER_VERTICAL);

        announcementHeader.addView(announcementsTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        announcementHeader.addView(addAnnouncement, new LinearLayout.LayoutParams(dp(38), dp(38)));

        //announcement list
        announcementList = new LinearLayout(this);
        announcementList.setOrientation(LinearLayout.VERTICAL);
        announcementList.setPadding(0, dp(8), 0, 0);

        announcementsLayout.addView(announcementHeader);
        announcementsLayout.addView(announcementList);

        //load saved announcements
        loadAnnouncements();

        //add announcement
        addAnnouncement.setOnClickListener(v -> showAnnouncementDialog(-1));

        //add homepage content
        contentLayout.addView(title);
        contentLayout.addView(welcomeText);
        contentLayout.addView(announcementsLayout);

        //featured trips will be added here later

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        //bottom navigation bar
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER);
        bottomBar.setBackgroundColor(cream);
        bottomBar.setPadding(dp(5), dp(15), dp(5), dp(15));

        //navigation buttons
        TextView createTrip = createNavItem("CREATE\nTRIP");
        TextView myTrips = createNavItem("MY\nTRIPS");
        TextView chat = createNavItem("CHAT");
        TextView settings = createNavItem("SETTINGS");
        //adding map to nav bar
        TextView map = createNavItem("MAP");

        //make navigation sections equal width
        bottomBar.addView(createTrip, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(myTrips, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(chat, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(settings, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(map, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        //add bottom navigation
        mainLayout.addView(bottomBar);

        setContentView(mainLayout);

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        100
                );
            }
        }

        //create trip
        createTrip.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CreateTripActivity.class);
            startActivity(intent);
        });

        //map page
        map.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MapActivity.class);
            startActivity(intent);
        });

        //my trips
        myTrips.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MyTrips.class);
            startActivity(intent);
        });

        //chat
        chat.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ChatMainActivity.class);
            startActivity(intent);
        });

        //settings
        settings.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }
//
@Override
protected void onStart() {
    super.onStart();

    String token = getSharedPreferences("TripMate", MODE_PRIVATE)
            .getString("jwt", "");

    announcementWebSocketManager = new AnnouncementWebSocketManager(new WebSocketListener() {

        @Override
        public void onWebSocketOpen(org.java_websocket.handshake.ServerHandshake handshake) {
            Log.d("ANNOUNCEMENT_WS", "HomeActivity connected");
        }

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

                        Log.d("ANNOUNCEMENT_WS", "Notification action: " + action);

                        Toast.makeText(HomeActivity.this,
                                "TripMate announcement updated!",
                                Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                Log.e("ANNOUNCEMENT_WS", "Could not parse message", e);
            }
        }

        @Override
        public void onWebSocketClose(int code, String reason, boolean remote) {
            Log.d("ANNOUNCEMENT_WS", "Disconnected");
        }

        @Override
        public void onWebSocketError(Exception ex) {
            Log.e("ANNOUNCEMENT_WS", "WebSocket error", ex);
        }
    });

    announcementWebSocketManager.connect(token);
    }
    @Override
    protected void onStop() {
        if (announcementWebSocketManager != null) {
            announcementWebSocketManager.disconnect();
        }

        super.onStop();
    }


    //create navigation text
    private TextView createNavItem(String text) {
        TextView item = new TextView(this);
        item.setText(text);
        item.setTextSize(13);
        item.setTextColor(green);
        item.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(2), dp(5), dp(2), dp(5));
        item.setClickable(true);
        return item;
    }

    //load announcements from local storage
    private void loadAnnouncements() {
        JsonObjectRequest request = new JsonObjectRequest( //long so not in line
                Request.Method.GET,
                announcementUrl + "/all",
                null,
                response -> {
                    Log.d("ANNOUNCEMENTS", "GET response: " + response);

                    Object data = response.opt("data");
                    JSONArray result = null;

                    if (data instanceof JSONArray) {
                        result = (JSONArray) data;
                    } else if (data instanceof JSONObject) {
                        JSONObject object = (JSONObject) data;

                        //support common response wrappers until backend format is confirmed
                        result = object.optJSONArray("announcements");

                        if (result == null) {
                            result = object.optJSONArray("content");
                        }
                    }

                    if (result != null) {
                        announcements = result;
                        displayAnnouncements();
                    } else {
                        Log.e("ANNOUNCEMENTS", "Unexpected GET response: " + response);
                        Toast.makeText(this, "Could not read announcement list", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                    Log.e("ANNOUNCEMENTS", "GET failed: " + code, error);

                    Toast.makeText(this,
                            "Could not load announcements: " + code,
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    //create announcement on backend
    private void createAnnouncement(String title, String content, AlertDialog dialog) {
        try {
            JSONObject body = new JSONObject();
            body.put("title", title);
            body.put("content", content);

            String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                    .getString("jwt", "");

            Log.d("ANNOUNCEMENTS", "JWT exists: " + !token.isEmpty());

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    announcementUrl,
                    body,
                    response -> {
                        Log.d("ANNOUNCEMENTS", "POST response: " + response);
                        Toast.makeText(this, "Announcement created!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadAnnouncements();
                    },
                    error -> {
                        int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                        Log.e("ANNOUNCEMENTS", "POST failed: " + code, error);
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            String errorBody = new String(
                                    error.networkResponse.data,
                                    java.nio.charset.StandardCharsets.UTF_8
                            );

                            Log.e("ANNOUNCEMENTS", "Backend error: " + errorBody);
                        }

                        Toast.makeText(this, "Could not create announcement: " + code, Toast.LENGTH_SHORT).show();
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    return getAuthHeaders();
                }
            };
            VolleySingleton.getInstance(this).addToRequestQueue(request);
        } catch (Exception e) {
            Log.e("ANNOUNCEMENTS", "Could not build announcement", e);
        }
    }

    //save announcements locally
    private void saveAnnouncements() {
        getSharedPreferences("TripMate", MODE_PRIVATE).edit().putString("announcements", announcements.toString()).apply();
    }

    //get authorization headers
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");
        headers.put("Authorization", "Bearer " + token);
        Log.d("ANNOUNCEMENTS", "Sending JWT header: " + !token.isEmpty());
        return headers;
    }

    //display all announcements
    private void displayAnnouncements() {
        announcementList.removeAllViews();

        if (announcements.length() == 0) {
            TextView emptyText = new TextView(this);
            emptyText.setText("Welcome to TripMate! Check here for future updates.");
            emptyText.setTextSize(15);
            emptyText.setTextColor(Color.DKGRAY);
            announcementList.addView(emptyText);
            return;
        }

        //show newest announcement first
        for (int i = announcements.length() - 1; i >= 0; i--) {

            //hide older announcements unless dropdown is expanded
            if (i < announcements.length() - 1 && !showOlderAnnouncements) {
                continue;
            }
            JSONObject announcement = announcements.optJSONObject(i);

            if (announcement == null) {
                continue;
            }

            final int index = i;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(10), dp(8), dp(10), dp(8));
            card.setBackground(roundedBackground(Color.rgb(235, 240, 235), 12));

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(6);

            TextView titleText = new TextView(this);
            titleText.setText(announcement.optString("title"));
            titleText.setTextSize(18);
            titleText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            titleText.setTextColor(green);

            TextView contentText = new TextView(this);
            contentText.setText(announcement.optString("content"));
            contentText.setTextSize(14);
            contentText.setTextColor(Color.DKGRAY);
            contentText.setPadding(0, dp(3), 0, dp(3));

            LinearLayout buttonRow = new LinearLayout(this);
            buttonRow.setOrientation(LinearLayout.HORIZONTAL);

            Button editButton = new Button(this);
            editButton.setText("EDIT");

            Button deleteButton = new Button(this);
            deleteButton.setText("DELETE");

            //customize edit/delete buttons on announcements
            editButton.setTextSize(11);
            deleteButton.setTextSize(11);

            editButton.setMinHeight(0);
            deleteButton.setMinHeight(0);

            editButton.setMinimumHeight(0);
            deleteButton.setMinimumHeight(0);

            editButton.setMinWidth(0);
            deleteButton.setMinWidth(0);

            editButton.setPadding(dp(8), 0, dp(8), 0);
            deleteButton.setPadding(dp(8), 0, dp(8), 0);

            buttonRow.addView(editButton, new LinearLayout.LayoutParams(dp(65), dp(34)));
            LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(dp(75), dp(34));deleteParams.leftMargin = dp(6);
            buttonRow.addView(deleteButton, deleteParams);

            card.addView(titleText);
            card.addView(contentText);
            card.addView(buttonRow);

            announcementList.addView(card, cardParams);

            editButton.setOnClickListener(v -> showAnnouncementDialog(index));

            deleteButton.setOnClickListener(v -> deleteAnnouncement(index));
        }

        //dropdown button for older announcements
        if (announcements.length() > 1) {
            TextView dropdownButton = new TextView(this);

            if (showOlderAnnouncements) {
                dropdownButton.setText("Hide older announcements ▲");
            } else {
                dropdownButton.setText("View older announcements ▼");
            }

            dropdownButton.setTextSize(14);
            dropdownButton.setTextColor(green);
            dropdownButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            dropdownButton.setGravity(Gravity.CENTER);
            dropdownButton.setPadding(dp(5), dp(6), dp(5), dp(2));
            dropdownButton.setClickable(true);

            dropdownButton.setOnClickListener(v -> {
                showOlderAnnouncements = !showOlderAnnouncements;
                displayAnnouncements();
            });
            announcementList.addView(dropdownButton);
        }
    }


    //popup for adding or editing an announcement
    private void showAnnouncementDialog(int index) {
        boolean editing = index >= 0;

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
            JSONObject existing = announcements.optJSONObject(index);

            if (existing != null) {
                titleInput.setText(existing.optString("title"));
                contentInput.setText(existing.optString("content"));
            }
        }

        dialogLayout.addView(titleInput);
        dialogLayout.addView(contentInput);

        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(editing ? "Edit Announcement" : "New Announcement").setView(dialogLayout).setPositiveButton("SAVE", null).setNegativeButton("CANCEL", null).create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                String title = titleInput.getText().toString().trim();
                String content = contentInput.getText().toString().trim();

                if (title.isEmpty() || content.isEmpty()) {
                    Toast.makeText(this, "Please enter a title and content", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (editing) {
                    updateAnnouncement(index, title, content);
                    dialog.dismiss();
                } else {
                    createAnnouncement(title, content, dialog);
                }
            });
        });

        dialog.show();
    }


    private void updateAnnouncement(int index, String title, String content) {
        try {
            JSONObject announcement = announcements.getJSONObject(index);
            long id = announcement.getLong("id");

            JSONObject body = new JSONObject();
            body.put("id", id);
            body.put("title", title);
            body.put("content", content);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.PUT,
                    announcementUrl,
                    body,
                    response -> {
                        Log.d("ANNOUNCEMENTS", "Announcement updated");
                        loadAnnouncements();
                    },
                    error -> {
                        Log.e("ANNOUNCEMENTS", "Update failed", error);
                        Toast.makeText(this, "Could not update announcement", Toast.LENGTH_SHORT).show();
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    return getAuthHeaders();
                }
            };

            VolleySingleton.getInstance(this).addToRequestQueue(request);

        } catch (JSONException e) {
            Log.e("ANNOUNCEMENTS", "Could not create update request", e);
        }
    }


    //delete an announcement
    private void deleteAnnouncement(int index) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Announcement")
                .setMessage("Are you sure you want to delete this announcement?")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    JSONObject announcement = announcements.optJSONObject(index);

                    if (announcement == null) {
                        return;
                    }

                    long id = announcement.optLong("id", -1);

                    if (id == -1) {
                        Toast.makeText(this, "Could not find announcement ID", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    JsonObjectRequest request = new JsonObjectRequest(
                            Request.Method.DELETE,
                            announcementUrl + "/" + id,
                            null,
                            response -> {
                                Toast.makeText(this, "Announcement deleted!", Toast.LENGTH_SHORT).show();
                                loadAnnouncements();
                            },
                            error -> {
                                int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;
                                Log.e("ANNOUNCEMENTS", "DELETE failed: " + code, error);
                                Toast.makeText(this, "Could not delete announcement: " + code, Toast.LENGTH_SHORT).show();
                            }
                    ) {
                        @Override
                        public Map<String, String> getHeaders() {
                            return getAuthHeaders();
                        }
                    };

                    VolleySingleton.getInstance(this).addToRequestQueue(request);
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

}
