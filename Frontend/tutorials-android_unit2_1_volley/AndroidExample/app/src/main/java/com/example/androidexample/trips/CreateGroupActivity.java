
package com.example.androidexample.trips;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.security.SecureRandom;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Activity that allows users to create a new TripMate group.
 * Users can enter a group name, set the maximum number of members,
 * and choose whether the group is private.
 * Sends group information to the backend using a POST request.
 *
 * @author Brooklyn Traczyk
 */
public class CreateGroupActivity extends AppCompatActivity {

    private EditText groupNameInput;
    private EditText maxMembersInput;
    private CheckBox privateCheckBox;
    private EditText inviteCodeInput;
    private TextView statusText;
    private Button createButton;

    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int background = Color.rgb(150, 170, 160);
    private final int cream = Color.rgb(255, 247, 235);
    private final int orange = Color.rgb(255, 157, 27);

    private static final String CODE_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final SecureRandom random = new SecureRandom();

    private static final String GROUP_URL = "http://coms-3090-044.class.las.iastate.edu:8080/group";

    /**
     * Creates a rounded background for UI elements.
     *
     * @param color the background color
     * @param radius the corner radius
     * @return a GradientDrawable with the specified color and radius
     */
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    /**
     * Applies consistent styling to an input field.
     * Sets the text color, background, padding, and margins.
     *
     * @param input the EditText field to style
     */
    private void styleInput(EditText input) {
        input.setTextColor(green);
        input.setHintTextColor(Color.rgb(105, 115, 105));
        input.setBackground(roundedBackground(cream, 20));
        input.setPadding(25, 20, 25, 20);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        params.setMargins(0, 0, 0, 20);
        input.setLayoutParams(params);
    }

    /**
     * Initializes the Create Group screen and its UI components.
     * Creates input fields for group name, maximum members, and privacy.
     * Sets up buttons for creating a group or canceling the operation.
     * Validates user input before sending a group creation request.
     *
     * @param savedInstanceState the previously saved activity state, or null if the activity is newly created
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //scroll view
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(background);

        //main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(40, 50, 40, 50);

        //title
        TextView title = new TextView(this);
        title.setText("Create Group");
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(green);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);

        //group name
        groupNameInput = new EditText(this);
        groupNameInput.setHint("Group Name");
        groupNameInput.setTextSize(18);
        groupNameInput.setSingleLine(true);
        styleInput(groupNameInput);

        //maximum members
        maxMembersInput = new EditText(this);
        maxMembersInput.setHint("Maximum Members");
        maxMembersInput.setTextSize(18);
        maxMembersInput.setSingleLine(true);
        maxMembersInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        styleInput(maxMembersInput);

        //invite code
        inviteCodeInput = new EditText(this);
        inviteCodeInput.setHint("Invite Code");
        inviteCodeInput.setTextSize(18);
        inviteCodeInput.setSingleLine(true);
        styleInput(inviteCodeInput);
        //generate invite code button
        Button generateCodeButton = new Button(this);
        generateCodeButton.setText("GENERATE CODE");
        generateCodeButton.setTextSize(15);
        generateCodeButton.setTextColor(cream);
        generateCodeButton.setBackground(roundedBackground(green, 20));
        generateCodeButton.setBackgroundTintList(null);
        generateCodeButton.setOnClickListener(v -> {
            String code = generateInviteCode();
            inviteCodeInput.setText(code);
        });

        //private group checkbox
        privateCheckBox = new CheckBox(this);
        privateCheckBox.setText("Private Group");
        privateCheckBox.setTextSize(18);
        privateCheckBox.setTextColor(green);
        privateCheckBox.setButtonTintList(ColorStateList.valueOf(green));
        privateCheckBox.setPadding(0, 5, 0, 20);

        //invite code information
        TextView inviteCodeInfo = new TextView(this);
        inviteCodeInfo.setText("A group invite code will be generated when the group is created.");
        inviteCodeInfo.setTextSize(14);
        inviteCodeInfo.setTextColor(green);
        inviteCodeInfo.setPadding(0, 0, 0, 25);

        //create group button
        createButton = new Button(this);
        createButton.setText("CREATE GROUP");
        createButton.setTextSize(18);
        createButton.setTextColor(green);
        createButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        createButton.setBackground(roundedBackground(orange, 50));
        createButton.setBackgroundTintList(null);

        //cancel button
        Button cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);
        cancelButton.setTextColor(Color.WHITE);
        cancelButton.setBackground(roundedBackground(green, 50));
        cancelButton.setBackgroundTintList(null);

        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cancelParams.setMargins(0, 40, 0, 0);

        //status text
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setTextColor(green);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 25, 0, 0);

        //add everything
        mainLayout.addView(title);
        mainLayout.addView(groupNameInput);
        mainLayout.addView(maxMembersInput);
        mainLayout.addView(inviteCodeInput);
        mainLayout.addView(generateCodeButton);
        mainLayout.addView(privateCheckBox);
        mainLayout.addView(createButton);
        mainLayout.addView(cancelButton, cancelParams);
        mainLayout.addView(statusText);

        scrollView.addView(mainLayout);
        setContentView(scrollView);

        //create group
        createButton.setOnClickListener(v -> {

            String groupName = groupNameInput.getText().toString().trim();
            String maxText = maxMembersInput.getText().toString().trim();

            if (groupName.isEmpty()) {
                statusText.setText("Enter a group name.");
                return;
            }

            if (maxText.isEmpty()) {
                statusText.setText("Enter the maximum number of members.");
                return;
            }
            int maxMembers;

            String inviteCode = inviteCodeInput.getText().toString().trim();
            if (inviteCode.isEmpty()) {
                statusText.setText("Enter an invite code.");
                return;
            }

            try {
                maxMembers = Integer.parseInt(maxText);
            } catch (NumberFormatException e) {
                statusText.setText("Enter a valid number.");
                return;
            }

            if (maxMembers < 1) {
                statusText.setText("Maximum members must be at least 1.");
                return;
            }

            makeCreateGroupReq(groupName, maxMembers);
        });

        //cancel
        cancelButton.setOnClickListener(v -> finish());
    }

    /**
     * Sends a POST request to the backend to create a new group.
     * Includes the group name, maximum members, privacy setting,
     * and the user's JWT token for authentication.
     * Handles successful creation and displays error messages if needed.
     *
     * @param groupName the name of the group being created
     * @param maxMembers the maximum number of members allowed in the group
     */
    private void makeCreateGroupReq(String groupName, int maxMembers) {

        String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                .getString("jwt", "");

        if (token.isEmpty()) {
            statusText.setText("Please log in again.");
            return;
        }

        try {
            JSONObject body = new JSONObject();

            body.put("groupName", groupName);
            body.put("numOfMembers", 1);
            body.put("maxMembers", maxMembers);
            body.put("status", "PLANNING");
            body.put("private", privateCheckBox.isChecked());
            body.put("inviteCode", inviteCodeInput.getText().toString().trim());

            Log.d("CREATE_GROUP", "Request body: " + body.toString());

            createButton.setEnabled(false);
            statusText.setText("Creating group...");

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    GROUP_URL,
                    body,
//response body changed to create chat
                    response -> {
                        Log.d("CREATE_GROUP", "POST response: " + response);

                        long groupId = response.optLong("data", -1);

                        if (groupId == -1) {
                            statusText.setText("Group created, but could not find its ID.");
                            Log.e("CREATE_GROUP", "Could not find group ID: " + response);
                            return;
                        }

                        statusText.setText("Group created! Setting up chat...");

                        createGroupChat(groupId, token);
                    },

                    error -> {
                        createButton.setEnabled(true);

                        if (error.networkResponse != null) {
                            int code = error.networkResponse.statusCode;
                            statusText.setText("Create group failed: " + code);
                            Log.e("CREATE_GROUP", "POST failed: " + code);
                        }
                        else {
                            statusText.setText("Could not connect to server.");
                            Log.e("CREATE_GROUP", "Network error", error);
                        }
                    }
            ) {
                /**
                 * Creates the HTTP headers for the group creation request.
                 * Includes the JWT token to authenticate the current user.
                 * @return a map containing the Authorization header
                 */
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer " + token);
                    return headers;
                }
            };

