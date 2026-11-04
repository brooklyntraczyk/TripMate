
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
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import java.util.Locale;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Activity that displays the groups a user belongs to in TripMate.
 * Allows users to create new groups and view existing groups.
 * Group leaders can create trips for groups they own.
 *
 * @author Brooklyn Traczyk
 */
public class MyGroupsActivity extends AppCompatActivity {

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);

    private final String groupsUrl = "http://coms-3090-044.class.las.iastate.edu:8080/group/my-groups";

    private LinearLayout groupsList;
    private TextView statusText;

    /**
     * Converts density-independent pixels into screen pixels.
     * @param value the measurement in dp
     * @return the converted measurement in pixels
     */
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    /**
     * Creates a rounded background for UI elements.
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
        button.setTextSize(14);
        button.setTextColor(cream);
        button.setBackground(roundedBackground(green, 12));
        return button;
    }

    /**
     * Initializes the My Groups screen and its UI components.
     * Creates the group list, navigation buttons, and page layout.
     * Allows users to open the Create Group screen.
     *
     * @param savedInstanceState the previously saved activity state,
     *                           or null if the activity is newly created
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
        //join group button
        Button joinGroupButton = createButton("JOIN GROUP");

        joinGroupButton.setOnClickListener(v -> {
            showJoinGroupDialog();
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
        LinearLayout.LayoutParams joinParams = new LinearLayout.LayoutParams(-1, -2);
        joinParams.topMargin = dp(10);

        contentLayout.addView(joinGroupButton, joinParams);
        contentLayout.addView(sectionTitle);
        contentLayout.addView(statusText);
        contentLayout.addView(groupsList);

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        mainLayout.addView(backButton);
        setContentView(mainLayout);
    }

    /**
     * Refreshes the user's groups whenever the activity resumes.
     * Ensures newly created groups appear when returning to this screen.
     */
    @Override
    protected void onResume() {
        super.onResume();
        //refresh when returning from another page
        loadGroups();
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
     * Sends a GET request to the backend to retrieve the user's groups.
     * Uses JWT authentication and processes the returned JSON response.
     * Displays the groups or an error message if the request fails.
     */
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
            /**
             * Provides the authorization headers for the group retrieval request.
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
     * Displays the user's groups as individual cards on the screen.
     * Shows group names, member counts, and privacy settings.
     * Checks group ownership to determine whether the user can create trips.
     *
     * @param groups the JSON array containing the user's group information
     */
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

            //open group details when the card is clicked
            card.setOnClickListener(v -> {
                Intent intent = new Intent(MyGroupsActivity.this, GroupDetailsActivity.class);
                intent.putExtra("groupId", groupId);
                intent.putExtra("groupName", groupName);
                startActivity(intent);
            });

            groupsList.addView(card, cardParams);
        }
    }

    //show popup for joining a group
    private void showJoinGroupDialog() {

        EditText codeInput = new EditText(this);
        codeInput.setHint("Enter invite code");
        codeInput.setSingleLine(true);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(10), dp(20), 0);
        container.addView(codeInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Join a Group")
                .setMessage("Enter the invite code shared by the group owner.")
                .setView(container)
                .setPositiveButton("JOIN", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {

                String inviteCode = codeInput.getText()
                        .toString()
                        .trim()
                        .toUpperCase(Locale.ROOT);

                if (inviteCode.isEmpty()) {
                    codeInput.setError("Enter an invite code");
                    return;
                }

                //send invite code to backend
                joinGroupByCode(inviteCode, dialog);
            });
        });

        dialog.show();
    }

    //join a group using an invite code
    private void joinGroupByCode(String inviteCode, AlertDialog dialog) {

        //temporary endpoint until backend confirms final URL
        String URL = "http://coms-3090-044.class.las.iastate.edu:8080/group/join-by-code";

        try {
            JSONObject body = new JSONObject();
            body.put("inviteCode", inviteCode);

            JsonObjectRequest joinRequest = new JsonObjectRequest(
                    Request.Method.PATCH,
                    URL,
                    body,

                    response -> {
                        Toast.makeText(MyGroupsActivity.this, "Successfully joined group!", Toast.LENGTH_SHORT).show();

                        //close popup
                        dialog.dismiss();

                        //refresh groups
                        loadGroups();
                    },

                    error -> {
                        int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                        Log.e("JOIN_GROUP", "Failed: " + code, error);

                        if (code == 400) {
                            Toast.makeText(this, "Invalid invite code or unable to join group.", Toast.LENGTH_LONG).show();

                        } else if (code == 404) {
                            Toast.makeText(this, "Group not found or endpoint not ready.", Toast.LENGTH_LONG).show();

                        } else if (code == 409) {
                            Toast.makeText(this, "You may already be in this group or it is full.", Toast.LENGTH_LONG).show();

                        } else {
                            Toast.makeText(this, "Could not join group: " + code, Toast.LENGTH_LONG).show();
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    return getAuthHeaders();
                }
            };

            VolleySingleton.getInstance(getApplicationContext())
                    .addToRequestQueue(joinRequest);

        } catch (Exception e) {
            Log.e("JOIN_GROUP", "Could not create request", e);
            Toast.makeText(this, "Could not create join request.", Toast.LENGTH_SHORT).show();
        }
    }
}
