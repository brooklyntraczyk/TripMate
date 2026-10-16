
package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.java_websocket.handshake.ServerHandshake;

public class ChatActivity extends AppCompatActivity implements WebSocketListener {

    private Button sendBtn;
    private EditText msgEtx;
    private LinearLayout messageContainer;
    private ScrollView chatScroll;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        sendBtn = findViewById(R.id.sendBtn);
        msgEtx = findViewById(R.id.msgEdt);
        messageContainer = findViewById(R.id.messageContainer);
        chatScroll = findViewById(R.id.chatScroll);

        username = getIntent().getStringExtra("username");

        WebSocketManager.getInstance().setWebSocketListener(this);

        sendBtn.setOnClickListener(v -> {
            String message = msgEtx.getText().toString().trim();

            if (!message.isEmpty()) {
                WebSocketManager.getInstance().sendMessage(message);
                msgEtx.setText("");
            }
        });
    }

    private void addMessage(String fullMessage) {
        String sender = "";
        String message = fullMessage;

        // Server messages look like "brook: hello"
        int separator = fullMessage.indexOf(": ");

        if (separator != -1) {
            sender = fullMessage.substring(0, separator);
            message = fullMessage.substring(separator + 2);
        }

        boolean isMine = sender.equals(username);

        LinearLayout messageGroup = new LinearLayout(this);
        messageGroup.setOrientation(LinearLayout.VERTICAL);
        messageGroup.setGravity(isMine ? Gravity.END : Gravity.START);

        LinearLayout.LayoutParams groupParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        groupParams.setMargins(0, 8, 0, 8);

        TextView nameText = new TextView(this);
        nameText.setText(sender);
        nameText.setTextSize(12);
        nameText.setTypeface(null, Typeface.BOLD);
        nameText.setTextColor(Color.DKGRAY);

        TextView messageText = new TextView(this);
        messageText.setText(message);
        messageText.setTextSize(16);
        messageText.setTextColor(isMine ? Color.WHITE : Color.BLACK);
        messageText.setPadding(28, 18, 28, 18);
        messageText.setMaxWidth(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.75f)
        );

        GradientDrawable bubble = new GradientDrawable();
        bubble.setColor(isMine
                ? Color.rgb(55, 95, 79)
                : Color.rgb(225, 230, 225));
        bubble.setCornerRadius(28);

        messageText.setBackground(bubble);

        messageGroup.addView(nameText);
        messageGroup.addView(messageText);
        messageContainer.addView(messageGroup, groupParams);

        chatScroll.post(() -> chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> addMessage(message));
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() ->
                Toast.makeText(this, "Connection closed", Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public void onWebSocketError(Exception ex) {
        runOnUiThread(() ->
                Toast.makeText(this, "Error: " + ex.getMessage(),
                        Toast.LENGTH_LONG).show()
        );
    }

    @Override
    protected void onDestroy() {
        WebSocketManager.getInstance().removeWebSocketListener();
        super.onDestroy();
    }
}
