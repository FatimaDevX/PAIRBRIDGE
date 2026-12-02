package com.pairbridge.app;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.app.RemoteInput;

public class ReplyReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "pairbridge_messages";
    private static final String KEY_TEXT_REPLY = "pairbridge_reply";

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
                "REPLY",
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

        NotificationManager manager =
            (NotificationManager) context.getSystemService(
                Context.NOTIFICATION_SERVICE
            );

        manager.notify(
            1001,
            buildNotification(context, "Reply received: " + reply)
        );
    }
}
