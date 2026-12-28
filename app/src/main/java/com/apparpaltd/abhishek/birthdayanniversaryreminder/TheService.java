package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.TaskStackBuilder;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.app.NotificationCompat;
import android.telephony.SmsManager;
import android.view.WindowManager;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;


/**
 * Created by Abhishek on 3/1/2016.
 */
    public class TheService extends Service {

    final Calendar cal = Calendar.getInstance();
    public static Ringtone ringtone;
    public static final int MY_PERMISSIONS_REQUEST_SEND_SMS =12;
    public static MediaPlayer mMediaPlayer;
    AlarmSchedularReciever alarmSchedularReciever = new AlarmSchedularReciever();
    Common common;
    final class TheThread implements Runnable{
        int serviceID;
        TheThread(int serviceID){
            this.serviceID = serviceID;
        }

        @Override
        public void run() {
            synchronized (this) {
               // Toast.makeText(TheService.this, "Inside run", Toast.LENGTH_LONG).show();
                //System.out.println("Inside run");
                setAlarm_method();
                //stopSelf(serviceID);
               // String time = cal.get(Calendar.HOUR_OF_DAY) + ":" + cal.get(Calendar.MINUTE);
                //Boolean flag = true;
                /*while(flag) {
                    if (time.equalsIgnoreCase("13:57")) {
                        notification_method();
                        flag = false;
                    }
                }*/
             /*   DataBaseHelper dbh = new DataBaseHelper(TheService.this);
                Boolean flag = true;
                Cursor cursor = dbh.serviceData();
                int count = cursor.getCount();
                System.out.println(count);
            while(count>0) {
            while (cursor.moveToNext()) {
                    int alarm_day = cursor.getInt(6);
                    int alarm_month = cursor.getInt(7);
                    String alarm_time = cursor.getString(8);
                    String time = cal.get(Calendar.HOUR_OF_DAY) + ":" + cal.get(Calendar.MINUTE);
                    //Toast.makeText(TheService.this,alarm_day+"|"+alarm_month+"|"+alarm_time,Toast.LENGTH_LONG).show();
                    //System.out.println(alarm_day+"|"+alarm_month+"|"+alarm_time);
                    //System.out.println(cal.get(Calendar.DAY_OF_MONTH)+"|"+(cal.get(Calendar.MONTH)+1)+"|"+time);
                    if (true*//*(cal.get(Calendar.MONTH)+1) == alarm_month*//*) {
                        //Toast.makeText(TheService.this, "Alarm month = current Month", Toast.LENGTH_LONG).show();
                        // System.out.println("Alarm month = current Month");
                        if (true*//*cal.get(Calendar.DAY_OF_MONTH) == alarm_day*//*) {
                            //Toast.makeText(TheService.this, "Alarm Day = current Day", Toast.LENGTH_LONG).show();
                            //System.out.println("Alarm Day = current Day");
                            //System.out.println(alarm_time + " | " + time);
                            if(true*//*time.equalsIgnoreCase(alarm_time)*//*) {
                                //Toast.makeText(TheService.this, "Alarm Time = Current Time", Toast.LENGTH_LONG).show();
                                //System.out.println("Alarm Time = Current Time");
                                Intent intent = new Intent();
                                int pendingFlags = 0;
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                    pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
                                }
                                PendingIntent pintent = PendingIntent.getActivity(TheService.this, 0, intent, pendingFlags);
                                Notification noti = new Notification.Builder(TheService.this)
                                        .setTicker(cursor.getString(0))
                                        .setContentTitle(cursor.getString(1) + "'s " + cursor.getString(0))
                                        .setContentText("Hello its " + cursor.getString(1) + "'s " + cursor.getString(0) + " today")
                                        .setSmallIcon(R.mipmap.ic_launcher)
                                        .setContentIntent(pintent).getNotification();
                                noti.flags = Notification.FLAG_AUTO_CANCEL;
                                NotificationManager nmanager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                                nmanager.notify(count, noti);
                                count--;
                                flag = false;
                            }
                        }
                    }
            }
            }*/
                //stopSelf(serviceID);
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
    public void notification_method(){
        DataBaseHelper dbh = new DataBaseHelper(TheService.this);
        Boolean flag = true;
        Cursor cursor = dbh.serviceData();
        int count = cursor.getCount();
        int notiID;
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(new GregorianCalendar().getTimeInMillis());
        int day = cal.get(Calendar.DAY_OF_MONTH);
        if(day%2==0){
            notiID = day+0;
        }
        else{
            notiID = day+100;
        }
        //System.out.println(count);
        while(count>0) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(1);
                String occasion = cursor.getString(0);
                String contactNo = cursor.getString(9);
                String sendSMSAutoFlag = cursor.getString(10);
                String smsData = cursor.getString(11);
                String smsStatus = null;
                //System.out.println("NotiId = "+notiID);

                /*if("Yes".equalsIgnoreCase(sendSMSAutoFlag)){
                    if("".equalsIgnoreCase(contactNo) || contactNo == null){
                        //sms cant be send as contact no is not valid
                    }
                    else{
                        if("".equalsIgnoreCase(smsData) || smsData == null){
                            //SMS cant be send as SMS data is empty
                        }
                        else{
                            if (ContextCompat.checkSelfPermission(TheService.this, Manifest.permission.SEND_SMS)
                                    != PackageManager.PERMISSION_GRANTED) {

                                // No explanation needed, we can request the permission.
                                //System.out.println("Requesting for permission");
                                Intent intent = new Intent("com.example.abhishek.navigation_drawer.AutoSMS");
                                intent.putExtra("contactNo",contactNo);
                                intent.putExtra("smsData",smsData);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                                //System.out.println("BACK TO SERVICE");
                                //Start of generating notification as permission not granted
                                Intent mreInfoIntent = new Intent(this, MoreInfoNotification.class);
                                mreInfoIntent.putExtra("name",name);
                                mreInfoIntent.putExtra("occasion",occasion);
                                mreInfoIntent.putExtra("sendSMSAutoFlag","No");
                                mreInfoIntent.putExtra("contactNo",contactNo);
                                mreInfoIntent.putExtra("smsData",smsData);
                                mreInfoIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                TaskStackBuilder taskStackBuilder = TaskStackBuilder.create(this);
                                taskStackBuilder.addParentStack(MoreInfoNotification.class);
                                taskStackBuilder.addNextIntent(mreInfoIntent);
                                int pendingFlags1 = PendingIntent.FLAG_UPDATE_CURRENT;
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                    pendingFlags1 |= PendingIntent.FLAG_IMMUTABLE;
                                }
                                PendingIntent pendingIntent = taskStackBuilder.getPendingIntent(count, pendingFlags1);

                                NotificationCompat.Builder mBuilder =
                                        (NotificationCompat.Builder) new NotificationCompat.Builder(this)
                                                .setContentTitle("Sorry!!! Click to WISH")
                                                .setContentText("Message not sent to "+name+" as access denied.")
                                                .setDefaults(Notification.DEFAULT_SOUND)
                                                .setAutoCancel(true)
                                                .setContentIntent(pendingIntent);

                                if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP){
                                    mBuilder.setSmallIcon(R.drawable.icon2);
                                    mBuilder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
                                    mBuilder.setColor(getResources().getColor(R.color.IconColor));
                                }else{
                                    mBuilder.setSmallIcon(R.mipmap.ic_launcher);
                                }
                                NotificationManager nmanager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                                nmanager.notify(count, mBuilder.build());
                                //End of generating notification
                            }else {
                                //System.out.println("Permission already granted for SEND_SMS");
                                try {
                                    SmsManager smsManager;
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        smsManager = getSystemService(SmsManager.class);
                                    } else {
                                        smsManager = SmsManager.getDefault();
                                    }
                                    if (smsManager != null) {
                                        smsManager.sendTextMessage(contactNo, null, smsData, null, null);
                                    }
                                    ContentValues values = new ContentValues();
                                    values.put("address", contactNo);
                                    values.put("body", smsData);
                                    getContentResolver().insert(Uri.parse("content://sms/sent"), values);
                                    smsStatus = "send";
                                }catch (SecurityException se){
                                    //Security Exception handling for Android 8.0 and 8.1
                                    Intent mreInfoIntent = new Intent(this, MoreInfoNotification.class);
                                    mreInfoIntent.putExtra("name",name);
                                    mreInfoIntent.putExtra("occasion",occasion);
                                    mreInfoIntent.putExtra("sendSMSAutoFlag","No");
                                    mreInfoIntent.putExtra("contactNo",contactNo);
                                    mreInfoIntent.putExtra("smsData",smsData);
                                    mreInfoIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    TaskStackBuilder taskStackBuilder = TaskStackBuilder.create(this);
                                    taskStackBuilder.addParentStack(MoreInfoNotification.class);
                                    taskStackBuilder.addNextIntent(mreInfoIntent);
                                    int pendingFlags2 = PendingIntent.FLAG_UPDATE_CURRENT;
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        pendingFlags2 |= PendingIntent.FLAG_IMMUTABLE;
                                    }
                                    PendingIntent pendingIntent = taskStackBuilder.getPendingIntent(count, pendingFlags2);

                                    NotificationCompat.Builder mBuilder =
                                            (NotificationCompat.Builder) new NotificationCompat.Builder(this)
                                                    .setContentTitle("Sorry!!! Click to WISH")
                                                    .setContentText("Message not sent to "+name+" as access denied.")
                                                    .setDefaults(Notification.DEFAULT_SOUND)
                                                    .setAutoCancel(true)
                                                    .setContentIntent(pendingIntent);

                                    if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP){
                                        mBuilder.setSmallIcon(R.drawable.icon2);
                                        mBuilder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
                                        mBuilder.setColor(getResources().getColor(R.color.IconColor));
                                    }else{
                                        mBuilder.setSmallIcon(R.mipmap.ic_launcher);
                                    }
                                    NotificationManager nmanager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                                    nmanager.notify(count, mBuilder.build());
                                }
                            }
                        }

                    }
                }*/
                //Finish Sending SMS
                //Start generating notification
                /*Intent intent = new Intent();
                PendingIntent pintent = PendingIntent.getActivity(TheService.this, 0, intent, 0);
                Notification noti = new Notification.Builder(TheService.this)
                        .setTicker(cursor.getString(0))
                        .setContentTitle(name + "'s " + occasion)
                        .setContentText("Hello its " + name + "'s " + occasion + " today")
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentIntent(pintent).getNotification();
                noti.flags = Notification.FLAG_AUTO_CANCEL;*/
        Intent mreInfoIntent = new Intent(this, MoreInfoNotification.class);
        mreInfoIntent.putExtra("name",name);
        mreInfoIntent.putExtra("occasion",occasion);
        mreInfoIntent.putExtra("smsStatus",smsStatus);
        mreInfoIntent.putExtra("contactNo",contactNo);
        mreInfoIntent.putExtra("smsData",smsData);
        mreInfoIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        TaskStackBuilder taskStackBuilder = TaskStackBuilder.create(this);
        taskStackBuilder.addParentStack(MoreInfoNotification.class);
        taskStackBuilder.addNextIntent(mreInfoIntent);
                int pendingFlags3 = PendingIntent.FLAG_UPDATE_CURRENT;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    pendingFlags3 |= PendingIntent.FLAG_IMMUTABLE;
                }
                PendingIntent pendingIntent = taskStackBuilder.getPendingIntent(notiID, pendingFlags3);

                /*NotificationCompat.Builder mBuilder =
                        (NotificationCompat.Builder) new NotificationCompat.Builder(this)
                                .setContentTitle(name + "'s " + occasion)
                                .setContentText("Hello! Its " + name + "'s " + occasion + " today.")
                                .setDefaults(Notification.DEFAULT_SOUND)
                                .setAutoCancel(true)
                                .setContentIntent(pendingIntent);

                if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP){
                    mBuilder.setSmallIcon(R.drawable.icon2);
                    mBuilder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
                    mBuilder.setColor(getResources().getColor(R.color.IconColor));
                }else{
                    mBuilder.setSmallIcon(R.mipmap.ic_launcher);
                }
                NotificationManager nmanager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                nmanager.notify(notiID, mBuilder.build());*/

                createNotificationChannel();
                NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(this,getString(R.string.channel_name))
                                .setContentTitle(name + "'s " + occasion)
                                .setContentText("Hello! Its " + name + "'s " + occasion + " today.")
                                .setDefaults(Notification.DEFAULT_SOUND)
                                .setAutoCancel(true)
                                .setContentIntent(pendingIntent);

                if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP){
                    mBuilder.setSmallIcon(R.drawable.icon2);
                    mBuilder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
                    mBuilder.setColor(getResources().getColor(R.color.IconColor));
                }else{
                    mBuilder.setSmallIcon(R.mipmap.ic_launcher);
                }
                NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
                try {
                    notificationManager.notify(notiID, mBuilder.build());
                } catch (SecurityException ignored) {
                }

                notiID++;
                count--;
            }
        }
        //alarmSchedularReciever.setAlarm(TheService.this,"Abhishek","Birthday",0,0);
        //.setSmallIcon(getNotificationIcon())
    }

    @TargetApi(26)
    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.channel_name);
            String description = getString(R.string.channel_description);
            String CHANNEL_ID = getString(R.string.channel_id);
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            NotificationManager notificationManager = this.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    /*private int getNotificationIcon() {
        boolean useWhiteIcon = (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP);
        return useWhiteIcon ? R.drawable.icon2 : R.mipmap.ic_launcher;
    }*/

    public void setAlarm_method(){
        DataBaseHelper dbh = new DataBaseHelper(TheService.this);
        Boolean flag = true;
        Cursor cursor = dbh.alarmServiceData();
        int count = cursor.getCount();
        int notiID;
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(new GregorianCalendar().getTimeInMillis());
        int day = cal.get(Calendar.DAY_OF_MONTH);
        if(day%2==0){
            notiID = day+0;
        }
        else{
            notiID = day+100;
        }
        //System.out.println("In setAlarm_method count = "+count);
        while(count>0) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(1);
                String occasion = cursor.getString(0);
                String time = cursor.getString(8);
                String contactNo = cursor.getString(9);
                String sendSMSAutoFlag = cursor.getString(10);
                String smsData = cursor.getString(11);
                String time_arr[] = time.split(":");
                int hour = Integer.parseInt(time_arr[0]);
                int minute = Integer.parseInt(time_arr[1]);
                alarmSchedularReciever.setAlarm(TheService.this,name,occasion,contactNo,smsData,hour,minute,notiID,sendSMSAutoFlag);
                notiID++;
                count--;
            }
        }
    }

    public void month_event_count(int day, int month){
        System.out.println("in month_event_count");
        DataBaseHelper dbh = new DataBaseHelper(TheService.this);
        Cursor bdayCursor =  dbh.eventCount("Birthday", day, month);
        int birthday_count = bdayCursor.getCount();
        Cursor anniCursor =  dbh.eventCount("Anniversary", day, month);
        int anniversary_count = anniCursor.getCount();
        String msg ="";
        if(0==birthday_count & 0==anniversary_count){
            msg="Hi, There is no Birthday or Anniversary this month. Keep tracking.";
        }else
        if(birthday_count>0 & 0==anniversary_count){
            if(birthday_count==1){
                msg="Hi, There is 1 Birthday and 0 anniversary this month.";
            }else{
                msg="Hi, There are "+ birthday_count +" Birthdays and 0 anniversary this month.";
            }
        }else
        if(anniversary_count>0 & 0==birthday_count){
            if(birthday_count==1){
                msg="Hi, There is 1 anniversary and 0 Birthday this month.";
            }else{
                msg="Hi, There are "+ anniversary_count +" anniversaries and 0 Birthday this month.";
            }
        }else
        if(1==birthday_count & 1==anniversary_count){
            msg="Hi, There is 1 Birthday and 1 anniversary this month.";
        }
        else{
            msg="Hi, There are "+ birthday_count +" Birthdays and "+ anniversary_count +" anniversaries this month.";
        }
        eventCountNotification(msg);
    }

    //Current Day event notification handling
    public void eventCountNotification(String noti_text){
        Random random = new Random();
        int notiID =250+ random.nextInt();
        /*Intent mreInfoIntent = new Intent(TheService.this, MoreInfoNotification.class);
        mreInfoIntent.putExtra("eventMsg",noti_text);*/
        Intent mreInfoIntent = new Intent(TheService.this, MainActivity.class);
        mreInfoIntent.putExtra("eventMsg",noti_text);
        mreInfoIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        TaskStackBuilder taskStackBuilder = TaskStackBuilder.create(TheService.this);
        taskStackBuilder.addParentStack(MoreInfoNotification.class);
        taskStackBuilder.addNextIntent(mreInfoIntent);
        int pendingFlags4 = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags4 |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = taskStackBuilder.getPendingIntent(notiID, pendingFlags4);

        createNotificationChannel();
        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(TheService.this,getString(R.string.channel_name))
                        .setContentTitle("This month events count")
                        .setContentText(noti_text)
                        .setDefaults(Notification.DEFAULT_SOUND)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP){
            mBuilder.setSmallIcon(R.drawable.icon2);
            mBuilder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
            mBuilder.setColor(getResources().getColor(R.color.IconColor));
        }else{
            mBuilder.setSmallIcon(R.mipmap.ic_launcher);
        }

        /*NotificationManager nmanager = (NotificationManager)TheService.this.getSystemService(TheService.this.NOTIFICATION_SERVICE);
        nmanager.notify(notiID, mBuilder.build());*/

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        try {
            notificationManager.notify(notiID, mBuilder.build());
        } catch (SecurityException ignored) {
        }
    }

    public void setRingingAlarm(Context context, final String name, final String occasion, final String contactNo, final String smsData, final String sendSMSAutoFlag){
        /*MoreInfoNotification inst = MoreInfoNotification.instance();
        inst.setAlarmText("Alarm! Wake up! Wake up!");*/

        //this will sound the alarm tone
        //this will sound the alarm once, if you wish to
        //raise alarm in loop continuously then use MediaPlayer and setLooping(true)


        /*if (ContextCompat.checkSelfPermission(TheService.this, Manifest.permission.SYSTEM_ALERT_WINDOW)
                != PackageManager.PERMISSION_GRANTED) {*/
        if(true){
            DataBaseHelper db = new DataBaseHelper(TheService.this);
            Cursor cursor = db.getConfigParamValue("CancelAllAlarm");
            String paramValue="No";
            while(cursor.moveToNext()) {
                paramValue = cursor.getString(0);
            }
            if("Yes".equalsIgnoreCase(paramValue)){
                System.out.println("All Alarm cancelled from setting");
            }else{
                Intent intent = new Intent(TheService.this, AlarmAlertView.class);
                intent.putExtra("name", name);
                intent.putExtra("occasion", occasion);
                intent.putExtra("contactNo", contactNo);
                intent.putExtra("smsData", smsData);
                intent.putExtra("sendSMSAutoFlag", sendSMSAutoFlag);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        }else {
            //System.out.println("Permission granted for SYSTEM_ALERT_WINDOW in TheService");
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            }
        /*ringtone = RingtoneManager.getRingtone(context, alarmUri);
        ringtone.play();*/

            try {
                mMediaPlayer = new MediaPlayer();
                //mMediaPlayer.setDataSource(this, alarmUri);
                mMediaPlayer.setDataSource(this, Uri.parse("content://media/internal/audio/media/5"));
                final AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                if (audioManager.getStreamVolume(AudioManager.STREAM_RING) != 0) {
                    mMediaPlayer.setAudioStreamType(AudioManager.STREAM_RING);
                    mMediaPlayer.setLooping(true);
                    mMediaPlayer.prepare();
                    mMediaPlayer.start();
                }
            } catch(Exception e) {
            }

            AlertDialog.Builder alert_builder =  new AlertDialog.Builder(context);
            alert_builder.setMessage("Hi its "+name+"'s "+occasion+" today").setCancelable(false)
                    .setPositiveButton("Wish", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Intent intent = new Intent(TheService.this, MoreInfoNotification.class);
                            intent.putExtra("name", name);
                            intent.putExtra("occasion", occasion);
                            intent.putExtra("contactNo", contactNo);
                            intent.putExtra("smsData", smsData);
                            intent.putExtra("sendSMSAutoFlag", sendSMSAutoFlag);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            //ringtone.stop();
                            mMediaPlayer.stop();
                            startActivity(intent);
                        }
                    }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    //ringtone.stop();
                    mMediaPlayer.stop();
                    dialog.cancel();
                }
            });
            AlertDialog alert = alert_builder.create();
            alert.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
            alert.setTitle(name + "'s " + occasion);
            alert.show();
            Timer stopAlarmTimer = new Timer();
            stopAlarmTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    /*if (ringtone.isPlaying()) {
                        ringtone.stop();
                    }*/
                    if (mMediaPlayer.isPlaying()) {
                        mMediaPlayer.stop();
                    }
                }
            }, 40000);
        }

    }

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String serviceFlag = intent.getStringExtra("Flag");
        if("SchedulerReceiver".equalsIgnoreCase(serviceFlag)) {
            System.out.println("SchedulerReceiver");
            Thread thread = new Thread(new TheThread(startId));
            thread.start();
            //Toast.makeText(TheService.this,serviceFlag,Toast.LENGTH_LONG).show();
            notification_method();
            final Calendar cal = Calendar.getInstance();
            int month_x = cal.get(Calendar.MONTH)+1;
            int day_x = cal.get(Calendar.DAY_OF_MONTH);
            //For Event Count on 1st day of month
            if(1==day_x){
                month_event_count(day_x,month_x);
            }
            //For Automatically backup data to device storage
            if(0==(day_x%7)){
                DataBaseHelper db = new DataBaseHelper(TheService.this);
                Cursor cursor = db.getConfigParamValue("AutomaticBackup");
                String paramValue="No";
                while(cursor.moveToNext()) {
                    paramValue = cursor.getString(0);
                }
                if("Yes".equalsIgnoreCase(paramValue)){
                    Intent intent1 = new Intent(TheService.this, BackgroundService.class);
                    intent1.setAction("exportToSDCard");
                    intent1.putExtra("method", "Automatic");
                    startService(intent1);
                }
            }
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            stopSelf(startId);
        }
        else{
            if("AlarmSchedularReciever".equalsIgnoreCase(serviceFlag)){
                System.out.println("AlarmSchedularReciever");
                String name = intent.getStringExtra("name");
                String occasion = intent.getStringExtra("occasion");
                String contactNo = intent.getStringExtra("contactNo");
                String smsData = intent.getStringExtra("smsData");
                String sendSMSAutoFlag = intent.getStringExtra("sendSMSAutoFlag");
                //Toast.makeText(TheService.this,serviceFlag+"|"+name+"|"+occasion,Toast.LENGTH_LONG).show();
                setRingingAlarm(TheService.this,name,occasion,contactNo,smsData,sendSMSAutoFlag);
                stopSelf(startId);
            }
        }
        return START_STICKY;
    }

    /*public void importFromContacts(){
        ContentResolver cr = getContentResolver();
        Cursor cur = cr.query(ContactsContract.Contacts.CONTENT_URI, null, null, null, null);
        System.out.println("Inside Onclick");
        Integer insertCount =0;
        common = new Common();
        //Toast.makeText(getActivity(),"Inside Onclick",Toast.LENGTH_LONG).show();
        if (cur.getCount() > 0) {
            System.out.println("cur.getCount() : "+cur.getCount());
            while (cur.moveToNext()) {
                String id = cur.getString(cur.getColumnIndex(ContactsContract.Contacts._ID));
                String name = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
                ContentResolver bd = getContentResolver();
                Cursor bdc = bd.query(android.provider.ContactsContract.Data.CONTENT_URI, new String[] { ContactsContract.CommonDataKinds.Event.DATA }, android.provider.ContactsContract.Data.CONTACT_ID+" = "+id+" AND "+ ContactsContract.Data.MIMETYPE+" = '"+ ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE+"' AND "+ ContactsContract.CommonDataKinds.Event.TYPE+" = "+ ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY, null, android.provider.ContactsContract.Data.DISPLAY_NAME);
                if (bdc.getCount() > 0) {
                    System.out.println("bdc.getCount() : " + bdc.getCount());
                    while (bdc.moveToNext()) {
                        String birth_date = bdc.getString(0);
                        String birth_array[] = birth_date.split("-");
                        String DOB = Integer.parseInt(birth_array[2])+"-"+common.getMonth(Integer.parseInt(birth_array[1]));
                        System.out.println("Birthday date : "+birth_date +" Name : "+name+ " Ocassion :  Birthday");
                        DataBaseHelper dataBaseHelper = new DataBaseHelper(TheService.this);
                        Cursor cursor = dataBaseHelper.eventCountForSyncing("Birthday",name,DOB,Integer.parseInt(birth_array[2]),Integer.parseInt(birth_array[1]),Integer.parseInt(birth_array[2]),Integer.parseInt(birth_array[1]));
                        int count = cursor.getCount();
                        System.out.println("Count of Duplicate : "+count);
                        if(count==0) {
                            //start
                            String cNumber="";
                            String hasPhone =
                                    cur.getString(cur.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER));
                            if (hasPhone.equalsIgnoreCase("1")) {
                                Cursor phones = getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                                        ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id, null, null);
                                phones.moveToFirst();
                                cNumber = phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                                cNumber = cNumber.replaceAll(" ","");
                                System.out.println("cNumber :" + cNumber);
                                //Toast.makeText(getApplicationContext(), cNumber, Toast.LENGTH_SHORT).show();
                            }
                            //End
                            dataBaseHelper.addData("Birthday", name, DOB, Integer.parseInt(birth_array[2]), Integer.parseInt(birth_array[1]), "Yes", Integer.parseInt(birth_array[2]), Integer.parseInt(birth_array[1]), "0:0", cNumber, "No", "");
                            insertCount++;
                        }
                        //Toast.makeText(getActivity(),"Birthday date : "+birthday,Toast.LENGTH_LONG).show();
                        // now "id" is the user's unique ID, "name" is his full name and "birthday" is the date and time of his birth
                    }
                }
                bdc.close();
            }
            if(insertCount<2){
                Toast.makeText(TheService.this,insertCount+" Event Imported",Toast.LENGTH_LONG).show();
            } else{
                Toast.makeText(TheService.this,insertCount+" Events Imported",Toast.LENGTH_LONG).show();
            }
        }
        cur.close();
    }*/

    @Override
    public void onDestroy() {
        //Toast.makeText(TheService.this,"Service Destoried",Toast.LENGTH_LONG).show();
    }


    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
