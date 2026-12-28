package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.TypedArray;
import android.database.Cursor;
import android.graphics.Point;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.provider.Telephony;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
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

        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.LOLLIPOP){
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(getResources().getColor(R.color.BarkCyan));
        }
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
        textMessage.setText("Hi its " + name + "'s " + occasion + " today.Wish " + name + " a sweet " + occasion + ".");
        getSupportActionBar().setTitle(name + "'s " + occasion);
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
        if(!muteAlarm){
            if("Default".equalsIgnoreCase(path)){
                //Playing file from row folder
                try{
                    mMediaPlayer = MediaPlayer.create(AlarmAlertView.this, R.raw.dafaulttone);
                    final AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                    if (audioManager.getStreamVolume(AudioManager.STREAM_RING) != 0) {
                        mMediaPlayer.setLooping(true);
                        mMediaPlayer.start();
                    }
                }catch(Exception e1){
                    //Exception occurred while playing file from row folder
                    //playing Default Alarm Tone
                    alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                    if (alarmUri == null) {
                        alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
                    }
                    try {
                        mMediaPlayer = new MediaPlayer();
                        mMediaPlayer.setDataSource(this, alarmUri);
                        final AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                        if (audioManager.getStreamVolume(AudioManager.STREAM_RING) != 0) {
                            mMediaPlayer.setAudioStreamType(AudioManager.STREAM_RING);
                            mMediaPlayer.setLooping(true);
                            mMediaPlayer.prepare();
                            mMediaPlayer.start();
                        }
                    } catch(Exception e) {
                        //System.out.println("Exception :: "+e2);
                        e.printStackTrace();
                    }
                }
            }else{
                //playing Custom Alarm tone
                alarmUri = Uri.parse(path);
                //System.out.println("parsed uri  :: "+alarmUri.toString());
                try {
                    mMediaPlayer = new MediaPlayer();
                    mMediaPlayer.setDataSource(this, alarmUri);
                    final AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                    if (audioManager.getStreamVolume(AudioManager.STREAM_RING) != 0) {
                        mMediaPlayer.setAudioStreamType(AudioManager.STREAM_RING);
                        mMediaPlayer.setLooping(true);
                        mMediaPlayer.prepare();
                        mMediaPlayer.start();
                    }
                } catch(Exception e) {
                    //Exception occurred while playing custom Alarm Tone
                    //playing Default Alarm Tone from raw folder
                    try{
                        mMediaPlayer = MediaPlayer.create(AlarmAlertView.this, R.raw.dafaulttone);
                        final AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                        if (audioManager.getStreamVolume(AudioManager.STREAM_RING) != 0) {
                            mMediaPlayer.setLooping(true);
                            mMediaPlayer.start();
                        }
                    }catch(Exception e1){
                        //Exception occurred while playing file from row folder
                        //playing Default Alarm Tone
                        alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                        if (alarmUri == null) {
                            alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
                        }
                        try {
                            mMediaPlayer = new MediaPlayer();
                            mMediaPlayer.setDataSource(this, alarmUri);
                            final AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                            if (audioManager.getStreamVolume(AudioManager.STREAM_RING) != 0) {
                                mMediaPlayer.setAudioStreamType(AudioManager.STREAM_RING);
                                mMediaPlayer.setLooping(true);
                                mMediaPlayer.prepare();
                                mMediaPlayer.start();
                            }
                        } catch(Exception e2) {
                            //System.out.println("Exception :: "+e2);
                            e.printStackTrace();
                        }
                    }
                }
            }
        }else{
            System.out.println("Alarm is Muted from setting");
            textMuteMessage.setVisibility(View.VISIBLE);
            textMuteMessage.setText("Alarm is muted from Setting.");
        }

        btmWish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (null!=mMediaPlayer && mMediaPlayer.isPlaying()) {
                    mMediaPlayer.stop();
                }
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
                                        call();
                                        break;
                                    case 1:
                                        if (!"Yes".equalsIgnoreCase(sendSMSAutoFlag)) {
                                            sms();
                                        } else {
                                            whatsapp();
                                        }
                                        break;
                                    case 2:
                                        whatsapp();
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
                //Creating the instance of PopupMenu
                /*PopupMenu popup = new PopupMenu(AlarmAlertView.this, btmWish);
                mMediaPlayer.stop();
                //Inflating the Popup using xml file
                popup.getMenuInflater().inflate(R.menu.menu_alarm_alert_view, popup.getMenu());

                //registering popup with OnMenuItemClickListener
                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    public boolean onMenuItemClick(MenuItem item) {
                        Toast.makeText(AlarmAlertView.this,"You Clicked : " + item.getTitle(),Toast.LENGTH_SHORT).show();
                        return true;
                    }
                });

                popup.show();*///showing popup menu

                /*Intent intent = new Intent("com.example.abhishek.navigation_drawer.MoreInfoNotification");
                intent.putExtra("name", name);
                intent.putExtra("occasion", occasion);
                intent.putExtra("contactNo", contactNo);
                intent.putExtra("smsData", smsData);
                intent.putExtra("sendSMSAutoFlag", sendSMSAutoFlag);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                //ringtone.stop();
                mMediaPlayer.stop();
                startActivity(intent);
                //finish();*/
            }
        });

        btmCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null!=mMediaPlayer && mMediaPlayer.isPlaying()) {
                    mMediaPlayer.stop();
                }
                if(!isAddFree && !isInterstitialAddPopulated && mInterstitialAd != null){
                    mInterstitialAd.show(AlarmAlertView.this);
                    isInterstitialAddPopulated=true;
                    Toast.makeText(AlarmAlertView.this,"Click again to exit.",Toast.LENGTH_LONG).show();
                }else{
                    openHomeActivity();
                }
            }
        });

        Timer stopAlarmTimer = new Timer();
        stopAlarmTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                    /*if (ringtone.isPlaying()) {
                        ringtone.stop();
                    }*/
                if (null!=mMediaPlayer && mMediaPlayer.isPlaying()) {
                    mMediaPlayer.stop();
                }
            }
        }, 40000);

        btmSnooze.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null!=mMediaPlayer && mMediaPlayer.isPlaying()) {
                    mMediaPlayer.stop();
                }
                showDialog(Dialog_z);
            }
        });
    }

    @Override
    public void onBackPressed() {
        //super.onBackPressed();
        //System.out.println("In onBackPressed");
        if (null!=mMediaPlayer && mMediaPlayer.isPlaying()) {
            mMediaPlayer.stop();
        }
        //finish();
        backPressCount++;
        if(backPressCount==1){
            Toast.makeText(AlarmAlertView.this,"Press again to exit.",Toast.LENGTH_LONG).show();
        }else if(backPressCount==2){
            finish();
            //super.onBackPressed();
        }
    }

    @Override
    protected Dialog onCreateDialog(int id){
        if(id==Dialog_z){
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(new GregorianCalendar().getTimeInMillis());
            hour_x = cal.get(Calendar.HOUR_OF_DAY);
            minute_x = cal.get(Calendar.MINUTE);
            TimePickerDialog timePickerDialog = new TimePickerDialog(AlarmAlertView.this, timePicerListner, hour_x, minute_x,false);
            timePickerDialog.setTitle("Snooze To");
            return timePickerDialog;
        }
        return  null;
    }

    private TimePickerDialog.OnTimeSetListener timePicerListner = new TimePickerDialog.OnTimeSetListener() {
        @Override
        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            alarmHour=hourOfDay;
            alarmMinute=minute;
            snoozeAlarm();
        }
    };

    public void snoozeAlarm(){
        //System.out.println("alarmHour " + alarmHour + " alarmMinute " + alarmMinute);
        //System.out.println("Calling alarmSchedularReciever.setAlarm method");
        String status = alarmSchedularReciever.setAlarm(AlarmAlertView.this, name, occasion, contactNo, smsData, alarmHour, alarmMinute, noti_id, sendSMSAutoFlag);
        if(status.equalsIgnoreCase("Done")){
            //System.out.println("Calling finish method");
            finish();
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
}
