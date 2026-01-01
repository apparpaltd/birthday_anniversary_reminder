package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.support.v4.app.NotificationCompat;
import android.support.v4.app.NotificationManagerCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;
import java.util.Random;

/**
 * Created by Abhishek on 16-04-2019.
 */
public class FcmMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage){
        //String title = remoteMessage.getNotification().getTitle();
        Map<String,String> data = remoteMessage.getData();
        currentDayNotificationHandling(data.get("name"),data.get("occasion"),"No",data.get("contactNo"),data.get("smsData"));

    }

    public void currentDayNotificationHandling(String name,String occasion,String smsStatus,String contactNo, String smsData){
        //Toast.makeText(getActivity(),"currentDayNotificationHandling",Toast.LENGTH_LONG).show();
        Random random = new Random();
        int notiID =210+ random.nextInt();
        Intent mreInfoIntent = new Intent(getApplicationContext(), MoreInfoNotification.class);
        mreInfoIntent.putExtra("name",name);
        mreInfoIntent.putExtra("occasion",occasion);
        mreInfoIntent.putExtra("smsStatus",smsStatus);
        mreInfoIntent.putExtra("contactNo",contactNo);
        mreInfoIntent.putExtra("smsData", smsData);
        mreInfoIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        TaskStackBuilder taskStackBuilder = TaskStackBuilder.create(getApplicationContext());
        taskStackBuilder.addParentStack(MoreInfoNotification.class);
        taskStackBuilder.addNextIntent(mreInfoIntent);
        // PendingIntent pendingIntent = taskStackBuilder.getPendingIntent(0,PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent pendingIntent = taskStackBuilder.getPendingIntent(notiID,PendingIntent.FLAG_UPDATE_CURRENT);

       /* NotificationCompat.Builder mBuilder =
                (NotificationCompat.Builder) new NotificationCompat.Builder(getActivity())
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
        NotificationManager nmanager = (NotificationManager)getActivity().getSystemService(getActivity().NOTIFICATION_SERVICE);
        nmanager.notify(notiID, mBuilder.build());*/
        createNotificationChannel();
        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(getApplicationContext(),getString(R.string.channel_name))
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

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getApplicationContext());
        // notificationId is a unique int for each notification that you must define
        notificationManager.notify(notiID, mBuilder.build());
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
            NotificationManager notificationManager = getApplicationContext().getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
