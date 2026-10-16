package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import org.java_websocket.handshake.ServerHandshake;

public class MainActivity extends AppCompatActivity implements WebSocketListener{

    private Button connectBtn;
    private EditText serverEtx, usernameEtx;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        /* initialize UI elements */
        connectBtn = findViewById(R.id.connectBtn);
        serverEtx = findViewById(R.id.serverEdt);
        usernameEtx = findViewById(R.id.unameEdt);

        /* connect button listener */
        connectBtn.setOnClickListener(view -> {
            String serverUrl = serverEtx.getText().toString().trim()
                    + usernameEtx.getText().toString().trim();

            WebSocketManager.getInstance().setWebSocketListener(MainActivity.this);
            WebSocketManager.getInstance().connectWebSocket(serverUrl);
        });
    }


    @Override
    public void onWebSocketMessage(String message) {}

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {}

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> {
            Intent intent = new Intent(MainActivity.this, ChatActivity.class);
            intent.putExtra("username", usernameEtx.getText().toString().trim());
            startActivity(intent);
        });
    }

    @Override
    public void onWebSocketError(Exception ex) {
        runOnUiThread(() -> {
            android.widget.Toast.makeText(
                    MainActivity.this,
                    "Connection failed: " + ex.getMessage(),
                    android.widget.Toast.LENGTH_LONG
            ).show();
        });
    }
}