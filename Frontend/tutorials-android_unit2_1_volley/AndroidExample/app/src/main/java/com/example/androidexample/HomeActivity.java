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
import android.widget.ImageView;
import android.content.res.ColorStateList;

import android.widget.Toast;

import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.admin.AdminActivity;
import com.example.androidexample.admin.AnnouncementWebSocketManager;
import com.example.androidexample.auth.LoginActivity;
import com.example.androidexample.guide.GuideSettings;
import com.example.androidexample.guide.MapActivity;
import com.example.androidexample.settings.SettingsActivity;
import com.example.androidexample.trips.MyTrips;
import com.example.androidexample.trips.MyGroupsActivity;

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

    private String token;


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

        //jwt
        token = getSharedPreferences("TripMate", MODE_PRIVATE)
                .getString("jwt", "");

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


        LinearLayout announcementHeader = new LinearLayout(this);
        announcementHeader.setOrientation(LinearLayout.HORIZONTAL);
        announcementHeader.setGravity(Gravity.CENTER_VERTICAL);

        announcementHeader.addView(announcementsTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        //announcement list
        announcementList = new LinearLayout(this);
        announcementList.setOrientation(LinearLayout.VERTICAL);
        announcementList.setPadding(0, dp(8), 0, 0);

        announcementsLayout.addView(announcementHeader);
        announcementsLayout.addView(announcementList);

        //load saved announcements
        loadAnnouncements();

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
        ImageView createTrip = createNavIcon(R.drawable.ic_groups);
        ImageView myTrips = createNavIcon(R.drawable.ic_flight);
        ImageView chat = createNavIcon(R.drawable.ic_chat);
        //adding map to nav bar
        ImageView map = createNavIcon(R.drawable.ic_map);
        ImageView settings = createNavIcon(R.drawable.ic_settings);

        //make navigation sections equal width
        bottomBar.addView(createTrip, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(myTrips, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(chat, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(map, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(settings, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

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

        //open groups before creating a trip
        createTrip.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MyGroupsActivity.class);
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
            checkUserRole(token);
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


    //create navigation text - remove soon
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
    //create navigation icon
    private ImageView createNavIcon(int iconRes) {
        ImageView item = new ImageView(this);

        item.setImageResource(iconRes);
        item.setImageTintList(ColorStateList.valueOf(green));
        item.setScaleType(ImageView.ScaleType.CENTER_INSIDE);

        item.setPadding(dp(15), dp(10), dp(15), dp(10));
        item.setClickable(true);
        item.setFocusable(true);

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

            card.addView(titleText);
            card.addView(contentText);

            announcementList.addView(card, cardParams);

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

    private void checkUserRole(String token) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/account/my-role";

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);

                        // Temporary: inspect the backend's actual response
                        Log.d("USER ROLE", response);

                        Object data = json.get("data");

                        String role;

                        if (data instanceof String) {
                            role = (String) data;
                        } else if (data instanceof JSONObject) {
                            role = ((JSONObject) data).optString("role", "");
                        } else {
                            role = "";
                        }

                        Intent intent;

                        if (role.equalsIgnoreCase("GUIDE") || role.equalsIgnoreCase("ROLE_GUIDE")) {
                            intent = new Intent(HomeActivity.this, GuideSettings.class);
                        } else {
                            intent = new Intent(HomeActivity.this, SettingsActivity.class);
                        }

                        startActivity(intent);
                        finish();

                    } catch (JSONException e) {
                        Log.e("USER ROLE", "Could not read role", e);
                    }
                },

                error -> {
                    Log.e("USER ROLE", "Could not retrieve role: " + error);

                    // Don't grant admin access if role lookup fails
                    // Show an error instead of guessing the user's role
                    Toast.makeText(this, "Could not verify account role.", Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }


}
