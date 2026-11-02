package com.example.androidexample.trips;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.Request;
import android.util.Log;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.VolleySingleton;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;

import java.util.HashMap;
import java.util.Map;

import androidx.appcompat.app.AppCompatActivity;

public class GroupDetailsActivity extends AppCompatActivity {

    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);
    private final int orange = Color.rgb(255, 157, 27);

    private long groupId;
    private String groupName;

    private LinearLayout tripsList;
    private LinearLayout membersList;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private TextView createTitle(String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(green);
        title.setPadding(0, dp(10), 0, dp(12));
        return title;
    }

    private Button createButton(String text, int color) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(15);
        button.setTextColor(color == orange ? green : Color.WHITE);
        button.setBackground(roundedBackground(color, 12));
        return button;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        groupId = getIntent().getLongExtra("groupId", -1);
        groupName = getIntent().getStringExtra("groupName");

        if (groupId == -1) {
            finish();
            return;
        }

        if (groupName == null) {
            groupName = "Group Details";
        }

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(sage);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(20), dp(30), dp(20), dp(30));

        TextView title = new TextView(this);
        title.setText(groupName);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(25));

        mainLayout.addView(title);

        //trips section
        LinearLayout tripsCard = new LinearLayout(this);
        tripsCard.setOrientation(LinearLayout.VERTICAL);
        tripsCard.setPadding(dp(15), dp(15), dp(15), dp(15));
        tripsCard.setBackground(roundedBackground(cream, 16));

        tripsCard.addView(createTitle("Group Trips"));

        tripsList = new LinearLayout(this);
        tripsList.setOrientation(LinearLayout.VERTICAL);

        TextView tripsPlaceholder = new TextView(this);
        tripsPlaceholder.setText("Trip information will appear here.");
        tripsPlaceholder.setTextColor(Color.DKGRAY);
        tripsList.addView(tripsPlaceholder);

        tripsCard.addView(tripsList);

        Button createTripButton = createButton("CREATE TRIP", green);

        createTripButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    GroupDetailsActivity.this,
                    CreateTripActivity.class
            );
            intent.putExtra("groupId", groupId);
            startActivity(intent);
        });

        tripsCard.addView(createTripButton);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);
        cardParams.bottomMargin = dp(20);

        mainLayout.addView(tripsCard, cardParams);

        //members section
        LinearLayout membersCard = new LinearLayout(this);
        membersCard.setOrientation(LinearLayout.VERTICAL);
        membersCard.setPadding(dp(15), dp(15), dp(15), dp(15));
        membersCard.setBackground(roundedBackground(cream, 16));

        membersCard.addView(createTitle("Group Members"));

        membersList = new LinearLayout(this);
        membersList.setOrientation(LinearLayout.VERTICAL);

        TextView membersPlaceholder = new TextView(this);
        membersPlaceholder.setText("Group members will appear here.");
        membersPlaceholder.setTextColor(Color.DKGRAY);
        membersList.addView(membersPlaceholder);

        membersCard.addView(membersList);

//add member button
        Button addMemberButton = createButton("ADD MEMBER", green);

        addMemberButton.setOnClickListener(v -> {
            showAddMemberDialog();
        });

        membersCard.addView(addMemberButton);

        mainLayout.addView(membersCard, cardParams);

        //delete group button
        Button deleteButton = createButton("DELETE GROUP", Color.RED);

        deleteButton.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Delete Group")
                    .setMessage("Are you sure you want to delete this group?")
                    .setNegativeButton("CANCEL", null)
                    .setPositiveButton("DELETE", (dialog, which) -> {
                        deleteGroup();
                    })
                    .show();
        });

        mainLayout.addView(deleteButton);

        Button backButton = createButton("BACK", green);
        backButton.setOnClickListener(v -> finish());
        mainLayout.addView(backButton);

        scrollView.addView(mainLayout);
        setContentView(scrollView);
        testGroupEndpoints(); //********************
    }

    //delete the selected group
    private void deleteGroup() {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/group/" + groupId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,

                response -> {
                    Toast.makeText(this, "Group deleted!", Toast.LENGTH_SHORT).show();
                    finish();
                },

                error -> {
                    int code = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    Log.e("DELETE_GROUP", "Delete failed: " + code, error);

                    statusMessage("Could not delete group: " + code);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();

                String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                        .getString("jwt", "");

                headers.put("Authorization", "Bearer " + token);

                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    //display an error message
    private void statusMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void testGroupEndpoints() {

        String baseUrl = "http://coms-3090-044.class.las.iastate.edu:8080/group/" + groupId;

        String[] urls = {
                baseUrl,
                baseUrl + "/accounts"
        };

        for (String url : urls) {

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.GET,
                    url,
                    null,

                    response -> {
                        Log.d("GROUP_TEST", "URL: " + url);
                        Log.d("GROUP_TEST", "Response: " + response.toString());
                    },

                    error -> {
                        int code = error.networkResponse != null
                                ? error.networkResponse.statusCode : -1;

                        Log.e("GROUP_TEST", "URL: " + url + " failed: " + code);
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();

                    String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                            .getString("jwt", "");

                    headers.put("Authorization", "Bearer " + token);

                    return headers;
                }
            };

            VolleySingleton.getInstance(getApplicationContext())
                    .addToRequestQueue(request);
        }
    }

    //show popup for adding a member
    private void showAddMemberDialog() {

        EditText usernameInput = new EditText(this);
        usernameInput.setHint("Enter username");
        usernameInput.setSingleLine(true);

        LinearLayout container = new LinearLayout(this);
        container.setPadding(dp(20), dp(10), dp(20), 0);
        container.addView(usernameInput);

        new AlertDialog.Builder(this)
                .setTitle("Add Group Member")
                .setMessage("Enter the username of the traveler you want to add.")
                .setView(container)
                .setPositiveButton("ADD", (dialog, which) -> {
                    String username = usernameInput.getText().toString().trim();

                    if (username.isEmpty()) {
                        statusMessage("Please enter a username.");
                        return;
                    }

                    //backend request will go here
                    statusMessage("Adding members requires backend support.");
                })
                .setNegativeButton("CANCEL", null).show();
    }
}