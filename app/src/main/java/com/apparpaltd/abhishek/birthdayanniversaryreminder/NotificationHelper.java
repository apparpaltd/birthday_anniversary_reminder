package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

public class NotificationHelper {

    public static void showEventNotification(Context context, String name, String occasion, String contactNo, String smsData, String sendSMSAutoFlag, String smsStatus) {
        if (context == null) return;
        if (name == null) name = "";
        if (occasion == null) occasion = "";

        int notificationId = (name + occasion).hashCode();

        Intent detailsIntent = new Intent(context, MoreInfoNotification.class);
        detailsIntent.putExtra("name", name);
        detailsIntent.putExtra("occasion", occasion);
        detailsIntent.putExtra("contactNo", contactNo);
        detailsIntent.putExtra("smsData", smsData);
        detailsIntent.putExtra("sendSMSAutoFlag", sendSMSAutoFlag);
        detailsIntent.putExtra("smsStatus", smsStatus);
        detailsIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                detailsIntent,
                pendingFlags
        );

        String channelId = context.getString(R.string.channel_id);
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && notificationManager != null) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    context.getString(R.string.channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(context.getString(R.string.channel_description));
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setContentTitle(name + "'s " + occasion)
                .setContentText("Hello! Its " + name + "'s " + occasion + " today.")
                .setSmallIcon(R.drawable.icon2)
                .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher))
                .setColor(ContextCompat.getColor(context, R.color.IconColor))
                .setDefaults(NotificationCompat.DEFAULT_SOUND)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if (notificationManager != null) {
            try {
                notificationManager.notify(notificationId, builder.build());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
