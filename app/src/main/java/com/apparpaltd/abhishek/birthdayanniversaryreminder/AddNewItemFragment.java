package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import androidx.fragment.app.Fragment;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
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

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;


/**
 * A simple {@link Fragment} subclass.
 */
public class AddNewItemFragment extends Fragment {

    private RadioButton rdBtmBday,rdBtmAniversary,rdBtmCustom;
    private EditText textName,textDate,textAlarmDate,textAlarmTime,textContactNo,textSMSData,textOtherEvent,textAlarmHiddenTime;
    private Button btmAdd;
    private ImageButton btmDate,btmAlarmDate,btmAlarmTime,btmSelectContactNo,btmSelectMsg;
    private RadioGroup rdGroup;
    private RadioButton rdBtm;
    private CheckBox checkBoxAlarm,checkBoxSMS,checkBoxYear;
    int year_x,month_x,day_x,hour_x,minute_x;
    static final int Dialog_x=0;
    static final int Dialog_y=1;
    static final int Dialog_z=2;
    static final int PICK_CONTACT = 11;
    final Calendar cal = Calendar.getInstance();
    public static final int MY_PERMISSIONS_REQUEST_READ_CONTACTS=10;
    public static int presstextContactNoCount = 0;
    DataBaseHelper myDbh;
    static Context context;
    Common common;

    //for adds
    private AdView mAdView;
    private Button btnFullscreenAd;

    protected ArrayList<CharSequence> selectedReceivers = new ArrayList<>();
    //protected Button selectReceiversBtn;
    protected String  wishText= "";

    private SharedPreferences mSharedPreferences;

