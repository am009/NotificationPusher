package com.example.notificationpusher;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private TextView statusText;
    private EditText editApiUrl;
    private Button btnOpenSettings;
    private Button btnTestConnection;
    private Button btnSave;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "NotificationPusherPrefs";
    private static final String KEY_API_URL = "api_url";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        loadSettings();
        updateServiceStatus();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateServiceStatus();
    }

    private void initViews() {
        statusText = findViewById(R.id.statusText);
        editApiUrl = findViewById(R.id.editApiUrl);
        btnOpenSettings = findViewById(R.id.btnOpenSettings);
        btnTestConnection = findViewById(R.id.btnTestConnection);
        btnSave = findViewById(R.id.btnSave);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private void loadSettings() {
        String apiUrl = sharedPreferences.getString(KEY_API_URL, "");
        editApiUrl.setText(apiUrl);
    }

    private void setupListeners() {
        btnOpenSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openNotificationSettings();
            }
        });

        btnTestConnection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testConnection();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSettings();
            }
        });
    }

    private void openNotificationSettings() {
        try {
            Intent intent;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP_MR1) {
                intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
            } else {
                intent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
            }
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to open settings: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveSettings() {
        String apiUrl = editApiUrl.getText().toString().trim();

        if (apiUrl.isEmpty()) {
            Toast.makeText(this, "Please enter an API URL", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_API_URL, apiUrl);
        editor.apply();

        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
    }

    private void testConnection() {
        String apiUrl = editApiUrl.getText().toString().trim();

        if (apiUrl.isEmpty()) {
            Toast.makeText(this, "Please enter an API URL", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String endpoint = apiUrl + "/on-notification";
                    URL url = new URL(endpoint);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setDoOutput(true);

                    String jsonData = "{}";
                    OutputStream os = conn.getOutputStream();
                    os.write(jsonData.getBytes());
                    os.flush();
                    os.close();

                    int responseCode = conn.getResponseCode();
                    conn.disconnect();

                    final String message;
                    if (responseCode == 200) {
                        message = "Connection successful!";
                    } else {
                        message = "Connection failed. Response code: " + responseCode;
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void updateServiceStatus() {
        if (isNotificationServiceEnabled()) {
            statusText.setText("Service enabled");
            statusText.setTextColor(0xFF00AA00);
        } else {
            statusText.setText("Service not enabled");
            statusText.setTextColor(0xFFFF0000);
        }
    }

    private boolean isNotificationServiceEnabled() {
        Set<String> enabledListeners = NotificationManagerCompat.getEnabledListenerPackages(this);
        return enabledListeners.contains(getPackageName());
    }

    public static String getApiUrl(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_API_URL, "");
    }
}
