package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.drive.Drive;
import com.google.android.gms.drive.DriveClient;
import com.google.android.gms.drive.DriveContents;
import com.google.android.gms.drive.DriveFile;
import com.google.android.gms.drive.DriveFolder;
import com.google.android.gms.drive.DriveId;
import com.google.android.gms.drive.DriveResourceClient;
import com.google.android.gms.drive.MetadataChangeSet;
import com.google.android.gms.drive.OpenFileActivityOptions;
import com.google.android.gms.drive.query.Filters;
import com.google.android.gms.drive.query.SearchableField;
import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.URISyntaxException;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

public class Import_Export extends Fragment {

    public Import_Export() {
        // Required empty public constructor
    }

    Button btmImportFromContact,btmExportToSDCard,btmImportFromSdCard,btmExportToGoogleDrive,btmImportFromGoogleDrive,btmImportFromServer,btmExportToServer;
    Common common;
    AlertDialog alert;
    public static final int MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE=15;
    public static final int  MY_PERMISSIONS_REQUEST_READ_CONTACTS =16;
    public static final int  MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE =17;
    private static final int FILE_SELECT_CODE = 0;

    FloatingActionButton fab;
    FragmentTransaction fragmentTransaction;

    //For Save to google drive
    private static final String TAG = "drive-quickstart";
    private static final int REQUEST_CODE_SIGN_IN_EXPORT = 1;
    private static final int REQUEST_CODE_SIGN_IN_IMPORT = 2;
    protected static final int REQUEST_CODE_OPEN_ITEM = 3;
    private DriveClient mDriveClient;
    private DriveResourceClient mDriveResourceClient;
    private TaskCompletionSource<DriveId> mOpenItemTaskSource;

    //For timing while importing from contact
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
        btmImportFromContact = (Button)view.findViewById(R.id.btmImportFromContacts);
        btmExportToSDCard = (Button)view.findViewById(R.id.btmExportToSDCard);
        btmImportFromSdCard =(Button)view.findViewById(R.id.btmImportFromSdCard);
        btmExportToGoogleDrive = (Button)view.findViewById(R.id.btmExportToGoogleDrive);
        btmImportFromGoogleDrive = (Button)view.findViewById(R.id.btmImportFromGoogleDrive);
        fragmentTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        fab = (FloatingActionButton) view.findViewById(R.id.fab);

        //For timing while importing from contact
        timerLayout=(LinearLayout)view.findViewById(R.id.importAlarmTimeLayout);
        checkboxForAlarmTime=(CheckBox)view.findViewById(R.id.checkboxForAlarmTime);
        textAlarmTimeContact=(EditText)view.findViewById(R.id.textAlarmTimeContact);
        textAlarmHiddenTimeContact=(EditText)view.findViewById(R.id.textAlarmHiddenTimeContact);
        btmImportForContact=(Button)view.findViewById(R.id.btmImportForContact);
        btmAlarmTimeForContact=(ImageButton)view.findViewById(R.id.btmAlarmTimeForContact);

        btmImportFromServer=(Button)view.findViewById(R.id.btmImportFromServer);
        btmExportToServer=(Button)view.findViewById(R.id.btmExportToServer);
        mPreferences = getActivity().getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", getActivity().MODE_PRIVATE);
        layoutExportToServer=(LinearLayout)view.findViewById(R.id.layoutExportToServer);
        layoutImportFromServer=(LinearLayout)view.findViewById(R.id.layoutImportFromServer);

        /*if(!mPreferences.getBoolean("isPremium", false)){
            layoutExportToServer.setVisibility(View.GONE);
            layoutImportFromServer.setVisibility(View.GONE);
        }*/

        btmImportFromContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_CONTACTS)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_CONTACTS},
                            MY_PERMISSIONS_REQUEST_READ_CONTACTS);
                } else {
                    //Changes for importing events form contact with alarm time
                    importFromContactWithAlarmTime();
                }
            }
        });

        btmExportToSDCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder alert = new AlertDialog.Builder(
                        getActivity(), R.style.StackedAlertDialogStyle);
                alert.setTitle("Save To SD Card");
                //alert.setIcon(R.mipmap.ic_launcher); //app icon here
                alert.setMessage("Your data will be saved to a single file BAR.txt on SD card.\n\nYou will later find it in folder\n\"BirthdayAnniversaryReminder\"");

                alert.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });

                alert.setPositiveButton("Continue",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                                        != PackageManager.PERMISSION_GRANTED) {
                                    requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                                            MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE);
                                } else {
                                    Toast.makeText(getActivity(),"Export Started ..",Toast.LENGTH_LONG).show();
                                    Intent intent1 = new Intent(getActivity(),BackgroundService.class);
                                    intent1.setAction("exportToSDCard");
                                    intent1.putExtra("method", "Manual");
                                    getActivity().startService(intent1);
                                }
                            }
                        });
                alert.show();
            }
        });

        btmImportFromSdCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                            MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
                } else {
                    /*Toast.makeText(getActivity(),"Import Started ..",Toast.LENGTH_LONG).show();
                    Intent intent1 = new Intent(getActivity(), BackgroundService.class);
                    intent1.setAction("importFromSdCard");
                    getActivity().startService(intent1);*/
                    showFileChooser();
                }
            }
        });

        btmExportToGoogleDrive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(TAG, "Start sign in");
                if(Common.checkNetworkConnection(getActivity())){
                    Set<Scope> requiredScopes = new HashSet<>(2);
                    requiredScopes.add(Drive.SCOPE_FILE);
                    requiredScopes.add(Drive.SCOPE_APPFOLDER);
                    GoogleSignInAccount signInAccount = GoogleSignIn.getLastSignedInAccount(getContext());
                    if (signInAccount != null && signInAccount.getGrantedScopes().containsAll(requiredScopes)) {
                        mDriveClient = Drive.getDriveClient(getContext(), signInAccount);
                        mDriveResourceClient = Drive.getDriveResourceClient(getContext(), signInAccount);
                        saveDataToGoogleDrive();
                    } else {
                        GoogleSignInClient GoogleSignInClient = buildGoogleSignInClient();
                        startActivityForResult(GoogleSignInClient.getSignInIntent(), REQUEST_CODE_SIGN_IN_EXPORT);
                    }
                }else{
                    showMessage("No internet connection");
                }
            }
        });

        btmImportFromGoogleDrive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(TAG, "Start sign in in btmImportFromGoogleDrive listener");
                if(Common.checkNetworkConnection(getActivity())){
                    Set<Scope> requiredScopes = new HashSet<>(2);
                    requiredScopes.add(Drive.SCOPE_FILE);
                    requiredScopes.add(Drive.SCOPE_APPFOLDER);
                    GoogleSignInAccount signInAccount = GoogleSignIn.getLastSignedInAccount(getContext());
                    if (signInAccount != null && signInAccount.getGrantedScopes().containsAll(requiredScopes)) {
                        mDriveClient = Drive.getDriveClient(getContext(), signInAccount);
                        mDriveResourceClient = Drive.getDriveResourceClient(getContext(), signInAccount);
                        importDataToGoogleDrive();
                    } else {
                        GoogleSignInClient GoogleSignInClient = buildGoogleSignInClient();
                        startActivityForResult(GoogleSignInClient.getSignInIntent(), REQUEST_CODE_SIGN_IN_IMPORT);
                    }
                }else{
                    showMessage("No internet connection");
                }
            }
        });

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*Intent intent = new Intent(getActivity(),MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("AddNewItemFlag",1);
                startActivity(intent);*/
                fragmentTransaction.add(R.id.main_container, new TabFragment(1));
                fragmentTransaction.commit();

                AppCompatActivity activity = (AppCompatActivity) getActivity();
                ActionBar actionBar = activity.getSupportActionBar();
                actionBar.setTitle("Home");
                //getActivity().getSupportActionBar().setTitle("Home");
            }
        });

        btmImportFromServer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userId = mPreferences.getString("userId", null);
                if(null==userId || "".equals(userId)){
                    //Toast.makeText(getActivity(), "Please login first", Toast.LENGTH_LONG).show();
                    showNotLoggedInDialog();
                }else{
                    new CheckConnectionAndImportDataFromServer().execute("");
                }
            }
        });

        btmExportToServer.setOnClickListener((v)->{
            String userId = mPreferences.getString("userId", null);
            if(null==userId || "".equals(userId)){
                //Toast.makeText(getActivity(), "Please login first", Toast.LENGTH_LONG).show();
                showNotLoggedInDialog();
            }else{
                new CheckConnectionAndExportDataToServer().execute("");
            }
        });

        /*btmExportToServer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userId = mPreferences.getString("userId", null);
                if(null==userId || "".equals(userId)){
                    Toast.makeText(getActivity(), "Not logged in", Toast.LENGTH_LONG).show();
                }else{
                    new CheckConnectionAndExportDataToServer().execute("");
                }
            }
        });*/
    }

    public class CheckConnectionAndImportDataFromServer extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            boolean status = Common.checkNetworkConnection(getActivity());
            if(status){
                return "success";
            }else{
                return  "fail";
            }
        }

        protected void onPostExecute(String netStatus) {
            if("success".equalsIgnoreCase(netStatus)){
                try {
                    Toast.makeText(getActivity(), "Online Restore Started ..", Toast.LENGTH_LONG).show();
                    Intent intent1 = new Intent(getActivity(),BackgroundService.class);
                    intent1.setAction("onlineRestore");
                    intent1.putExtra("userId", mPreferences.getString("userId", null));
                    getActivity().startService(intent1);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }else{
                showMessage("No internet connection");
            }
        }
    }

    public class CheckConnectionAndExportDataToServer extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            boolean status = Common.checkNetworkConnection(getActivity());
            if(status){
                return "success";
            }else{
                return  "fail";
            }
        }

        protected void onPostExecute(String netStatus) {
            if("success".equalsIgnoreCase(netStatus)){
                try {
                    Toast.makeText(getActivity(), "Online Export Started ..", Toast.LENGTH_LONG).show();
                    Intent intent1 = new Intent(getActivity(),BackgroundService.class);
                    intent1.setAction("onlineBackup");
                    intent1.putExtra("userId", mPreferences.getString("userId", null));
                    getActivity().startService(intent1);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }else{
                showMessage("No internet connection");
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
                    /*Toast.makeText(getActivity(),"Import Started ..",Toast.LENGTH_LONG).show();
                    Intent intent1 = new Intent(getActivity(),BackgroundService.class);
                    intent1.setAction("importFromSdCard");
                    getActivity().startService(intent1);*/
                    showFileChooser();
                } else {
                    if (!ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)) {
                        AlertDialog.Builder alert_builder =  new AlertDialog.Builder(getActivity());
                        alert_builder.setTitle("Read External Storage disabled");
                        alert_builder.setMessage("Please enable read external storage permission.").setCancelable(false)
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
            case MY_PERMISSIONS_REQUEST_READ_CONTACTS: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    /*Toast.makeText(getActivity(),"Import Started ..",Toast.LENGTH_LONG).show();
                    Intent intent1 = new Intent(getActivity(),BackgroundService.class);
                    intent1.setAction("importFromContacts");
                    getActivity().startService(intent1);*/
                    importFromContactWithAlarmTime();
                } else {
                    Toast.makeText(getActivity(),"Permission denied",Toast.LENGTH_LONG).show();
                }
                return;
            }
            case MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getActivity(),"Export Started ..",Toast.LENGTH_LONG).show();
                    Intent intent1 = new Intent(getActivity(),BackgroundService.class);
                    intent1.setAction("exportToSDCard");
                    getActivity().startService(intent1);
                } else {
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

    private void showFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        try {
            startActivityForResult(
                    Intent.createChooser(intent, "Select a File to Upload"),
                    FILE_SELECT_CODE);
        } catch (android.content.ActivityNotFoundException ex) {
            // Potentially direct the user to the Market with a Dialog
            Toast.makeText(getActivity(), "Please install a File Manager.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case FILE_SELECT_CODE:
                if (null!=data) {
                    // Get the Uri of the selected file
                    //Toast.makeText(getActivity(), "Inside case", Toast.LENGTH_SHORT).show();
                    Uri uri = data.getData();
                    System.out.println("File Uri: " + uri.toString());
                    //Toast.makeText(getActivity(), "File Uri: " + uri.toString(), Toast.LENGTH_SHORT).show();
                    // Get the path
                    String path = null;
                    try {
                        path = getPath(getActivity(), uri);
                    } catch (URISyntaxException e) {
                        e.printStackTrace();
                    }
                    System.out.println("File Path: " + path);
                    //Toast.makeText(getActivity(), "File Path: " + path, Toast.LENGTH_SHORT).show();
                    String verifyFile = path.substring(path.lastIndexOf("/")+1);
                    if("BAR.txt".equalsIgnoreCase(verifyFile)) {
                        //dToast.makeText(getActivity(),path,Toast.LENGTH_LONG).show();
                        Toast.makeText(getActivity(), "Import Started ..", Toast.LENGTH_LONG).show();
                        Intent intent1 = new Intent(getActivity(), BackgroundService.class);
                        intent1.setAction("importFromSdCard");
                        intent1.putExtra("path", path);
                        getActivity().startService(intent1);
                    }else{
                        Toast.makeText(getActivity(), "Wrong file selected. Please select BAR.txt file.", Toast.LENGTH_LONG).show();
                    }
                    // Get the file instance
                    // File file = new File(path);
                    // Initiate the upload
                }
                break;
            case REQUEST_CODE_SIGN_IN_EXPORT:
                Log.i(TAG, "Sign in request code" + data);
                // Called after user is signed in.
                if (null!=data) {
                    Log.i(TAG, "Signed in successfully.");
                    //Toast.makeText(getContext(),"Logged in successfully",Toast.LENGTH_LONG).show();
                    try{
                        Task<GoogleSignInAccount> getAccountTask =  GoogleSignIn.getSignedInAccountFromIntent(data);
                        mDriveClient = Drive.getDriveClient(getContext(), getAccountTask.getResult());
                        mDriveResourceClient = Drive.getDriveResourceClient(getContext(), getAccountTask.getResult());
                        saveDataToGoogleDrive();
                    }catch(RuntimeException re){
                        showMessage("Login Canceled.");
                    }
                }
                break;
            case REQUEST_CODE_SIGN_IN_IMPORT:
                Log.i(TAG, "Sign in request code for Import" + data);
                // Called after user is signed in.
                if (null!=data) {
                    Log.i(TAG, "Signed in successfully.");
                    try{
                        Task<GoogleSignInAccount> getAccountTask =  GoogleSignIn.getSignedInAccountFromIntent(data);
                        mDriveClient = Drive.getDriveClient(getContext(), getAccountTask.getResult());
                        mDriveResourceClient = Drive.getDriveResourceClient(getContext(), getAccountTask.getResult());
                        Toast.makeText(getContext(),"Logged in successfully",Toast.LENGTH_LONG).show();
                        importDataToGoogleDrive();
                    }catch(RuntimeException re){
                        showMessage("Login Canceled.");
                    }
                }
                break;
            case REQUEST_CODE_OPEN_ITEM:
                Log.i(TAG, "Open item from google drive" + data);
                if (null!=data) {
                    DriveId driveId = data.getParcelableExtra(
                            OpenFileActivityOptions.EXTRA_RESPONSE_DRIVE_ID);
                    mOpenItemTaskSource.setResult(driveId);
                } else {
                    mOpenItemTaskSource.setException(new RuntimeException("Unable to open file"));
                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    public static String getPath(Context context, Uri uri) throws URISyntaxException {
        if ("content".equalsIgnoreCase(uri.getScheme())) {
            String[] projection = { "_data" };
            Cursor cursor = null;

            try {
                cursor = context.getContentResolver().query(uri, projection, null, null, null);
                int column_index = cursor.getColumnIndexOrThrow("_data");
                if (cursor.moveToFirst()) {
                    //return cursor.getString(column_index);
                    String path = cursor.getString(column_index);
                    if(null != path){
                        return path;
                    }
                }
            } catch (Exception e) {
                // Eat it
            } finally {
                if(null != cursor){
                    cursor.close();
                }
            }
        }
        else if ("file".equalsIgnoreCase(uri.getScheme())) {
            return uri.getPath();
        }

        return null;
    }

    //Google Drive content start
    /** Build a Google SignIn client. */
    private GoogleSignInClient buildGoogleSignInClient() {
        GoogleSignInOptions signInOptions =
                new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestScopes(Drive.SCOPE_FILE)
                        .build();
        return GoogleSignIn.getClient(getContext(), signInOptions);
    }

    public void saveDataToGoogleDrive(){
        AlertDialog.Builder alert = new AlertDialog.Builder(
                getActivity(), R.style.StackedAlertDialogStyle);
        alert.setTitle("Export to Google Drive");
        Calendar calendar = Calendar.getInstance();
        String date = calendar.get(Calendar.DAY_OF_MONTH) + "-" + Common.getMonth((calendar.get(Calendar.MONTH) + 1)) + "-" + calendar.get(Calendar.YEAR);
        //alert.setIcon(R.mipmap.ic_launcher); //app icon here
        alert.setMessage("Your data will be saved to a single file \"BAR_"+date+".txt\" on Google Drive.");

        alert.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        alert.setPositiveButton("Continue",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        final Task<DriveFolder> rootFolderTask = mDriveResourceClient.getRootFolder();
                        final Task<DriveContents> createContentsTask = mDriveResourceClient.createContents();
                        Toast.makeText(getContext(), "Export Started ..", Toast.LENGTH_LONG).show();
                        Tasks.whenAll(rootFolderTask, createContentsTask)
                                .continueWithTask(task -> {
                                    DriveFolder parent = rootFolderTask.getResult();
                                    DriveContents contents = createContentsTask.getResult();
                                    OutputStream outputStream = contents.getOutputStream();
                                    DataBaseHelper db = new DataBaseHelper(getContext());
                                    Cursor cursor = db.viewdata();
                                    try (Writer writer = new OutputStreamWriter(outputStream)) {
                                        while (cursor.moveToNext()) {
                                            writer.append(cursor.getString(0) + "," + cursor.getString(1) + "," + cursor.getString(2) + "," + cursor.getString(3) + ","
                                                    + cursor.getString(4) + "," + cursor.getString(5) + "," + cursor.getString(6) + "," + cursor.getString(7) + ","
                                                    + cursor.getString(8) + "," + cursor.getString(9) + "," + cursor.getString(10) + "," + cursor.getString(11));
                                            writer.append("\n");
                                        }
                                        writer.close();
                                    }

                                    MetadataChangeSet changeSet = new MetadataChangeSet.Builder()
                                            .setTitle("BAR_" + date + ".txt")
                                            .setMimeType("text/plain")
                                            .setStarred(true)
                                            .build();

                                    return mDriveResourceClient.createFile(parent, changeSet, contents);
                                })
                                .addOnSuccessListener(getActivity(),
                                        driveFile -> {
                                            Toast.makeText(getContext(), "Export Successful to Google drive.", Toast.LENGTH_LONG).show();
                                        })
                                .addOnFailureListener(getActivity(), e -> {
                                    Log.e(TAG, "Unable to create file", e);
                                    Toast.makeText(getContext(), "File not created", Toast.LENGTH_LONG).show();
                                });
                    }
                });
        alert.show();

    }

    public void importDataToGoogleDrive(){
        OpenFileActivityOptions openOptions =
                new OpenFileActivityOptions.Builder()
                        .setSelectionFilter(Filters.eq(SearchableField.MIME_TYPE, "text/plain"))
                        .setActivityTitle("Select BAR.txt")
                        .build();

        pickItem(openOptions).addOnSuccessListener(getActivity(),
                driveId -> retrieveContents(driveId.asDriveFile()))
                .addOnFailureListener(getActivity(), e -> {
                    Log.e(TAG, "No file selected", e);
                    showMessage("No file selected");
                });
    }

    private Task<DriveId> pickItem(OpenFileActivityOptions openOptions) {
        mOpenItemTaskSource = new TaskCompletionSource<>();
        mDriveClient.newOpenFileActivityIntentSender(openOptions)
                .continueWith((Continuation<IntentSender, Void>) task -> {
                    startIntentSenderForResult(
                            task.getResult(), REQUEST_CODE_OPEN_ITEM, null, 0, 0, 0, null);
                    return null;
                });
        return mOpenItemTaskSource.getTask();
    }

    private void retrieveContents(DriveFile file) {
        // [START drive_android_open_file]
        Task<DriveContents> openFileTask =
                mDriveResourceClient.openFile(file, DriveFile.MODE_READ_ONLY);
        // [END drive_android_open_file]
        // [START drive_android_read_contents]
        openFileTask
                .continueWithTask(task -> {
                    DriveContents contents = task.getResult();
                    // Process contents...
                    // [START_EXCLUDE]
                    // [START drive_android_read_as_string]
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(contents.getInputStream()))) {
                        /*StringBuilder builder = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            builder.append(line).append("\n");
                            Log.i(TAG,line);
                        }*/
                        Toast.makeText(getActivity(), "Import Started from google drive", Toast.LENGTH_LONG).show();
                        importFromGoogleDrive(reader);
                        //textView.setText(builder.toString());
                    }
                    // [END drive_android_read_as_string]
                    // [END_EXCLUDE]
                    // [START drive_android_discard_contents]
                    Task<Void> discardTask = mDriveResourceClient.discardContents(contents);
                    // [END drive_android_discard_contents]
                    return discardTask;
                })
                .addOnFailureListener(e -> {
                    // Handle failure
                    // [START_EXCLUDE]
                    Log.e(TAG, "Unable to read contents", e);
                    showMessage("Unable to read contents");
                    // [END_EXCLUDE]
                });
        // [END drive_android_read_contents]
    }

    public void importFromGoogleDrive(BufferedReader br){
        String toastMessage = "";
        String line = "";
        String splitBy = ",";
        DataBaseHelper dataBaseHelper = new DataBaseHelper(getContext());
        Integer insertCount =0;

        try {
            while ((line = br.readLine()) != null) {
                String[] req = line.split(splitBy);
                String smsData="";
                System.out.println("Length : "+req.length);
                if(req.length==11){
                    smsData="";
                }else{
                    if(req.length==12){
                        smsData=req[11];
                    }else{
                        toastMessage="Wrong file selected. Please select BAR_(DATE).txt file.";
                        break;
                    }
                }

                //int count = dataBaseHelper.eventCountForSyncing(req[0], req[1], Integer.parseInt(req[3]), Integer.parseInt(req[4]), req[5], Integer.parseInt(req[6]), Integer.parseInt(req[7]), req[8], req[9], req[10], smsData);

                int count = dataBaseHelper.eventCountForSyncingForContacts(req[0], req[1], Integer.parseInt(req[3]), Integer.parseInt(req[4]));
                if(count==0) {
                    dataBaseHelper.addData(req[0],req[1],req[2],Integer.parseInt(req[3]),Integer.parseInt(req[4]),req[5],Integer.parseInt(req[6]),Integer.parseInt(req[7]),req[8],req[9],req[10],smsData);
                    insertCount++;
                }
                if(insertCount<2){
                    toastMessage = insertCount + " Event Imported";
                } else{
                    toastMessage = insertCount + " Events Imported";
                }
            }
            showMessage(toastMessage);
        }catch (FileNotFoundException e){
            Toast.makeText(getContext(), "Wrong file selected. Please select BAR_(DATE).txt file.", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }catch (IOException e){
            Toast.makeText(getContext(), "Wrong file selected. Please select BAR_(DATE).txt file.", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }finally{
            if (br != null) {
                try {
                    br.close();
                }catch (IOException e){
                    e.printStackTrace();
                }
            }
        }
    }

    public void importFromContactWithAlarmTime(){
        /*LinearLayout timerLayout;
        CheckBox checkboxForAlarmTime;
        EditText textAlarmTimeContact;
        Button btmImportForContact;
        ImageButton btmAlarmTimeForContact;*/
        if(timerLayout.getVisibility()==View.GONE){
            timerLayout.setVisibility(View.VISIBLE);
        }else {
            timerLayout.setVisibility(View.GONE);
        }
        btmAlarmTimeForContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TimePickerFragment time = new TimePickerFragment();
                time.setCallBack(onTime);
                time.show(getFragmentManager(), "time picker");
            }
        });

        checkboxForAlarmTime.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    textAlarmTimeContact.setEnabled(true);
                    btmAlarmTimeForContact.setEnabled(true);
                    btmAlarmTimeForContact.setColorFilter(getActivity().getResources().getColor(R.color.IconColor));
                } else {
                    textAlarmTimeContact.setEnabled(false);
                    btmAlarmTimeForContact.setEnabled(false);
                    btmAlarmTimeForContact.setColorFilter(getActivity().getResources().getColor(R.color.IconColor2));
                }
            }
        });

        btmImportForContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String alarmFlag="";
                String alarm_time="";
                boolean allOk=true;
                if(checkboxForAlarmTime.isChecked()){
                    alarmFlag="Yes";
                    alarm_time=textAlarmHiddenTimeContact.getText().toString();
                    if("".equalsIgnoreCase(alarm_time)){
                        showMessage("Alarm Time cannot be blank");
                        allOk=false;
                    }
                }else{
                    alarmFlag="No";
                    alarm_time="";
                }
                if(allOk){
                    Toast.makeText(getActivity(),"Import Started ..",Toast.LENGTH_LONG).show();
                    Intent intent1 = new Intent(getActivity(),BackgroundService.class);
                    intent1.setAction("importFromContacts");
                    intent1.putExtra("AlarmStatus",alarmFlag);
                    intent1.putExtra("AlarmTime",alarm_time);
                    getActivity().startService(intent1);
                }
            }
        });
    }

    TimePickerDialog.OnTimeSetListener onTime = new TimePickerDialog.OnTimeSetListener() {
        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            textAlarmHiddenTimeContact.setText(hourOfDay+":"+minute);
            textAlarmTimeContact.setText(Common.convertTime(hourOfDay+":"+minute));
            //Toast.makeText(context, "onTimeSet in TimePicker " + hourOfDay + ":" + minute, Toast.LENGTH_LONG).show();
        }
    };

    protected void showMessage(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }

    public void showNotLoggedInDialog(){
        AlertDialog.Builder alert = new AlertDialog.Builder(
                getContext(), R.style.StackedAlertDialogStyle);
        alert.setTitle("Not Logged In");
        //alert.setIcon(R.mipmap.ic_launcher); //app icon here
        alert.setMessage("Hello User! You are not logged in to online server. To enjoy backup/restore events on online server " +
                "please log in first OR Sign up if not registered earlier.");

        alert.setNeutralButton("Cancel",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int whichButton) {
                        dialog.cancel();
                    }
                });

        alert.setNegativeButton("New User? Sign Up", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent loginIntent = new Intent(getContext(),SignUp.class);
                loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(loginIntent);
            }
        });

        alert.setPositiveButton("Log In",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        Intent loginIntent = new Intent(getContext(),Login.class);
                        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(loginIntent);
                    }
                });
        alert.show();
    }
}
