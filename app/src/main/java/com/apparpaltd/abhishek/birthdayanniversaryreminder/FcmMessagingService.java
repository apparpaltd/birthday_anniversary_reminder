package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;
import java.util.Random;

/**
 * Created by Abhishek on 16-04-2019.
 */
public class FcmMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String recentToken) {
        super.onNewToken(recentToken);
        SharedPreferences sharedPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("fcmToken", recentToken);
        editor.commit();

        String userId = sharedPreferences.getString("userId", "");
        if (!"".equals(userId)) {
            Intent intent1 = new Intent(this, BackgroundService.class);
            intent1.setAction("updateFcmToken");
            intent1.putExtra("userId", userId);
            intent1.putExtra("fcmToken", recentToken);
            getApplicationContext().startService(intent1);
        }
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage){
        Map<String,String> data = remoteMessage.getData();
        if (data != null && data.containsKey("name")) {
            currentDayNotificationHandling(data.get("name"), data.get("occasion"), "No", data.get("contactNo"), data.get("smsData"));
        }
    }

    public void currentDayNotificationHandling(String name,String occasion,String smsStatus,String contactNo, String smsData){
        NotificationHelper.showEventNotification(getApplicationContext(), name, occasion, contactNo, smsData, "No", smsStatus);
    }

    @TargetApi(26)
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.channel_name);
            String description = getString(R.string.channel_description);
            String CHANNEL_ID = getString(R.string.channel_id);
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getApplicationContext().getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}
