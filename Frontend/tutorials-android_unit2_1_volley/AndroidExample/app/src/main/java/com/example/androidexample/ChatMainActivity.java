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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ChatMainActivity extends AppCompatActivity {

    private Button home_button;

    private Button search_button;

    private LinearLayout user_list;

    private ConstraintLayout background;

    private TextView title;

    private TextInputEditText new_user;

    //private String AccountURL = "http://coms-3090-044.class.las.iastate.edu:8080/account/";

   // private String serverURL = "ws://coms-3090-044.class.las.iastate.edu:8080/chat";

    private String token;
    private int myUserId = -1;

    private String baseURL = "http://coms-3090-044.class.las.iastate.edu:8080";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_chat_activity);

        //jwt stuff
        android.content.SharedPreferences prefs =
                getSharedPreferences("TripMate", MODE_PRIVATE);

        token = prefs.getString("jwt", null);
        String myUsername = prefs.getString("username", null);

        /* initialize UI elements */
        home_button = findViewById(R.id.main_chat_home);
        search_button = findViewById(R.id.search_user);
        user_list = findViewById(R.id.chat_user_list);
        background = findViewById(R.id.main_chat_background);
        title = findViewById(R.id.chat_title);
        new_user = findViewById(R.id.find_user_input);

        background.setBackgroundColor(Color.rgb(150, 170, 160));

        title.setTextSize(30);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        home_button.setTextColor(Color.WHITE);
        home_button.setBackgroundColor(Color.rgb(55, 90, 60));

        /* home button listener */
        home_button.setOnClickListener(view -> {
            // got to chat activity
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
        });

        /* search button listener */
        search_button.setOnClickListener(view -> {
            // got to chat activity
           // makeGetReq();
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
        });

    }

    
    //searches for user
    private void GetSearchUser(String query) {
        String url = AccountURL + "/users/search?query="
                + Uri.encode(query);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONArray users = json.getJSONArray("users");

                        for (int i = 0; i < users.length(); i++) {
                            JSONObject user = users.getJSONObject(i);

                            int userId = user.getInt("id");
                            String username = user.getString("username");

                            // Add a clickable row to your users layout.
                            addNewChat(userId, username);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("UserSearch", "Search failed", error)
        );

        Volley.newRequestQueue(this).add(request);
    }

    //helper method to add user to linear layout of past chats
    private void addNewChat(int userId, String username) {
        TextView userView = new TextView(this);

        userView.setText(username);
        userView.setTextSize(18);
        userView.setPadding(16, 20, 16, 20);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 4, 0, 4);

        userView.setLayoutParams(params);

        userView.setOnClickListener(v -> {
            openConversation(userId, username);
        });

        user_list.addView(userView);
    }

    //Gets all users historic conversations
    //CHANGE URL
    private void GetConversations() {
        String url = serverURL;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        JSONArray conversations =
                                response.getJSONArray("conversations");

                        user_list.removeAllViews();

                        for (int i = 0; i < conversations.length(); i++) {
                            JSONObject chat =
                                    conversations.getJSONObject(i);

                            int conversationId = chat.getInt("id");
                            int otherUserId = chat.getInt("otherUserId");
                            String username =
                                    chat.getString("otherUsername");
                            String lastMessage =
                                    chat.optString("lastMessage", "");

                            addPastChat(
                                    username,
                                    lastMessage,
                                    conversationId,
                                    otherUserId
                            );
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("Conversations", "GET failed", error)
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void addPastChat(
            String username,
            String lastMessage,
            int conversationId,
            int otherUserId) {

        // Create a vertical layout for this chat row
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(16, 16, 16, 16);

        // Display username
        TextView nameView = new TextView(this);
        nameView.setText(username);
        nameView.setTextSize(18);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);

        // Display last message
        TextView lastMessageView = new TextView(this);
        lastMessageView.setText(lastMessage);
        lastMessageView.setTextSize(14);

        row.addView(nameView);
        row.addView(lastMessageView);

        // Set row size and margins
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 4, 0, 4);
        row.setLayoutParams(params);

        // Open the selected conversation
        row.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ChatMainActivity.this,
                    ChatActivity.class
            );

            intent.putExtra("conversationId", conversationId);
            intent.putExtra("otherUserId", otherUserId);
            intent.putExtra("username", username);

            startActivity(intent);
        });

        // Add the row to your past chats LinearLayout
        user_list.addView(row);
        user_list.addView(row);
    }
    //When the user searches for a user to chat with
    //creates new conversstion
    //CHANGE URL
    // Creates or retrieves a conversation with the selected user
    private void openConversation(int userId, String username) {
        String url = serverURL;

        JSONObject requestBody = new JSONObject();

        try {
            requestBody.put("otherUserId", userId);
        } catch (JSONException e) {
            Log.e("Conversation", "Could not create request body", e);
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                requestBody,

                response -> {
                    try {
                        // Accept either response key, depending on your backend
                        int conversationId = response.optInt("conversationId", -1);

                        if (conversationId == -1) {
                            conversationId = response.optInt("id", -1);
                        }

                        if (conversationId == -1) {
                            Log.e("Conversation",
                                    "No conversation ID returned: " + response);
                            return;
                        }

                        // Add the conversation to the past chats list
                        addPastChat(
                                username,
                                "",
                                conversationId,
                                userId
                        );

                        // Open the conversation screen
                        Intent intent = new Intent(
                                ChatMainActivity.this,
                                ChatActivity.class
                        );

                        intent.putExtra("conversationId", conversationId);
                        intent.putExtra("otherUserId", userId);
                        intent.putExtra("username", username);

                        startActivity(intent);

                    } catch (Exception e) {
                        Log.e("Conversation",
                                "Error opening conversation", e);
                    }
                },

                error -> Log.e(
                        "Conversation",
                        "Failed to create or retrieve conversation",
                        error
                )
        );

        Volley.newRequestQueue(this).add(request);
    }

}