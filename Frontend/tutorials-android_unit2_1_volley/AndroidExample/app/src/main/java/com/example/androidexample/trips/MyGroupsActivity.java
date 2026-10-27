
package com.example.androidexample.trips;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MyGroupsActivity extends AppCompatActivity {

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);

    private final String groupsUrl = "http://coms-3090-044.class.las.iastate.edu:8080/group/my-groups";

    private LinearLayout groupsList;
    private TextView statusText;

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

    //styled button
    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(14);
        button.setTextColor(cream);
        button.setBackground(roundedBackground(green, 12));
        return button;
    }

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

        //title
        TextView title = new TextView(this);
        title.setText("My Groups");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        //subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("Select a group to plan a trip.");
        subtitle.setTextSize(16);
        subtitle.setTextColor(cream);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(8), 0, dp(20));

        //create group button
        Button createGroupButton = createButton("CREATE GROUP");

        createGroupButton.setOnClickListener(v -> {
            Intent intent = new Intent(MyGroupsActivity.this, CreateGroupActivity.class);
            startActivity(intent);
        });

        //section title
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText("Your Groups");
        sectionTitle.setTextSize(21);
        sectionTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        sectionTitle.setTextColor(Color.WHITE);
        sectionTitle.setPadding(0, dp(20), 0, dp(10));

        //status message
        statusText = new TextView(this);
        statusText.setText("Loading groups...");
        statusText.setTextSize(15);
        statusText.setTextColor(cream);

        //group list
        groupsList = new LinearLayout(this);
        groupsList.setOrientation(LinearLayout.VERTICAL);

        //back button
        Button backButton = createButton("BACK");

        backButton.setOnClickListener(v -> finish());

        contentLayout.addView(title);
        contentLayout.addView(subtitle);
        contentLayout.addView(createGroupButton);
        contentLayout.addView(sectionTitle);
        contentLayout.addView(statusText);
        contentLayout.addView(groupsList);

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        mainLayout.addView(backButton);
        setContentView(mainLayout);
    }

    @Override
    protected void onResume() {
        super.onResume();
        //refresh when returning from another page
        loadGroups();
        testGetGroup(); //********************test debug
    }

    //get saved JWT
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");
        headers.put("Authorization", "Bearer " + token);

        return headers;
    }

    //load groups from backend
    private void loadGroups() {

        statusText.setText("Loading groups...");

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                groupsUrl,
                null,

                response -> {
                    Log.d("MY_GROUPS", "GET response: " + response);

                    Object data = response.opt("data");
                    JSONArray groups = null;

                    if (data instanceof JSONArray) {
                        groups = (JSONArray) data;
                    }
                    else if (data instanceof JSONObject) {
                        JSONObject object = (JSONObject) data;

                        groups = object.optJSONArray("groups");

                        if (groups == null) {
                            groups = object.optJSONArray("content");
                        }
                    }

                    if (groups != null) {
                        displayGroups(groups);
                    } else {
                        statusText.setText("Could not read groups from server.");
                        Log.e("MY_GROUPS", "Unexpected response: " + response);
                    }
                },

                error -> {
                    int code = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    Log.e("MY_GROUPS", "GET failed: " + code, error);

                    statusText.setText("Could not load groups: " + code);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    //display group cards
    private void displayGroups(JSONArray groups) {

        groupsList.removeAllViews();

        if (groups.length() == 0) {
            statusText.setText("You are not in any groups yet.");
            return;
        }

        statusText.setText("");

        for (int i = 0; i < groups.length(); i++) {

            JSONObject group = groups.optJSONObject(i);

            if (group == null) {
                continue;
            }
            Log.d("GROUP_DEBUG", "Group data: " + group.toString());
            Log.d("GROUP_DEBUG", "Current user ID: " + getSharedPreferences("TripMate", MODE_PRIVATE).getLong("userId", -1));

            long groupId = group.optLong("id", group.optLong("groupId", -1));

            String groupName = group.optString("groupName", "Unnamed Group");

            int numOfMembers = group.optInt("numOfMembers", 0);
            int maxMembers = group.optInt("maxMembers", 0);

            boolean isPrivate = group.optBoolean("private", false);

            //group card
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(15), dp(12), dp(15), dp(12));
            card.setBackground(roundedBackground(cream, 16));

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);

            cardParams.bottomMargin = dp(12);

            TextView nameText = new TextView(this);
            nameText.setText(groupName);
            nameText.setTextSize(20);
            nameText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            nameText.setTextColor(green);

            TextView detailsText = new TextView(this);
            detailsText.setText("Members: " + numOfMembers + "/" + maxMembers + "\nPrivacy: " + (isPrivate ? "Private" : "Public"));
            detailsText.setTextSize(14);
            detailsText.setTextColor(Color.DKGRAY);
            detailsText.setPadding(0, dp(8), 0, dp(10));

            card.addView(nameText);
            card.addView(detailsText);

            long currentUserId = getSharedPreferences("TripMate", MODE_PRIVATE).getLong("userId", -1);

            long plannerId = group.optLong("plannerId", -1);

            boolean isLeader = currentUserId != -1 && currentUserId == plannerId;

            Button createTripButton = createButton("CREATE TRIP");
            createTripButton.setEnabled(isLeader);

            createTripButton.setOnClickListener(v -> {
                Intent intent = new Intent(MyGroupsActivity.this, CreateTripActivity.class);
                intent.putExtra("groupId", groupId);
                startActivity(intent);
            });

            card.addView(createTripButton);

            TextView permissionText = new TextView(this);
            permissionText.setText(isLeader ? "You are the group leader." : "Only the group leader can create trips.");            permissionText.setTextSize(12);
            permissionText.setTextColor(Color.DKGRAY);
            card.addView(permissionText);

            groupsList.addView(card, cardParams);
        }
    }
    private void testGetGroup() {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/group/3";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    Log.d("GROUP_BY_ID", "Response: " + response);
                },

                error -> {
                    int code = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    Log.e("GROUP_BY_ID", "GET failed: " + code, error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}
