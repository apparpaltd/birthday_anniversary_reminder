package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Random;
import java.util.LinkedHashSet;
import java.util.List;

public class Update extends AppCompatActivity {

    private RadioButton rdBtmBday,rdBtmAniversary,rdBtmCustom;
    private EditText textName,textDate,textAlarmDate,textAlarmTime,textContactNo,textSMSData,textCustomEvent,textAlarmTimeHidden;
    private Button btmUpdate,btmCancel;
    private ImageButton btmDate,btmAlarmDate,btmAlarmTime,btmSelectContactNo,btmSelectMsg;
    private RadioGroup rdGroup;
    private RadioButton rdBtm;
    private CheckBox checkBoxAlarm,checkBoxSMS,checkBoxYear;
    int year_x,month_x,day_x,hour_x,minute_x;
    static final int Dialog_x=0;
    static final int Dialog_y=1;
    static final int Dialog_z=2;
    static final int PICK_CONTACT = 11;
    public static final int MY_PERMISSIONS_REQUEST_READ_CONTACTS=10;
    final Calendar cal = Calendar.getInstance();
    Common common;
    BirthDto dto;
    DataBaseHelper myDbh;

    //for adds
    private AdView mAdView;
    SharedPreferences sharedPreferences = null;

    protected ArrayList<CharSequence> selectedReceivers = new ArrayList<>();
    //protected Button selectReceiversBtn;
    protected String  wishText= "", globalBirthDate="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Update");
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
        mAdView = (AdView) findViewById(R.id.adViewUpdate);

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

        Boolean isAddFree = sharedPreferences.getBoolean("isAddFree", false);
        Boolean isPremium = sharedPreferences.getBoolean("isPremium", false);
        if(isAddFree){
            System.out.println("AddRemove Update Act, Add not showing. isAddFree : "+isAddFree+" | isPremium : "+isPremium);
        }else{
            AdRequest adRequest = new AdRequest.Builder()
                    .build();
            mAdView.loadAd(adRequest);
        }
        rdBtmBday = (RadioButton)findViewById(R.id.rdbtmbday);
        rdBtmAniversary = (RadioButton)findViewById(R.id.rdbtmaniversary);
        rdBtmCustom = (RadioButton)findViewById(R.id.rdbtmCustomEvent);
        textName = (EditText)findViewById(R.id.textname);
        textDate = (EditText)findViewById(R.id.textdate);
        textAlarmDate = (EditText)findViewById(R.id.textAlarmDate);
        textAlarmTime = (EditText)findViewById(R.id.textAlarmTime);
        textContactNo = (EditText)findViewById(R.id.textContactNo);
        textSMSData = (EditText)findViewById(R.id.textSMSData);
        textCustomEvent  = (EditText)findViewById(R.id.textCustomEvent);
        btmUpdate = (Button)findViewById(R.id.btmUpdate);
        btmDate = (ImageButton)findViewById(R.id.btmDate);
        btmAlarmDate = (ImageButton)findViewById(R.id.btmAlarmDate);
        btmAlarmTime = (ImageButton)findViewById(R.id.btmAlarmTime);
        btmCancel = (Button)findViewById(R.id.btmCancel);
        btmSelectContactNo = (ImageButton)findViewById(R.id.btmContactNo);
        rdGroup = (RadioGroup)findViewById(R.id.rdgroup);
        checkBoxAlarm = (CheckBox)findViewById(R.id.checkBoxAlarm);
        checkBoxSMS = (CheckBox)findViewById(R.id.checkBoxSMS);
        checkBoxYear = (CheckBox)findViewById(R.id.checkBoxYear);
        year_x = cal.get(Calendar.YEAR);
        month_x = cal.get(Calendar.MONTH);
        day_x = cal.get(Calendar.DAY_OF_MONTH);
        myDbh = new DataBaseHelper(this);
        common = new Common();
        btmDate.setColorFilter(getResources().getColor(R.color.IconColor));
        btmAlarmDate.setColorFilter(getResources().getColor(R.color.IconColor));
        btmAlarmTime.setColorFilter(getResources().getColor(R.color.IconColor));
        btmSelectContactNo.setColorFilter(getResources().getColor(R.color.IconColor));

        btmSelectMsg = (ImageButton)findViewById(R.id.btmSelectMsg);
        btmSelectMsg.setColorFilter(getResources().getColor(R.color.IconColor));

        textAlarmTimeHidden = (EditText)findViewById(R.id.textAlarmTimeHidden);

        getSupportActionBar().setDefaultDisplayHomeAsUpEnabled(true);
        populateData();

    }

    public void populateData(){
        dto = new BirthDto();
        Common common = new Common();
        Intent intent = getIntent();
        final String occasion = intent.getStringExtra("occasion");
        final String name = intent.getStringExtra("name");
        final String birth_Date = intent.getStringExtra("birth_Date");
        globalBirthDate=birth_Date;
        final String alarm_Flag = intent.getStringExtra("alarm_Flag");
        final String alarm_Date = intent.getStringExtra("alarm_Date");

        final int alarm_day = intent.getIntExtra("alarm_day",0);
        final int alarm_month = intent.getIntExtra("alarm_month", 0);

        final String alarm_Time = intent.getStringExtra("alarm_Time");
        final String contact_no = intent.getStringExtra("contactNo");
        final String sms_flag = intent.getStringExtra("smsFlag");
        final String sms_data = intent.getStringExtra("smsData");

        //final String activity = intent.getStringExtra("activity");
        dto.setOccasion(occasion);
        dto.setName(name);
        dto.setBirthDate(birth_Date);
        dto.setAlarmFlag(alarm_Flag);
        /*String alarmDateArr[] = alarm_Date.split(" - ");
        dto.setAlarmDay(Integer.parseInt(alarmDateArr[0]));
        dto.setAlarmMonth(common.getMonthInInt(alarmDateArr[1]));*/
        dto.setAlarmDay(alarm_day);
        dto.setAlarmMonth(alarm_month);
        dto.setAlarmTime(alarm_Time);
        dto.setContactNo(contact_no);
        dto.setSmsFlag(sms_flag);
        dto.setSmsData(sms_data);
        dto.setActivity("com.example.abhishek.navigation_drawer.Detail");

        //populating data in fields
        if("Birthday".equalsIgnoreCase(occasion)){
            rdBtmBday.setChecked(true);
        }
        else {
            if("Anniversary".equalsIgnoreCase(occasion)){
                rdBtmAniversary.setChecked(true);
            }else {
                rdBtmCustom.setChecked(true);
                textCustomEvent.setVisibility(View.VISIBLE);
                textCustomEvent.setText(occasion);
            }
        }
        textName.setText(name);

        if(birth_Date.split("-").length>2){
            checkBoxYear.setChecked(false);
        }else{
            checkBoxYear.setChecked(true);
        }

        textDate.setText(birth_Date);
        if("Yes".equalsIgnoreCase(alarm_Flag)){
            checkBoxAlarm.setChecked(true);
            textAlarmDate.setText(alarm_day + "-" + common.getMonth(alarm_month));

            textAlarmTimeHidden.setText(alarm_Time);

            textAlarmTime.setText(Common.convertTime(alarm_Time));
        }
        else{
            checkBoxAlarm.setChecked(false);
            textAlarmDate.setText("");
            textAlarmDate.setEnabled(false);
            textAlarmTime.setText("");
            textAlarmTime.setEnabled(false);
            btmAlarmDate.setEnabled(false);
            btmAlarmTime.setEnabled(false);
            btmAlarmDate.setColorFilter(getResources().getColor(R.color.IconDisableColor));
            btmAlarmTime.setColorFilter(getResources().getColor(R.color.IconDisableColor));

            textAlarmTimeHidden.setText("");
        }
        textContactNo.setText(contact_no);
        if("Yes".equalsIgnoreCase(sms_flag)) {
            checkBoxSMS.setChecked(true);
        }
        else {
            checkBoxSMS.setChecked(false);
        }
        textSMSData.setText(sms_data);

        updateData(dto);
    }

    public void updateData(final BirthDto oldData){

        //Toast.makeText(Update.this, "Inside updateData", Toast.LENGTH_SHORT).show();
        textDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog(Dialog_x);
                hideKeyboardFrom(Update.this,v);
            }
        });

        btmDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog(Dialog_x);
                hideKeyboardFrom(Update.this,v);
            }
        });

        textAlarmDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog(Dialog_y);
            }
        });

        btmAlarmDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog(Dialog_y);
            }
        });

        textAlarmTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog(Dialog_z);
            }
        });

        btmAlarmTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog(Dialog_z);
            }
        });

        checkBoxYear.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(null!=globalBirthDate && !"".equalsIgnoreCase(globalBirthDate)){
                    if (!isChecked) {
                        textDate.setText(globalBirthDate);
                    }else{
                        String arr[] = globalBirthDate.split("-");
                        textDate.setText(arr[0]+"-"+arr[1]);
                    }
                }
            }
        });

        btmSelectContactNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(Update.this, Manifest.permission.READ_CONTACTS)
                        != PackageManager.PERMISSION_GRANTED) {

                    // No explanation needed, we can request the permission.
                    //System.out.println("Requesting for permission");
                        ActivityCompat.requestPermissions(Update.this,
                                new String[]{Manifest.permission.READ_CONTACTS},
                                MY_PERMISSIONS_REQUEST_READ_CONTACTS);
                    /*requestPermissions(new String[]{Manifest.permission.READ_CONTACTS},
                            MY_PERMISSIONS_REQUEST_READ_CONTACTS);*/

                    // MY_PERMISSIONS_REQUEST_READ_CONTACTS is an
                    // app-defined int constant. The callback method gets the
                    // result of the request.
                }else {
                    //System.out.println("Permission already granted");
                    Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
                    //startActivityForResult(intent, PICK_CONTACT);
                    startActivityForResult(intent, PICK_CONTACT);
                }

            }
        });

        btmSelectMsg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedRdBtmId = rdGroup.getCheckedRadioButtonId();
                rdBtm = (RadioButton) findViewById(selectedRdBtmId);
                String event = rdBtm.getText().toString();
                if("Custom".equalsIgnoreCase(event)){
                    Toast.makeText(getApplicationContext(),"No text available for Custom events",Toast.LENGTH_LONG).show();
                }else{
                    if("Birthday".equalsIgnoreCase(event)){
                        CharSequence[] receivers ={
                                getString(R.string.Birthday_1),
                                getString(R.string.Birthday_2),
                                getString(R.string.Birthday_3),
                                getString(R.string.Birthday_4),
                                getString(R.string.Birthday_5),
                                getString(R.string.Birthday_6),
                                getString(R.string.Birthday_7),
                                getString(R.string.Birthday_8),
                                getString(R.string.Birthday_9),
                                getString(R.string.Birthday_10),
                                getString(R.string.Birthday_11)
                        };
                        showSelectReceiversDialog(event, receivers);
                    }else{
                        CharSequence[] receivers ={
                                getString(R.string.Anniversary_1),
                                getString(R.string.Anniversary_2),
                                getString(R.string.Anniversary_3),
                                getString(R.string.Anniversary_4),
                                getString(R.string.Anniversary_5),
                                getString(R.string.Anniversary_6),
                                getString(R.string.Anniversary_7),
                                getString(R.string.Anniversary_8),
                                getString(R.string.Anniversary_9),
                                getString(R.string.Anniversary_10),
                        };
                        showSelectReceiversDialog(event, receivers);
                    }
                }
            }
        });

        checkBoxAlarm.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    textAlarmDate.setEnabled(true);
                    textAlarmTime.setEnabled(true);
                    btmAlarmDate.setEnabled(true);
                    btmAlarmTime.setEnabled(true);
                    btmAlarmDate.setColorFilter(getResources().getColor(R.color.IconColor));
                    btmAlarmTime.setColorFilter(getResources().getColor(R.color.IconColor));
                } else {
                    textAlarmDate.setEnabled(false);
                    textAlarmTime.setEnabled(false);
                    btmAlarmDate.setEnabled(false);
                    btmAlarmTime.setEnabled(false);
                    btmAlarmDate.setColorFilter(getResources().getColor(R.color.IconDisableColor));
                    btmAlarmTime.setColorFilter(getResources().getColor(R.color.IconDisableColor));
                }
            }
        });

        rdBtmCustom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    textCustomEvent.setVisibility(View.VISIBLE);
                }else{
                    textCustomEvent.setVisibility(View.GONE);
                }
            }
        });

        btmUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Toast.makeText(Update.this, "Inside listner", Toast.LENGTH_SHORT).show();
                String eventText;
                int selectedRdBtmId = rdGroup.getCheckedRadioButtonId();
                rdBtm = (RadioButton) findViewById(selectedRdBtmId);

                eventText = rdBtm.getText().toString();

                if("Custom".equalsIgnoreCase(eventText)){
                    eventText=textCustomEvent.getText().toString();
                }

                String name = textName.getText().toString();
                String date = textDate.getText().toString();
                String alarmFlag = null;
                int alarm_day=0;
                int alarm_month=0;
                String alarm_time = null;
                String contactNo = textContactNo.getText().toString();
                String SMSFlag = null;
                String SMSData = textSMSData.getText().toString();
                Boolean alarmCheck = true,smsCheck=true;

                if (name.equalsIgnoreCase("") || name == null) {
                    Toast.makeText(Update.this, "Name cannot be blank", Toast.LENGTH_SHORT).show();
                } else {
                    if (date.equalsIgnoreCase("") || date == null) {
                        Toast.makeText(Update.this, "Birth date cannot be blank", Toast.LENGTH_SHORT).show();
                    } else {
                        if (checkBoxAlarm.isChecked()) {
                            alarmFlag = "Yes";
                            String alarm_date = textAlarmDate.getText().toString();
                            if ("".equalsIgnoreCase(alarm_date) || null == alarm_date) {
                                Toast.makeText(Update.this, "Alarm date cannot be blank", Toast.LENGTH_SHORT).show();
                                alarmCheck=false;
                            }
                            else {
                                String alarm_arr[] = alarm_date.split("-");
                                alarm_day = Integer.parseInt(alarm_arr[0]);
                                //alarm_month = Integer.parseInt(alarm_arr[1]);
                                alarm_month = common.getMonthInInt(alarm_arr[1]);
                            }
                            //alarm_time=textAlarmTime.getText().toString();
                            alarm_time=textAlarmTimeHidden.getText().toString();
                            if(alarmCheck) {
                                if ("".equalsIgnoreCase(alarm_time) || null == alarm_time) {
                                    Toast.makeText(Update.this, "Alarm Time cannot be blank", Toast.LENGTH_SHORT).show();
                                    alarmCheck = false;
                                }
                            }
                        } else {
                            alarmFlag = "No";
                            alarm_day = 0;
                            alarm_month = 0;
                            alarm_time = "";
                        }
                        if(alarmCheck){
                            if (checkBoxSMS.isChecked()) {
                                SMSFlag = "Yes";
                                if (contactNo.equalsIgnoreCase("") || contactNo == null) {
                                    Toast.makeText(Update.this, "Contact no cannot be blank", Toast.LENGTH_SHORT).show();
                                    smsCheck=false;
                                }
                                if(smsCheck) {
                                    if (SMSData.equalsIgnoreCase("") || SMSData == null) {
                                        Toast.makeText(Update.this, "SMS data cannot be blank", Toast.LENGTH_SHORT).show();
                                        smsCheck = false;
                                    }
                                }
                            } else {
                                SMSFlag = "No";
                            }
                            if(smsCheck){
                                String[] birth_arr = date.split("-");
                                int birth_day = Integer.parseInt(birth_arr[0]);
                                //int birth_month = Integer.parseInt(birth_arr[1]);
                                int birth_month = common.getMonthInInt(birth_arr[1]);

                                /*int birth_year=0;
                                if(birth_arr.length<=2){
                                    birth_year=0;
                                }else{
                                    birth_year=Integer.parseInt(birth_arr[2]);
                                }*/

                                boolean flag = myDbh.updateData(oldData, eventText, name, date, birth_day, birth_month, alarmFlag, alarm_day, alarm_month, alarm_time,contactNo,SMSFlag,SMSData);
                                if (flag) {
                                    String userId = sharedPreferences.getString("userId", null);
                                    if(null!=userId & ("Birthday".equalsIgnoreCase(oldData.getOccasion()) | "Anniversary".equalsIgnoreCase(oldData.getOccasion()))
                                            & Common.isNetworkAvailable(getApplicationContext())){
                                        JSONObject jsonObject = new JSONObject();
                                        try {
                                            jsonObject.put("userId", userId);

                                            JSONObject oldJsonData = new JSONObject();
                                            oldJsonData.put(Constant.col1, oldData.getOccasion());
                                            oldJsonData.put(Constant.col2, oldData.getName());
                                            oldJsonData.put(Constant.col3, oldData.getBirthDate());
                                            oldJsonData.put(Constant.col6, oldData.getAlarmFlag());
                                            oldJsonData.put(Constant.col7, oldData.getAlarmDay());
                                            oldJsonData.put(Constant.col8, oldData.getAlarmMonth());
                                            oldJsonData.put(Constant.col9, oldData.getAlarmTime());
                                            oldJsonData.put(Constant.col10, oldData.getContactNo());
                                            oldJsonData.put(Constant.col11, oldData.getSmsFlag());
                                            oldJsonData.put(Constant.col12, oldData.getSmsData());

                                            jsonObject.put("oldData",oldJsonData.toString());

                                            JSONObject newData = new JSONObject();
                                            newData.put(Constant.col1, eventText);
                                            newData.put(Constant.col2, name);
                                            newData.put(Constant.col3, date);
                                            newData.put(Constant.col4, birth_day);
                                            newData.put(Constant.col5, birth_month);
                                            newData.put(Constant.col6, alarmFlag);
                                            newData.put(Constant.col7, alarm_day);
                                            newData.put(Constant.col8, alarm_month);
                                            newData.put(Constant.col9, alarm_time);
                                            newData.put(Constant.col10, contactNo);
                                            newData.put(Constant.col11, SMSFlag);
                                            newData.put(Constant.col12, SMSData);

                                            jsonObject.put("newData", newData.toString());

                                            Intent intent1 = new Intent(getApplicationContext(),BackgroundService.class);
                                            intent1.setAction("updateDataToServer");
                                            intent1.putExtra("jsonData", jsonObject.toString());
                                            startService(intent1);
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    }

                                    if ("Yes".equalsIgnoreCase(alarmFlag)) {
                                        Calendar calNow = Calendar.getInstance();
                                        if (alarm_day == calNow.get(Calendar.DAY_OF_MONTH) && alarm_month == (calNow.get(Calendar.MONTH) + 1)) {
                                            currentDayAlarmHandling(name, eventText, contactNo, SMSData, alarm_time, "No");
                                        }
                                    }

                                    Toast.makeText(Update.this, "Event updated", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(Update.this,MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    startActivity(intent);
                                } else
                                    Toast.makeText(Update.this, "Event not updated", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
            }
        });
        btmCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*Intent intent = new Intent(Update.this,MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);*/
                onBackPressed();
            }
        });
    }

    public void currentDayAlarmHandling(String name, String occasion, String contactNo, String smsData, String time, String sendSMSAutoFlag) {
        if (time == null || time.isEmpty()) return;
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        String time_arr[] = time.split(":");
        int hour = Integer.parseInt(time_arr[0]);
        int minute = Integer.parseInt(time_arr[1]);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        long difference = System.currentTimeMillis() - calendar.getTimeInMillis();
        if (difference <= 0) {
            Random random = new Random();
            int notiID = 220 + random.nextInt(1000);
            AlarmSchedularReciever alarmSchedularReciever = new AlarmSchedularReciever();
            alarmSchedularReciever.setAlarm(Update.this, name, occasion, contactNo, smsData, hour, minute, notiID, sendSMSAutoFlag);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        //System.out.println("Inside onRequestPermissionsResult in Update");
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_READ_CONTACTS: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    //System.out.println("permission granted");
                    // permission was granted, yay! Do the
                    // contacts-related task you need to do.
                    Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
                    startActivityForResult(intent, PICK_CONTACT);

                } else {
                    //System.out.println("Permission denied in Update");
                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                    Toast.makeText(Update.this,"Permission denied",Toast.LENGTH_LONG).show();
                }
                return;
            }

            // other 'case' lines to check for other
            // permissions this app might request
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        LinkedHashSet<String> check_duplicate=new LinkedHashSet<String>();
        //System.out.println("inside onActivityResult method");
        //Toast.makeText(getApplicationContext(), "inside onActivityResult method | "+requestCode+" | "+resultCode, Toast.LENGTH_SHORT).show();
        if(PICK_CONTACT==requestCode)
        {
            //System.out.println("inside case");
            if(data!=null) {
                /*Uri contactData = data.getData();
                Cursor c = managedQuery(contactData, null, null, null, null);
                if (c.moveToFirst()) {
                    String id = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts._ID));

                    String hasPhone =
                            c.getString(c.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER));

                    if (hasPhone.equalsIgnoreCase("1")) {
                        Cursor phones = getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id, null, null);
                        phones.moveToFirst();
                        String cNumber = phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                        //Toast.makeText(getApplicationContext(), cNumber, Toast.LENGTH_SHORT).show();
                        textContactNo.setText(cNumber);
                    }
                }*/
                Uri contactData = data.getData();
                String id = contactData.getLastPathSegment();
                Cursor c = getContentResolver().query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                        ContactsContract.CommonDataKinds.Phone.CONTACT_ID + "=?",
                        new String[]{id}, null);

                int phoneIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                int phoneType = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE);
                if(c.getCount() > 1) { // contact has multiple phone numbers
                    //final CharSequence[] numbers = new CharSequence[c.getCount()];
                    List<String> numbers = new ArrayList<String>();
                    int i=0;
                    if(c.moveToFirst()) {
                        while(!c.isAfterLast()) { // for each phone number, add it to the numbers array
                            String type = (String) ContactsContract.CommonDataKinds.Phone.getTypeLabel(this.getResources(), c.getInt(phoneType), ""); // insert a type string in front of the number
                            //Start
                            String MSISDN = c.getString(phoneIdx);
                            System.out.println("Before MSISDN  :"+MSISDN);
                            MSISDN=MSISDN.replaceAll(" ","");
                            System.out.println("After MSISDN  :"+MSISDN);
                            if(check_duplicate.add(MSISDN)) {
                                String number = type + ": " + MSISDN;
                                System.out.println("number  :"+number);
                                //numbers[i++] = number;
                                numbers.add(number);
                            }
                            c.moveToNext();
                        }
                        final CharSequence[] finalNumbers = numbers.toArray(new CharSequence[i]);//new CharSequence[i];
                        /*for(int j=0;j<i;j++){
                            finalNumbers[j] = numbers[j];
                        }*/
                        if(finalNumbers.length==1){
                            String number = (String) finalNumbers[0];
                            int index = number.indexOf(":");
                            number = number.substring(index + 2);
                            textContactNo.setText(number); // do something with the selected number
                        }else {
                            // build and show a simple dialog that allows the user to select a number
                            AlertDialog.Builder builder = new AlertDialog.Builder(this);
                            builder.setTitle("Select");
                            builder.setItems(finalNumbers, new DialogInterface.OnClickListener() {

                                @Override
                                public void onClick(DialogInterface dialog, int item) {
                                    //String number = (String) numbers[item];
                                    String number = (String) finalNumbers[item];
                                    int index = number.indexOf(":");
                                    number = number.substring(index + 2);
                                    textContactNo.setText(number); // do something with the selected number
                                }
                            });
                            AlertDialog alert = builder.create();
                            alert.setOwnerActivity(this);
                            alert.show();
                        }

                    } else System.out.println("No Contact no found");
                } else if(c.getCount() == 1) {
                    // contact has a single phone number, so there's no need to display a second dialog
                    if (c.moveToFirst()) {
                        String id1 = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts._ID));

                        String hasPhone =
                                c.getString(c.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER));

                        if (hasPhone.equalsIgnoreCase("1")) {
                            Cursor phones = getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id, null, null);
                            phones.moveToFirst();
                            String cNumber = phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                            //Toast.makeText(getApplicationContext(), cNumber, Toast.LENGTH_SHORT).show();
                            textContactNo.setText(cNumber);
                        }
                    }

                }
            }
        }
    }

    @Override
    protected Dialog onCreateDialog(int id){
        if(id==Dialog_x) {
            String birthDate = textDate.getText().toString();
            if (birthDate.equalsIgnoreCase("") || birthDate == null) {
                year_x = cal.get(Calendar.YEAR);
                month_x = cal.get(Calendar.MONTH);
                day_x = cal.get(Calendar.DAY_OF_MONTH);
            }else {
                String[] birth_arr=birthDate.split("-");
                month_x = common.getMonthInInt(birth_arr[1])-1;
                day_x = Integer.parseInt(birth_arr[0]);

                if(null!=birth_arr && 3==birth_arr.length){
                    year_x = Integer.parseInt(birth_arr[2]);
                }else{
                    year_x = cal.get(Calendar.YEAR);
                }
            }
            //DatePickerDialog datePickerDialog = new DatePickerDialog(Update.this, dpickerlistner, year_x, month_x, day_x);
            DatePickerDialog datePickerDialog=null;
            try{
                datePickerDialog = new DatePickerDialog(Update.this,android.R.style.Theme_Holo_Light_Panel, dpickerlistner, year_x, month_x, day_x);
            }catch (Exception e){
                datePickerDialog = new DatePickerDialog(Update.this, dpickerlistner, year_x, month_x, day_x);
            }
            /*DatePickerDialog datePickerDialog = new DatePickerDialog(Update.this, dpickerlistner, year_x, month_x, day_x){
                @Override
                protected void onCreate(Bundle savedInstanceState)
                {
                    super.onCreate(savedInstanceState);
                    int year = getContext().getResources()
                            .getIdentifier("android:id/year", null, null);
                    if(year != 0){
                        View yearPicker = findViewById(year);
                        if(yearPicker != null){
                            yearPicker.setVisibility(View.GONE);
                        }
                    }
                }
            };*/
            datePickerDialog.setTitle("Event Date");
            datePickerDialog.setCancelable(true);
            datePickerDialog.setCanceledOnTouchOutside(true);
            return datePickerDialog;
        }
        if(id==Dialog_y) {
            String birthDate = textDate.getText().toString();
            if (birthDate.equalsIgnoreCase("") || birthDate == null) {
                year_x = cal.get(Calendar.YEAR);
                month_x = cal.get(Calendar.MONTH);
                day_x = cal.get(Calendar.DAY_OF_MONTH);
            }else{
                String birth_arr[]=birthDate.split("-");
                year_x = cal.get(Calendar.YEAR);
                //month_x = Integer.parseInt(birth_arr[1])-1;
                //month_x = Integer.parseInt(birth_arr[1])-1;
                month_x = common.getMonthInInt(birth_arr[1])-1;
                day_x = Integer.parseInt(birth_arr[0]);
            }
            //DatePickerDialog dlg = new DatePickerDialog(Update.this, alarmdpickerlistner, year_x, month_x, day_x);
            //DatePickerDialog dlg = new DatePickerDialog(Update.this,android.R.style.Theme_Holo_Light_Panel, alarmdpickerlistner, year_x, month_x, day_x);

            DatePickerDialog dlg = new DatePickerDialog(Update.this,android.R.style.Theme_Holo_Light_Panel, alarmdpickerlistner, year_x, month_x, day_x){
                @Override
                protected void onCreate(Bundle savedInstanceState)
                {
                    super.onCreate(savedInstanceState);
                    int year = getContext().getResources()
                            .getIdentifier("android:id/year", null, null);
                    if(year != 0){
                        View yearPicker = findViewById(year);
                        if(yearPicker != null){
                            yearPicker.setVisibility(View.GONE);
                        }
                    }
                }
            };
            dlg.setTitle("Alarm Date");
            dlg.setCancelable(true);
            dlg.setCanceledOnTouchOutside(true);
            return dlg;
        }
        if(id==Dialog_z){
            String savedTime = textAlarmTimeHidden != null ? textAlarmTimeHidden.getText().toString() : "";
            try {
                if (savedTime.contains(":")) {
                    String[] parts = savedTime.split(":");
                    hour_x = Integer.parseInt(parts[0].trim());
                    minute_x = Integer.parseInt(parts[1].trim());
                } else {
                    hour_x = 0;
                    minute_x = 0;
                }
            } catch (Exception e) {
                hour_x = 0;
                minute_x = 0;
            }
            return new TimePickerDialog(Update.this, timePicerListner, hour_x, minute_x, false);
        }
        return null;
    }

    /*private DatePickerDialog.OnCancelListener dpickerlistner = new DatePickerDialog.OnCancelListener(){
        @Override
        public void onCancel(DialogInterface dialog) {

        }
    };*/
    private DatePickerDialog.OnDateSetListener dpickerlistner = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
            year_x = year;
            month_x= monthOfYear+1;
            day_x = dayOfMonth;
            //textDate.setText(day_x+"-"+common.getMonth(month_x));
            if(checkBoxYear.isChecked()){
                textDate.setText(day_x+"-"+common.getMonth(month_x));
            }else {
                textDate.setText(day_x + "-" + common.getMonth(month_x) + "-" + year);
            }
            globalBirthDate=textDate.getText().toString();
            //Toast.makeText(Update.this,day_x+"/"+month_x+"/"+year_x,Toast.LENGTH_LONG).show();
        }
    };

    private DatePickerDialog.OnDateSetListener alarmdpickerlistner = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
            year_x = year;
            month_x= monthOfYear+1;
            day_x = dayOfMonth;
            textAlarmDate.setText(day_x+"-"+common.getMonth(month_x));
            //Toast.makeText(Update.this,day_x+"/"+month_x,Toast.LENGTH_LONG).show();
        }
    };

    private TimePickerDialog.OnTimeSetListener timePicerListner = new TimePickerDialog.OnTimeSetListener() {
        @Override
        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            textAlarmTimeHidden.setText(hourOfDay+":"+minute);

            textAlarmTime.setText(Common.convertTime(hourOfDay+":"+minute));
        }
    };

    public static void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        //getMenuInflater().inflate(R.menu.menu_update, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        }
        //noinspection SimplifiableIfStatement
        /*if (id == R.id.action_settings) {
            return true;
        }*/

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        // Write your code here
        super.onBackPressed();
    }

    protected void showSelectReceiversDialog(String event, CharSequence[] receivers) {
        /*CharSequence[] receivers = {
                "Receiver4", "Receiver5", "Receivers6"};*/
        boolean[] checkedReceivers = new boolean[receivers.length];
        int checkedReceiver = 0;
        int count = receivers.length;

        for(int i = 0; i < count; i++)
            checkedReceivers[i] = selectedReceivers.contains(receivers[i]);


        DialogInterface.OnClickListener receiversDialogListeners = new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which) {
                wishText=receivers[which].toString();
            }
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder
                .setTitle(event +" Wishes")
                        //.setMultiChoiceItems(receivers, checkedReceivers, receiversDialogListener)
                .setSingleChoiceItems(receivers, checkedReceiver, receiversDialogListeners)
                .setCancelable(false)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        textSMSData.setText(wishText.trim());
                        dialog.dismiss();
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }
}