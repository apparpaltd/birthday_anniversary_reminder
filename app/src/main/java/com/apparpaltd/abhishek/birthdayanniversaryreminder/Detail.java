package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.AdView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

public class Detail extends AppCompatActivity {

    private TextView textOccasion,textDate,textAlarmFlag,textAlarmDateAndTime,textContactNo,textSmsData,textNoOfDays,textNoOfDaysDisc;
    CollapsingToolbarLayout collapsingToolbarLayout;
    LinearLayout noOfDaysLayout;
    //private Button btmUpdate,btmDelete;

    private String occasion,name,date, birthDate=null,alarmFlag = null,alarmDate = null,alarmTime = null,contactNo = null,smsFlag = null, smsData = null;
    private int alarmDay = 0, alarmMonth = 0;
    //for adds
    private AdView mAdView;
    SharedPreferences sharedPreferences = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        final Toolbar mToolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        sharedPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);
        mAdView = (AdView) findViewById(R.id.adViewDetail);

        mAdView.setAdListener(new AdListener() {


            @Override
            public void onAdLoaded() {
                mAdView.setVisibility(View.VISIBLE);
                //System.out.println("Inside onAdLoaded");
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                mAdView.setVisibility(View.GONE);
                //System.out.println("Inside onAdFailedToLoad");
            }

        });

        Boolean isAddFree = sharedPreferences.getBoolean("isAddFree", false);
        Boolean isPremium = sharedPreferences.getBoolean("isPremium", false);
        if(isAddFree){
            System.out.println("AddRemove MainActivity, Add not showing. isAddFree : "+isAddFree+" | isPremium : "+isPremium);
        }else{
            AdRequest adRequest = new AdRequest.Builder()
                    .build();
            mAdView.loadAd(adRequest);
        }

        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.LOLLIPOP){
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(getResources().getColor(R.color.BarkCyan));
        }

        /*textOccasion=(TextView)findViewById(R.id.occassion);
        textName=(TextView)findViewById(R.id.name);
        textDate=(TextView)findViewById(R.id.date);
        textAlarmFlag=(TextView)findViewById(R.id.alarmFlag);
        textAlarmDate=(TextView)findViewById(R.id.alarmDate);
        textAlarmTime=(TextView)findViewById(R.id.alarmTime);
        textContactNo=(TextView)findViewById(R.id.contactNo);
        textSmsFlag=(TextView)findViewById(R.id.smsFlag);
        textSmsData=(TextView)findViewById(R.id.smsData);
        btmUpdate = (Button)findViewById(R.id.btmUpdate);
        btmDelete = (Button)findViewById(R.id.btmDelete);*/

        textOccasion=(TextView)findViewById(R.id.occassion);
        textDate=(TextView)findViewById(R.id.date);
        textAlarmFlag=(TextView)findViewById(R.id.alarmFlag);
        textAlarmDateAndTime=(TextView)findViewById(R.id.alarmDate);
        textContactNo=(TextView)findViewById(R.id.contactNo);
        textSmsData=(TextView)findViewById(R.id.smsData);
        textNoOfDays=(TextView)findViewById(R.id.countOfDays);
        textNoOfDaysDisc=(TextView)findViewById(R.id.noOfDaysDisc);

        noOfDaysLayout=(LinearLayout)findViewById(R.id.noOfDaysLayout);

        collapsingToolbarLayout=(CollapsingToolbarLayout) findViewById(R.id.toolbar_layout);

        FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                update();
            }
        });

        getSupportActionBar().setDefaultDisplayHomeAsUpEnabled(true);
        showDetails();
    }

    public void showDetails(){
        Intent intent = getIntent();
        occasion = intent.getStringExtra("occasion");
        name = intent.getStringExtra("name");
        date = intent.getStringExtra("date");

        int day,month;
        //String birthDate=null,alarmFlag = null,alarmDate = null,alarmTime = null,contactNo = null,smsFlag = null, smsData = null;
        String date_arr[] = date.split("-");
        Common common = new Common();
        day = Integer.parseInt(date_arr[0]);
        month = common.getMonthInInt(date_arr[1]);
        DataBaseHelper dbh = new DataBaseHelper(Detail.this);
        //Toast toast = Toast.makeText(Detail.this, day + "|" + month, Toast.LENGTH_LONG);
        //toast.show();
        //getting detail from database
        Cursor cursor = dbh.viewDetail(occasion,name,day,month);
        while(cursor.moveToNext()){
            birthDate = cursor.getString(2);
            alarmFlag = cursor.getString(5);
            alarmDay = cursor.getInt(6);
            alarmMonth = cursor.getInt(7);
            alarmTime = cursor.getString(8);
            contactNo = cursor.getString(9);
            smsFlag = cursor.getString(10);
            smsData = cursor.getString(11);
        }
        cursor.close();

        if(alarmDay !=0 || alarmMonth !=0){
            alarmDate = alarmDay+"-"+common.getMonth(alarmMonth);
        }
        else{
            alarmDate="";
        }

        Calendar cal = Calendar.getInstance();
        String time = cal.get(Calendar.HOUR_OF_DAY) + ":" + cal.get(Calendar.MINUTE);
        //System.out.println(alarmTime + " | " + time);
        if(time.equalsIgnoreCase(alarmTime)){
            //System.out.println("Both times are equals");
        }

        collapsingToolbarLayout.setTitle(name); //Mandatory

        textOccasion.setText(occasion); //Mandatory
        textDate.setText(birthDate);    //Mandatory

        if("Yes".equalsIgnoreCase(alarmFlag)){
            textAlarmFlag.setText(alarmFlag); //Mandatory --- Yes OR No
            textAlarmDateAndTime.setText(alarmDate+" at "+Common.convertTime(alarmTime)); //Optional
        }else{
            textAlarmFlag.setText("Alarm Not set"); //Mandatory --- Yes OR No
            textAlarmDateAndTime.setText("Alarm"); //Optional
        }

        if("".equalsIgnoreCase(contactNo.trim())){
            textContactNo.setText("Not Available"); //Optional
        }else{
            textContactNo.setText(contactNo); //Optional
        }

        if("".equalsIgnoreCase(smsData.trim())){
            textSmsData.setText("Not Available"); //optional
        }else{
            textSmsData.setText(smsData); //optional
        }
        if("Birthday".equalsIgnoreCase(occasion) || "Anniversary".equalsIgnoreCase(occasion)){
            int noOfDays = new Common().calculateDays(day,month);
            textNoOfDays.setText(noOfDays+"");
            textNoOfDaysDisc.setText("Days until next "+occasion);
        }else{
            noOfDaysLayout.setVisibility(View.GONE);
        }

        final String birth_Date = birthDate;
        final String alarm_Flag = alarmFlag;
        final String alarm_Date = alarmDate;
        final String alarm_Time = alarmTime;
        final int alarm_day = alarmDay;
        final int alarm_month = alarmMonth;
        final String contact_no = contactNo;
        final String sms_flag = smsFlag;
        final String sms_data = smsData;

        /*btmUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent("com.apparpaltd.abhishek.birthdayanniversaryreminder.Update");
                intent.putExtra("occasion",occasion);
                intent.putExtra("name",name);
                intent.putExtra("birth_Date",birth_Date);
                intent.putExtra("alarm_Flag",alarm_Flag);
                intent.putExtra("alarm_Date",alarm_Date);
                intent.putExtra("alarm_Time",alarm_Time);
                *//*intent.putExtra("alarm_day",alarm_day);
                intent.putExtra("alarm_month",alarm_month);*//*
                intent.putExtra("alarm_day",alarm_day);
                intent.putExtra("alarm_month",alarm_month);
                intent.putExtra("contactNo",contact_no);
                intent.putExtra("smsFlag",sms_flag);
                intent.putExtra("smsData", sms_data);

               // intent .putExtra("activity",activity);
                startActivity(intent);
            }
        });*/

        /*btmDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder alert_builder =  new AlertDialog.Builder(Detail.this);
                alert_builder.setMessage("Do you want to delete this event?").setCancelable(false)
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                BirthDto dto = new BirthDto();
                                Common common = new Common();
                                DataBaseHelper dbh = new DataBaseHelper(Detail.this);
                                dto.setOccasion(occasion);
                                dto.setName(name);
                                dto.setBirthDate(birth_Date);
                                dto.setAlarmFlag(alarm_Flag);
                                *//*String alarmDateArr[] = alarm_Date.split(" - ");
                                dto.setAlarmDay(Integer.parseInt(alarmDateArr[0]));
                                dto.setAlarmMonth(common.getMonthInInt(alarmDateArr[1]));*//*
                                dto.setAlarmDay(alarm_day);
                                dto.setAlarmMonth(alarm_month);
                                dto.setAlarmTime(alarm_Time);
                                dto.setContactNo(contact_no);
                                dto.setSmsFlag(sms_flag);
                                dto.setSmsData(sms_data);
                                Boolean deleteFlag = dbh.deletedta(dto);
                                if(deleteFlag){
                                    Toast.makeText(Detail.this,"Event deleted",Toast.LENGTH_LONG).show();
                                    Intent intent = new Intent(Detail.this,MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    startActivity(intent);
                                }
                                else{
                                    Toast.makeText(Detail.this,"Event not deleted",Toast.LENGTH_LONG).show();
                                }
                            }
                        }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
                AlertDialog alert = alert_builder.create();
                alert.setTitle("Confirm Delete");
                alert.show();
            }
        });*/
    }

    public void delete(){
            AlertDialog.Builder alert_builder =  new AlertDialog.Builder(Detail.this);
            alert_builder.setMessage("Do you want to delete this event?").setCancelable(false)
                    .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            BirthDto dto = new BirthDto();
                            Common common = new Common();
                            DataBaseHelper dbh = new DataBaseHelper(Detail.this);
                            dto.setOccasion(occasion);
                            dto.setName(name);
                            dto.setBirthDate(birthDate);
                            dto.setAlarmFlag(alarmFlag);
                                /*String alarmDateArr[] = alarm_Date.split(" - ");
                                dto.setAlarmDay(Integer.parseInt(alarmDateArr[0]));
                                dto.setAlarmMonth(common.getMonthInInt(alarmDateArr[1]));*/
                            dto.setAlarmDay(alarmDay);
                            dto.setAlarmMonth(alarmMonth);
                            dto.setAlarmTime(alarmTime);
                            dto.setContactNo(contactNo);
                            dto.setSmsFlag(smsFlag);
                            dto.setSmsData(smsData);
                            Boolean deleteFlag = dbh.deletedta(dto);
                            if(deleteFlag){
                                String userId = sharedPreferences.getString("userId", null);
                                if (null != userId & ("Birthday".equalsIgnoreCase(occasion) | "Anniversary".equalsIgnoreCase(occasion))
                                        & Common.isNetworkAvailable(getApplicationContext())){
                                    JSONObject jsonObject = new JSONObject();
                                    try {
                                        jsonObject.put("userId", userId);

                                        JSONObject oldJsonData = new JSONObject();
                                        oldJsonData.put(Constant.col1, occasion);
                                        oldJsonData.put(Constant.col2, name);
                                        oldJsonData.put(Constant.col3, birthDate);
                                        oldJsonData.put(Constant.col6, alarmFlag);
                                        oldJsonData.put(Constant.col7, alarmDay);
                                        oldJsonData.put(Constant.col8, alarmMonth);
                                        oldJsonData.put(Constant.col9, alarmTime);
                                        oldJsonData.put(Constant.col10, contactNo);
                                        oldJsonData.put(Constant.col11, smsFlag);
                                        oldJsonData.put(Constant.col12, smsData);
                                        jsonObject.put("oldData", oldJsonData.toString());
                                        Intent intent1 = new Intent(getApplicationContext(), BackgroundService.class);
                                        intent1.setAction("deleteDataFromServer");
                                        intent1.putExtra("jsonData", jsonObject.toString());
                                        startService(intent1);
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                                Toast.makeText(Detail.this,"Event deleted",Toast.LENGTH_LONG).show();
                                Intent intent = new Intent(Detail.this,MainActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                startActivity(intent);
                            }
                            else{
                                Toast.makeText(Detail.this,"Event not deleted",Toast.LENGTH_LONG).show();
                            }
                        }
                    }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.cancel();
                }
            });
            AlertDialog alert = alert_builder.create();
            alert.setTitle("Confirm Delete");
            alert.show();
    }

    public void update(){
        Intent intent = new Intent(Detail.this, Update.class);
        intent.putExtra("occasion",occasion);
        intent.putExtra("name",name);
        intent.putExtra("birth_Date",birthDate);
        intent.putExtra("alarm_Flag",alarmFlag);
        intent.putExtra("alarm_Date",alarmDate);
        intent.putExtra("alarm_Time",alarmTime);
                /*intent.putExtra("alarm_day",alarm_day);
                intent.putExtra("alarm_month",alarm_month);*/
        intent.putExtra("alarm_day",alarmDay);
        intent.putExtra("alarm_month",alarmMonth);
        intent.putExtra("contactNo",contactNo);
        intent.putExtra("smsFlag",smsFlag);
        intent.putExtra("smsData", smsData);

        // intent .putExtra("activity",activity);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        /*if (id == R.id.action_update) {
            Toast.makeText(getApplicationContext(),"More info clicked",Toast.LENGTH_LONG).show();
            update();
            return true;
        }*/

        if (id == R.id.action_delete) {
            //Toast.makeText(getApplicationContext(),"Delete clicked",Toast.LENGTH_LONG).show();
            delete();
            return true;
        }

        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        // Write your code here
        super.onBackPressed();
    }
}
