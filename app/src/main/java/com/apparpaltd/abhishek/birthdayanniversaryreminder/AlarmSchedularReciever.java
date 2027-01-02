package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;

import androidx.core.app.NotificationCompat;

import java.util.Calendar;

/**
 * Created by Abhishek on 4/14/2016.
 */
public class AlarmSchedularReciever extends BroadcastReceiver {

    // The app's AlarmManager, which provides access to the system alarm services.
    private AlarmManager alarmMgr;
    // The pending intent that is triggered when the alarm fires.
    private PendingIntent alarmIntent;

    @Override
    public void onReceive(Context context, Intent intent) {
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "birthdayreminder:AlarmSchedularReciever");
        wl.acquire(10_000L);
        try {
            Intent intent1 = new Intent(context, TheService.class);
            intent1.putExtra("Flag", "AlarmSchedularReciever");
            intent1.putExtra("name", intent.getStringExtra("name"));
            intent1.putExtra("occasion", intent.getStringExtra("occasion"));
            intent1.putExtra("contactNo", intent.getStringExtra("contactNo"));
            intent1.putExtra("smsData", intent.getStringExtra("smsData"));
            intent1.putExtra("sendSMSAutoFlag", intent.getStringExtra("sendSMSAutoFlag"));

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent1);
            } else {
                context.startService(intent1);
            }
        } finally {
            if (wl.isHeld()) {
                wl.release();
            }
        }
    }

    private void triggerAlarm(Context context, Intent intent) {
        String name = intent.getStringExtra("name");
        String occasion = intent.getStringExtra("occasion");
        String contactNo = intent.getStringExtra("contactNo");
        String smsData = intent.getStringExtra("smsData");
        String sendSMSAutoFlag = intent.getStringExtra("sendSMSAutoFlag");

        if (name == null) name = "";
        if (occasion == null) occasion = "";

        DataBaseHelper db = new DataBaseHelper(context);
        Cursor cursor = db.getConfigParamValue("CancelAllAlarm");
        String paramValue = "No";
        if (cursor != null) {
            while (cursor.moveToNext()) {
                paramValue = cursor.getString(0);
            }
            cursor.close();
        }
        if ("Yes".equalsIgnoreCase(paramValue)) {
            System.out.println("All Alarm cancelled from setting");
            return;
        }

        int notificationId = (name + occasion).hashCode();

        Intent alarmActivityIntent = new Intent(context, AlarmAlertView.class);
        alarmActivityIntent.putExtra("name", name);
        alarmActivityIntent.putExtra("occasion", occasion);
        alarmActivityIntent.putExtra("contactNo", contactNo);
        alarmActivityIntent.putExtra("smsData", smsData);
        alarmActivityIntent.putExtra("sendSMSAutoFlag", sendSMSAutoFlag);
        alarmActivityIntent.putExtra("notificationId", notificationId);
        alarmActivityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        String ringtonePath = null;
        Cursor ringtoneCursor = db.getRingTonePath();
        if (ringtoneCursor != null) {
            if (ringtoneCursor.moveToNext()) {
                ringtonePath = ringtoneCursor.getString(0);
            }
            ringtoneCursor.close();
        }

        Uri alarmUri = null;
        if (ringtonePath != null && !ringtonePath.isEmpty() && !"Default".equalsIgnoreCase(ringtonePath)) {
            try {
                alarmUri = Uri.parse(ringtonePath);
            } catch (Exception ignored) {}
        }
        if (alarmUri == null) {
            alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            }
        }

        String channelId = "alarm_channel_v4";
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Alarm Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setLockscreenVisibility(NotificationCompat.VISIBILITY_PUBLIC);
            channel.setSound(null, null);
            channel.enableVibration(true);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                context,
                (int) System.currentTimeMillis(),
                alarmActivityIntent,
                flags
        );

        Intent detailsIntent = new Intent(context, MoreInfoNotification.class);
        detailsIntent.putExtra("name", name);
        detailsIntent.putExtra("occasion", occasion);
        detailsIntent.putExtra("contactNo", contactNo);
        detailsIntent.putExtra("smsData", smsData);
        detailsIntent.putExtra("sendSMSAutoFlag", sendSMSAutoFlag);
        detailsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent contentPendingIntent = PendingIntent.getActivity(
                context,
                (int) System.currentTimeMillis(),
                detailsIntent,
                flags
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(name + "'s " + occasion)
                .setContentText("Hi, it's " + name + "'s " + occasion + " today!")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setDefaults(NotificationCompat.DEFAULT_VIBRATE | NotificationCompat.DEFAULT_LIGHTS)
                .setContentIntent(contentPendingIntent)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setAutoCancel(true);

        if (notificationManager != null) {
            notificationManager.notify(notificationId, builder.build());
        }

        try {
            context.startActivity(alarmActivityIntent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String setAlarm(Context context, String name, String occasion,String contactNo, String smsData, int hour, int minute, int count,String sendSMSAutoFlag) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        return setAlarmByMillis(context, name, occasion, contactNo, smsData, calendar.getTimeInMillis(), count, sendSMSAutoFlag);
    }

    public String setAlarmByMillis(Context context, String name, String occasion, String contactNo, String smsData, long triggerAtMillis, int count, String sendSMSAutoFlag) {
        alarmMgr = (AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmSchedularReciever.class);
        intent.putExtra("name", name);
        intent.putExtra("occasion", occasion);
        intent.putExtra("contactNo", contactNo);
        intent.putExtra("smsData", smsData);
        intent.putExtra("sendSMSAutoFlag", sendSMSAutoFlag);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        alarmIntent = PendingIntent.getBroadcast(context, count, intent, flags);

        if (alarmMgr != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                try {
                    alarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, alarmIntent);
                } catch (SecurityException e) {
                    alarmMgr.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, alarmIntent);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmMgr.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, alarmIntent);
            } else {
                alarmMgr.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, alarmIntent);
            }
        }
        return "Done";
    }
}
