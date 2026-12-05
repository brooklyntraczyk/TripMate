package com.example.androidexample;

import static android.view.View.TEXT_ALIGNMENT_CENTER;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;
import com.example.androidexample.admin.AdminActivity;
import android.graphics.drawable.GradientDrawable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Allows users to search for past chats, create new chats, and
 * search for users to create new chats with
 * @author Jessica Kabat
 */
public class ChatMainActivity extends AppCompatActivity {

    private Button home_button;

    private Button search_button;

    private LinearLayout user_list;

    private ConstraintLayout background;

    private TextView title;

    private TextInputEditText new_user;

    private String token;
    private int myUserId = -1;

    private String myUsername;
    private String baseURL = "http://coms-3090-044.class.las.iastate.edu:8080";

    /**
     * Creates screen and initializes UI elements
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_chat_activity);

        //jwt stuff
        android.content.SharedPreferences prefs =
                getSharedPreferences("TripMate", MODE_PRIVATE);

        token = prefs.getString("jwt", null);
        myUsername = prefs.getString("username", null);

        /* initialize UI elements */
        home_button = findViewById(R.id.main_chat_home);
        search_button = findViewById(R.id.search_user);
        user_list = findViewById(R.id.chat_user_list);
        background = findViewById(R.id.main_chat_background);
        title = findViewById(R.id.chat_title);
        new_user = findViewById(R.id.find_user_input);

        background.setBackgroundColor(Color.rgb(150, 170, 160));

