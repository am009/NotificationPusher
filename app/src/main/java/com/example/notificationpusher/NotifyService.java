package com.example.notificationpusher;


import android.annotation.SuppressLint;
import android.app.Notification;
import android.content.Intent;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import android.widget.RemoteViews;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

public class NotifyService extends NotificationListenerService {

    private static final String TAG = NotifyService.class.getName();

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        super.onNotificationPosted(sbn);

        String packageName = sbn.getPackageName();
        Notification notification = sbn.getNotification();
        Bundle extras = notification.extras;

        String title = "";
        String content = "";

        // Try to get title and content from extras
        if (extras != null) {
            title = extras.getString(Notification.EXTRA_TITLE, "");
            content = extras.getString(Notification.EXTRA_TEXT, "");
        }

        // If content is empty, try tickerText
        if (content.isEmpty() && notification.tickerText != null) {
            content = notification.tickerText.toString();
        }

        // If still empty, try reflection method
        if (content.isEmpty()) {
            Map<String, Object> notiInfo = getNotiInfo(notification);
            if (notiInfo != null) {
                title = (String) notiInfo.get("title");
                content = (String) notiInfo.get("text");
            }
        }

        // Get channelId (API 26+)
        String channelId = "";
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            channelId = notification.getChannelId();
        }

        // Get timestamp from notification.when
        long timestamp = notification.when;

        // Log the notification details
        Log.i(TAG, "=== Notification Received ===");
        Log.i(TAG, "Package: " + packageName);
        Log.i(TAG, "Title: " + title);
        Log.i(TAG, "Content: " + content);
        Log.i(TAG, "Channel ID: " + channelId);
        Log.i(TAG, "Timestamp: " + timestamp);
        Log.i(TAG, "===========================");

        // Send notification to API endpoint
        sendNotificationToApi(packageName, title, content, channelId, timestamp);
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        super.onNotificationRemoved(sbn);
        Log.i(TAG, "Notification removed from: " + sbn.getPackageName());
    }

    private void sendNotificationToApi(final String packageName, final String title, final String content, final String channelId, final long timestamp) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String apiUrl = MainActivity.getApiUrl(NotifyService.this);

                    if (apiUrl == null || apiUrl.isEmpty()) {
                        Log.i(TAG, "API URL not configured, skipping notification push");
                        return;
                    }

                    String endpoint = apiUrl + "/on-notification";
                    URL url = new URL(endpoint);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setDoOutput(true);
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);

                    JSONObject jsonData = new JSONObject();
                    jsonData.put("package", packageName);
                    jsonData.put("title", title);
                    jsonData.put("content", content);
                    jsonData.put("channelId", channelId);
                    jsonData.put("timestamp", timestamp);

                    String jsonString = jsonData.toString();
                    OutputStream os = conn.getOutputStream();
                    os.write(jsonString.getBytes("UTF-8"));
                    os.flush();
                    os.close();

                    int responseCode = conn.getResponseCode();
                    conn.disconnect();

                    Log.i(TAG, "Notification sent to API. Response code: " + responseCode);

                } catch (Exception e) {
                    Log.e(TAG, "Failed to send notification to API: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private Map<String, Object> getNotiInfo(Notification notification) {
        int key = 0;
        if (notification == null)
            return null;
        RemoteViews views = notification.contentView;
        if (views == null)
            return null;
        Class secretClass = views.getClass();

        try {
            Map<String, Object> text = new HashMap<>();

            Field outerFields[] = secretClass.getDeclaredFields();
            for (int i = 0; i < outerFields.length; i++) {
                if (!outerFields[i].getName().equals("mActions"))
                    continue;

                outerFields[i].setAccessible(true);

                ArrayList<Object> actions = (ArrayList<Object>) outerFields[i].get(views);
                for (Object action : actions) {
                    Field innerFields[] = action.getClass().getDeclaredFields();
                    Object value = null;
                    Integer type = null;
                    for (Field field : innerFields) {
                        field.setAccessible(true);
                        if (field.getName().equals("value")) {
                            value = field.get(action);
                        } else if (field.getName().equals("type")) {
                            type = field.getInt(action);
                        }
                    }
                    // 经验所得 type 等于9 10为短信title和内容，不排除其他厂商拿不到的情况
                    if (type != null && (type == 9 || type == 10)) {
                        if (key == 0) {
                            text.put("title", value != null ? value.toString() : "");
                        } else if (key == 1) {
                            text.put("text", value != null ? value.toString() : "");
                        } else {
                            text.put(Integer.toString(key), value != null ? value.toString() : null);
                        }
                        key++;
                    }
                }
                key = 0;

            }
            return text;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
    }
}