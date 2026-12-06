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
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.widget.HorizontalScrollView;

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
    //featured trips
    private LinearLayout featuredTripsList;
    private TextView featuredStatus;
    private HorizontalScrollView featuredScroll;

    private final Handler carouselHandler = new Handler(Looper.getMainLooper());
    private boolean carouselRunning = false;
    private long pauseCarouselUntil = 0;

    private final String featuredUrl = "http://coms-3090-044.class.las.iastate.edu:8080/trip/all-featured";

    private String token;

    //slowly move the featured row while the homepage is visible
    private final Runnable carouselTask = new Runnable() {
        @Override
        public void run() {
            if (!carouselRunning || featuredScroll == null) {
                return;
            }

            if (System.currentTimeMillis() >= pauseCarouselUntil
                    && featuredTripsList.getChildCount() > 1) {

                int maxScroll = Math.max(0, featuredTripsList.getWidth() - featuredScroll.getWidth() + featuredScroll.getPaddingLeft() + featuredScroll.getPaddingRight());

                if (maxScroll > 0) {
                    if (featuredScroll.getScrollX() >= maxScroll) {
                        //pause at the end before returning to the beginning
                        featuredScroll.smoothScrollTo(0, 0);
                        pauseCarouselUntil = System.currentTimeMillis() + 1000;
                    } else {
                        featuredScroll.scrollBy(dp(1), 0);
                    }
                }
            }

            carouselHandler.postDelayed(this, 60);
        }
    };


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

        //featured trips section
        TextView featuredTitle = new TextView(this);
        featuredTitle.setText("Find your next adventure");
        featuredTitle.setTextSize(24);
        featuredTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        featuredTitle.setTextColor(Color.WHITE);
        featuredTitle.setPadding(0, dp(24), 0, dp(4));
        contentLayout.addView(featuredTitle);

        TextView featuredSubtitle = new TextView(this);
        featuredSubtitle.setText("Public trips picked by TripMate admins");
        featuredSubtitle.setTextSize(14);
        featuredSubtitle.setTextColor(cream);
        featuredSubtitle.setPadding(0, 0, 0, dp(12));
        contentLayout.addView(featuredSubtitle);

        featuredStatus = new TextView(this);
        featuredStatus.setText("Loading featured trips...");
        featuredStatus.setTextColor(cream);
        featuredStatus.setTextSize(14);
        contentLayout.addView(featuredStatus);

        featuredScroll = new HorizontalScrollView(this);
        featuredScroll.setHorizontalScrollBarEnabled(false);
        featuredScroll.setFillViewport(false);

        featuredTripsList = new LinearLayout(this);
        featuredTripsList.setOrientation(LinearLayout.HORIZONTAL);
        featuredTripsList.setPadding(0, dp(4), 0, dp(12));

        featuredScroll.addView(featuredTripsList);

        contentLayout.addView(featuredScroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        //let users swipe freely, then wait before automatically moving again
        featuredScroll.setOnTouchListener((view, event) -> {
            pauseCarouselUntil = System.currentTimeMillis() + 8000;
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                carouselHandler.removeCallbacks(carouselTask);
            } else if (event.getActionMasked() == MotionEvent.ACTION_UP || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                carouselHandler.removeCallbacks(carouselTask);
                if (carouselRunning) {
                    carouselHandler.postDelayed(carouselTask, 60);
                }
            }
            //false allows the scroll view to handle the swipe normally
            return false;
        });

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        //AI Chat Button
        TextView AIChatButton = new TextView(this);
        AIChatButton.setText("Questions? Ask Dug, our AI Chat Bot!");
        AIChatButton.setTextSize(16);
        AIChatButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        AIChatButton.setTextColor(Color.WHITE);
        AIChatButton.setGravity(Gravity.CENTER);
        AIChatButton.setPadding(dp(18), dp(16), dp(18), dp(16));
        AIChatButton.setBackground(roundedBackground(green, 18));

        LinearLayout.LayoutParams AIParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        AIParams.setMargins(0, dp(20), 0, dp(15));

        contentLayout.addView(AIChatButton, AIParams);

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

        // Open chatbot when clicked
        AIChatButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AIChat.class);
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

    //refresh featured trips whenever the user returns to the homepage
    @Override
    protected void onResume() {
        super.onResume();
        loadFeaturedTrips();
        carouselRunning = true;
        pauseCarouselUntil = System.currentTimeMillis() + 1000;
        carouselHandler.removeCallbacks(carouselTask);
        carouselHandler.postDelayed(carouselTask, 60);
    }

    @Override
    protected void onPause() {
        carouselRunning = false;
        carouselHandler.removeCallbacks(carouselTask);
        super.onPause();
    }

    //get the trips selected by admins
    private void loadFeaturedTrips() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                featuredUrl,
                null,

                response -> {
                    Log.d("FEATURED_RESPONSE", response.toString());
                    JSONArray trips = response.optJSONArray("data");

                    if (trips == null) {
                        featuredStatus.setVisibility(android.view.View.VISIBLE);
                        featuredStatus.setText("Could not read featured trips.");
                        Log.e("FEATURED_TRIPS", "Unexpected response: " + response);
                        return;
                    }

                    featuredTripsList.removeAllViews();
                    featuredScroll.scrollTo(0, 0);

                    for (int i = 0; i < trips.length(); i++) {
                        JSONObject trip = trips.optJSONObject(i);

                        if (trip != null) {
                            addFeaturedTripCard(trip);
                        }
                    }

                    boolean empty = featuredTripsList.getChildCount() == 0;

                    featuredStatus.setVisibility(empty ? android.view.View.VISIBLE : android.view.View.GONE);

                    featuredStatus.setText("No featured trips yet. Check back soon!");
                },

                error -> {
                    int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                    featuredStatus.setVisibility(android.view.View.VISIBLE);
                    featuredStatus.setText(code == -1 ? "Could not connect to load featured trips." : "Could not load featured trips: " + code);
                    Log.e("FEATURED_TRIPS", "GET failed: " + code, error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        //refresh from the server rather than showing an old cached selection
        request.setShouldCache(false);

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    //create one rounded trip card using its existing information
    private void addFeaturedTripCard(JSONObject trip) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setBackground(roundedBackground(cream, 20));

        //show most of one card and a little of the next on a phone
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int cardWidth = Math.min(dp(300), Math.max(dp(180), screenWidth - dp(76)));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(cardWidth, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMarginEnd(dp(12));

        TextView badge = new TextView(this);
        badge.setText("★ ADMIN PICK");
        badge.setTextSize(12);
        badge.setTextColor(green);
        badge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        badge.setPadding(0, 0, 0, dp(12));

        TextView name = new TextView(this);
        name.setText(tripText(trip, "tripName", "Unnamed trip"));
        name.setTextSize(23);
        name.setTextColor(green);
        name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        name.setMaxLines(2);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);

        TextView location = new TextView(this);
        location.setText(tripText(trip, "location", "Location not provided"));
        location.setTextSize(16);
        location.setTextColor(Color.DKGRAY);
        location.setPadding(0, dp(8), 0, dp(8));

        TextView dates = new TextView(this);
        String dateText = joinTripValues(trip.optJSONArray("dates"), " – ");
        dates.setText(dateText.isEmpty() ? "Dates to be announced" : dateText);
        dates.setTextSize(14);
        dates.setTextColor(green);

        TextView description = new TextView(this);
        description.setText(tripText(trip, "description", "Explore this featured adventure."));
        description.setTextSize(15);
        description.setTextColor(Color.DKGRAY);
        description.setPadding(0, dp(12), 0, dp(12));
        description.setMaxLines(3);
        description.setEllipsize(android.text.TextUtils.TruncateAt.END);

        card.addView(badge);
        card.addView(name);
        card.addView(location);
        card.addView(dates);
        card.addView(description);

        String activities = joinTripValues(trip.optJSONArray("activities"), " • ");

        if (!activities.isEmpty()) {
            TextView activityText = new TextView(this);
            activityText.setText(activities);
            activityText.setTextSize(13);
            activityText.setTextColor(green);
            activityText.setMaxLines(2);
            activityText.setEllipsize(android.text.TextUtils.TruncateAt.END);
            card.addView(activityText);
        }


//show full trip details when card is tapped

        card.setOnClickListener(v -> {
            String details =
                    "Location: " + tripText(trip, "location", "Not provided")
                            + "\n\nDates: "
                            + (dateText.isEmpty() ? "Not provided" : dateText)
                            + "\n\n"
                            + tripText(trip, "description", "No description provided.")
                            + (activities.isEmpty() ? "" : "\n\nActivities: " + activities);

            // Get invite code
            String inviteCode = tripText(trip, "inviteCode", "");

            if (!inviteCode.isEmpty()) {
                details += "\n\nGroup Invite Code: " + inviteCode;
            } else {
                details += "\n\nGroup Invite Code: Not available";
            }

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle(tripText(trip, "tripName", "Trip details"))
                    .setMessage(details)
                    .setPositiveButton("CLOSE", null)
                    .show();
        });



        card.setFocusable(true);
        featuredTripsList.addView(card, params);
    }

    //avoid displaying the word "null" for missing fields
    private String tripText(JSONObject trip, String key, String fallback) {
        if (trip.isNull(key)) {
            return fallback;
        }

        String value = trip.optString(key, "").trim();

        return value.isEmpty() || value.equalsIgnoreCase("null") ? fallback : value;
    }

    //format existing date and activity arrays
    private String joinTripValues(JSONArray values, String separator) {
        if (values == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < values.length(); i++) {
            if (values.isNull(i)) {
                continue;
            }

            String value = values.optString(i, "").trim();

            if (value.isEmpty()) {
                continue;
            }

            if (result.length() > 0) {
                result.append(separator);
            }

            result.append(value);
        }

        return result.toString();
    }


}