            VolleySingleton.getInstance(getApplicationContext())
                    .addToRequestQueue(request);

        } catch (JSONException e) {
            createButton.setEnabled(true);
            statusText.setText("Could not create group request.");
        }
    }

    //Jess: adding group groupchats
    private void createGroupChat(long groupId, String token) {

        String chatURL = "http://coms-3090-044.class.las.iastate.edu:8080/chats/group/"
                + groupId;

        JsonObjectRequest chatRequest = new JsonObjectRequest(
                Request.Method.POST,
                chatURL,
                null,

                response -> {
                    Log.d("CREATE_GROUP_CHAT", "Chat created: " + response);

                    JSONObject chatData = response.optJSONObject("data");

                    if (chatData == null) {
                        statusText.setText("Could not retrieve chat information.");
                        Log.e("GROUP_CHAT", "Missing data object: " + response);
                        return;
                    }

                    int conversationId = chatData.optInt("id", -1);

                    if (conversationId == -1) {
                        statusText.setText("Could not retrieve chat ID.");
                        Log.e("GROUP_CHAT", "Missing chat ID: " + response);
                        return;
                    }

                    if (conversationId == -1) {
                        statusText.setText("Chat created, but could not retrieve chat ID.");
                        return;
                    }

                    Log.d("CREATE_GROUP_CHAT", "Conversation ID: " + conversationId);

                    statusText.setText("Group and chat created!");

                    finish();
                },

                error -> {
                    statusText.setText("Group created, but chat setup failed.");

                    if (error.networkResponse != null) {
                        Log.e("CREATE_GROUP_CHAT",
                                "Chat creation failed: "
                                        + error.networkResponse.statusCode);
                    } else {
                        Log.e("CREATE_GROUP_CHAT", "Network error", error);
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(chatRequest);
    }

    //generate a random 8-character invite code
    private String generateInviteCode() {

        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 8; i++) {
            int index = random.nextInt(CODE_CHARACTERS.length());
            code.append(CODE_CHARACTERS.charAt(index));
        }

        return code.toString();
    }
}
