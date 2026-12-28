package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;

import java.util.Calendar;
import java.util.GregorianCalendar;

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
        PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP, "AlarmSchedularReciever");
        wl.acquire();
        Intent intent1 = new Intent(context, TheService.class);
        intent1.putExtra("Flag","AlarmSchedularReciever");
        intent1.putExtra("name", intent.getStringExtra("name"));
        intent1.putExtra("occasion",intent.getStringExtra("occasion"));
        intent1.putExtra("contactNo",intent.getStringExtra("contactNo"));
        intent1.putExtra("smsData",intent.getStringExtra("smsData"));
        intent1.putExtra("sendSMSAutoFlag",intent.getStringExtra("sendSMSAutoFlag"));
        context.startService(intent1);
        wl.release();
    }

    public String setAlarm(Context context, String name, String occasion,String contactNo, String smsData, int hour, int minute, int count,String sendSMSAutoFlag) {
        Long alarmTime = new GregorianCalendar().getTimeInMillis()+20*1000;
        alarmMgr = (AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmSchedularReciever.class);
        intent.putExtra("name",name);
        intent.putExtra("occasion",occasion);
        intent.putExtra("contactNo",contactNo);
        intent.putExtra("smsData",smsData);
        intent.putExtra("sendSMSAutoFlag",sendSMSAutoFlag);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        alarmIntent = PendingIntent.getBroadcast(context, count, intent, flags);

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(new GregorianCalendar().getTimeInMillis());
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (alarmMgr != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmMgr.canScheduleExactAlarms()) {
                alarmMgr.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), alarmIntent);
            } else if(Build.VERSION.SDK_INT < 23){
                if(Build.VERSION.SDK_INT >= 19){
                    alarmMgr.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), alarmIntent);
                }
                else{
                    alarmMgr.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), alarmIntent);
                }
            }
            else{
                try {
                    alarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), alarmIntent);
                } catch (SecurityException e) {
                    alarmMgr.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), alarmIntent);
                }
            }
        }
        return "Done";
    }
}
