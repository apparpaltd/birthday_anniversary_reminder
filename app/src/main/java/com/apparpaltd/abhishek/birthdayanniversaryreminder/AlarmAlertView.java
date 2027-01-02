package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.app.NotificationManager;
import android.app.TimePickerDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.content.res.TypedArray;
import android.database.Cursor;
import android.graphics.Point;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.provider.Telephony;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Timer;
import java.util.TimerTask;

public class AlarmAlertView extends AppCompatActivity {

    private TextView textMessage,textMuteMessage;
    private Button btmCancel,btmWish,btmSnooze;
    private  MediaPlayer mMediaPlayer;
    private String menuItems[];
    private TypedArray menuIcons;
    private ArrayList<MenuItemDto> navDrawerItems;
    MenuAdapter adapter;
    static final int Dialog_z=2;
    static final int noti_id=200;
    static int backPressCount = 0;
    public static final  int MY_PERMISSIONS_REQUEST_CALL_PHONE = 13;
    int hour_x,minute_x,alarmHour,alarmMinute;
    AlarmSchedularReciever alarmSchedularReciever;
    Context context;
    String name="",occasion="",contactNo="",smsData="",sendSMSAutoFlag="";

    //for adds
    private AdView mAdView;
    SharedPreferences sharedPreferences = null;

    Boolean isInterstitialAddPopulated = false, isAppRatingDialogPopulated=false;
    int resumeCount = 0;
    Boolean isAddFree;
    private InterstitialAd mInterstitialAd;

    int notificationId = -1;

