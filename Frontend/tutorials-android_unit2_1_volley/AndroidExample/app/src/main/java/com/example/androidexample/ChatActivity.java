package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ChatActivity extends AppCompatActivity implements WebSocketListener {
    private Button sendBtn, backMainBtn;
    private EditText msgEtx;
    private LinearLayout messages;

    private String AccountURL = "http://coms-3090-044.class.las.iastate.edu:8080/account/";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chat_activity);

        /* initialize UI elements */
        sendBtn = (Button) findViewById(R.id.send_chat_button);
        backMainBtn = (Button) findViewById(R.id.chat_back_button);
        msgEtx = (EditText) findViewById(R.id.chat_input);
        messages = (LinearLayout) findViewById(R.id.messages);


        /* connect this activity to the websocket instance */
        WebSocketManagerChat.getInstance().setWebSocketListener(ChatActivity.this);


        //get converstion and username from prior screen
        int conversationId = getIntent()
                .getIntExtra("conversationId", -1);

        String username = getIntent()
                .getStringExtra("username");

        /* send button listener */
        sendBtn.setOnClickListener(v -> {
            String message = msgEtx.getText().toString().trim();
            if (message.isEmpty()) {
                Toast.makeText(ChatActivity.this, "Message cannot be empty!", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    // send message
                    WebSocketManagerChat.getInstance().sendMessage(msgEtx.getText().toString());
                    msgEtx.setText(""); //clear text box
                } catch (Exception e) {
                    Log.d("ExceptionSendMessage:", e.getMessage().toString());
                }
            }
        });

        /* back button listener */
        backMainBtn.setOnClickListener(view -> {
            // got to chat activity
            Intent intent = new Intent(this, ChatMainActivity.class);
            startActivity(intent);
        });
    }


    @Override
    public void onWebSocketMessage(String message) {
        /**
         * In Android, all UI-related operations must be performed on the main UI thread
         * to ensure smooth and responsive user interfaces. The 'runOnUiThread' method
         * is used to post a runnable to the UI thread's message queue, allowing UI updates
         * to occur safely from a background or non-UI thread.
         */
        runOnUiThread(() -> {
            addMessageToLayout(message, -1);
        });
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        String closedBy = remote ? "server" : "local";
        runOnUiThread(() -> {
            addMessageToLayout("Connection closed by " + closedBy + "\nReason: " + reason,-1);
        });
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {}

    @Override
    public void onWebSocketError(Exception ex) {}

    //load conversation
    //CHANGE URL
    private void getMessages(int conversationId) {
        String url = AccountURL + "/conversations/"
                + conversationId + "/messages";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        JSONArray messageArray =
                                response.getJSONArray("messages");

                        // Clear the LinearLayout, not the JSON array.
                        messages.removeAllViews();

                        for (int i = 0; i < messageArray.length(); i++) {
                            JSONObject message =
                                    messageArray.getJSONObject(i);

                            String text =
                                    message.getString("message");

                            int senderId =
                                    message.getInt("senderId");

                            addMessageToLayout(text, senderId);
                        }

                    } catch (JSONException e) {
                        Log.e("ChatMessages", "JSON parsing failed", e);
                    }
                },
                error -> Log.e("ChatMessages", "GET failed", error)
        );

        Volley.newRequestQueue(this).add(request);
    }

    //helper method to add messages to linear layout chat
    private void addMessageToLayout(String text, int senderId) {
        TextView messageView = new TextView(this);

        messageView.setText(text);
        messageView.setTextSize(18);
        messageView.setPadding(16, 12, 16, 12);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 4, 0, 4);

        messages.addView(messageView, params);
    }
}
