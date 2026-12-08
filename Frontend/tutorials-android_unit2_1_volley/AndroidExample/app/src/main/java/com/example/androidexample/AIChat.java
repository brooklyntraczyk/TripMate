package com.example.androidexample;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public class AIChat extends AppCompatActivity {

    private Button back;
    private Button send;
    private LinearLayout messages;
    private ScrollView scrollView;
    private EditText input;
    private String token;
    private Button delete;
    private String chatId;
    private String baseURL = "http://coms-3090-044.class.las.iastate.edu:8080";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ai_chat_layout);

        //jwt
        token = getSharedPreferences("TripMate", MODE_PRIVATE)
                .getString("jwt", "");

        // Load saved AI chat ID
        chatId = getSharedPreferences("TripMate", MODE_PRIVATE)
                .getString("aiChatId", null);

        //initialize UI
        back = findViewById(R.id.ai_back);
        send = findViewById(R.id.ai_send);
        messages = findViewById(R.id.ai_messages);
        input = findViewById(R.id.ai_input);
        scrollView = findViewById(R.id.ai_scroll);
        delete = findViewById(R.id.ai_clear);


        //back button
        back.setOnClickListener(v -> {
            Intent intent = new Intent(AIChat.this, HomeActivity.class);
            startActivity(intent);
        });

        //send button
        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();
            if (message.isEmpty()) {
                return;
            }
            // Display user's message on right
            addMessage(message, true);
            input.setText("");
            sendToAI(message);
        });

        //clear chat button
        delete.setOnClickListener(v -> {
            clearAIChats();
        });

        //load chats
        loadChats();
    }

    //clear chat
    private void clearAIChats() {

        String url = baseURL + "/api/ai/chat/my-chats";

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                url,

                response -> {
                    try {
                        JSONArray chats = null;

                        // Handle array response
                        if (response.trim().startsWith("[")) {
                            chats = new JSONArray(response);
                        } else {
                            JSONObject result = new JSONObject(response);

                            if (result.has("data")) {
                                Object data = result.get("data");

                                if (data instanceof JSONArray) {
                                    chats = (JSONArray) data;
                                } else if (data instanceof JSONObject) {
                                    chats = new JSONArray();
                                    chats.put(data);
                                }
                            }
                        }

                        if (chats == null) {
                            Toast.makeText(this,
                                    "Could not retrieve chat history",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (chats.length() == 0) {
                            messages.removeAllViews();
                            chatId = null;

                            getSharedPreferences("TripMate", MODE_PRIVATE)
                                    .edit()
                                    .remove("aiChatId")
                                    .apply();

                            Toast.makeText(this,
                                    "No chat history to clear",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Collect every saved chat ID
                        java.util.ArrayList<String> chatIds =
                                new java.util.ArrayList<>();

                        for (int i = 0; i < chats.length(); i++) {
                            JSONObject chat = chats.getJSONObject(i);

                            String id = chat.optString("id", "");

                            if (!id.isEmpty() && !chatIds.contains(id)) {
                                chatIds.add(id);
                            }
                        }

                        if (chatIds.isEmpty()) {
                            Toast.makeText(this,
                                    "Could not find chat IDs",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Track deletion results
                        final int[] remaining = {chatIds.size()};
                        final int[] failed = {0};

                        for (String id : chatIds) {

                            String deleteURL =
                                    baseURL + "/api/ai/chat/" + id;

                            StringRequest deleteRequest = new StringRequest(
                                    Request.Method.DELETE,
                                    deleteURL,

                                    deleteResponse -> {
                                        remaining[0]--;

                                        if (remaining[0] == 0) {
                                            finishClearAIChats(failed[0]);
                                        }
                                    },

                                    error -> {
                                        Log.e("AI_CHAT",
                                                "Failed to delete chat " + id,
                                                error);

                                        if (error.networkResponse != null) {
                                            Log.e("AI_CHAT",
                                                    "DELETE status: " +
                                                            error.networkResponse.statusCode);
                                        }

                                        failed[0]++;
                                        remaining[0]--;

                                        if (remaining[0] == 0) {
                                            finishClearAIChats(failed[0]);
                                        }
                                    }
                            ) {
                                @Override
                                public Map<String, String> getHeaders() {
                                    Map<String, String> headers =
                                            new java.util.HashMap<>();

                                    headers.put("Authorization",
                                            "Bearer " + token);

                                    return headers;
                                }
                            };

                            VolleySingleton.getInstance(getApplicationContext())
                                    .addToRequestQueue(deleteRequest);
                        }

                    } catch (Exception e) {
                        Log.e("AI_CHAT", "Could not process chat history", e);

                        Toast.makeText(this,
                                "Could not clear chat history",
                                Toast.LENGTH_SHORT).show();
                    }
                },

                error -> {
                    Log.e("AI_CHAT", "Could not retrieve chats", error);

                    Toast.makeText(this,
                            "Could not retrieve chat history",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new java.util.HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(getRequest);
    }

    private void finishClearAIChats(int failed) {

        if (failed == 0) {

            // All records were deleted
            messages.removeAllViews();

            chatId = null;

            getSharedPreferences("TripMate", MODE_PRIVATE)
                    .edit()
                    .remove("aiChatId")
                    .apply();

            Toast.makeText(this,
                    "All chat history cleared",
                    Toast.LENGTH_SHORT).show();

        } else {

            Toast.makeText(this,
                    failed + " chat records could not be deleted",
                    Toast.LENGTH_LONG).show();

            // Reload remaining records
            loadChats();
        }
    }
    private void sendToAI(String message) {
        String url = baseURL + "/api/ai/chat";

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,

                response -> {
                    try {
                        JSONObject result = new JSONObject(response);

                        // Handle data wrapper
                        if (result.has("data") &&
                                result.opt("data") instanceof JSONObject) {
                            result = result.getJSONObject("data");
                        }

                        // Save chat ID returned by backend
                        if (result.has("id")) {
                            chatId = result.optString("id");

                            getSharedPreferences("TripMate", MODE_PRIVATE)
                                    .edit()
                                    .putString("aiChatId", chatId)
                                    .apply();

                            Log.d("AI_CHAT", "Saved chat ID: " + chatId);
                        }

                        String aiResponse = result.optString("aiMessage", "");

                        if (aiResponse.isEmpty()) {
                            Log.e("AI_CHAT", "Missing aiMessage: " + response);
                            Toast.makeText(this,
                                    "Could not read AI response",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Display AI response
                        addMessage(aiResponse, false);

                    } catch (Exception e) {
                        Log.e("AI_CHAT", "Response parsing error", e);
                        Toast.makeText(this,
                                "Error processing AI response",
                                Toast.LENGTH_SHORT).show();
                    }
                },

                error -> {
                    Log.e("AI_CHAT", "POST error: " + error.toString());

                    if (error.networkResponse != null) {
                        Log.e("AI_CHAT", "Status: " +
                                error.networkResponse.statusCode);

                        if (error.networkResponse.data != null) {
                            String errorBody = new String(
                                    error.networkResponse.data,
                                    StandardCharsets.UTF_8
                            );

                            Log.e("AI_CHAT", "Server response: " + errorBody);
                        }
                    }

                    Toast.makeText(this,
                            "AI request failed",
                            Toast.LENGTH_SHORT).show();
                }
        ) {

            @Override
            public byte[] getBody() {
                try {
                    JSONObject body = new JSONObject();
                    body.put("message", message);

                    return body.toString().getBytes(StandardCharsets.UTF_8);

                } catch (Exception e) {
                    return null;
                }
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new java.util.HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(this)
                .addToRequestQueue(request);
    }

    //add message to chat layout

    private void addMessage(String message, boolean isUser) {

        TextView textView = new TextView(this);

        textView.setText(message);
        textView.setTextSize(16);
        textView.setTextColor(Color.rgb(40, 45, 40));
        textView.setPadding(35, 24, 35, 24);


        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(35);

        if (isUser) {
            background.setColor(Color.rgb(55, 95, 79));
            textView.setTextColor(Color.WHITE);
        } else {
            background.setColor(Color.rgb(255, 247, 235));
            textView.setTextColor(Color.rgb(55, 95, 79));
        }

        textView.setBackground(background);

        // Limit bubble width to 75% of screen
        int maxWidth = (int) (getResources()
                .getDisplayMetrics().widthPixels * 0.75);

        textView.setMaxWidth(maxWidth);


        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(20, 12, 20, 12);

        if (isUser) {
            params.gravity = Gravity.END;
        } else {
            params.gravity = Gravity.START;
        }

        messages.addView(textView, params);

        // Automatically scroll to newest message
        scrollView.post(() ->
                scrollView.fullScroll(View.FOCUS_DOWN)
        );
    }


    //load chat history
    private void loadChats() {

        String url = baseURL + "/api/ai/chat/my-chats";

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,

                response -> {
                    try {

                        Log.d("AI_CHAT", "GET my-chats response: " + response);
                        messages.removeAllViews();

                        JSONObject result = null;
                        JSONArray chats = null;

                        // Backend may return an array directly
                        if (response.trim().startsWith("[")) {
                            chats = new JSONArray(response);
                        } else {
                            result = new JSONObject(response);

                            if (result.has("data")) {
                                Object data = result.get("data");

                                if (data instanceof JSONArray) {
                                    chats = (JSONArray) data;
                                } else if (data instanceof JSONObject) {
                                    chats = new JSONArray();
                                    chats.put(data);
                                }
                            }
                        }

                        if (chats == null) {
                            Log.e("AI_CHAT", "Unexpected chat response: "
                                    + response);
                            return;
                        }

                        for (int i = 0; i < chats.length(); i++) {

                            JSONObject chat = chats.getJSONObject(i);

                            String userMessage =
                                    chat.optString("userMessage", "");

                            String aiMessage =
                                    chat.optString("aiMessage", "");

                            if (!userMessage.isEmpty()) {
                                addMessage(userMessage, true);
                            }

                            if (!aiMessage.isEmpty()) {
                                addMessage(aiMessage, false);
                            }
                        }

                    } catch (Exception e) {
                        Log.e("AI_CHAT", "Load chats error", e);
                    }
                },

                error -> {
                    Log.e("AI_CHAT", "GET error: " + error.toString());

                    Toast.makeText(this,
                            "Could not load previous chats",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers =
                        new java.util.HashMap<>();

                headers.put("Authorization", "Bearer " + token);

                return headers;
            }
        };

        VolleySingleton.getInstance(this)
                .addToRequestQueue(request);
    }
}

