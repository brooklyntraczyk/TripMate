
package com.example.androidexample;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.example.androidexample.admin.AnnouncementWebSocketManager;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;

public class NotificationService extends Service {

    private static final String CHANNEL_ID = "tripmate_announcements";
    private AnnouncementWebSocketManager webSocketManager;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                .getString("jwt", "");

        if (token.isEmpty()) {
            stopSelf();
            return START_NOT_STICKY;
        }

        if (webSocketManager != null) {
            return START_STICKY;
        }

        webSocketManager = new AnnouncementWebSocketManager(new WebSocketListener() {
            @Override
            public void onWebSocketOpen(ServerHandshake handshake) {
                Log.d("ANNOUNCEMENT_WS", "Notification service connected");
            }

            @Override
            public void onWebSocketMessage(String message) {
                Log.d("ANNOUNCEMENT_WS", "SERVICE RECEIVED: " + message);

                try {
                    JSONObject json = new JSONObject(message);
                    String action = json.optString("action");

                    if (action.equals("CREATE")) {
                        JSONObject data = json.optJSONObject("data");

                        String title = data != null ? data.optString("title", "New announcement") : "New announcement";

                        showNotification("New TripMate Announcement", title);
                        Log.d("ANNOUNCEMENT_WS", "Notification requested");
                    }

                } catch (Exception e) {
                    Log.e("ANNOUNCEMENT_WS", "Notification message error", e);
                }
            }

            @Override
            public void onWebSocketClose(int code, String reason, boolean remote) {
                Log.d("ANNOUNCEMENT_WS", "Notification service disconnected");
            }

            @Override
            public void onWebSocketError(Exception ex) {
                Log.e("ANNOUNCEMENT_WS", "Notification service error", ex);
            }
        });

        webSocketManager.connect(token);
        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "TripMate Announcements",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Notifications for new TripMate announcements");

            NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

            manager.createNotificationChannel(channel);
        }
    }

    private void showNotification(String title, String message) {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
        );

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build();

        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        manager.notify(1001, notification);

        Log.d("ANNOUNCEMENT_WS", "Android notification posted");
    }

    @Override
    public void onDestroy() {
        if (webSocketManager != null) {
            webSocketManager.disconnect();
            webSocketManager = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
