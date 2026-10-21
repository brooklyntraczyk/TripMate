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

    private String AccountURL = "http://coms-3090-044.class.las.iastate.edu:8080/account/";

    private String serverURL = "ws://10.0.2.2:8080/chat/1/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_chat_activity);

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
                            addUserRow(userId, username);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("UserSearch", "Search failed", error)
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void addUserRow(int userId, String username) {
        Button user = new Button();

    }

    //Gets all users historic conversations
    //CHANGE URL
    private void GetConversations() {
        String url = AccountURL + "/conversations";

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

    private void addPastChat(String username, String lastMessage, int conversationId, int otherUserId) {
    }

    //When the user searches for a user to chat with
    //creates new conversstion
    //CHANGE URL
    private void openConversation(int userId, String username) {
        String url = AccountURL + "/conversations";

        JSONObject body = new JSONObject();

        try {
            body.put("otherUserId", userId);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                body,
                response -> {
                    try {
                        int conversationId = response.getInt("id");

                        Intent intent = new Intent(
                                ChatMainActivity.this,
                                ChatActivity.class
                        );

                        intent.putExtra("conversationId", conversationId);
                        intent.putExtra("otherUserId", userId);
                        intent.putExtra("username", username);

                        startActivity(intent);

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("CreateConversation",
                        "POST failed", error)
        );

        Volley.newRequestQueue(this).add(request);
    }

}