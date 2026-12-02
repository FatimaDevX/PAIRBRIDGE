package com.pairbridge.app;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.Manifest;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int REQUEST_NOTIFICATION = 100;
    private static final String CHANNEL_ID = "pairbridge_messages";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        createScreen();
    }

    private void createScreen() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(35, 35, 35, 35);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("PAIRBRIDGE");
        title.setTextSize(32);
        title.setTextColor(Color.BLACK);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("PRIVATE MESSAGE PROTOTYPE");
        subtitle.setTextSize(13);
        subtitle.setTextColor(Color.GRAY);
        subtitle.setGravity(Gravity.CENTER);

        Button start = new Button(this);
        start.setText("START FLOATING WINDOW");

        LinearLayout.LayoutParams buttonParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                65
            );

        buttonParams.topMargin = 65;

        start.setOnClickListener(v -> startPairBridge());

        layout.addView(title);
        layout.addView(subtitle);

        layout.addView(start, buttonParams);

        setContentView(layout);
    }

    private void startPairBridge() {

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_NOTIFICATION
            );

            return;
        }

        showPairBridgeNotification();
    }

    private void showPairBridgeNotification() {

        NotificationManager manager =
            (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        NotificationChannel channel = new NotificationChannel(
            CHANNEL_ID,
            "PairBridge Messages",
            NotificationManager.IMPORTANCE_DEFAULT
        );

        channel.setDescription("PairBridge private message notifications");
        manager.createNotificationChannel(channel);

        manager.notify(
            1001,
            ReplyReceiver.buildNotification(this, "PAIRBRIDGE is active")
        );

        Toast.makeText(
            this,
            "PAIRBRIDGE notification activated",
            Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_NOTIFICATION) {

            if (grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                showPairBridgeNotification();

            } else {

                Toast.makeText(
                    this,
                    "Notification permission is required",
                    Toast.LENGTH_LONG
                ).show();
            }
        }
    }
}
