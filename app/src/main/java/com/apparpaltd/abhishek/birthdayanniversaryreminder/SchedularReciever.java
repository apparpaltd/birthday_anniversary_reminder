package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.annotation.TargetApi;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.PowerManager;
import android.support.v4.content.WakefulBroadcastReceiver;
import android.support.v7.app.NotificationCompat;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Created by Abhishek on 3/29/2016.
 */
public class SchedularReciever extends WakefulBroadcastReceiver {
    // The app's AlarmManager, which provides access to the system alarm services.
    private AlarmManager alarmMgr;
    // The pending intent that is triggered when the alarm fires.
    private PendingIntent alarmIntent;
    @Override
    public void onReceive(final Context context, Intent intent) {
        //System.out.println("Inside onRecieve");
        final Context context1=context;
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SchedularReciever");
        wl.acquire();
        //cerateNotification(context, "Times Up", "Its working", "Alert");
        Intent intent1 = new Intent(context,TheService.class);
        intent1.putExtra("Flag","SchedulerReceiver");
        //setRingingAlarm(context);
        startWakefulService(context, intent1);
        Timer setTrigger = new Timer();
        setTrigger.schedule(new TimerTask() {
            @Override
            public void run() {
                setAlarm(context1);
            }
        }, 5000);
        //System.out.println("Exiting from onReceive");
        //Toast.makeText(context, "Alarm !!!!!!!!!!", Toast.LENGTH_LONG).show();
        wl.release();
    }

    /*@TargetApi(Build.VERSION_CODES.JELLY_BEAN)
    public void cerateNotification(Context context, String msg, String msgText, String msgAlert){
        //PendingIntent notificIntent = PendingIntent.getActivity(context, 0 , new Intent(context, MainActivity.class),0);
        //android.support.v7.app.NotificationCompat.Builder = new NotificationCompat.Builder(context)
        //  .setSmallIcon(R.mipmap.ic_launcher);

        Intent mreInfoIntent = new Intent(context, MoreInfoNotification.class);
        //mreInfoIntent.putExtra("key","value");
        //mreInfoIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        TaskStackBuilder taskStackBuilder = TaskStackBuilder.create(context);
        taskStackBuilder.addParentStack(MoreInfoNotification.class);
        taskStackBuilder.addNextIntent(mreInfoIntent);
        PendingIntent pendingIntent = taskStackBuilder.getPendingIntent(0,PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_CANCEL_CURRENT);
        *//*Notification noti = new Notification.Builder(context)
                .setTicker(msg)
                .setContentTitle(msgAlert)
                .setContentText(msgText)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pintent).getNotification();
        noti.flags |= Notification.FLAG_AUTO_CANCEL;
*//*
        NotificationCompat.Builder mBuilder =
                (NotificationCompat.Builder) new NotificationCompat.Builder(context)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(msgAlert)
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText(msg))
                        .setContentText(msgText)
                        .setDefaults(Notification.DEFAULT_SOUND)
                        .setAutoCancel(true)
                .setContentIntent(pendingIntent);
        //mBuilder.setContentIntent(pendingIntent);
        NotificationManager nmanager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        nmanager.notify(10, mBuilder.build());
    }*/

    public void setAlarm(Context context) {
        Long alarmTime = new GregorianCalendar().getTimeInMillis()+20*1000;
        alarmMgr = (AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, SchedularReciever.class);
        alarmIntent = PendingIntent.getBroadcast(context, 0, intent, 0);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(new GregorianCalendar().getTimeInMillis());
        // Set the alarm's trigger time to 8:30 a.m.
        //System.out.println("Before "+calendar.get(Calendar.HOUR_OF_DAY)+":"+calendar.get(Calendar.MINUTE)+":"+calendar.get(Calendar.SECOND));
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND,0);
        //calendar.set(Calendar.DAY_OF_MONTH, 30);
        //System.out.println(calendar.get(Calendar.HOUR_OF_DAY)+":"+calendar.get(Calendar.MINUTE)+":"+calendar.get(Calendar.SECOND));
        Long difference = System.currentTimeMillis() - calendar.getTimeInMillis();
        //System.out.println("difference:"+difference);
        if(difference>0){
            calendar.set(Calendar.DAY_OF_MONTH,(calendar.get(Calendar.DAY_OF_MONTH)+1));
        }
        /*int a_day = calendar.get(Calendar.DAY_OF_MONTH);
        int a_month = calendar.get(Calendar.MONTH);
        calendar.set(Calendar.DAY_OF_MONTH,(calendar.get(Calendar.DAY_OF_MONTH)+1));
        int b_day = calendar.get(Calendar.DAY_OF_MONTH);
        int b_month = calendar.get(Calendar.MONTH);*/
        //Toast.makeText(context,difference+"!!!!"+a_day+"|"+a_month+"|||||"+b_day+"|"+b_month,Toast.LENGTH_LONG).show();
        //alarmMgr.setInexactRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, PendingIntent.getBroadcast(context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT));
        //alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, PendingIntent.getBroadcast(context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT));
        //alarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTime, PendingIntent.getBroadcast(context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT));
        // Enable {@code SampleBootReceiver} to automatically restart the alarm when the
        // device is rebooted.
        //calendar.getTimeInMillis()

        if(Build.VERSION.SDK_INT < 23){
            if(Build.VERSION.SDK_INT >= 19){
                alarmMgr.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), PendingIntent.getBroadcast(context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT));
            }
            else{
                alarmMgr.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), PendingIntent.getBroadcast(context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT));
            }
        }
        else{
            alarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), PendingIntent.getBroadcast(context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT));
        }
        ComponentName receiver = new ComponentName(context, BootReciever.class);
        PackageManager pm = context.getPackageManager();

        pm.setComponentEnabledSetting(receiver,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP);
        //System.out.println("Enabling Boot Receiver");
    }

    /*public void setAlarm(Context context, int hour, int minute) {
        Long alarmTime = new GregorianCalendar().getTimeInMillis()+2*1000;
        alarmMgr = (AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, SchedularReciever.class);
        alarmIntent = PendingIntent.getBroadcast(context, 0, intent, 0);

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        // Set the alarm's trigger time to 8:30 a.m.
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        alarmMgr.setInexactRepeating(AlarmManager.RTC_WAKEUP, alarmTime,60*1000,PendingIntent.getBroadcast(context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT));

        // Enable {@code SampleBootReceiver} to automatically restart the alarm when the
        // device is rebooted.
        ComponentName receiver = new ComponentName(context, BootReciever.class);
        PackageManager pm = context.getPackageManager();

        pm.setComponentEnabledSetting(receiver,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP);
    }*/


}
