package com.apparpaltd.abhishek.birthdayanniversaryreminder;


import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;


/**
 * A simple {@link Fragment} subclass.
 */
public class settings extends Fragment {


    public settings() {
        // Required empty public constructor
    }

    private EditText textChoose;
    private Button btmChoose,btmSave,btmPlayStop;
    private RadioButton radioBtmDefault;
    private RadioButton radioBtmCustom;
    private RadioGroup radioGroup;
    private Switch switchSyncAutomatically,switchDeleteAutomatically,switchCancelAllAlarm,switchMuteAllAlarm;
    private MediaPlayer previewMediaPlayer;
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
        btmPlayStop = (Button)view.findViewById(R.id.btmPlayStop);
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
        String paramName,paramValue;
        while(cursor.moveToNext()){
            paramName=cursor.getString(0);
            paramValue=cursor.getString(1);
            if("RingtonePath".equalsIgnoreCase(paramName)){
                if ("Default".equalsIgnoreCase(paramValue)){
                    radioBtmDefault.setChecked(true);
                    radioBtmCustom.setChecked(false);
                    textChoose.setText("Choose one");
                    textChoose.setEnabled(false);
                    btmChoose.setEnabled(false);
                    btmPlayStop.setEnabled(false);
                }else{
                    alarmtonePath = paramValue;
                    radioBtmDefault.setChecked(false);
                    radioBtmCustom.setChecked(true);
                    btmPlayStop.setEnabled(true);
                }
            }
            if("RingtoneName".equalsIgnoreCase(paramName)){
                if (!"Default".equalsIgnoreCase(paramValue)){
                    alarmtoneName=paramValue;
                    textChoose.setText(paramValue);
                    textChoose.setEnabled(true);
                    btmChoose.setEnabled(true);
                    btmPlayStop.setEnabled(true);
                }
            }
            if("AutomaticBackup".equalsIgnoreCase(paramName)){
                if("Yes".equalsIgnoreCase(paramValue)){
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
            if("CancelAllAlarm".equalsIgnoreCase(paramName)){
                if("Yes".equalsIgnoreCase(paramValue)){
                    switchCancelAllAlarm.setChecked(true);
                }else{
                    switchCancelAllAlarm.setChecked(false);
                }
            }

            if("MuteAllAlarm".equalsIgnoreCase(paramName)){
                if("Yes".equalsIgnoreCase(paramValue)){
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
                    btmPlayStop.setEnabled(false);
                    stopPreview();
                } else {
                    textChoose.setEnabled(true);
                    btmChoose.setEnabled(true);
                    if (alarmtonePath != null && !alarmtonePath.isEmpty()) {
                        btmPlayStop.setEnabled(true);
                    }
                }
            }
        });

        btmChoose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("audio/*");
                startActivityForResult(intent, 10);
            }
        });

        btmPlayStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ("Play".equalsIgnoreCase(btmPlayStop.getText().toString())) {
                    if (alarmtonePath != null && !alarmtonePath.isEmpty()) {
                        try {
                            if (previewMediaPlayer != null) {
                                previewMediaPlayer.release();
                            }
                            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                    .build();
                            previewMediaPlayer = new MediaPlayer();
                            previewMediaPlayer.setAudioStreamType(AudioManager.STREAM_RING);
                            previewMediaPlayer.setAudioAttributes(audioAttributes);
                            previewMediaPlayer.setDataSource(getActivity(), Uri.parse(alarmtonePath));
                            previewMediaPlayer.prepare();
                            previewMediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                                @Override
                                public void onCompletion(MediaPlayer mp) {
                                    if (btmPlayStop != null) {
                                        btmPlayStop.setText("Play");
                                    }
                                }
                            });
                            previewMediaPlayer.start();
                            btmPlayStop.setText("Stop");
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(getActivity(), "Unable to play audio", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    stopPreview();
                }
            }
        });

        switchSyncAutomatically.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // No storage permission needed for app-specific external storage
            }
        });

        btmSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopPreview();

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

    private void stopPreview() {
        if (previewMediaPlayer != null) {
            try {
                if (previewMediaPlayer.isPlaying()) {
                    previewMediaPlayer.stop();
                }
                previewMediaPlayer.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
            previewMediaPlayer = null;
        }
        if (btmPlayStop != null) {
            btmPlayStop.setText("Play");
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if(requestCode == 10 && resultCode == -1){
            if(null!=data) {
                Uri uriSound = data.getData();
                if (uriSound != null) {
                    try {
                        final int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                        getActivity().getContentResolver().takePersistableUriPermission(uriSound, takeFlags);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    String name = "Custom Tone";
                    try (Cursor cursor = getActivity().getContentResolver().query(uriSound, null, null, null, null)) {
                        if (cursor != null && cursor.moveToFirst()) {
                            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                            if (nameIndex != -1) {
                                name = cursor.getString(nameIndex);
                                if (name.contains(".")) {
                                    name = name.substring(0, name.lastIndexOf("."));
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    alarmtonePath = uriSound.toString();
                    alarmtoneName = name;
                    textChoose.setText(name);
                    btmPlayStop.setEnabled(true);
                    btmPlayStop.setText("Play");
                }
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopPreview();
    }

    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE: {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // no-op
                } else {
                    Toast.makeText(getActivity(),"Permission denied",Toast.LENGTH_LONG).show();
                }
                return;
            }
            case MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE: {
                if (grantResults.length > 0 && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                    if (!ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                        AlertDialog.Builder alert_builder =  new AlertDialog.Builder(getActivity());
                        alert_builder.setTitle("Write External Storage disabled");
                        alert_builder.setMessage("Please enable write external storage permission.").setCancelable(false)
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        // no-op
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
                    }
                }
                return;
            }
        }
    }
}
