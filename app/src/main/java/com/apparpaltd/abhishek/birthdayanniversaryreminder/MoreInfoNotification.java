package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.provider.Telephony;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import androidx.annotation.NonNull;

public class MoreInfoNotification extends AppCompatActivity {

    private TextView textMsg,textsendSMSMsg;
    //private Button btmMsg,btmCall;
    private ImageButton btmMsg,btmCall,btmWhatsApp;
    private Button btmClose;
    String contactNo="", smsData = "",smsStatus="",sendSMSAutoFlag="";
    String name = "abc";
    String occasion = "occ";
    String eventMsg=null;
    public static final  int MY_PERMISSIONS_REQUEST_CALL_PHONE = 13;
    static int smsPressCount = 0;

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
        setContentView(R.layout.activity_more_info_notification);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Wish");
        }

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

        sharedPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);
        mAdView = (AdView) findViewById(R.id.adViewNotification);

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
            System.out.println("AddRemove MoreInfoNotification Act, Add not showing. isAddFree : "+isAddFree+" | isPremium : "+isPremium);
        }else{
            AdRequest adRequest = new AdRequest.Builder()
                    .build();
            mAdView.loadAd(adRequest);
        }

        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.LOLLIPOP){
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(getResources().getColor(R.color.BarkCyan));
            //getSupportActionBar().setElevation(0);
        }
        //getSupportActionBar().setDefaultDisplayHomeAsUpEnabled(true);
        textMsg = (TextView)findViewById(R.id.textMessage);
        textsendSMSMsg = (TextView)findViewById(R.id.textMessage1);
        //btmCall = (Button)findViewById(R.id.btmCall);
        //btmMsg = (Button)findViewById(R.id.btmMsg);
        btmCall = (ImageButton)findViewById(R.id.imageButton4);
        btmMsg = (ImageButton)findViewById(R.id.imageButton2);
        btmWhatsApp = (ImageButton)findViewById(R.id.imageButton3);
        btmClose = (Button)findViewById(R.id.btmClose);
        Bundle extras = getIntent().getExtras();

        if(extras != null){
            // extract the extra-data in the Notification
            name = extras.getString("name");
            occasion = extras.getString("occasion");
            smsStatus = extras.getString("smsStatus");
            contactNo = extras.getString("contactNo");
            smsData = extras.getString("smsData");
            sendSMSAutoFlag = extras.getString("sendSMSAutoFlag");
            eventMsg = extras.getString("eventMsg");
        }
        String msg = "Hello its " + name + "'s " + occasion + " today." +" Wish "+name+" a sweet "+occasion+".";
        textMsg.setText(msg);
        //btmCall.setText("Call  " + name);
        if("send".equalsIgnoreCase(smsStatus)){
            //btmMsg.setText("Message sent to " + name);
            //btmMsg.setEnabled(false);
        }else{
            if("Yes".equalsIgnoreCase(sendSMSAutoFlag)){
                //btmMsg.setText("Message sent to " + name);
                //btmMsg.setEnabled(false);
            }else  {
                //btmMsg.setText("Message  " + name);
            }
        }

        if(null!=eventMsg){
            Intent intent = new Intent(MoreInfoNotification.this,MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            AlertDialog.Builder alert_builder =  new AlertDialog.Builder(MoreInfoNotification.this);
            alert_builder.setMessage(eventMsg).setCancelable(true)
                    .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.cancel();
                        }
                    });
            AlertDialog alert = alert_builder.create();
            alert.setTitle("Count");
            alert.show();
            startActivity(intent);
        }
        /*Toast.makeText(getApplicationContext(),
                "Hello its " + name + "'s " + occasion + " today",
                Toast.LENGTH_LONG).show();*/
        openSMSOption();
        openContacts();
        openWhatsApp();
        closeView();
    }

    public void openSMSOption(){
        btmMsg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //System.out.println("Inside open sms");
                if("send".equalsIgnoreCase(smsStatus)){
                    textsendSMSMsg.setText("Message \""+smsData+"\" already sent to "+name+". Press again to send new message.");
                    smsPressCount++;
                    if(smsPressCount==2){
                        openSms(" ");
                    }
                }else{
                    openSms(smsData);
                }
                /*Intent smsIntent = new Intent(Intent.ACTION_VIEW);
                smsIntent.setType("vnd.android-dir/mms-sms");
                smsIntent.putExtra("address", "12125551212");
                smsIntent.putExtra("sms_body","Body of Message");
                startActivity(smsIntent);*/
                /*Uri uri = Uri.parse("smsto:1234567890");
                Intent it = new Intent(Intent.ACTION_SENDTO, uri);
                it.putExtra("sms_body", "The sms text");
                startActivity(it);*/
                /*String messageToSend = "this is a message";
                String number = "9122274899";
                SmsManager.getDefault().sendTextMessage(number, null, messageToSend, null,null);
                */

            }
        });
    }

    public void openSms(String data){
        Uri uri = Uri.parse("sms:"+contactNo);
        Intent intent = new Intent();
        intent.setData(uri);
        intent.putExtra(Intent.EXTRA_TEXT, "extra text");
        intent.putExtra("sms_body",data);
        intent.putExtra("address",contactNo);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            intent.setAction(Intent.ACTION_SENDTO);
            String defaultSmsPackageName = Telephony.Sms.getDefaultSmsPackage(MoreInfoNotification.this);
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

    public void openContacts(){
        btmCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ("".equalsIgnoreCase(contactNo) || contactNo == null) {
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

                    Toast.makeText(MoreInfoNotification.this, "Contact not saved, Please select and call", Toast.LENGTH_LONG).show();
                    //for closing activity
                    //finish();
                } else {
                    if (ContextCompat.checkSelfPermission(MoreInfoNotification.this, Manifest.permission.CALL_PHONE)
                            != PackageManager.PERMISSION_GRANTED) {
                        AlertDialog.Builder alert_builder = new AlertDialog.Builder(MoreInfoNotification.this);
                        alert_builder.setTitle("Call Permission Required");
                        alert_builder.setMessage("To make direct calls from the app, Call Phone permission is required.\n\n" +
                                "• Tap 'Grant' to request permission.\n" +
                                "• Tap 'App Settings' if permission was disabled.\n" +
                                "• Tap 'Use Dialer' to open phone dialer instead.")
                                .setCancelable(true)
                                .setPositiveButton("Grant", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        ActivityCompat.requestPermissions(MoreInfoNotification.this,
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
                                            Toast.makeText(MoreInfoNotification.this, "Unable to open settings", Toast.LENGTH_SHORT).show();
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
        });
    }

    public void openWhatsApp(){
        btmWhatsApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
                    Toast.makeText(MoreInfoNotification.this, "WhatsApp not Installed", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Intent waIntent = new Intent(Intent.ACTION_SEND);
                    waIntent.setType("text/plain");
                    waIntent.putExtra(Intent.EXTRA_TEXT, message);
                    waIntent.setPackage("com.whatsapp");
                    try {
                        startActivity(waIntent);
                    } catch (Exception ex) {
                        Toast.makeText(MoreInfoNotification.this, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    public void closeView(){
        btmClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!isAddFree && !isInterstitialAddPopulated && mInterstitialAd != null){
                    mInterstitialAd.show(MoreInfoNotification.this);
                    isInterstitialAddPopulated=true;
                    Toast.makeText(MoreInfoNotification.this,"Click again to close.",Toast.LENGTH_LONG).show();
                }else{
                    openHomeActivity();
                }
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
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
                    //finish();
                } else {
                    //System.out.println("Permission denied in MoreInfoNotification");
                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                    Toast.makeText(MoreInfoNotification.this,"Permission denied",Toast.LENGTH_LONG).show();
                }
                return;
            }
            // other 'case' lines to check for other
            // permissions this app might request
        }
    }

    @Override
    public void onBackPressed() {
        if(!isAddFree && !isInterstitialAddPopulated && mInterstitialAd != null){
            mInterstitialAd.show(MoreInfoNotification.this);
            isInterstitialAddPopulated=true;
            Toast.makeText(MoreInfoNotification.this,"Click again to exit.",Toast.LENGTH_LONG).show();
        }else{
            openHomeActivity();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        Boolean rateApp = sharedPreferences.getBoolean("rateApp", true);
        if(rateApp && resumeCount>0 && !isAppRatingDialogPopulated && !isInterstitialAddPopulated){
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
