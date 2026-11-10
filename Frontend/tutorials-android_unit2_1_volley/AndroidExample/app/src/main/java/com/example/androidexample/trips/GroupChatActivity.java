package com.example.androidexample.trips;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;
import com.example.androidexample.WebSocketListener;
import com.example.androidexample.WebSocketManagerChat;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Screen for chatting within groups
 * @author Jessica Kabat
 */
public class GroupChatActivity extends AppCompatActivity implements WebSocketListener {
    private Button sendBtn, backMainBtn;
    private EditText msgEtx;
    private LinearLayout messages;
    private int conversationId = -1;
    private int myUserId = -1;
    private String token;
    private String baseURL = "http://coms-3090-044.class.las.iastate.edu:8080";
    private String username;

    /**
     * creates screen and initializes UI elements
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chat_activity);

        //jwt stuff
        conversationId = getIntent().getIntExtra("conversationId", -1);

        myUserId = getIntent().getIntExtra("myUserId", -1);

        token = getIntent().getStringExtra("token");

        username = getIntent().getStringExtra("username");

        if (token == null || token.isEmpty()
                || conversationId == -1 || myUserId == -1) {
            Log.e("ChatActivity",
                    "Missing token, chat ID, or user ID");
            return;
        }

        /* initialize UI elements */
        sendBtn = (Button) findViewById(R.id.send_chat_button);
        backMainBtn = (Button) findViewById(R.id.chat_back_button);
        msgEtx = (EditText) findViewById(R.id.chat_input);
        messages = (LinearLayout) findViewById(R.id.messages);

        //Brook styling - TripMate new colors
        int green = Color.rgb(55, 95, 79);
        int sage = Color.rgb(150, 170, 160);
        //message input styling
        msgEtx.setTextColor(green);
        msgEtx.setHintTextColor(Color.GRAY);
        msgEtx.setBackground(roundedBackground(Color.WHITE, 15));
        msgEtx.setPadding(dp(14), dp(10), dp(14), dp(10));
        //send button styling
        sendBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        sendBtn.setTextColor(Color.WHITE);
        //back button styling
        backMainBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        backMainBtn.setTextColor(Color.WHITE);


        /* connect this activity to the websocket instance */
        WebSocketManagerGroupChat.getInstance().setWebSocketListener(GroupChatActivity.this);

        // Connect to this specific conversation.
        WebSocketManagerGroupChat.getInstance()
                .connectWebSocket(conversationId, myUserId, token);

        // Load previous messages.
        getMessages(conversationId);


        /* send button listener */
        sendBtn.setOnClickListener(v -> {
            String message = msgEtx.getText().toString().trim();
            if (message.isEmpty()) {
                msgEtx.setError("Enter a message");
                return;
            }

            // Sends raw text. Confirm the backend's expected format.
            WebSocketManagerGroupChat.getInstance().sendMessage(message);

            // Clear the input after attempting to send.
            msgEtx.setText("");
        });

        /* back button listener */
        backMainBtn.setOnClickListener(view -> {
            // got to chat activity
//            Intent intent = new Intent(this, ChatMainActivity.class);
//            startActivity(intent);
            finish(); //hehehe, brook and her admin struggles were here
        });
    }

    /**
     * adds JWT to authenticated REST requests
     * @return headers
     */
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    /**
     * attempts of send user message
     * @param message The received WebSocket message.
     */
    @Override
    public void onWebSocketMessage(String message) {
        Log.d("CHAT_WEBSOCKET", message);
        runOnUiThread(() -> {
            try {
                JSONObject json = new JSONObject(message);

                String content = json.getString("content");
                int senderId = json.optInt("senderId", -1);

                addMessageToLayout(content, senderId, username);

            } catch (JSONException e) {
                Log.e("CHAT_WS", "Could not parse message: " + message, e);
            }
        });
    }


    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        Log.d("ChatWebSocket", "Connection closed: " + reason);
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        Log.d("ChatWebSocket", "Connected to chat " + conversationId);
    }

    @Override
    public void onWebSocketError(Exception ex) {
        Log.e("ChatWebSocket", "WebSocket error", ex);
    }

    @Override
    protected void onDestroy() {
        WebSocketManagerGroupChat.getInstance().removeWebSocketListener();
        super.onDestroy();
    }

    //load conversation
    private void getMessages(int conversationId) {
        String url = baseURL + "/chats/"
                + conversationId + "/messages";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        Log.d("ChatMessages", response.toString());

                        JSONArray messageArray =
                                response.optJSONArray("messages");

                        if (messageArray == null) {
                            JSONObject data =
                                    response.optJSONObject("data");

                            if (data != null) {
                                messageArray =
                                        data.optJSONArray("messages");
                            } else {
                                messageArray =
                                        response.optJSONArray("data");
                            }
                        }

                        if (messageArray == null) {
                            Log.e("ChatMessages",
                                    "Messages array not found");
                            return;
                        }

                        messages.removeAllViews();

                        for (int i = 0; i < messageArray.length(); i++) {
                            JSONObject message =
                                    messageArray.getJSONObject(i);
                            Log.d("CHAT_MESSAGE", message.toString());

                            String content =
                                    message.optString(
                                            "content",
                                            message.optString("message", ""));

                            int senderId = message.optInt("senderId", message.optInt("sender_id", -1));
                            String senderUsername = message.optString("username", "Unknown");

                            addMessageToLayout(content, senderId, senderUsername);
                        }

                    } catch (JSONException e) {
                        Log.e("ChatMessages",
                                "Could not parse messages", e);
                    }
                },
                error -> Log.e("ChatMessages",
                        "GET messages failed", error)
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    //helper method to add messages to linear layout chat for group chat

    private void addMessageToLayout(String text, int senderId, String senderUsername) {

        boolean isMine = senderId == myUserId;

        // Outer row controls message alignment
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(isMine ? Gravity.END : Gravity.START);
        row.setPadding(dp(10), dp(4), dp(10), dp(4));

        // Container stacks username above message
        LinearLayout messageContainer = new LinearLayout(this);
        messageContainer.setOrientation(LinearLayout.VERTICAL);

        // Username above message
        TextView usernameView = new TextView(this);
        usernameView.setText(senderUsername);
        usernameView.setTextSize(12);
        usernameView.setTextColor(Color.BLACK);

        // Message bubble (your original code)
        TextView messageView = new TextView(this);
        messageView.setText(text);
        messageView.setTextSize(16);
        messageView.setPadding(dp(14), dp(10), dp(14), dp(10));

        if (isMine) {
            messageView.setTextColor(Color.WHITE);
            messageView.setBackground(roundedBackground(Color.rgb(55, 95, 79), 18));
            usernameView.setGravity(Gravity.END);
        } else {
            messageView.setTextColor(Color.rgb(55, 95, 79));
            messageView.setBackground(roundedBackground(Color.rgb(255, 247, 235), 18));
            usernameView.setGravity(Gravity.START);
        }

        // Limit bubble width
        int maxWidth = getResources().getDisplayMetrics().widthPixels - dp(90);
        messageView.setMaxWidth(maxWidth);

        // Add username and message to container
        messageContainer.addView(usernameView);
        messageContainer.addView(messageView);

        // Add container to aligned row
        row.addView(messageContainer);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        messages.addView(row, params);
    }

    //added by brook for UI help :3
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
