package com.example.androidexample.trips;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.util.Log;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import android.widget.CheckBox;
import android.widget.PopupMenu;
import com.android.volley.VolleyError;
import java.nio.charset.StandardCharsets;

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
    private boolean isOwner;

    private LinearLayout tripsList;
    private LinearLayout membersList;
    private LinearLayout pollsList;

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
        isOwner = ownerId != -1 && currentUserId != -1 && ownerId == currentUserId;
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

        if (isOwner) {
            tripsCard.addView(createTripButton);
        }

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);
        cardParams.bottomMargin = dp(20);

        mainLayout.addView(tripsCard, cardParams);


        // Group polls section
        LinearLayout pollsCard = new LinearLayout(this);
        pollsCard.setOrientation(LinearLayout.VERTICAL);
        pollsCard.setPadding(dp(15), dp(15), dp(15), dp(15));
        pollsCard.setBackground(roundedBackground(cream, 16));

        // Header with small add button
        LinearLayout pollsHeader = new LinearLayout(this);
        pollsHeader.setOrientation(LinearLayout.HORIZONTAL);
        pollsHeader.setGravity(Gravity.CENTER_VERTICAL);

        TextView pollsTitle = createTitle("Group Polls");

        pollsHeader.addView(pollsTitle, new LinearLayout.LayoutParams(0, -2, 1));

        Button addPollButton = createButton("+ NEW", green);
        addPollButton.setTextSize(11);
        addPollButton.setMinWidth(0);
        addPollButton.setMinimumWidth(0);
        addPollButton.setMinHeight(0);
        addPollButton.setMinimumHeight(0);
        addPollButton.setPadding(dp(10), dp(4), dp(10), dp(4));

        pollsHeader.addView(addPollButton);

        pollsCard.addView(pollsHeader);

        // Container for polls
        pollsList = new LinearLayout(this);
        pollsList.setOrientation(LinearLayout.VERTICAL);

        TextView noPollsText = new TextView(this);
        noPollsText.setText("No polls yet. Create one to get started!");
        noPollsText.setTextSize(14);
        noPollsText.setTextColor(Color.DKGRAY);
        noPollsText.setPadding(0, dp(8), 0, dp(8));

        pollsList.addView(noPollsText);
        pollsCard.addView(pollsList);

        addPollButton.setOnClickListener(v -> showCreatePollDialog());

        LinearLayout.LayoutParams pollsParams = new LinearLayout.LayoutParams(-1, -2);
        pollsParams.bottomMargin = dp(20);

        mainLayout.addView(pollsCard, pollsParams);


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

        //groupChat button
        Button chatButton = createButton("CHAT WITH GROUP", green);
        mainLayout.addView(chatButton);

        chatButton.setOnClickListener(v -> {
            openGroupChat();
        });

        //edit group button
        if (isOwner) {
            Button editGroupButton = createButton("EDIT GROUP", green);
            editGroupButton.setOnClickListener(v -> showEditGroupDialog());
            mainLayout.addView(editGroupButton);
        }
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
    }


    @Override
    protected void onResume() {
        super.onResume();

        if (groupId != -1) {
            if (membersList != null) {
                loadGroupMembers();
            }

            if (tripsList != null) {
                loadGroupTrips();
            }

            if (pollsList != null) {
                loadGroupPolls();
            }
        }
    }

    // finds users of groups, and then creates chat using
    //helper method
    private void openGroupChat() {

        String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                .getString("jwt", "");

        if (token.isEmpty()) {
            statusMessage("Please log in again.");
            return;
        }

        String url = "http://coms-3090-044.class.las.iastate.edu:8080"
                + "/group/" + groupId + "/accounts";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    Log.d("GROUP_CHAT", "Members response: " + response);

                    JSONArray members = response.optJSONArray("data");

                    if (members == null) {
                        statusMessage("Could not retrieve group members.");
                        return;
                    }

                    // Collect usernames
                    for (int i = 0; i < members.length(); i++) {
                        JSONObject member = members.optJSONObject(i);

                        if (member != null) {
                            String username = member.optString("username", "");

                            Log.d("GROUP_CHAT", "Member: " + username);
                        }
                    }

                    // Open or create the chat for this TripMate group
                    createOrOpenGroupChat(token);
                },

                error -> {
                    int code = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    Log.e("GROUP_CHAT", "Could not retrieve members: " + code, error);
                    statusMessage("Could not retrieve group members.");
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    //creates group chat
    private void createOrOpenGroupChat(String token) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080"
                + "/chats/group/" + groupId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,

                response -> {
                    Log.d("GROUP_CHAT", "Chat response: " + response);

                    JSONObject chatData = response.optJSONObject("data");

                    if (chatData == null) {
                        chatData = response;
                    }

                    int conversationId = chatData.optInt("id", -1);

                    if (conversationId == -1) {
                        statusMessage("Could not retrieve chat ID.");
                        return;
                    }

                    long currentUserId = getSharedPreferences("TripMate", MODE_PRIVATE)
                            .getLong("userId", -1);

                    Intent intent = new Intent(
                            GroupDetailsActivity.this,
                            GroupChatActivity.class
                    );

                    intent.putExtra("conversationId", conversationId);
                    intent.putExtra("myUserId", (int) currentUserId);
                    intent.putExtra("token", token);

                    String username = getSharedPreferences("TripMate", MODE_PRIVATE)
                            .getString("username", "");

                    intent.putExtra("username", username);

                    startActivity(intent);
                },

                error -> {
                    int code = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    Log.e("GROUP_CHAT", "Chat request failed: " + code, error);
                    statusMessage("Could not open group chat.");
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    //delete the selected group - Jess added more error messages for debugging
    private void deleteGroup() {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/group/" + groupId;

        Log.d("DELETE_GROUP", "Deleting group ID: " + groupId);
        Log.d("DELETE_GROUP", "URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,

                response -> {
                    Log.d("DELETE_GROUP", "Delete response: " + response);

                    Toast.makeText(this, "Group deleted!", Toast.LENGTH_SHORT).show();
                    finish();
                },

                error -> {

                    int code = -1;
                    String responseBody = "No response body";

                    if (error.networkResponse != null) {
                        code = error.networkResponse.statusCode;

                        if (error.networkResponse.data != null) {
                            responseBody = new String(error.networkResponse.data);
                        }
                    }

                    Log.e("DELETE_GROUP", "Delete failed: " + code);
                    Log.e("DELETE_GROUP", "Server response: " + responseBody, error);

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


    //retrieve and display trips belonging to this group
    private void loadGroupTrips() {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/group/" + groupId + "/trips";

        tripsList.removeAllViews();

        TextView loadingText = new TextView(this);
        loadingText.setText("Loading group trips...");
        loadingText.setTextColor(Color.DKGRAY);
        tripsList.addView(loadingText);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    Log.d("GROUP_TRIPS", "Response: " + response);

                    tripsList.removeAllViews();

                    JSONArray trips = response.optJSONArray("data");

                    if (trips == null) {
                        showTripsMessage("Could not read group trips.");
                        return;
                    }

                    if (trips.length() == 0) {
                        showTripsMessage("No trips created yet.");
                        return;
                    }

                    for (int i = 0; i < trips.length(); i++) {

                        JSONObject trip = trips.optJSONObject(i);

                        if (trip == null) {
                            continue;
                        }

                        String tripName = trip.optString("tripName", "Unnamed Trip");
                        String location = trip.optString("location", "Not specified");
                        String description = trip.optString("description", "");
                        long tripId = trip.optLong("id", -1);
                        String maxPeople = trip.optString("maxPeople", "");
                        String isPrivate = trip.optString("isPrivate", "false");

                        JSONArray datesArray = trip.optJSONArray("dates");
                        String dates = "Dates not specified";

                        if (datesArray != null && datesArray.length() > 0) {
                            StringBuilder dateBuilder = new StringBuilder();

                            for (int j = 0; j < datesArray.length(); j++) {
                                if (j > 0) {
                                    dateBuilder.append(" - ");
                                }
                                dateBuilder.append(datesArray.optString(j));
                            }

                            dates = dateBuilder.toString();
                        }

                        LinearLayout tripCard = new LinearLayout(this);
                        tripCard.setOrientation(LinearLayout.VERTICAL);
                        tripCard.setPadding(dp(12), dp(12), dp(12), dp(12));
                        tripCard.setBackground(roundedBackground(
                                Color.rgb(230, 238, 232), 12));

                        TextView nameText = new TextView(this);
                        nameText.setText(tripName);
                        nameText.setTextSize(18);
                        nameText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                        nameText.setTextColor(green);

                        TextView locationText = new TextView(this);
                        locationText.setText("Location: " + location);
                        locationText.setTextSize(15);
                        locationText.setTextColor(Color.DKGRAY);

                        TextView datesText = new TextView(this);
                        datesText.setText("Dates: " + dates);
                        datesText.setTextSize(15);
                        datesText.setTextColor(Color.DKGRAY);

                        tripCard.addView(nameText);
                        tripCard.addView(locationText);
                        tripCard.addView(datesText);

                        if (!description.isEmpty() && !description.equalsIgnoreCase("null")) {

                            TextView descriptionText = new TextView(this);
                            descriptionText.setText(description);
                            descriptionText.setTextSize(14);
                            descriptionText.setTextColor(Color.DKGRAY);

                            tripCard.addView(descriptionText);
                        }

                        if (tripId != -1) {
                            // All group members can view the trip itinerary
                            //Jess - all group members can also view expense manager
                            Button itineraryButton = createButton("VIEW ITINERARY", green);
                            Button expenseButton = createButton("EXPENSE MANAGER", green);


                            itineraryButton.setOnClickListener(v -> {
                                Intent intent = new Intent(GroupDetailsActivity.this, TripItineraryActivity.class);

                                intent.putExtra("tripId", tripId);
                                intent.putExtra("tripName", tripName);
                                intent.putExtra("groupId", groupId);

                                startActivity(intent);
                            });

                            expenseButton.setOnClickListener(v -> {
                                Intent intent = new Intent(GroupDetailsActivity.this, ExpenseManager.class);

                                intent.putExtra("tripId", tripId);
                                intent.putExtra("tripName", tripName);
                                intent.putExtra("groupId", groupId);

                                startActivity(intent);
                            });


                            tripCard.addView(itineraryButton);
                            tripCard.addView(expenseButton);
                        }

                        // Only group owners can edit trips
                        if (isOwner && tripId != -1) {

                            Button expenseSettings = createButton("EXPENSE SETTINGS", green);
                            Button editTripButton = createButton("EDIT TRIP", green);

                            editTripButton.setOnClickListener(v -> {

                                JSONArray activitiesArray = trip.optJSONArray("activities");
                                StringBuilder activitiesText = new StringBuilder();

                                if (activitiesArray != null) {
                                    for (int j = 0; j < activitiesArray.length(); j++) {
                                        if (j > 0) {
                                            activitiesText.append(", ");
                                        }
                                        activitiesText.append(activitiesArray.optString(j));
                                    }
                                }

                                Intent intent = new Intent(
                                        GroupDetailsActivity.this,
                                        EditTripActivity.class
                                );

                                intent.putExtra("tripId", tripId);
                                intent.putExtra("tripName", tripName);
                                intent.putExtra("location", location);
                                intent.putExtra("maxPeople", maxPeople);
                                intent.putExtra("description", description);
                                intent.putExtra("isPrivate", isPrivate);
                                intent.putExtra("dates", datesText.getText().toString().replace("Dates: ", ""));
                                intent.putExtra("activities", activitiesText.toString());

                                startActivity(intent);
                            });

                            expenseSettings.setOnClickListener(v -> {
                                Intent intent = new Intent(GroupDetailsActivity.this, ExpenseManagerSettings.class);

                                intent.putExtra("tripId", tripId);
                                intent.putExtra("tripName", tripName);
                                intent.putExtra("groupId", groupId);

                                startActivity(intent);
                            });

                            tripCard.addView(expenseSettings);
                            tripCard.addView(editTripButton);
                        }

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                        params.bottomMargin = dp(10);

                        tripsList.addView(tripCard, params);
                    }
                },

                error -> {
                    int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                    Log.e("GROUP_TRIPS", "Failed: HTTP " + code, error);

                    tripsList.removeAllViews();
                    showTripsMessage("Could not load trips: HTTP " + code);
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }


    private void showTripsMessage(String message) {

        TextView messageText = new TextView(this);
        messageText.setText(message);
        messageText.setTextSize(14);
        messageText.setTextColor(Color.DKGRAY);

        tripsList.addView(messageText);
    }


    private void showEditGroupDialog() {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/group/" + groupId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    JSONObject group = response.optJSONObject("data");

                    if (group == null) {
                        statusMessage("Could not load group information.");
                        return;
                    }

                    EditText nameInput = new EditText(this);
                    nameInput.setSingleLine(true);
                    nameInput.setHint("Group Name");
                    nameInput.setText(group.optString("groupName", groupName));

                    CheckBox privateCheckBox = new CheckBox(this);
                    privateCheckBox.setText("Private Group");
                    privateCheckBox.setChecked(group.optBoolean("private", false));

                    LinearLayout layout = new LinearLayout(this);
                    layout.setOrientation(LinearLayout.VERTICAL);
                    layout.setPadding(dp(20), dp(10), dp(20), dp(10));

                    layout.addView(nameInput);
                    layout.addView(privateCheckBox);

                    AlertDialog dialog = new AlertDialog.Builder(this)
                            .setTitle("Edit Group")
                            .setView(layout)
                            .setPositiveButton("SAVE CHANGES", null)
                            .setNegativeButton("CANCEL", null)
                            .create();

                    dialog.setOnShowListener(v -> {
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {

                            String newName = nameInput.getText()
                                    .toString().trim();

                            if (newName.isEmpty()) {
                                nameInput.setError("Enter a group name");
                                return;
                            }

                            updateGroup(
                                    group,
                                    newName,
                                    privateCheckBox.isChecked()
                            );

                            dialog.dismiss();
                        });
                    });

                    dialog.show();
                },

                error -> {
                    Log.e("EDIT_GROUP", "Could not retrieve group", error);
                    statusMessage("Could not load group details.");
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    private void updateGroup(JSONObject group, String newName, boolean isPrivate) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/group/" + groupId;

        JSONObject body = new JSONObject();

        try {
            body.put("groupName", newName);
            body.put("private", isPrivate);

            //preserve existing values
            body.put("numOfMembers", group.optInt("numOfMembers", 0));
            body.put("maxMembers", group.optInt("maxMembers", 0));
            body.put("status", group.optString("status", "PLANNING"));

            if (!group.isNull("inviteCode") && group.has("inviteCode")) {
                body.put("inviteCode", group.optString("inviteCode"));
            }

        } catch (Exception e) {
            Log.e("EDIT_GROUP", "Could not build update request", e);
            statusMessage("Could not prepare group update.");
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                body,

                response -> {
                    Log.d("EDIT_GROUP", "Updated: " + response);

                    Toast.makeText(this, "Group updated successfully!", Toast.LENGTH_SHORT).show();

                    groupName = newName;

                    //reopen the page with refreshed group details
                    Intent intent = new Intent(this, MyGroupsActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                },

                error -> {
                    int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                    Log.e("EDIT_GROUP", "Update failed: HTTP " + code, error);

                    statusMessage("Could not update group: HTTP " + code);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    private Map<String, String> getGroupAuthHeaders() {
        Map<String, String> headers = new HashMap<>();

        String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");

        headers.put("Authorization", "Bearer " + token);

        return headers;
    }


    private void showCreatePollDialog() {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(10), dp(20), dp(10));

        EditText questionInput = new EditText(this);
        questionInput.setHint("Poll Question");
        form.addView(questionInput);

        EditText descriptionInput = new EditText(this);
        descriptionInput.setHint("Description (optional)");
        form.addView(descriptionInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Create Group Poll")
                .setView(form)
                .setPositiveButton("CREATE", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(button -> {

                        String question = questionInput.getText().toString().trim();
                        String description = descriptionInput.getText().toString().trim();

                        if (question.isEmpty()) {
                            questionInput.setError("Enter a poll question");
                            return;
                        }

                        createPoll(question, description, dialog);
                    });
        });

        dialog.show();
    }


    private void createPoll(String question, String description,
                            AlertDialog dialog) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/poll/group/" + groupId;

        JSONObject body = new JSONObject();

        try {
            body.put("question", question);
            body.put("description", description);
        } catch (Exception e) {
            Toast.makeText(this, "Error creating poll", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                body,

                response -> {
                    Toast.makeText(this, "Poll created!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadGroupPolls();

                    long pollId = response.optLong("data", -1);

                    if (pollId != -1) {
                        showAddPollOptionDialog(pollId);
                    } else {
                        statusMessage("Poll created, but could not find its ID.");
                    }
                },

                error -> {
                    Toast.makeText(this,
                            "Failed to create poll",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers = new java.util.HashMap<>();
                String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");

                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void showAddPollOptionDialog(long pollId) {

        EditText optionInput = new EditText(this);
        optionInput.setHint("Enter an option");
        optionInput.setSingleLine(true);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(10), dp(20), dp(10));
        layout.addView(optionInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Poll Option")
                .setView(layout)
                .setPositiveButton("ADD", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(button -> {

                        String option = optionInput.getText().toString().trim();

                        if (option.isEmpty()) {
                            optionInput.setError("Enter an option");
                            return;
                        }

                        addPollOption(pollId, option, dialog);
                    });
        });

        dialog.show();
    }



    private void addPollOption(long pollId, String option, AlertDialog dialog) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080"
                + "/poll/" + pollId + "/options?optionText="
                + android.net.Uri.encode(option);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,

                response -> {
                    Toast.makeText(this, "Option added!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();

                    loadGroupPolls();

                    new AlertDialog.Builder(this)
                            .setTitle("Add Another Option?")
                            .setMessage("Would you like to add another answer to this poll?")
                            .setPositiveButton("YES", (d, which) ->
                                    showAddPollOptionDialog(pollId))
                            .setNegativeButton("NO", null)
                            .show();
                },

                error -> {
                    int code = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    Log.e("POLL_OPTION", "Failed: HTTP " + code, error);
                    statusMessage("Could not add option: HTTP " + code);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    private void loadGroupPolls() {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080"
                + "/poll/group/" + groupId;

        pollsList.removeAllViews();

        TextView loadingText = new TextView(this);
        loadingText.setText("Loading polls...");
        loadingText.setTextColor(Color.DKGRAY);
        pollsList.addView(loadingText);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    Log.d("GROUP_POLLS", "Response: " + response);

                    pollsList.removeAllViews();

                    JSONArray polls = response.optJSONArray("data");

                    if (polls == null) {
                        showPollsMessage("Could not read group polls.");
                        return;
                    }

                    if (polls.length() == 0) {
                        showPollsMessage("No polls yet. Create one to get started!");
                        return;
                    }

                    for (int i = 0; i < polls.length(); i++) {

                        JSONObject poll = polls.optJSONObject(i);

                        if (poll == null) {
                            continue;
                        }

                        long pollId = poll.optLong("id", -1);
                        String question = poll.optString("question", "Untitled Poll");
                        String description = poll.optString("description", "");

                        // Poll card
                        LinearLayout pollCard = new LinearLayout(this);
                        pollCard.setOrientation(LinearLayout.VERTICAL);
                        pollCard.setPadding(dp(12), dp(12), dp(12), dp(12));
                        pollCard.setBackground(
                                roundedBackground(Color.rgb(230, 238, 232), 12)
                        );

                        // Poll question
                        TextView questionText = new TextView(this);
                        questionText.setText(question);
                        questionText.setTextSize(18);
                        questionText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                        questionText.setTextColor(green);

                        LinearLayout pollHeader = new LinearLayout(this);
                        pollHeader.setOrientation(LinearLayout.HORIZONTAL);
                        pollHeader.setGravity(Gravity.CENTER_VERTICAL);
                        pollHeader.addView(questionText, new LinearLayout.LayoutParams(0, -2, 1));

                        TextView menuButton = new TextView(this);
                        menuButton.setText("⋮");
                        menuButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                        menuButton.setTextSize(26);
                        menuButton.setTextColor(green);
                        menuButton.setPadding(dp(10), 0, dp(4), 0);

                        menuButton.setOnClickListener(v -> showPollMenu(v, pollId, poll.optString("question", ""), poll.optString("description", "")));
                        pollHeader.addView(menuButton);
                        pollCard.addView(pollHeader);

                        // Poll description
                        if (!description.isEmpty() && !description.equalsIgnoreCase("null")) {

                            TextView descriptionText = new TextView(this);
                            descriptionText.setText(description);
                            descriptionText.setTextColor(Color.DKGRAY);
                            descriptionText.setPadding(0, dp(4), 0, dp(8));

                            pollCard.addView(descriptionText);
                        }

                        if (pollId != -1) {

                            // Load answer choices for this poll
                            LinearLayout optionsList = new LinearLayout(this);
                            optionsList.setOrientation(LinearLayout.VERTICAL);

                            pollCard.addView(optionsList);

                            loadPollOptions(pollId, optionsList);

                            // Add another answer choice
                            TextView optionButton = new TextView(this);
                            optionButton.setText("+ Add option");
                            optionButton.setTextSize(14);
                            optionButton.setTextColor(green);
                            optionButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                            optionButton.setPadding(dp(4), dp(12), dp(4), dp(12));
                            optionButton.setOnClickListener(v ->
                                    showAddPollOptionDialog(pollId));

                            pollCard.addView(optionButton);

                        }

                        // Add poll card to screen
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);

                        params.bottomMargin = dp(10);

                        pollsList.addView(pollCard, params);
                    }
                },

                error -> {
                    int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                    Log.e("GROUP_POLLS", "Failed: HTTP " + code, error);

                    pollsList.removeAllViews();
                    showPollsMessage("Could not load polls: HTTP " + code);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    private void showPollsMessage(String message) {

        TextView messageText = new TextView(this);
        messageText.setText(message);
        messageText.setTextSize(14);
        messageText.setTextColor(Color.DKGRAY);

        pollsList.addView(messageText);
    }


    private void voteOnPoll(long optionId) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/poll/options/" + optionId + "/vote";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,

                response -> {
                    Toast.makeText(this, "Vote submitted!", Toast.LENGTH_SHORT).show();
                    loadGroupPolls();
                },

                error -> {
                    int code = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                    Log.e("POLL_VOTE", "Failed: HTTP " + code, error);
                    statusMessage("Could not submit vote: HTTP " + code);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    private void removeVote(long pollId) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/poll/" + pollId + "/vote";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,

                response -> {
                    statusMessage("Vote removed!");
                    loadGroupPolls();
                },

                error -> {
                    statusMessage("Could not remove vote.");
                    Log.e("POLL_VOTES", "Could not remove vote", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    private void loadPollOptions(long pollId, LinearLayout optionsList) {
        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/poll/" + pollId + "/options";

        optionsList.removeAllViews();

        TextView loadingText = new TextView(this);
        loadingText.setText("Loading options...");
        loadingText.setTextColor(Color.DKGRAY);
        optionsList.addView(loadingText);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    JSONArray options = response.optJSONArray("data");

                    optionsList.removeAllViews();

                    if (options == null || options.length() == 0) {
                        TextView emptyText = new TextView(this);
                        emptyText.setText("No options yet.");
                        emptyText.setTextColor(Color.DKGRAY);
                        optionsList.addView(emptyText);
                        return;
                    }

                    // Keep track of the user's selected option
                    long[] selectedOptionId = {-1};
                    int[] completedRequests = {0};

                    for (int i = 0; i < options.length(); i++) {

                        JSONObject option = options.optJSONObject(i);

                        long optionId = option != null ? option.optLong("id", -1) : -1;

                        if (optionId == -1) {
                            completedRequests[0]++;

                            if (completedRequests[0] == options.length()) {
                                displayPollOptions(options, optionsList, selectedOptionId[0], pollId);                            }

                            continue;
                        }

                        checkOptionVotes(optionId, (hasVoted, voteCount) -> {

                            try {
                                option.put("voteCount", voteCount);
                            } catch (Exception e) {
                                Log.e("POLL_VOTES", "Could not store vote count", e);
                            }

                            if (hasVoted) {
                                selectedOptionId[0] = optionId;
                            }

                            completedRequests[0]++;

                            // Wait until all options have been checked
                            if (completedRequests[0] == options.length()) {
                                displayPollOptions(options, optionsList, selectedOptionId[0], pollId);
                            }
                        });
                    }
                },

                error -> {
                    optionsList.removeAllViews();

                    TextView errorText = new TextView(this);
                    errorText.setText("Could not load poll options.");
                    errorText.setTextColor(Color.DKGRAY);
                    optionsList.addView(errorText);

                    Log.e("POLL_OPTIONS", "Could not load options", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        request.setShouldCache(false);

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    private void displayPollOptions(JSONArray options, LinearLayout optionsList, long selectedOptionId, long pollId) {
        optionsList.removeAllViews();
        boolean hasVoted = selectedOptionId != -1;
        long totalVotes = 0;
        for (int i = 0; i < options.length(); i++) {
            JSONObject option = options.optJSONObject(i);

            if (option != null) {
                long count = option.optLong("voteCount", -1);

                if (count < 0) {
                    totalVotes = -1;
                    break;
                }

                totalVotes += count;
            }
        }

        for (int i = 0; i < options.length(); i++) {
            JSONObject option = options.optJSONObject(i);
            if (option == null) {
                continue;
            }
            long optionId = option.optLong("id", -1);
            String optionName = option.optString("optionText", "Unknown Option");
            long voteCount = option.optLong("voteCount", 1);

            String buttonText = optionName;

            // Only show results if the current user voted
            if (hasVoted && voteCount >= 0) {
                buttonText += " - " + voteCount + (voteCount == 1 ? " vote" : " votes");

                if (totalVotes > 0) {
                    int percentage = (int) Math.round(voteCount * 100.0 / totalVotes);
                    buttonText += " (" + percentage + "%)";
                }
            }


            boolean isSelected = hasVoted && optionId == selectedOptionId;

            if (isSelected) {
                buttonText = "✓ " + buttonText;
            }


            Button voteButton = createButton(buttonText, isSelected ? Color.rgb(185, 210, 190) : green);

            if (isSelected) {
                voteButton.setTextColor(green);
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);

            params.bottomMargin = dp(6);

            if (optionId != -1) {
                voteButton.setOnClickListener(v -> voteOnPoll(optionId));
            } else {
                voteButton.setEnabled(false);
            }

            LinearLayout optionRow = new LinearLayout(this);
            optionRow.setOrientation(LinearLayout.HORIZONTAL);
            optionRow.setGravity(Gravity.CENTER_VERTICAL);

            optionRow.addView(voteButton, new LinearLayout.LayoutParams(0, -2, 1));

            TextView optionMenuButton = new TextView(this);
            optionMenuButton.setText("⋮");
            optionMenuButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            optionMenuButton.setTextSize(18);
            optionMenuButton.setTextColor(green);
            optionMenuButton.setPadding(dp(8), dp(8), dp(4), dp(8));

            if (optionId != -1) {
                optionMenuButton.setOnClickListener(v ->
                        showOptionMenu(v, optionId, optionName));

                optionRow.addView(optionMenuButton);
            }

            optionsList.addView(optionRow, params);
        }

        if (!hasVoted) {
            TextView message = new TextView(this);
            message.setText("Vote to reveal results.");
            message.setTextSize(12);
            message.setTextColor(Color.DKGRAY);
            message.setGravity(Gravity.CENTER);
            message.setPadding(0, dp(4), 0, dp(4));

            optionsList.addView(message);
        }

        else {
            TextView removeVoteButton = new TextView(this);
            removeVoteButton.setText("Remove vote");
            removeVoteButton.setTextSize(13);
            removeVoteButton.setTextColor(green);
            removeVoteButton.setGravity(Gravity.END);
            removeVoteButton.setPadding(0, dp(6), 0, dp(6));
            removeVoteButton.setOnClickListener(v -> removeVote(pollId));
            optionsList.addView(removeVoteButton);
        }

    }

    private void checkOptionVotes(long optionId, java.util.function.BiConsumer<Boolean, Integer> callback) {        long currentUserId = getSharedPreferences("TripMate", MODE_PRIVATE).getLong("userId", -1);
        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/poll/options/" + optionId + "/votes";
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,


                response -> {
                    JSONArray votes = response.optJSONArray("data");

                    boolean hasVoted = false;
                    int voteCount = 0;

                    if (votes != null) {

                        voteCount = votes.length();

                        for (int i = 0; i < votes.length(); i++) {

                            JSONObject vote = votes.optJSONObject(i);

                            if (vote != null && currentUserId != -1 &&
                                    vote.optLong("voterId", -1) == currentUserId) {

                                hasVoted = true;
                            }
                        }
                    }

                    callback.accept(hasVoted, voteCount);
                },

                error -> {
                    Log.e("POLL_VOTES", "Could not retrieve votes", error);
                    callback.accept(false, -1);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        request.setShouldCache(false);

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    private void showPollMenu(View anchor, long pollId, String question, String description) {

        PopupMenu menu = new PopupMenu(this, anchor);

        menu.getMenu().add("Edit poll");
        menu.getMenu().add("Delete poll");

        menu.setOnMenuItemClickListener(item -> {

            if (item.getTitle().equals("Edit poll")) {
                showEditPollDialog(pollId, question, description);
                return true;
            }

            if (item.getTitle().equals("Delete poll")) {
                new AlertDialog.Builder(this)
                        .setTitle("Delete poll?")
                        .setMessage("This will permanently delete the poll, its options, and all votes.")
                        .setPositiveButton("Delete", (dialog, which) ->
                                deletePoll(pollId))
                        .setNegativeButton("Cancel", null)
                        .show();

                return true;
            }
            return false;
        });

        menu.show();
    }

    private void showOptionMenu(View anchor, long optionId, String optionName) {

        PopupMenu menu = new PopupMenu(this, anchor);

        menu.getMenu().add("Edit option");
        menu.getMenu().add("Delete option");

        menu.setOnMenuItemClickListener(item -> {

            if (item.getTitle().equals("Edit option")) {
                showEditOptionDialog(optionId, optionName);
                return true;
            }


            if (item.getTitle().equals("Delete option")) {

                new AlertDialog.Builder(this)
                        .setTitle("Delete option?")
                        .setMessage("Are you sure you want to delete " + optionName + "?")
                        .setPositiveButton("Delete", (dialog, which) ->
                                deletePollOption(optionId))
                        .setNegativeButton("Cancel", null)
                        .show();

                return true;
            }

            return false;
        });

        menu.show();
    }


    private void deletePoll(long pollId) {
        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/poll/" + pollId;
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,

                response -> {
                    statusMessage("Poll deleted!");
                    loadGroupPolls();
                },

                error -> {
                    statusMessage("Could not delete poll.");
                    Log.e("POLL_DELETE", "Could not delete poll", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    private void deletePollOption(long optionId) {
        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/poll/options/" + optionId;
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,

                response -> {
                    statusMessage("Option deleted!");
                    loadGroupPolls();
                },

                error -> {
                    statusMessage("Could not delete option.");
                    Log.e("OPTION_DELETE", "Could not delete option", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

    private void showEditPollDialog(long pollId, String question, String description) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(10), dp(20), dp(10));

        EditText questionInput = new EditText(this);
        questionInput.setHint("Poll question");
        questionInput.setText(question);

        EditText descriptionInput = new EditText(this);
        descriptionInput.setHint("Description (optional)");
        descriptionInput.setText(description);

        layout.addView(questionInput);
        layout.addView(descriptionInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit poll")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String newQuestion = questionInput.getText()
                            .toString().trim();

                    String newDescription = descriptionInput.getText()
                            .toString().trim();

                    if (newQuestion.isEmpty()) {
                        questionInput.setError("Question is required");
                        return;
                    }

                    updatePoll(pollId, newQuestion, newDescription, dialog);
                });
    }

    private void showEditOptionDialog(long optionId, String optionName) {
        EditText optionInput = new EditText(this);
        optionInput.setHint("Option text");
        optionInput.setText(optionName);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(10), dp(20), dp(10));
        layout.addView(optionInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit option")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String newOptionText = optionInput.getText()
                            .toString().trim();

                    if (newOptionText.isEmpty()) {
                        optionInput.setError("Option is required");
                        return;
                    }

                    updatePollOption(optionId, newOptionText, dialog);
                });
    }


    private void updatePollOption(long optionId, String newOptionText, AlertDialog dialog) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/poll/options/" + optionId + "?newOptionText=" + android.net.Uri.encode(newOptionText);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                null,

                response -> {
                    dialog.dismiss();
                    statusMessage("Option updated!");
                    loadGroupPolls();
                },

                error -> {
                    statusMessage("Could not update option.");
                    Log.e("OPTION_UPDATE", "Could not update option", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }



    private void updatePoll(long pollId, String question, String description, AlertDialog dialog) {
        String url = "http://coms-3090-044.class.las.iastate.edu:8080" + "/poll/" + pollId;
        JSONObject body = new JSONObject();

        try {
            body.put("question", question);
            body.put("description", description);
        } catch (Exception e) {
            statusMessage("Could not create request.");
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                body,

                response -> {
                    dialog.dismiss();
                    statusMessage("Poll updated!");
                    loadGroupPolls();
                },

                error -> {
                    statusMessage("Could not update poll.");
                    Log.e("POLL_UPDATE", "Could not update poll", error);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getGroupAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }

}