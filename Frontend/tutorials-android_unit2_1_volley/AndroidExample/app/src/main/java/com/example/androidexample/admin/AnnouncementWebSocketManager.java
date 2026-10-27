
package com.example.androidexample.admin;

import android.util.Log;

import com.example.androidexample.WebSocketListener;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class AnnouncementWebSocketManager {

    private WebSocketClient webSocketClient;
    private WebSocketListener listener;

    public AnnouncementWebSocketManager(WebSocketListener listener) {
        this.listener = listener;
    }

    public void connect(String token) {
        if (token == null || token.isEmpty()) {
            Log.e("ANNOUNCEMENT_WS", "No JWT token available");
            return;
        }

        try {
            String url = "ws://coms-3090-044.class.las.iastate.edu:8080/announcements?token=" + token;

            webSocketClient = new WebSocketClient(URI.create(url)) {

                @Override
                public void onOpen(ServerHandshake handshake) {
                    Log.d("ANNOUNCEMENT_WS", "Connected successfully");
                    listener.onWebSocketOpen(handshake);
                }

                @Override
                public void onMessage(String message) {
                    Log.d("ANNOUNCEMENT_WS", "Announcement message received");
                    listener.onWebSocketMessage(message);
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d("ANNOUNCEMENT_WS", "Connection closed");
                    listener.onWebSocketClose(code, reason, remote);
                }

                @Override
                public void onError(Exception ex) {
                    Log.e("ANNOUNCEMENT_WS", "Connection error", ex);
                    listener.onWebSocketError(ex);
                }
            };

            webSocketClient.connect();

        } catch (Exception e) {
            Log.e("ANNOUNCEMENT_WS", "Could not connect", e);
        }
    }

    public void disconnect() {
        if (webSocketClient != null) {
            webSocketClient.close();
            webSocketClient = null;
        }
    }
}