        title.setTextSize(30);
        title.setTextColor(Color.rgb(255, 247, 235));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        home_button.setTextColor(Color.WHITE);
        home_button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(55, 95, 79)));
        /* home button listener */
        home_button.setOnClickListener(view -> {
            boolean fromAdmin = getIntent().getBooleanExtra("fromAdmin", false);

            Intent intent;

            if (fromAdmin) {
                intent = new Intent(this, AdminActivity.class);
            } else {
                intent = new Intent(this, HomeActivity.class);
            }

            startActivity(intent);
            finish();
        });

        /* search button listener */
        search_button.setOnClickListener(view -> {
            String username = new_user.getText().toString().trim();

            if (username.isEmpty()) {
                new_user.setError("Enter a username");
                return;
            }

            if (token == null || token.isEmpty()) {
                new_user.setError("Please log in again");
                return;
            }

            if (myUserId == -1) {
                new_user.setError("Account is still loading");
                return;
            }

            if (username.equalsIgnoreCase(myUsername)) {
                new_user.setError("You cannot chat with yourself");
                return;
            }
            Log.d("CHAT_SEARCH", "Opening conversation with: " + username);
            openConversation(username);
        });

        if (token == null || token.isEmpty()) {
            Log.e("ChatMain", "No saved JWT. Please log in.");
            return;
        }

        getMyAccount();
    }

    /**
     * Adds JWT to authenticated REST requests
     * @return headers
     */
    // Adds the JWT to authenticated REST requests.
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    /**
     * finds the user's account using jwt
     */
    private void getMyAccount() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                baseURL + "/account",
                null,
                response -> {
                    try {
                        Log.d("MyAccount", response.toString());

                        JSONObject account = response;

                        if (response.has("data")
                                && response.optJSONObject("data") != null) {
                            account = response.getJSONObject("data");
                        }

                        myUserId = account.optInt("id", -1);

                        if (myUserId == -1) {
                            Log.e("MyAccount",
                                    "Account ID not found in response");
                            return;
                        }

                        // Load past chats after the account ID is known.
                        getConversations();

                        //check if admin selected a user to chat with - This if statement was added by Brook
                        String selectedUsername = getIntent().getStringExtra("chatUsername");
                        if (selectedUsername != null && !selectedUsername.isEmpty()) {
                            //prevent opening the same chat again
                            getIntent().removeExtra("chatUsername");
                            //start or open conversation with selected user
                            openConversation(selectedUsername);
                        }

                    } catch (JSONException e) {
                        Log.e("MyAccount", "Could not parse account", e);
                    }
                },
                error -> Log.e("MyAccount",
                        "Account request failed", error)
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }


    /**
     * Gets all of the user's historic direct conversations.
     */
    private void getConversations() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                baseURL + "/chats",
                null,
                response -> {
                    try {
                        Log.d("Chats", response.toString());

                        JSONArray chats = response.optJSONArray("data");

                        if (chats == null) {
                            Log.e("Chats", "Could not find chat array");
                            return;
                        }

                        user_list.removeAllViews();

                        for (int i = 0; i < chats.length(); i++) {
                            JSONObject chat = chats.getJSONObject(i);

                            // Only display direct messages
                            String type = chat.optString("type", "");

                            if (!type.equals("DIRECT")) {
                                continue;
                            }

                            int chatId = chat.optInt("id", -1);

                            // Get the participants
                            JSONArray participants =
                                    chat.optJSONArray("participants");

                            if (participants == null) {
                                continue;
                            }

                            String username = "";

                            // Find the other participant
                            for (int j = 0; j < participants.length(); j++) {
                                String participant =
                                        participants.optString(j);

                                if (!participant.equalsIgnoreCase(myUsername)) {
                                    username = participant;
                                    break;
                                }
                            }

                            if (chatId == -1 || username.isEmpty()) {
                                Log.w("Chats", "Skipping invalid chat: " + chat);
                                continue;
                            }

                            // Add clickable conversation card
                            addPastChat(username, "Tap to open conversation",
                                    chatId, -1);
                        }

                        if (user_list.getChildCount() == 0) {
                            TextView emptyMessage = new TextView(this);
                            emptyMessage.setText("No previous conversations yet.");
                            emptyMessage.setTextSize(16);
                            emptyMessage.setTextColor(Color.WHITE);
                            emptyMessage.setGravity(Gravity.CENTER);
                            emptyMessage.setPadding(dp(15), dp(20), dp(15), dp(20));

                            user_list.addView(emptyMessage);
                        }

                    } catch (JSONException e) {
                        Log.e("Chats", "Could not parse chats", e);
                    }
                },
                error -> Log.e("Chats", "GET /chats failed", error)
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    /**
     * starts a chat with an already existing conversation
     * @param username - of another user
     */
    private void openConversation(String username) {
        Log.d("CHAT_SEARCH", "openConversation called");

        String url = baseURL + "/chats/direct";

        JSONObject body = new JSONObject();

        try {
            body.put("username", username);
        } catch (JSONException e) {
            Log.e("Conversation", "Could not create request", e);
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                body,
                response -> {
                    Log.d("Conversation", response.toString());

                    // The chat information is inside "data".
                    JSONObject data = response.optJSONObject("data");

                    if (data == null) {
                        Log.e("Conversation", "Chat data missing from response");
                        return;
                    }

                    int chatId = data.optInt("id", -1);

                    if (chatId == -1) {
                        Log.e("Conversation", "Chat ID missing from response");
                        return;
                    }

                    // The response gives usernames, not numeric user IDs.
                    int otherUserId = -1;
                    String returnedUsername = username;

                    // Add the conversation to the list after success.
                    addPastChat(returnedUsername, "", chatId, otherUserId);

                    // Open the chat screen.
                    Intent intent = new Intent(
                            ChatMainActivity.this, ChatActivity.class);

                    intent.putExtra("conversationId", chatId);
                    intent.putExtra("myUserId", myUserId);
                    intent.putExtra("otherUserId", otherUserId);
                    intent.putExtra("username", returnedUsername);
                    intent.putExtra("token", token);
                    intent.putExtra("fromAdmin", getIntent().getBooleanExtra("fromAdmin", false));

                    startActivity(intent);
                },
                error -> {
                    if (error.networkResponse != null) {
                        int statusCode = error.networkResponse.statusCode;
                        String responseBody = "";

                        if (error.networkResponse.data != null) {
                            responseBody = new String(
                                    error.networkResponse.data,
                                    java.nio.charset.StandardCharsets.UTF_8
                            );
                        }

                        Log.e("Conversation", "Status: " + statusCode);
                        Log.e("Conversation", "Response: " + responseBody);
                    } else {
                        Log.e("Conversation", "Network error", error);
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    /**
     * displays existing chats
     * @param username
     * @param lastMessage
     * @param chatId
     * @param otherUserId
     */
    private void addPastChat(
            String username,
            String lastMessage,
            int chatId,
            int otherUserId) {

        // Prevent duplicate rows for the same chat.
        for (int i = 0; i < user_list.getChildCount(); i++) {
            android.view.View child = user_list.getChildAt(i);
            Object existingId = child.getTag();

            if (existingId != null
                    && existingId.toString().equals(String.valueOf(chatId))) {
                return;
            }
        }

        //replaced by brook to improve UI
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(18), dp(14), dp(18), dp(14));
        row.setTag(chatId);
        //rounded cream card
        row.setBackground(roundedBackground(Color.rgb(255, 247, 235), 18));

        TextView nameView = new TextView(this);
        nameView.setText(username);
        nameView.setTextSize(18);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);
        nameView.setTextColor(Color.rgb(55, 95, 79));

        TextView lastMessageView = new TextView(this);
        lastMessageView.setText(lastMessage);
        lastMessageView.setTextSize(14);
        lastMessageView.setTextColor(Color.DKGRAY); //brook
        lastMessageView.setPadding(0, dp(5), 0, 0); //brook

        row.addView(nameView);
        row.addView(lastMessageView);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        params.setMargins(0, 4, 0, 4);
        row.setLayoutParams(params);

        row.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ChatMainActivity.this, ChatActivity.class);

            intent.putExtra("conversationId", chatId);
            intent.putExtra("myUserId", myUserId);
            intent.putExtra("otherUserId", otherUserId);
            intent.putExtra("username", username);
            intent.putExtra("token", token);
            intent.putExtra("fromAdmin", getIntent().getBooleanExtra("fromAdmin", false));

            startActivity(intent);
        });

        user_list.addView(row);
    }

    /**
     * refreshes past chats when returning from a conversation
     */
    @Override
    protected void onResume() {
        super.onResume();

        // Refresh past chats when returning from a conversation.
        if (token != null && myUserId != -1) {
            getConversations();
        }
    }

    //added by brook to help the UI
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }
}