    public AddNewItemFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_add_new_item, container, false);
        rdBtmBday = (RadioButton)view.findViewById(R.id.rdbtmbday);
        rdBtmAniversary = (RadioButton)view.findViewById(R.id.rdbtmaniversary);
        textName = (EditText)view.findViewById(R.id.textname);
        textDate = (EditText)view.findViewById(R.id.textdate);
        textAlarmDate = (EditText)view.findViewById(R.id.textAlarmDate);
        textAlarmTime = (EditText)view.findViewById(R.id.textAlarmTime);
        textContactNo = (EditText)view.findViewById(R.id.textContactNo);
        textSMSData = (EditText)view.findViewById(R.id.textSMSData);
        btmAdd = (Button)view.findViewById(R.id.btmadd);
        btmDate = (ImageButton)view.findViewById(R.id.btmDate);
        btmAlarmDate = (ImageButton)view.findViewById(R.id.btmAlarmDate);
        btmAlarmTime = (ImageButton)view.findViewById(R.id.btmAlarmTime);
        btmSelectContactNo = (ImageButton)view.findViewById(R.id.btmContactNo);
        rdGroup = (RadioGroup)view.findViewById(R.id.rdgroup);
        checkBoxAlarm = (CheckBox)view.findViewById(R.id.checkBoxAlarm);
        checkBoxSMS = (CheckBox)view.findViewById(R.id.checkBoxSMS);
        year_x = cal.get(Calendar.YEAR);
        month_x = cal.get(Calendar.MONTH);
        day_x = cal.get(Calendar.DAY_OF_MONTH);
        context = getActivity();
        myDbh = new DataBaseHelper(context);
        common = new Common();
        btmDate.setColorFilter(context.getResources().getColor(R.color.IconColor));
        btmAlarmDate.setColorFilter(context.getResources().getColor(R.color.IconColor));
        btmAlarmTime.setColorFilter(context.getResources().getColor(R.color.IconColor));
        btmSelectContactNo.setColorFilter(context.getResources().getColor(R.color.IconColor));

        textOtherEvent = (EditText)view.findViewById(R.id.textOtherEvent);
        rdBtmCustom = (RadioButton)view.findViewById(R.id.rdbtmCustomEvent);
        checkBoxYear = (CheckBox)view.findViewById(R.id.checkBoxYear);

        btmSelectMsg =(ImageButton)view.findViewById(R.id.btmSelectMsg);
        btmSelectMsg.setColorFilter(context.getResources().getColor(R.color.IconColor));

        textAlarmHiddenTime=(EditText)view.findViewById(R.id.textAlarmHiddenTime);

        mSharedPreferences = getActivity().getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", getActivity().MODE_PRIVATE);
        //mAdView = (AdView) view.findViewById(R.id.adView);
        //selectDate();
        return  view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        /*AdRequest adRequest = new AdRequest.Builder()
                .build();
        mAdView.loadAd(adRequest);*/

        addNewItem(view);
        //showDatePicker();
    }

    public void addNewItem(final View view){

        textDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerFragment date = new DatePickerFragment();
                Bundle args = new Bundle();
                args.putInt("year", cal.get(Calendar.YEAR));
                args.putInt("month", cal.get(Calendar.MONTH));
                args.putInt("day", cal.get(Calendar.DAY_OF_MONTH));
                args.putString("method","birthDate");
                date.setArguments(args);
                date.setCallBack(onDate);
                date.show(getFragmentManager(), "date picker");
                hideKeyboardFrom(context,v);
            }
        });

        btmDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerFragment date = new DatePickerFragment();
                Bundle args = new Bundle();
                args.putInt("year", cal.get(Calendar.YEAR));
                args.putInt("month", cal.get(Calendar.MONTH));
                args.putInt("day", cal.get(Calendar.DAY_OF_MONTH));
                args.putCharSequence("method", "birthDate");
                date.setArguments(args);
                date.setCallBack(onDate);
                date.show(getFragmentManager(), "date picker");
                hideKeyboardFrom(context,v);
            }
        });

        textAlarmDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerFragment date = new DatePickerFragment();
                Bundle args = new Bundle();
                String birthDate = textDate.getText().toString();
                if (birthDate == null || birthDate.equalsIgnoreCase("")) {
                    year_x = cal.get(Calendar.YEAR);
                    month_x = cal.get(Calendar.MONTH);
                    day_x = cal.get(Calendar.DAY_OF_MONTH);
                }else{
                    String birth_arr[]=birthDate.split("-");
                    year_x = cal.get(Calendar.YEAR);
                    //month_x = Integer.parseInt(birth_arr[1])-1;
                    month_x = common.getMonthInInt(birth_arr[1])-1;
                    day_x = Integer.parseInt(birth_arr[0]);
                }
                args.putInt("year", year_x);
                args.putInt("month", month_x);
                args.putInt("day", day_x);
                args.putCharSequence("method", "alarmDate");
                date.setArguments(args);
                date.setCallBack(onAlarmDate);
                date.show(getFragmentManager(), "date picker");
            }
        });

        btmAlarmDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerFragment date = new DatePickerFragment();
                Bundle args = new Bundle();
                String birthDate = textDate.getText().toString();
                if (birthDate.equalsIgnoreCase("") || birthDate == null) {
                    year_x = cal.get(Calendar.YEAR);
                    month_x = cal.get(Calendar.MONTH);
                    day_x = cal.get(Calendar.DAY_OF_MONTH);
                }else{
                    String birth_arr[]=birthDate.split("-");
                    year_x = cal.get(Calendar.YEAR);
                    //month_x = Integer.parseInt(birth_arr[1])-1;
                    month_x = common.getMonthInInt(birth_arr[1])-1;
                    day_x = Integer.parseInt(birth_arr[0]);
                }
                args.putInt("year", year_x);
                args.putInt("month", month_x);
                args.putInt("day", day_x);
                args.putCharSequence("method", "alarmDate");
                date.setArguments(args);
                date.setCallBack(onAlarmDate);
                date.show(getFragmentManager(), "date picker");
            }
        });

        textAlarmTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TimePickerFragment time = new TimePickerFragment();
                time.setCallBack(onTime);
                time.show(getFragmentManager(), "time picker");
            }
        });

        btmAlarmTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TimePickerFragment time = new TimePickerFragment();
                time.setCallBack(onTime);
                time.show(getFragmentManager(), "time picker");
            }
        });

        textContactNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                presstextContactNoCount++;
                if((presstextContactNoCount%2)!=0){
                    if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_CONTACTS)
                            != PackageManager.PERMISSION_GRANTED) {

                        // No explanation needed, we can request the permission.
                        //System.out.println("Requesting for permission");
                        /*ActivityCompat.requestPermissions(getActivity(),
                                new String[]{Manifest.permission.READ_CONTACTS},
                                MY_PERMISSIONS_REQUEST_READ_CONTACTS);*/
                        getParentFragment().requestPermissions(new String[]{Manifest.permission.READ_CONTACTS},
                                MY_PERMISSIONS_REQUEST_READ_CONTACTS);

                        // MY_PERMISSIONS_REQUEST_READ_CONTACTS is an
                        // app-defined int constant. The callback method gets the
                        // result of the request.
                    }else {
                        //System.out.println("Permission already granted");
                        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
                        //intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
                        getParentFragment().startActivityForResult(intent, PICK_CONTACT);
                    }
                }
            }
        });

        btmSelectContactNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_CONTACTS)
                        != PackageManager.PERMISSION_GRANTED) {

                    // No explanation needed, we can request the permission.
                    //System.out.println("Requesting for permission");
                        /*ActivityCompat.requestPermissions(getActivity(),
                                new String[]{Manifest.permission.READ_CONTACTS},
                                MY_PERMISSIONS_REQUEST_READ_CONTACTS);*/
                    getParentFragment().requestPermissions(new String[]{Manifest.permission.READ_CONTACTS},
                            MY_PERMISSIONS_REQUEST_READ_CONTACTS);

                    // MY_PERMISSIONS_REQUEST_READ_CONTACTS is an
                    // app-defined int constant. The callback method gets the
                    // result of the request.
                }else {
                    //System.out.println("Permission already granted");
                    Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
                    //intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
                    getParentFragment().startActivityForResult(intent, PICK_CONTACT);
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
                    btmAlarmDate.setColorFilter(context.getResources().getColor(R.color.IconColor));
                    btmAlarmTime.setColorFilter(context.getResources().getColor(R.color.IconColor));
                } else {
                    textAlarmDate.setEnabled(false);
                    textAlarmTime.setEnabled(false);
                    btmAlarmDate.setEnabled(false);
                    btmAlarmTime.setEnabled(false);
                    btmAlarmDate.setColorFilter(context.getResources().getColor(R.color.IconDisableColor));
                    btmAlarmTime.setColorFilter(context.getResources().getColor(R.color.IconDisableColor));
                }
            }
        });

        checkBoxSMS.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    textSMSData.setHint("SMS Text");
                }else{
                    textSMSData.setHint("SMS Text(Optional)");
                }
            }
        });

        rdBtmCustom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    textOtherEvent.setVisibility(View.VISIBLE);
                }else{
                    textOtherEvent.setVisibility(View.GONE);
                }
            }
        });

        btmSelectMsg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedRdBtmId = rdGroup.getCheckedRadioButtonId();
                rdBtm = (RadioButton) view.findViewById(selectedRdBtmId);
                String event = rdBtm.getText().toString();
                if("Custom".equalsIgnoreCase(event)){
                    Toast.makeText(getActivity(),"No text available for Custom events",Toast.LENGTH_LONG).show();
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

        btmAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String eventText;
                int selectedRdBtmId = rdGroup.getCheckedRadioButtonId();
                rdBtm = (RadioButton) view.findViewById(selectedRdBtmId);

                eventText = rdBtm.getText().toString();

                if("Custom".equalsIgnoreCase(eventText)){
                    eventText=textOtherEvent.getText().toString();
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

                if("".equalsIgnoreCase(eventText) || null == eventText){
                    Toast.makeText(context, R.string.Custom_event_cannot_be_blank, Toast.LENGTH_SHORT).show();
                }else{
                    if (name.equalsIgnoreCase("") || name == null) {
                        Toast.makeText(context, R.string.Name_cannot_be_blank, Toast.LENGTH_SHORT).show();
                    } else {
                        if (date.equalsIgnoreCase("") || date == null) {
                            Toast.makeText(context, R.string.Birth_date_cannot_be_blank, Toast.LENGTH_SHORT).show();
                        } else {
                            if (checkBoxAlarm.isChecked()) {
                                alarmFlag = "Yes";
                                String alarm_date = textAlarmDate.getText().toString();
                                if ("".equalsIgnoreCase(alarm_date) || null == alarm_date) {
                                    Toast.makeText(context, R.string.Alarm_Date_cannot_be_blank, Toast.LENGTH_SHORT).show();
                                    alarmCheck=false;
                                }
                                else {
                                    String alarm_arr[] = alarm_date.split("-");
                                    alarm_day = Integer.parseInt(alarm_arr[0]);
                                    //alarm_month = Integer.parseInt(alarm_arr[1]);
                                    alarm_month = common.getMonthInInt(alarm_arr[1]);
                                }
                                //alarm_time=textAlarmTime.getText().toString();
                                alarm_time=textAlarmHiddenTime.getText().toString();
                                if(alarmCheck) {
                                    if ("".equalsIgnoreCase(alarm_time) || null == alarm_time) {
                                        Toast.makeText(context, R.string.Alarm_Time_cannot_be_blank, Toast.LENGTH_SHORT).show();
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
                                        Toast.makeText(context, R.string.Contact_no_cannot_be_blank, Toast.LENGTH_SHORT).show();
                                        smsCheck=false;
                                    }
                                    if(smsCheck) {
                                        if (SMSData.equalsIgnoreCase("") || SMSData == null) {
                                            Toast.makeText(context, R.string.SMS_data_cannot_be_blank, Toast.LENGTH_SHORT).show();
                                            smsCheck = false;
                                        }
                                    }
                                } else {
                                    SMSFlag = "No";
                                }
                                if(smsCheck){
                                    String birth_arr[] = date.split("-");
                                    int birth_day = Integer.parseInt(birth_arr[0]);
                                    //int birth_month = Integer.parseInt(birth_arr[1]);
                                    int birth_month = common.getMonthInInt(birth_arr[1]);
                                /*int birth_year=0;
                                if(birth_arr.length>2){
                                    birth_year = Integer.parseInt(birth_arr[2]);
                                }else{
                                    birth_year=0;
                                }

                                System.out.println("birth_year : "+ birth_year);*/
                                    //boolean flag = myDbh.addData(rdBtm.getText().toString(), name, date, birth_day, birth_month, alarmFlag, alarm_day, alarm_month, alarm_time, contactNo, SMSFlag, SMSData);
                                    boolean flag = myDbh.addData(eventText, name, date, birth_day, birth_month, alarmFlag, alarm_day, alarm_month, alarm_time, contactNo, SMSFlag, SMSData);
                                    if (flag) {
                                        Toast.makeText(context, R.string.Event_Added, Toast.LENGTH_SHORT).show();
                                        Calendar calendar = Calendar.getInstance();
                                        calendar.setTimeInMillis(new GregorianCalendar().getTimeInMillis());
                                        //System.out.println("For birthday "+birth_day+":"+calendar.get(Calendar.DAY_OF_MONTH)+"|"+birth_month+":"+(calendar.get(Calendar.MONTH)+1));
                                        if(birth_day==calendar.get(Calendar.DAY_OF_MONTH) && birth_month==(calendar.get(Calendar.MONTH)+1)){
                                            //System.out.println("Calling currentDayNotificationHandling");
                                            //currentDayNotificationHandling(name, rdBtm.getText().toString(),"No",contactNo,SMSData);
                                            currentDayNotificationHandling(name, eventText,"No",contactNo,SMSData);
                                        }
                                        if(alarm_day==calendar.get(Calendar.DAY_OF_MONTH) && alarm_month==(calendar.get(Calendar.MONTH)+1)){
                                            //currentDayAlarmHandling(name,rdBtm.getText().toString(),contactNo,SMSData,alarm_time,"No");
                                            currentDayAlarmHandling(name,eventText,contactNo,SMSData,alarm_time,"No");
                                        }

                                        String userId = mSharedPreferences.getString("userId", null);
                                        if(null!=userId & ("Birthday".equalsIgnoreCase(eventText) | "Anniversary".equalsIgnoreCase(eventText))
                                                & Common.isNetworkAvailable(getActivity())){
                                            Intent intent1 = new Intent(getActivity(),BackgroundService.class);
                                            intent1.setAction("addToServer");
                                            intent1.putExtra("userId", userId);
                                            intent1.putExtra("eventText",eventText );
                                            intent1.putExtra("name", name);
                                            intent1.putExtra("date", date);
                                            intent1.putExtra("birth_day", birth_day);
                                            intent1.putExtra("birth_month", birth_month);
                                            intent1.putExtra("alarmFlag", alarmFlag);
                                            intent1.putExtra("alarm_day", alarm_day);
                                            intent1.putExtra("alarm_month", alarm_month);
                                            intent1.putExtra("alarm_time", alarm_time);
                                            intent1.putExtra("contactNo", contactNo);
                                            intent1.putExtra("SMSFlag", SMSFlag);
                                            intent1.putExtra("SMSData", SMSData);
                                            getActivity().startService(intent1);
                                        }

                                        Intent intent = new Intent(context,MainActivity.class);
                                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                        intent.putExtra("AddNewItemFlag",0);
                                        startActivity(intent);
                                    /*textName.setText("");
                                    textDate.setText("");
                                    checkBoxAlarm.setChecked(true);
                                    textAlarmDate.setText("");
                                    textAlarmTime.setText("");
                                    textContactNo.setText("");
                                    checkBoxSMS.setChecked(true);
                                    textSMSData.setText("");*/
                                    } else
                                        Toast.makeText(context, R.string.Event_not_added, Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    }
                }
            }
        });
    }//Add_new_item() end

    /*public void showDatePicker(){
        btmDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerFragment date = new DatePickerFragment();
                date.setCallBack(onDate);
                date.show(getFragmentManager(), "date picker");
            }
        });

        btmSelectContactNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
                intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
                startActivityForResult(intent, PICK_CONTACT);
            }
        });

        btmAlarmTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TimePickerFragment time = new TimePickerFragment();
                time.setCallBack(onTime);
                time.show(getFragmentManager(),"time picker");
            }
        });
    }*/

    /*@Override
    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
        //System.out.println("inside onDateSet" + year + "|" + monthOfYear + "|" + dayOfMonth);
        Toast.makeText(context,year + "|" + monthOfYear + "|" + dayOfMonth,Toast.LENGTH_LONG).show();
    }*/


    DatePickerDialog.OnDateSetListener onDate = new DatePickerDialog.OnDateSetListener() {
        public void onDateSet(DatePicker view, int year, int monthOfYear,
                              int dayOfMonth) {
            //System.out.println("inside onDateSet" + year + "|" + (monthOfYear+1) + "|" + dayOfMonth);
            year_x = year;
            month_x= monthOfYear+1;
            day_x = dayOfMonth;
            //textDate.setText(day_x + "/" + month_x + "/" + year_x);
            //textDate.setText(day_x + "-" + common.getMonth(month_x));
            if(checkBoxYear.isChecked()){
                textDate.setText(day_x + "-" + common.getMonth(month_x));
            }else{
                textDate.setText(day_x + "-" + common.getMonth(month_x) + "-" + year_x);
            }
            textAlarmDate.setText(day_x + "-" + common.getMonth(month_x));

            textAlarmHiddenTime.setText("0:0");
            textAlarmTime.setText(Common.convertTime("0:0"));
           // Toast.makeText(context,day_x+"/"+month_x+"/"+year_x,Toast.LENGTH_LONG).show();
        }
    };


    DatePickerDialog.OnDateSetListener onAlarmDate = new DatePickerDialog.OnDateSetListener() {
        public void onDateSet(DatePicker view, int year, int monthOfYear,
                              int dayOfMonth) {
            //System.out.println("inside onAlarmDate" + year + "|" + (monthOfYear+1) + "|" + dayOfMonth);
            year_x = year;
            month_x= monthOfYear+1;
            day_x = dayOfMonth;
            textAlarmDate.setText(day_x + "-" + common.getMonth(month_x));
            //Toast.makeText(context,day_x+"/"+month_x+"/"+year_x,Toast.LENGTH_LONG).show();
        }
    };

    TimePickerDialog.OnTimeSetListener onTime = new TimePickerDialog.OnTimeSetListener() {
        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            textAlarmHiddenTime.setText(hourOfDay+":"+minute);
            textAlarmTime.setText(Common.convertTime(hourOfDay+":"+minute));
            //Toast.makeText(context, "onTimeSet in TimePicker " + hourOfDay + ":" + minute, Toast.LENGTH_LONG).show();
        }
    };

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        //System.out.println("Inside onRequestPermissionsResult in AddNewItemFragment");
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_READ_CONTACTS: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    //System.out.println("permission granted");
                    // permission was granted, yay! Do the
                    // contacts-related task you need to do.
                    Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
                    //intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
                    getParentFragment().startActivityForResult(intent, PICK_CONTACT);

                } else {
                    //System.out.println("Permission denied in AddNewItemFragment");
                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                    Toast.makeText(getActivity(),R.string.Permission_denied,Toast.LENGTH_LONG).show();
                }
                return;
            }

            // other 'case' lines to check for other
            // permissions this app might request
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        LinkedHashSet<String> check_duplicate=new LinkedHashSet<String>();
        //System.out.println("inside onActivityResult method| " + requestCode + " | " + resultCode + " | " + data);
        //Toast.makeText(context, "inside onActivityResult method | "+requestCode+" | "+resultCode, Toast.LENGTH_SHORT).show();
        if(PICK_CONTACT==requestCode) {
            //System.out.println("inside case");
            if (data != null) {
                /*//Toast.makeText(context, "data not null", Toast.LENGTH_SHORT).show();
                Uri contactData = data.getData();
                Cursor c = getActivity().managedQuery(contactData, null, null, null, null);
                if (c.moveToFirst()) {
                    //Toast.makeText(context, "cursor movetonext", Toast.LENGTH_SHORT).show();
                    String id = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts._ID));

                    String hasPhone =
                            c.getString(c.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER));

                    if (hasPhone.equalsIgnoreCase("1")) {
                        Cursor phones = getActivity().getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id, null, null);
                        phones.moveToFirst();
                        //Toast.makeText(context, "hasPhone.equalsIgnoreCase, "+id+" phones= "+phones, Toast.LENGTH_SHORT).show();
                        String cNumber = phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                        //Toast.makeText(context, cNumber, Toast.LENGTH_SHORT).show();
                        textContactNo.setText(cNumber);
                    }
                }*/
                Uri contactData = data.getData();
                String id = contactData.getLastPathSegment();
                Cursor c = getActivity().getContentResolver().query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                        ContactsContract.CommonDataKinds.Phone.CONTACT_ID + "=?",
                        new String[]{id}, null);

                int phoneIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                int phoneType = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE);
                if (c.getCount() > 1) { // contact has multiple phone numbers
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
                            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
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
                            alert.setOwnerActivity(getActivity());
                            alert.show();
                        }

                    } else System.out.println("No Contact no found");
                } else if (c.getCount() == 1) {
                    // contact has a single phone number, so there's no need to display a second dialog
                    if (c.moveToFirst()) {
                        String id1 = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts._ID));

                        String hasPhone =
                                c.getString(c.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER));

                        if (hasPhone.equalsIgnoreCase("1")) {
                            Cursor phones = getActivity().getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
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

    //Current Day event notification handling
    public void currentDayNotificationHandling(String name,String occasion,String smsStatus,String contactNo, String smsData){
        Random random = new Random();
        int notiID =210+ random.nextInt();
        Intent mreInfoIntent = new Intent(getActivity(), MoreInfoNotification.class);
        mreInfoIntent.putExtra("name",name);
        mreInfoIntent.putExtra("occasion",occasion);
        mreInfoIntent.putExtra("smsStatus",smsStatus);
        mreInfoIntent.putExtra("contactNo",contactNo);
        mreInfoIntent.putExtra("smsData",smsData);
        mreInfoIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        TaskStackBuilder taskStackBuilder = TaskStackBuilder.create(getActivity());
        taskStackBuilder.addParentStack(MoreInfoNotification.class);
        taskStackBuilder.addNextIntent(mreInfoIntent);
        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = taskStackBuilder.getPendingIntent(notiID, pendingFlags);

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
        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(getActivity(),getString(R.string.channel_name))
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

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getActivity());
        try {
            notificationManager.notify(notiID, mBuilder.build());
        } catch (SecurityException ignored) {
        }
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
            NotificationManager notificationManager = getActivity().getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    //Current Day event alarm handling
    public void currentDayAlarmHandling(String name,String occasion,String contactNo, String smsData,String time,String sendSMSAutoFlag){
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(new GregorianCalendar().getTimeInMillis());
        String time_arr[] = time.split(":");
        int hour = Integer.parseInt(time_arr[0]);
        int minute = Integer.parseInt(time_arr[1]);
        calendar.set(Calendar.HOUR_OF_DAY,hour);
        calendar.set(Calendar.MINUTE,minute);
        calendar.set(Calendar.SECOND, 0);
        Long difference = (new GregorianCalendar().getTimeInMillis()) - calendar.getTimeInMillis();
        //System.out.println("Difference = " + ((new GregorianCalendar().getTimeInMillis()) - calendar.getTimeInMillis()));
        //System.out.println("Alarm time = " + hour + ":" + minute);
        if(difference<=0){
            Random random = new Random();
            int notiID =220+ random.nextInt();
            AlarmSchedularReciever alarmSchedularReciever = new AlarmSchedularReciever();
            alarmSchedularReciever.setAlarm(getActivity(),name,occasion,contactNo,smsData,hour,minute,notiID,sendSMSAutoFlag);
        }
    }

    public static void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        menu.findItem(R.id.action_search).setVisible(false);
        super.onCreateOptionsMenu(menu, inflater);
    }

    protected void showSelectReceiversDialog(String event, CharSequence[] receivers) {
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

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder
                .setTitle(event+" Wishes")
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