    public void stopRingtoneAndDismiss() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            if (notificationId != -1) {
                nm.cancel(notificationId);
            } else {
                nm.cancelAll();
            }
        }
        if (mMediaPlayer != null) {
            try {
                if (mMediaPlayer.isPlaying()) {
                    mMediaPlayer.stop();
                }
                mMediaPlayer.release();
            } catch (Exception ignored) {}
            mMediaPlayer = null;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alarm_alert_view);

        sharedPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);
        mAdView = (AdView) findViewById(R.id.adViewAlarmActivity);

        InterstitialAd.load(this, Common.interstitialAddUnit, new AdRequest.Builder().build(), new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                mInterstitialAd = interstitialAd;
            }
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                mInterstitialAd = null;
            }
        });

        mAdView.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                mAdView.setVisibility(View.VISIBLE);
                System.out.println("Inside onAdLoaded");
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                mAdView.setVisibility(View.GONE);
                System.out.println("Inside onAdFailedToLoad");
            }

        });

        isAddFree = sharedPreferences.getBoolean("isAddFree", false);
        Boolean isPremium = sharedPreferences.getBoolean("isPremium", false);
        if(isAddFree){
            System.out.println("AddRemove AlarmAlert Activity, Add not showing. isAddFree : "+isAddFree+" | isPremium : "+isPremium);
        }else{
            AdRequest adRequest = new AdRequest.Builder()
                    .build();
            mAdView.loadAd(adRequest);
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.BarkCyan));
            getWindow().setNavigationBarColor(ContextCompat.getColor(this, android.R.color.black));
        }
        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(false);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                    | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                stopRingtoneAndDismiss();
                finish();
            }
        });

        //System.out.println("In AlarmAlertView");
        context = getApplicationContext();
        textMessage=(TextView)findViewById(R.id.textAlarmMessage);
        textMuteMessage =(TextView)findViewById(R.id.textMuteMessage);
        btmCancel=(Button)findViewById(R.id.btmCancel);
        btmWish=(Button)findViewById(R.id.btmWish);
        btmSnooze=(Button)findViewById(R.id.btmSnooze);
        alarmSchedularReciever = new AlarmSchedularReciever();
        /*Bundle extras = getIntent().getExtras();
        name = extras.getString("name");
        occasion = extras.getString("occasion");
        contactNo = extras.getString("contactNo");
        smsData = extras.getString("smsData");
        sendSMSAutoFlag = extras.getString("sendSMSAutoFlag");*/
        Intent extras = getIntent();
        name = extras.getStringExtra("name");
        occasion = extras.getStringExtra("occasion");
        contactNo = extras.getStringExtra("contactNo");
        smsData = extras.getStringExtra("smsData");
        sendSMSAutoFlag = extras.getStringExtra("sendSMSAutoFlag");
        notificationId = extras.getIntExtra("notificationId", -1);
        textMessage.setText("Hi its " + name + "'s " + occasion + " today.Wish " + name + " a sweet " + occasion + ".");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(name + "'s " + occasion);
        }
        DataBaseHelper dataBaseHelper = new DataBaseHelper(AlarmAlertView.this);
        Cursor cursor = dataBaseHelper.getRingTonePath();
        String path = "Default";
        Uri alarmUri;
        while (cursor.moveToNext()){
            path = cursor.getString(0);
            //System.out.println("Path :: "+path);
        }

        //Getting value from database to check if Alarm muted
        DataBaseHelper db = new DataBaseHelper(AlarmAlertView.this);
        Cursor cursor1 = db.getConfigParamValue("MuteAllAlarm");
        String paramValue="No";
        while(cursor1.moveToNext()) {
            paramValue = cursor1.getString(0);
        }
        boolean muteAlarm = false;
        if("Yes".equalsIgnoreCase(paramValue)){
            System.out.println("All Alarm Muted from setting");
            muteAlarm = true;
        }
        if (notificationId != -1) {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.cancel(notificationId);
            }
        }
        if(!muteAlarm){
            playAlarmTone(path);
        }else{
            System.out.println("Alarm is Muted from setting");
            textMuteMessage.setVisibility(View.VISIBLE);
            textMuteMessage.setText("Alarm is muted from Setting.");
        }

        btmWish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopRingtoneAndDismiss();
                menuItems = getResources().getStringArray(R.array.popup_menu);
                menuIcons = getResources().obtainTypedArray(R.array.popup_icon_array);
                navDrawerItems = new ArrayList<MenuItemDto>();
                navDrawerItems.add(new MenuItemDto(menuIcons.getResourceId(0, -1), menuItems[0]));
                //System.out.println("sendSMSAutoFlag : "+sendSMSAutoFlag);
                if(!"Yes".equalsIgnoreCase(sendSMSAutoFlag)) {
                    navDrawerItems.add(new MenuItemDto(menuIcons.getResourceId(1, -1), menuItems[1]));
                }
                navDrawerItems.add(new MenuItemDto(menuIcons.getResourceId(2, -1), menuItems[2]));
                // Recycle the typed array
                menuIcons.recycle();

                adapter = new MenuAdapter(getApplicationContext(),
                        navDrawerItems);

                AlertDialog.Builder builder = new AlertDialog.Builder(AlarmAlertView.this);
                builder.setTitle("Select One")
                        .setAdapter(adapter, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                // The 'which' argument contains the index position
                                // of the selected item
                                switch (which) {
                                    case 0:
                                        performWishActionWithAd(() -> call());
                                        break;
                                    case 1:
                                        if (!"Yes".equalsIgnoreCase(sendSMSAutoFlag)) {
                                            performWishActionWithAd(() -> sms());
                                        } else {
                                            performWishActionWithAd(() -> whatsapp());
                                        }
                                        break;
                                    case 2:
                                        performWishActionWithAd(() -> whatsapp());
                                        break;
                                }
                                //Toast.makeText(AlarmAlertView.this, "You Clicked : " + which, Toast.LENGTH_SHORT).show();
                            }
                        });
                AlertDialog alert = builder.create();
                alert.setOnShowListener(new DialogInterface.OnShowListener() {
                    @Override
                    public void onShow(DialogInterface dialog) {
                        Window view = ((AlertDialog)dialog).getWindow();
                        if(Build.VERSION.SDK_INT > Build.VERSION_CODES.KITKAT) {
                            view.setBackgroundDrawableResource(R.color.popupbcg);
                        }

                        int measuredWidth = 0;
                        int measuredHeight = 0;
                        WindowManager w = getWindowManager();

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB_MR2) {
                            Point size = new Point();
                            w.getDefaultDisplay().getSize(size);
                            measuredWidth = size.x;
                            measuredHeight = size.y;
                        } else {
                            Display d = w.getDefaultDisplay();
                            measuredWidth = d.getWidth();
                            measuredHeight = d.getHeight();
                        }
                        //System.out.println("Width :: "+measuredWidth+" Height :: "+measuredHeight);
                        int width = (int)(measuredWidth*0.75);
                        view.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
                    }
                });
                alert.show();
            }
        });

        btmCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopRingtoneAndDismiss();
                openHomeActivity();
            }
        });

        Timer stopAlarmTimer = new Timer();
        stopAlarmTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                stopRingtoneAndDismiss();
            }
        }, 40000);

        btmSnooze.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopRingtoneAndDismiss();
                showSnoozeOptions();
            }
        });
    }

    private void performWishActionWithAd(Runnable wishAction) {
        KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        boolean isLocked = km != null && km.isKeyguardLocked();

        if (!isAddFree && !isInterstitialAddPopulated && mInterstitialAd != null && !isLocked) {
            isInterstitialAddPopulated = true;
            mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    mInterstitialAd = null;
                    wishAction.run();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull com.google.android.gms.ads.AdError adError) {
                    mInterstitialAd = null;
                    wishAction.run();
                }
            });
            mInterstitialAd.show(AlarmAlertView.this);
        } else {
            wishAction.run();
        }
    }

    private void showSnoozeOptions() {
        String[] options = {"5 Minutes", "10 Minutes", "15 Minutes", "30 Minutes", "Custom Time..."};
        AlertDialog.Builder builder = new AlertDialog.Builder(AlarmAlertView.this);
        builder.setTitle("Snooze Alarm")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            snoozeForMinutes(5);
                            break;
                        case 1:
                            snoozeForMinutes(10);
                            break;
                        case 2:
                            snoozeForMinutes(15);
                            break;
                        case 3:
                            snoozeForMinutes(30);
                            break;
                        case 4:
                            Calendar cal = Calendar.getInstance();
                            TimePickerDialog timePickerDialog = new TimePickerDialog(
                                    AlarmAlertView.this,
                                    (view, hourOfDay, minute) -> {
                                        Calendar target = Calendar.getInstance();
                                        target.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                        target.set(Calendar.MINUTE, minute);
                                        target.set(Calendar.SECOND, 0);
                                        target.set(Calendar.MILLISECOND, 0);

                                        long now = System.currentTimeMillis();
                                        if (target.getTimeInMillis() <= now) {
                                            Toast.makeText(AlarmAlertView.this, "Please select future time", Toast.LENGTH_LONG).show();
                                            showSnoozeOptions();
                                            return;
                                        }

                                        long diffMillis = target.getTimeInMillis() - now;
                                        long minutes = (diffMillis + 59999L) / 60000L;

                                        int snoozeReqCode = (int) (System.currentTimeMillis() & 0xfffffff);
                                        alarmSchedularReciever.setAlarmByMillis(
                                                AlarmAlertView.this, name, occasion, contactNo, smsData,
                                                target.getTimeInMillis(), snoozeReqCode, sendSMSAutoFlag);

                                        String timeMsg = minutes == 1 ? "1 minute" : minutes + " minutes";
                                        Toast.makeText(AlarmAlertView.this, "Alarm will ring again in " + timeMsg, Toast.LENGTH_LONG).show();
                                        finish();
                                    },
                                    cal.get(Calendar.HOUR_OF_DAY),
                                    cal.get(Calendar.MINUTE),
                                    false
                            );
                            timePickerDialog.setTitle("Snooze To");
                            timePickerDialog.show();
                            break;
                    }
                });
        builder.show();
    }

    private void snoozeForMinutes(int minutes) {
        long triggerAtMillis = System.currentTimeMillis() + (minutes * 60L * 1000L);
        int snoozeReqCode = (int) (System.currentTimeMillis() & 0xfffffff);
        alarmSchedularReciever.setAlarmByMillis(
                AlarmAlertView.this, name, occasion, contactNo, smsData,
                triggerAtMillis, snoozeReqCode, sendSMSAutoFlag);
        String timeMsg = minutes == 1 ? "1 minute" : minutes + " minutes";
        Toast.makeText(AlarmAlertView.this, "Alarm will ring again in " + timeMsg, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (mMediaPlayer != null) {
            try {
                if (mMediaPlayer.isPlaying()) {
                    mMediaPlayer.stop();
                }
                mMediaPlayer.release();
            } catch (Exception e) {
                // Ignore
            }
            mMediaPlayer = null;
        }
        name = intent.getStringExtra("name");
        occasion = intent.getStringExtra("occasion");
        contactNo = intent.getStringExtra("contactNo");
        smsData = intent.getStringExtra("smsData");
        sendSMSAutoFlag = intent.getStringExtra("sendSMSAutoFlag");
        notificationId = intent.getIntExtra("notificationId", -1);
        if (notificationId != -1) {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.cancel(notificationId);
            }
        }
        if (textMessage != null) {
            textMessage.setText("Hi its " + name + "'s " + occasion + " today.Wish " + name + " a sweet " + occasion + ".");
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(name + "'s " + occasion);
        }
        DataBaseHelper dataBaseHelper = new DataBaseHelper(AlarmAlertView.this);
        Cursor cursor = dataBaseHelper.getRingTonePath();
        String path = "Default";
        while (cursor.moveToNext()) {
            path = cursor.getString(0);
        }
        cursor.close();
        Cursor muteCursor = dataBaseHelper.getConfigParamValue("MuteAllAlarm");
        boolean muteAlarm = false;
        if (muteCursor != null) {
            while (muteCursor.moveToNext()) {
                if ("Yes".equalsIgnoreCase(muteCursor.getString(0))) {
                    muteAlarm = true;
                }
            }
            muteCursor.close();
        }
        if (!muteAlarm) {
            playAlarmTone(path);
        }
    }

    private void playAlarmTone(String path) {
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        final AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null && audioManager.getStreamVolume(AudioManager.STREAM_RING) == 0) {
            return;
        }

        try {
            if (mMediaPlayer != null) {
                mMediaPlayer.release();
                mMediaPlayer = null;
            }

            mMediaPlayer = new MediaPlayer();
            mMediaPlayer.setAudioStreamType(AudioManager.STREAM_RING);
            mMediaPlayer.setAudioAttributes(audioAttributes);

            if ("Default".equalsIgnoreCase(path) || path == null || path.isEmpty()) {
                AssetFileDescriptor afd = getResources().openRawResourceFd(R.raw.dafaulttone);
                if (afd != null) {
                    mMediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                    afd.close();
                } else {
                    mMediaPlayer.setDataSource(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE));
                }
            } else {
                try {
                    Uri alarmUri = Uri.parse(path);
                    mMediaPlayer.setDataSource(this, alarmUri);
                } catch (Exception e) {
                    AssetFileDescriptor afd = getResources().openRawResourceFd(R.raw.dafaulttone);
                    if (afd != null) {
                        mMediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                        afd.close();
                    }
                }
            }

            mMediaPlayer.setLooping(true);
            mMediaPlayer.prepare();
            mMediaPlayer.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sms(){
        Uri uri = Uri.parse("sms:"+contactNo);
        Intent intent = new Intent();
        intent.setData(uri);
        intent.putExtra(Intent.EXTRA_TEXT, "extra text");
        intent.putExtra("sms_body", smsData);
        intent.putExtra("address", contactNo);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            intent.setAction(Intent.ACTION_SENDTO);
            String defaultSmsPackageName = Telephony.Sms.getDefaultSmsPackage(AlarmAlertView.this);
            if(defaultSmsPackageName != null) {
                intent.setPackage(defaultSmsPackageName);
            }
        } else {
            intent.setAction(Intent.ACTION_VIEW);
            intent.setType("vnd.android-dir/mms-sms");
        }
        startActivity(intent);
        //for closing activity
        //finish();
    }

    public void call(){
        if("".equalsIgnoreCase(contactNo) || contactNo == null) {
            try{
                Intent i = new Intent();
                i.setComponent(new ComponentName("com.android.contacts", "com.android.contacts.DialtactsContactsEntryActivity"));
                i.setAction("android.intent.action.MAIN");
                i.addCategory("android.intent.category.LAUNCHER");
                i.addCategory("android.intent.category.DEFAULT");
                startActivity(i);
            }catch(Exception e){
                Intent i1 = new Intent();
                i1.setAction(Intent.ACTION_VIEW);
                i1.setData(Uri.parse("content://contacts/people/"));
                startActivity(i1);
            }
            Toast.makeText(AlarmAlertView.this,"Contact not saved, Please select and call",Toast.LENGTH_LONG).show();
            //for closing activity
            //finish();
        }
        else {
            if (ContextCompat.checkSelfPermission(AlarmAlertView.this, Manifest.permission.CALL_PHONE)
                    != PackageManager.PERMISSION_GRANTED) {
                AlertDialog.Builder alert_builder = new AlertDialog.Builder(AlarmAlertView.this);
                alert_builder.setTitle("Call Permission Required");
                alert_builder.setMessage("To make direct calls from the app, Call Phone permission is required.\n\n" +
                        "• Tap 'Grant' to request permission.\n" +
                        "• Tap 'App Settings' if permission was disabled.\n" +
                        "• Tap 'Use Dialer' to open phone dialer instead.")
                        .setCancelable(true)
                        .setPositiveButton("Grant", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                ActivityCompat.requestPermissions(AlarmAlertView.this,
                                        new String[]{Manifest.permission.CALL_PHONE},
                                        MY_PERMISSIONS_REQUEST_CALL_PHONE);
                            }
                        })
                        .setNeutralButton("App Settings", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                try {
                                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                                    intent.setData(uri);
                                    startActivity(intent);
                                } catch (Exception e) {
                                    Toast.makeText(AlarmAlertView.this, "Unable to open settings", Toast.LENGTH_SHORT).show();
                                }
                            }
                        })
                        .setNegativeButton("Use Dialer", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                                Intent intent = new Intent(Intent.ACTION_DIAL);
                                intent.setData(Uri.parse("tel:" + contactNo));
                                startActivity(intent);
                            }
                        });
                AlertDialog alert = alert_builder.create();
                alert.show();
            } else {
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + contactNo));
                startActivity(callIntent);
            }
        }
    }

    public void whatsapp(){
        String cleanContactNo = contactNo != null ? contactNo.replace("+", "").replace(" ", "").trim() : "";
        String message = (smsData != null && !smsData.isEmpty()) ? smsData : ".";
        PackageManager pm = getPackageManager();
        try {
            pm.getPackageInfo("com.whatsapp", PackageManager.GET_META_DATA);
            Intent waIntent;
            if (!cleanContactNo.isEmpty()) {
                String url = "https://api.whatsapp.com/send?phone=" + cleanContactNo + "&text=" + Uri.encode(message);
                waIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            } else {
                waIntent = new Intent(Intent.ACTION_SEND);
                waIntent.setType("text/plain");
                waIntent.putExtra(Intent.EXTRA_TEXT, message);
                waIntent.setPackage("com.whatsapp");
            }
            startActivity(waIntent);
        } catch (PackageManager.NameNotFoundException e) {
            Toast.makeText(this, "WhatsApp not Installed", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Intent waIntent = new Intent(Intent.ACTION_SEND);
            waIntent.setType("text/plain");
            waIntent.putExtra(Intent.EXTRA_TEXT, message);
            waIntent.setPackage("com.whatsapp");
            try {
                startActivity(waIntent);
            } catch (Exception ex) {
                Toast.makeText(this, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        //System.out.println("Inside onRequestPermissionsResult in MoreInfoNotification");
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_CALL_PHONE: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    //System.out.println("permission granted in MoreInfoNotification");
                    // permission was granted, yay! Do the
                    // contacts-related task you need to do.
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(Uri.parse("tel:"+contactNo));
                    startActivity(callIntent);
                    //for closing activity
                    finish();
                } else {
                    //System.out.println("Permission denied in MoreInfoNotification");
                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                    Toast.makeText(AlarmAlertView.this,"Permission denied",Toast.LENGTH_LONG).show();
                }
                return;
            }

            // other 'case' lines to check for other
            // permissions this app might request
        }
    }

    public static DisplayMetrics getDeviceMetrics(Context context){
        DisplayMetrics metrics = new DisplayMetrics();
        WindowManager wm = (WindowManager)context.getSystemService(context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        display.getMetrics(metrics);
        return metrics;
    }

    @Override
    protected void onResume() {
        super.onResume();
        Boolean rateApp = sharedPreferences.getBoolean("rateApp", true);
        if(rateApp && resumeCount>1 && !isAppRatingDialogPopulated && !isInterstitialAddPopulated){
            appRater();
            isAppRatingDialogPopulated=true;
        }else{
            resumeCount++;
        }
    }

    private void openHomeActivity(){
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("AddNewItemFlag", 1);
        startActivity(intent);
        finish();
    }

    public void appRater(){
        AlertDialog.Builder alert = new AlertDialog.Builder(
                this, R.style.StackedAlertDialogStyle);
        alert.setTitle("Rate This App");
        //alert.setIcon(R.mipmap.ic_launcher); //app icon here
        alert.setMessage("Enjoying this app, Please take a moment to rate it. It won't take more than 60 seconds. Thank you for your support!");

        alert.setNeutralButton("No, Thanks",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int whichButton) {
                        cancelRatingAndPreminum("rateApp");
                        //dialog.cancel();
                    }
                });

        alert.setNegativeButton("Remind later", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        alert.setPositiveButton("Rate it",
                new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int which) {

                        final String appName = getApplicationContext().getPackageName();
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW,
                                    Uri.parse("market://details?id="
                                            + appName)));
                        } catch (android.content.ActivityNotFoundException anfe) {
                            startActivity(new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("http://play.google.com/store/apps/details?id="
                                            + appName)));
                        }
                        cancelRatingAndPreminum("rateApp");
                    }
                });
        alert.show();
    }

    public void cancelRatingAndPreminum(String input){
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("rateApp", false);
        editor.commit();
    }

    @Override
    protected void onUserLeaveHint() {
        stopRingtoneAndDismiss();
        super.onUserLeaveHint();
    }
}
