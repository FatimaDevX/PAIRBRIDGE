package com.pairbridge.app;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.app.RemoteInput;

import org.json.JSONObject;

import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReplyReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "pairbridge_messages";
    private static final String KEY_TEXT_REPLY = "pairbridge_reply";

    private static final ExecutorService EXECUTOR =
        Executors.newSingleThreadExecutor();

    public static Notification buildNotification(
        Context context,
        String message
    ) {

        RemoteInput remoteInput = new RemoteInput.Builder(KEY_TEXT_REPLY)
            .setLabel("Write a message...")
            .build();

        Intent replyIntent = new Intent(context, ReplyReceiver.class);

        PendingIntent replyPendingIntent = PendingIntent.getBroadcast(
            context,
            2001,
            replyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
        );

        Notification.Action replyAction =
            new Notification.Action.Builder(
                android.R.drawable.ic_menu_send,
                "SEND",
                replyPendingIntent
            )
            .addRemoteInput(remoteInput)
            .setAllowGeneratedReplies(true)
            .build();

        return new Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle("PAIRBRIDGE")
            .setContentText(message)
            .setStyle(new Notification.BigTextStyle().bigText(message))
            .setPriority(Notification.PRIORITY_DEFAULT)
            .setOngoing(true)
            .addAction(replyAction)
            .build();
    }

    @Override
    public void onReceive(Context context, Intent intent) {

        Bundle results = RemoteInput.getResultsFromIntent(intent);

        if (results == null) return;

        CharSequence reply = results.getCharSequence(KEY_TEXT_REPLY);

        if (reply == null || reply.toString().trim().isEmpty()) return;

        String message = reply.toString().trim();

        final PendingResult pendingResult = goAsync();

        EXECUTOR.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL("http://100.80.116.36:8765/send");

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(10000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                );

                JSONObject json = new JSONObject();
                json.put("message", message);

                byte[] data = json.toString().getBytes("UTF-8");

                connection.setFixedLengthStreamingMode(data.length);

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(data);
                }

                int responseCode = connection.getResponseCode();

                android.util.Log.i(
                    "PAIRBRIDGE",
                    "Python backend response: " + responseCode
                );

            } catch (Exception error) {

                android.util.Log.e(
                    "PAIRBRIDGE",
                    "Could not reach Python backend",
                    error
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }

                pendingResult.finish();
            }
        });
    }
}
