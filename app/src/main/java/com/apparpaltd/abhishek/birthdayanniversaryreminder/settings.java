package com.apparpaltd.abhishek.birthdayanniversaryreminder;


import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;

import java.util.Timer;
import java.util.TimerTask;

import static android.support.v4.content.WakefulBroadcastReceiver.startWakefulService;


/**
 * A simple {@link Fragment} subclass.
 */
public class settings extends Fragment {


    public settings() {
        // Required empty public constructor
    }

    private EditText textChoose;
    private Button btmChoose,btmSave;
    private RadioButton radioBtmDefault;
    private RadioButton radioBtmCustom;
    private RadioGroup radioGroup;
    private Switch switchSyncAutomatically,switchDeleteAutomatically,switchCancelAllAlarm,switchMuteAllAlarm;
    DataBaseHelper dataBaseHelper;
    private static String alarmtonePath,alarmtoneName;
    public static final int MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE=202;
    public static final int MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE=120;
    Common common;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_settings, container, false);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        textChoose = (EditText)view.findViewById(R.id.textChoose);
        btmChoose = (Button)view.findViewById(R.id.btmChoose);
        btmSave = (Button)view.findViewById(R.id.btmSave);
        radioBtmDefault = (RadioButton)view.findViewById(R.id.radioBtmDefault);
        radioBtmCustom = (RadioButton)view.findViewById(R.id.radioBtmCustom);
        radioGroup = (RadioGroup)view.findViewById(R.id.radioGroup1);
        switchSyncAutomatically = (Switch)view.findViewById(R.id.switchSyncAutomatically);
        switchCancelAllAlarm = (Switch)view.findViewById(R.id.switchCancelAllAlarm);
        switchMuteAllAlarm = (Switch)view.findViewById(R.id.switchMuteAllAlarm);
        dataBaseHelper = new DataBaseHelper(getActivity());
        populateData(view);
    }

    public void populateData(View view){
        Cursor cursor = dataBaseHelper.settingData();
        String param_name,param_value;
        while(cursor.moveToNext()){
            param_name=cursor.getString(0);
            param_value=cursor.getString(1);
            System.out.println("param_name : "+param_name+", param_value : "+param_value);
            if("RingtonePath".equalsIgnoreCase(param_name)){
                if ("Default".equalsIgnoreCase(param_value)){
                    radioBtmDefault.setChecked(true);
                    radioBtmCustom.setChecked(false);
                    textChoose.setText("Choose one");
                    textChoose.setEnabled(false);
                    btmChoose.setEnabled(false);
                }else{
                    alarmtonePath = param_value;
                    radioBtmDefault.setChecked(false);
                    radioBtmCustom.setChecked(true);
                }
            }
            if("RingtoneName".equalsIgnoreCase(param_name)){
                if (!"Default".equalsIgnoreCase(param_value)){
                    alarmtoneName=param_value;
                    textChoose.setText(param_value);
                    textChoose.setEnabled(true);
                    btmChoose.setEnabled(true);
                }
            }
            if("AutomaticBackup".equalsIgnoreCase(param_name)){
                if("Yes".equalsIgnoreCase(param_value)){
                    if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            == PackageManager.PERMISSION_GRANTED) {
                        switchSyncAutomatically.setChecked(true);
                    }else {
                        switchSyncAutomatically.setChecked(false);
                    }
                }else{
                    switchSyncAutomatically.setChecked(false);
                }
            }
            if("CancelAllAlarm".equalsIgnoreCase(param_name)){
                if("Yes".equalsIgnoreCase(param_value)){
                    switchCancelAllAlarm.setChecked(true);
                }else{
                    switchCancelAllAlarm.setChecked(false);
                }
            }

            if("MuteAllAlarm".equalsIgnoreCase(param_name)){
                if("Yes".equalsIgnoreCase(param_value)){
                    switchMuteAllAlarm.setChecked(true);
                }else{
                    switchMuteAllAlarm.setChecked(false);
                }
            }
        }
        updateData(view);
    }

    public void updateData(final View view){

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton rdBtm = (RadioButton) view.findViewById(checkedId);
                if ("Default".equalsIgnoreCase(rdBtm.getText().toString())) {
                    textChoose.setEnabled(false);
                    btmChoose.setEnabled(false);
                } else {
                    textChoose.setEnabled(true);
                    btmChoose.setEnabled(true);
                }
            }
        });

        btmChoose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                            MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
                } else {
                    Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI);
                    startActivityForResult(intent, 10);
                }
            }
        });

        switchSyncAutomatically.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(switchSyncAutomatically.isChecked()){
                    if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                                MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE);
                    }
                }
            }
        });

        btmSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("AddNewItemFlag", 1);
                String AutomaticSyncValue, AutomaticDeleteCusEvents, CancelAllAlarm,MuteAllAlarm;
                //getting automatic sync data
                if (switchSyncAutomatically.isChecked()) {
                    AutomaticSyncValue="Yes";
                } else {
                    AutomaticSyncValue="No";
                }

                if (switchCancelAllAlarm.isChecked()) {
                    CancelAllAlarm="Yes";
                } else {
                    CancelAllAlarm = "No";
                }

                if (switchMuteAllAlarm.isChecked()) {
                    MuteAllAlarm="Yes";
                } else {
                    MuteAllAlarm = "No";
                }

                /*if (radioBtmDefault.isChecked()) {
                    dataBaseHelper.configUpdate("RingtonePath", "Default");
                    dataBaseHelper.configUpdate("RingtoneName", "Default");
                    dataBaseHelper.configUpdate("AutomaticBackup", AutomaticSyncValue);
                    getActivity().startActivity(intent);
                } else {
                    if ("Choose one".equalsIgnoreCase(textChoose.getText().toString())) {
                        Toast.makeText(getActivity(), "Please select a AlarmTone", Toast.LENGTH_LONG).show();
                    } else {
                        dataBaseHelper.configUpdate("RingtonePath", alarmtonePath);
                        dataBaseHelper.configUpdate("RingtoneName", alarmtoneName);
                        dataBaseHelper.configUpdate("AutomaticBackup", AutomaticSyncValue);
                        getActivity().startActivity(intent);
                    }
                }*/

                boolean isUpdate = true;
                if (radioBtmDefault.isChecked()) {
                    alarmtonePath = "Default";
                    alarmtoneName = "Default";
                    isUpdate = true;
                } else {
                    if ("Choose one".equalsIgnoreCase(textChoose.getText().toString())) {
                        Toast.makeText(getActivity(), "Please select a AlarmTone", Toast.LENGTH_LONG).show();
                        isUpdate = false;
                    } else {
                        isUpdate = true;
                    }
                }

                if (isUpdate) {
                    dataBaseHelper.configUpdate("RingtonePath", alarmtonePath);
                    dataBaseHelper.configUpdate("RingtoneName", alarmtoneName);
                    dataBaseHelper.configUpdate("AutomaticBackup", AutomaticSyncValue);
                    dataBaseHelper.configUpdate("CancelAllAlarm", CancelAllAlarm);
                    dataBaseHelper.configUpdate("MuteAllAlarm", MuteAllAlarm);
                    getActivity().startActivity(intent);
                }
            }
        });

    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        //Toast.makeText(getActivity(),"In onActivityResult",Toast.LENGTH_LONG).show();
        if(requestCode == 10){
            if(null!=data) {
                //getting URI of selected music for mediaPlayer
                Uri uriSound = data.getData();
                //Start of getting name
                String[] pro = {MediaStore.Audio.Media.DATA};
                Cursor cursor = getActivity().managedQuery(uriSound, pro, null, null, null);
                int index = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                cursor.moveToFirst();
                String nameWithPath = cursor.getString(index);
                String name = nameWithPath.substring((nameWithPath.lastIndexOf("/") + 1), nameWithPath.lastIndexOf("."));
                System.out.println("Uri toString : " + uriSound.toString());
                System.out.println("Name : " + name);
                //End of getting name
                alarmtonePath = uriSound.toString();
                //alarmtoneName=uriSound.toString();
                alarmtoneName = name;
                //textChoose.setText(uriSound.toString());
                textChoose.setText(name);
            }
        }
    }

    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        //System.out.println("Inside onRequestPermissionsResult in settings");
        //Toast.makeText(MainActivity.this,"Inside onRequestPermissionsResult in MainActivity",Toast.LENGTH_LONG).show();
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI);
                    startActivityForResult(intent, 10);
                } else {
                    Toast.makeText(getActivity(),"Permission denied",Toast.LENGTH_LONG).show();
                }
                return;
            }
            case MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                    if (!ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                        AlertDialog.Builder alert_builder =  new AlertDialog.Builder(getActivity());
                        alert_builder.setTitle("Write External Storage disabled");
                        alert_builder.setMessage("Please enable write external storage permission.").setCancelable(false)
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        Intent intent = new Intent();
                                        intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                        final String appPackageName = getContext().getPackageName();
                                        Uri uri = Uri.fromParts("package", appPackageName, null);
                                        intent.setData(uri);
                                        startActivity(intent);
                                    }
                                }).setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(getActivity(),"Permission denied",Toast.LENGTH_LONG).show();
                                switchSyncAutomatically.setChecked(false);
                                dialog.cancel();
                            }
                        });
                        AlertDialog alert = alert_builder.create();
                        alert.show();
                    }
                    else{
                        Toast.makeText(getActivity(),"Permission denied",Toast.LENGTH_LONG).show();
                        switchSyncAutomatically.setChecked(false);
                    }
                }
                return;
            }
        }
    }
}
