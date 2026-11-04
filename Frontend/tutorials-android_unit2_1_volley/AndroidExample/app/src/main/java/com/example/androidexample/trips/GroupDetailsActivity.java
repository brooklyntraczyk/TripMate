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
import org.json.JSONArray;
import org.json.JSONObject;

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
        String inviteCode = getIntent().getStringExtra("inviteCode");

        long ownerId = getIntent().getLongExtra("ownerId", -1);

        long currentUserId = getSharedPreferences("TripMate", MODE_PRIVATE).getLong("userId", -1);
        boolean isOwner = ownerId != -1 && currentUserId != -1 && ownerId == currentUserId;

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
        //display group invite code
        TextView inviteCodeText = new TextView(this);
        inviteCodeText.setText(inviteCode != null && !inviteCode.trim().isEmpty() && !inviteCode.equalsIgnoreCase("null") ? "Invite Code: " + inviteCode : "Invite code unavailable");
        inviteCodeText.setTextSize(18);
        inviteCodeText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        inviteCodeText.setTextColor(cream);
        inviteCodeText.setGravity(Gravity.CENTER);
        inviteCodeText.setPadding(0, 0, 0, dp(20));

        mainLayout.addView(inviteCodeText);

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

        if (isOwner) {
            Button removeMemberButton = createButton("REMOVE MEMBER", green);

            removeMemberButton.setOnClickListener(v -> {
                showRemoveMemberDialog();
            });

            membersCard.addView(removeMemberButton);
        }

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

        if (isOwner) {
            mainLayout.addView(deleteButton);
        }
        Button backButton = createButton("BACK", green);
        backButton.setOnClickListener(v -> finish());
        mainLayout.addView(backButton);

        scrollView.addView(mainLayout);
        setContentView(scrollView);
        loadGroupMembers();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (membersList != null && groupId != -1) {
            loadGroupMembers();
        }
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


    //show popup for removing a member
    private void showRemoveMemberDialog() {

        EditText usernameInput = new EditText(this);
        usernameInput.setHint("Enter member username");
        usernameInput.setSingleLine(true);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(10), dp(20), dp(10));
        container.addView(usernameInput);

        new AlertDialog.Builder(this)
                .setTitle("Remove Group Member")
                .setMessage("Enter the username of the member you want to remove.")
                .setView(container)
                .setPositiveButton("REMOVE", (dialog, which) -> {

                    String username = usernameInput.getText()
                            .toString().trim();

                    if (username.isEmpty()) {
                        statusMessage("Please enter a username.");
                        return;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("Confirm Removal")
                            .setMessage("Remove " + username + " from this group?")
                            .setPositiveButton("REMOVE",
                                    (d, w) -> removeGroupMember(username))
                            .setNegativeButton("CANCEL", null)
                            .show();
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    //PATCH remove member from group
    private void removeGroupMember(String username) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080"
                + "/group/" + groupId + "/remove/"
                + android.net.Uri.encode(username);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PATCH,
                url,
                null,

                response -> {
                    Toast.makeText(this, username + " removed from group!", Toast.LENGTH_SHORT).show();

                    loadGroupMembers();
                },

                error -> {
                    int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                    Log.e("REMOVE_MEMBER", "Failed: HTTP " + code, error);

                    if (code == 403) {
                        statusMessage("Only the group owner can remove members.");
                    } else if (code == 404) {
                        statusMessage("Group or member not found.");
                    } else {
                        statusMessage("Could not remove member: HTTP " + code);
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    //retrieve and display the members of this group
    private void loadGroupMembers() {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/group/" + groupId + "/accounts";

        membersList.removeAllViews();

        TextView loadingText = new TextView(this);
        loadingText.setText("Loading group members...");
        loadingText.setTextColor(Color.DKGRAY);
        membersList.addView(loadingText);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    Log.d("GROUP_MEMBERS", "Response: " + response);

                    membersList.removeAllViews();

                    JSONArray members = response.optJSONArray("data");

                    if (members == null) {
                        showMembersMessage("Could not read group members.");
                        return;
                    }

                    if (members.length() == 0) {
                        showMembersMessage("No members found.");
                        return;
                    }

                    for (int i = 0; i < members.length(); i++) {

                        JSONObject member = members.optJSONObject(i);

                        if (member == null) {
                            continue;
                        }

                        String username = member.optString("username", "Unknown User");

                        TextView memberText = new TextView(this);
                        memberText.setText("• " + username);
                        memberText.setTextSize(16);
                        memberText.setTextColor(green);
                        memberText.setPadding(0, dp(8), 0, dp(8));

                        membersList.addView(memberText);
                    }
                },

                error -> {
                    int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                    Log.e("GROUP_MEMBERS", "Failed: HTTP " + code, error);

                    membersList.removeAllViews();
                    showMembersMessage("Could not load members: HTTP " + code);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();

                String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");

                headers.put("Authorization", "Bearer " + token);

                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    //display a message inside the group members section
    private void showMembersMessage(String message) {

        TextView messageText = new TextView(this);
        messageText.setText(message);
        messageText.setTextSize(14);
        messageText.setTextColor(Color.DKGRAY);

        membersList.addView(messageText);
    }
}