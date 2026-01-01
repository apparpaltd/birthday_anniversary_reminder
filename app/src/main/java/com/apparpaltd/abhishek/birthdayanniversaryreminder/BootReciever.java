package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Created by Abhishek on 3/29/2016.
 */
public class BootReciever extends BroadcastReceiver {
    SchedularReciever alarm = new SchedularReciever();
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("android.intent.action.BOOT_COMPLETED"))
        {
            //System.out.println("Enabling SchedularReciever in BootReciever");
            alarm.setAlarm(context);
        }
    }
}
