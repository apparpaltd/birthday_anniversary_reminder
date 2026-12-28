package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TimePicker;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.URISyntaxException;
import java.util.Calendar;

public class Import_Export extends Fragment {

    public Import_Export() {
        // Required empty public constructor
    }

    Button btmImportFromContact,btmExportToSDCard,btmImportFromSdCard,btmShareBackup,btmImportFromServer,btmExportToServer;
    Common common;
    AlertDialog alert;
    public static final int MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE=15;
    public static final int  MY_PERMISSIONS_REQUEST_READ_CONTACTS =16;
    public static final int  MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE =17;
    private static final int FILE_SELECT_CODE = 0;
    private static final int CREATE_FILE_CODE = 2;

    FloatingActionButton fab;
    FragmentTransaction fragmentTransaction;

    LinearLayout layoutExportToServer,layoutImportFromServer;
    CheckBox checkboxForAlarmTime;
    EditText textAlarmTimeContact,textAlarmHiddenTimeContact;
    Button btmImportForContact;
    ImageButton btmAlarmTimeForContact;

    private SharedPreferences mPreferences;
    LinearLayout timerLayout;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_import__export, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        btmImportFromContact = (Button) view.findViewById(R.id.btmImportFromContacts);
        btmExportToSDCard = (Button) view.findViewById(R.id.btmExportToSDCard);
        btmImportFromSdCard = (Button) view.findViewById(R.id.btmImportFromSdCard);
        btmShareBackup = (Button) view.findViewById(R.id.btmShareBackup);
        fab = (FloatingActionButton)view.findViewById(R.id.fab);
        common = new Common();

        final LinearLayout importAlarmTimeLayout = (LinearLayout) view.findViewById(R.id.importAlarmTimeLayout);
        checkboxForAlarmTime = (CheckBox) view.findViewById(R.id.checkboxForAlarmTime);
        textAlarmTimeContact = (EditText) view.findViewById(R.id.textAlarmTimeContact);
        textAlarmHiddenTimeContact = (EditText) view.findViewById(R.id.textAlarmHiddenTimeContact);
        btmAlarmTimeForContact = (ImageButton) view.findViewById(R.id.btmAlarmTimeForContact);
        btmImportForContact = (Button) view.findViewById(R.id.btmImportForContact);

        btmImportFromContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_CONTACTS)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_CONTACTS},
                            MY_PERMISSIONS_REQUEST_READ_CONTACTS);
                } else {
                    if (importAlarmTimeLayout.getVisibility() == View.VISIBLE) {
                        importAlarmTimeLayout.setVisibility(View.GONE);
                    } else {
                        importAlarmTimeLayout.setVisibility(View.VISIBLE);
                    }
                }
            }
        });

        btmAlarmTimeForContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TimePickerFragment time = new TimePickerFragment();
                time.setCallBack(onTime);
                time.show(getParentFragmentManager(), "time picker");
            }
        });

        btmImportForContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent1 = new Intent(getActivity(), BackgroundService.class);
                intent1.setAction("importFromContacts");
                intent1.putExtra("AlarmStatus", checkboxForAlarmTime.isChecked() ? "Yes" : "No");
                intent1.putExtra("AlarmTime", textAlarmHiddenTimeContact.getText().toString());
                getActivity().startService(intent1);
                Toast.makeText(getActivity(), "Importing from Contacts...", Toast.LENGTH_LONG).show();
            }
        });

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("AddNewItemFlag", 1);
                startActivity(intent);
            }
        });

        btmExportToSDCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                String date = calendar.get(Calendar.DAY_OF_MONTH) + "-" + Common.getMonth((calendar.get(Calendar.MONTH) + 1)) + "-" + calendar.get(Calendar.YEAR);
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TITLE, "BAR_" + date + ".txt");
                try {
                    startActivityForResult(intent, CREATE_FILE_CODE);
                } catch (Exception e) {
                    Toast.makeText(getActivity(), "Unable to create file", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btmShareBackup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Calendar calendar = Calendar.getInstance();
                    String date = calendar.get(Calendar.DAY_OF_MONTH) + "-" + Common.getMonth((calendar.get(Calendar.MONTH) + 1)) + "-" + calendar.get(Calendar.YEAR);
                    java.io.File cacheFile = new java.io.File(getContext().getCacheDir(), "BAR_" + date + ".txt");
                    BufferedWriter bw = new BufferedWriter(new FileWriter(cacheFile, false));
                    DataBaseHelper db = new DataBaseHelper(getContext());
                    Cursor cursor = db.viewdata();
                    while (cursor.moveToNext()) {
                        bw.append(cursor.getString(0) + "," + cursor.getString(1) + "," + cursor.getString(2) + "," + cursor.getString(3) + ","
                                + cursor.getString(4) + "," + cursor.getString(5) + "," + cursor.getString(6) + "," + cursor.getString(7) + ","
                                + cursor.getString(8) + "," + cursor.getString(9) + "," + cursor.getString(10) + "," + cursor.getString(11));
                        bw.append("\n");
                    }
                    bw.close();
                    cursor.close();

                    Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", cacheFile);
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(shareIntent, "Share Backup File"));
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(getActivity(), "Sharing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        btmImportFromSdCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFileChooser();
            }
        });
    }

    TimePickerDialog.OnTimeSetListener onTime = new TimePickerDialog.OnTimeSetListener() {
        @Override
        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            textAlarmHiddenTimeContact.setText(hourOfDay + ":" + minute);
            textAlarmTimeContact.setText(Common.convertTime(hourOfDay + ":" + minute));
        }
    };

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MY_PERMISSIONS_REQUEST_READ_CONTACTS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                View view = getView();
                if (view != null) {
                    LinearLayout importAlarmTimeLayout = (LinearLayout) view.findViewById(R.id.importAlarmTimeLayout);
                    if (importAlarmTimeLayout != null) {
                        importAlarmTimeLayout.setVisibility(View.VISIBLE);
                    }
                }
            } else {
                Toast.makeText(getActivity(), "Read Contacts permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showFileChooser() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");

        try {
            startActivityForResult(
                    Intent.createChooser(intent, "Select Backup File"),
                    FILE_SELECT_CODE);
        } catch (Exception ex) {
            Toast.makeText(getActivity(), "Please install a File Manager.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case FILE_SELECT_CODE:
                if (resultCode == -1 && data != null) {
                    Uri uri = data.getData();
                    if (uri != null) {
                        Toast.makeText(getActivity(), "Import Started ..", Toast.LENGTH_LONG).show();
                        Intent intent1 = new Intent(getActivity(), BackgroundService.class);
                        intent1.setAction("importFromSdCard");
                        intent1.putExtra("path", uri.toString());
                        getActivity().startService(intent1);
                    } else {
                        Toast.makeText(getActivity(), "Wrong file selected.", Toast.LENGTH_LONG).show();
                    }
                }
                break;
            case CREATE_FILE_CODE:
                if (resultCode == -1 && data != null) {
                    Uri uri = data.getData();
                    if (uri != null) {
                        try {
                            OutputStream os = getContext().getContentResolver().openOutputStream(uri);
                            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(os));
                            DataBaseHelper db = new DataBaseHelper(getContext());
                            Cursor cursor = db.viewdata();
                            while (cursor.moveToNext()) {
                                bw.append(cursor.getString(0) + "," + cursor.getString(1) + "," + cursor.getString(2) + "," + cursor.getString(3) + ","
                                        + cursor.getString(4) + "," + cursor.getString(5) + "," + cursor.getString(6) + "," + cursor.getString(7) + ","
                                        + cursor.getString(8) + "," + cursor.getString(9) + "," + cursor.getString(10) + "," + cursor.getString(11));
                                bw.append("\n");
                            }
                            bw.close();
                            cursor.close();
                            Toast.makeText(getActivity(), "Exported Successfully", Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(getActivity(), "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }
}
