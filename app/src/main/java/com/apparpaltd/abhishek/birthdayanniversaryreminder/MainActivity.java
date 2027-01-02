package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.app.AlertDialog;
import android.app.SearchManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentTransaction;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.MenuItemCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.ActionBar;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.widget.SearchView;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout mDrawerLayout;
    private ListView mDrawerList;
    private String menuItems[];
    private TypedArray menuIcons;
    private ArrayList<MenuItemDto> navDrawerItems;
    private ActionBarDrawerToggle mDrawerToggle;
    private String mActivityTitle;
    MenuAdapter adapter;
    FragmentTransaction fragmentTransaction;
    public static final int MY_PERMISSIONS_REQUEST_SEND_SMS=101;
    public static final int MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE=102;
    public static final int MY_PERMISSIONS_REQUEST_POST_NOTIFICATIONS=103;
    String eventMsg=null;
    SharedPreferences sharedPreferences = null;
    SharedPreferences.Editor editor;
    String popUpImportFlag = "No";
    int AddNewItemFlag=1;

    MenuItem mSearchMenuItem;
    EditText searchEditText;
    SearchView mSearchView;
    TextView headerName,headerEmail;

    //for adds
    private AdView mAdView;
    private boolean isAddFree = false;
    private boolean isPremium = true;
    private Button btnFullscreenAd;
    TabFragment tabFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAdView = (AdView) findViewById(R.id.adView);
        tabFragment = new TabFragment();

        sharedPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);
        mAdView.setAdListener(new AdListener() {

            @Override
            public void onAdLoaded() {
                if (mAdView != null) {
                    mAdView.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                if (mAdView != null) {
                    mAdView.setVisibility(View.GONE);
                }
                System.out.println("AdMob Banner Ad failed to load: " + adError.getMessage());
            }

        });

        isAddFree = sharedPreferences.getBoolean("isAddFree", false);
        isPremium = sharedPreferences.getBoolean("isPremium", true);
        loadBannerAd();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.LOLLIPOP) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.BarkCyan));
            getWindow().setNavigationBarColor(ContextCompat.getColor(this, android.R.color.black));
            if (getSupportActionBar() != null) {
                getSupportActionBar().setElevation(0);
            }
        }
        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(false);
        }

        //Calling scheduler receiver for start the scheduler
        SchedularReciever receiver = new SchedularReciever();
        receiver.setAlarm(this);

        // Request Notification Permission on launch
        checkAndRequestNotificationPermission();

        //getting flag for open add fragment after adding one event
        Intent intent = getIntent();
        AddNewItemFlag = intent.getIntExtra("AddNewItemFlag", 1);
        eventMsg = intent.getStringExtra("eventMsg");

        /*Starting of adding title and icon*/
        menuItems = getResources().getStringArray(R.array.menu_array);
        menuIcons = getResources().obtainTypedArray(R.array.menu_icon_array);
        navDrawerItems = new ArrayList<MenuItemDto>();
        for (int idx = 0; idx < menuItems.length; idx++) {
            if (idx == (menuItems.length - 1) && isAddFree) {
                continue;
            }
            navDrawerItems.add(new MenuItemDto(menuIcons.getResourceId(idx, -1), menuItems[idx]));
        }
        // Recycle the typed array
        menuIcons.recycle();

        mDrawerList = (ListView) findViewById(R.id.left_drawer);

        // setting the nav drawer list adapter
        adapter = new MenuAdapter(getApplicationContext(),
                navDrawerItems);

        View header = getLayoutInflater().inflate(R.layout.drawer_header, mDrawerList, false);
        headerName = header.findViewById(R.id.headerName);
        headerEmail= header.findViewById(R.id.headerEmail);

        mDrawerList.setAdapter(adapter);
        /*End of adding title and icon*/

        mActivityTitle = getTitle().toString();
        mDrawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        mDrawerToggle = new ActionBarDrawerToggle(this, mDrawerLayout, toolbar, R.string.drawer_open, R.string.drawer_close);
        mDrawerToggle.setDrawerIndicatorEnabled(true);
        mDrawerLayout.addDrawerListener(mDrawerToggle);
        mDrawerToggle.syncState();

        if (savedInstanceState == null) {
            fragmentTransaction = getSupportFragmentManager().beginTransaction();
            if(0==AddNewItemFlag) {
                tabFragment = new TabFragment(0);
            }else{
                tabFragment = new TabFragment();
            }
            fragmentTransaction.add(R.id.main_container, tabFragment);
            fragmentTransaction.commit();
        } else {
            tabFragment = (TabFragment) getSupportFragmentManager().findFragmentById(R.id.main_container);
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Home");
        }

        /*listener of header list started*/
        header.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isPremium){
                    String userId = sharedPreferences.getString("userId", "");
                    if("".equalsIgnoreCase(userId)){
                        Intent loginIntent = new Intent(getApplicationContext(), Login.class);
                        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(loginIntent);
                    }else{
                        Intent homeIntent = new Intent(getApplicationContext(),Profile.class);
                        homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(homeIntent);
                    }
                }else {
                    Intent loginIntent = new Intent(getApplicationContext(), InAppBilling.class);
                    loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(loginIntent);
                }
                mDrawerLayout.closeDrawers();
            }
        });

        /*listener of drawer list started*/
        mDrawerList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0:
                        fragmentTransaction = getSupportFragmentManager().beginTransaction();
                        fragmentTransaction.replace(R.id.main_container, tabFragment);
                        fragmentTransaction.commit();
                        mSearchMenuItem.setVisible(true);
                        getSupportActionBar().setTitle("Home");
                        mDrawerLayout.closeDrawers();
                        break;
                    case 1:
                        fragmentTransaction = getSupportFragmentManager().beginTransaction();
                        fragmentTransaction.replace(R.id.main_container, new AboutUsFragment());
                        fragmentTransaction.commit();
                        mSearchMenuItem.setVisible(false);
                        mSearchView.onActionViewCollapsed();
                        getSupportActionBar().setTitle("About Us");
                        mDrawerLayout.closeDrawers();
                        break;
                    case 2:
                        Intent i = new Intent(android.content.Intent.ACTION_SEND);
                        i.setType("text/plain");
                        i.putExtra(android.content.Intent.EXTRA_SUBJECT, "Don't miss to wish.");
                        i.putExtra(android.content.Intent.EXTRA_TEXT, "Hi, Try this app. It will never let you miss " +
                                "to wish your loving's Birthdays and anniversaries. Please download it from here https://goo.gl/vh2mvT");
                        startActivity(Intent.createChooser(i, "Share via"));
                        mDrawerLayout.closeDrawers();
                        break;
                    case 3:
                        fragmentTransaction = getSupportFragmentManager().beginTransaction();
                        fragmentTransaction.replace(R.id.main_container, new Import_Export());
                        fragmentTransaction.commit();
                        mSearchMenuItem.setVisible(false);
                        mSearchView.onActionViewCollapsed();
                        getSupportActionBar().setTitle("Import/Export");
                        mDrawerLayout.closeDrawers();
                        break;
                    case 4:
                        fragmentTransaction = getSupportFragmentManager().beginTransaction();
                        fragmentTransaction.replace(R.id.main_container, new settings());
                        fragmentTransaction.commit();
                        mSearchMenuItem.setVisible(false);
                        mSearchView.onActionViewCollapsed();
                        getSupportActionBar().setTitle("Settings");
                        mDrawerLayout.closeDrawers();
                        break;
                    case 5:
                        fragmentTransaction = getSupportFragmentManager().beginTransaction();
                        fragmentTransaction.replace(R.id.main_container, new HelpFragment());
                        fragmentTransaction.commit();
                        mSearchMenuItem.setVisible(false);
                        mSearchView.onActionViewCollapsed();
                        getSupportActionBar().setTitle("Help");
                        mDrawerLayout.closeDrawers();
                        break;
                    case 6:
                        final String appPackageName = getPackageName();
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
                        } catch (android.content.ActivityNotFoundException anfe) {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
                        }
                        mDrawerLayout.closeDrawers();
                        break;
                    case 7:
                        Intent loginIntent = new Intent(getApplicationContext(), InAppBilling.class);
                        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(loginIntent);
                        mDrawerLayout.closeDrawers();
                        break;
                }
            }
        });

        //checkAndGetPermission();
        if(null!=eventMsg) {
            AlertDialog.Builder alert_builder = new AlertDialog.Builder(this);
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
        }
    }
    /*listener of drawer list started*/

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        mDrawerToggle.syncState();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mDrawerToggle.onConfigurationChanged(newConfig);
    }

    //overriding the back press functionality to check if any other option is open other than home tab
    //and to close the drawer in open
    @Override
    public void onBackPressed() {
        if(mDrawerLayout.isDrawerOpen(GravityCompat.START)){
            mDrawerLayout.closeDrawer(GravityCompat.START);
        }else{
            if(!mSearchView.isIconified() && mSearchMenuItem.isVisible() && !mSearchView.getQuery().toString().equalsIgnoreCase("")){
                mSearchView.onActionViewCollapsed();
            }else {
                if ("Home".equalsIgnoreCase(getSupportActionBar().getTitle().toString())) {
                    super.onBackPressed();
                } else {
                    mDrawerList.setSelection(0);
                    fragmentTransaction = getSupportFragmentManager().beginTransaction();
                    fragmentTransaction.replace(R.id.main_container, tabFragment);
                    mSearchMenuItem.setVisible(true);
                    fragmentTransaction.commit();
                    getSupportActionBar().setTitle("Home");
                }
            }
        }
    }

   /* public void checkAndGetSMSPermission(){
        if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.SEND_SMS},
                    MY_PERMISSIONS_REQUEST_SEND_SMS);
        }
    }*/

    public void checkAndGetWriteExternalStoragePermission(){
        if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        //System.out.println("Inside onRequestPermissionsResult in MainActivity");
        //Toast.makeText(MainActivity.this,"Inside onRequestPermissionsResult in MainActivity",Toast.LENGTH_LONG).show();
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_SEND_SMS: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // permission was granted, yay! Do the
                    // contacts-related task you need to do.
                    //Toast.makeText(MainActivity.this, "Permission granted", Toast.LENGTH_LONG).show();
                    checkAndGetWriteExternalStoragePermission();
                } else {
                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                    //Toast.makeText(MainActivity.this,"Permission denied! Automatic SMS function will not work",Toast.LENGTH_LONG).show();
                    if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.SEND_SMS)) {
                        AlertDialog.Builder alert_builder =  new AlertDialog.Builder(MainActivity.this);
                        alert_builder.setMessage("Automatic SMS will not send without this permission. Do you want to try again?").setCancelable(false)
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        //checkAndGetSMSPermission();
                                    }
                                }).setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.cancel();
                                checkAndGetWriteExternalStoragePermission();
                            }
                        });
                        AlertDialog alert = alert_builder.create();
                        alert.show();
                    }
                }
                return;
            }
            case MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE: {
                // If request is cancelled, the result arrays are empty.
                final Intent popUpIntent = new Intent(this, Pop_up.class);
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // permission was granted, yay! Do the
                    // contacts-related task you need to do.
                    //Toast.makeText(MainActivity.this, "Permission granted", Toast.LENGTH_LONG).show();
                    startActivityForResult(popUpIntent, 1);
                } else {
                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                    //Toast.makeText(MainActivity.this,"Permission denied! Automatic SMS function will not work",Toast.LENGTH_LONG).show();
                    if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                        AlertDialog.Builder alert_builder =  new AlertDialog.Builder(MainActivity.this);
                        alert_builder.setMessage("Automatic Data backup will not work without this permission. Do you want to try again?").setCancelable(false)
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        checkAndGetWriteExternalStoragePermission();
                                    }
                                }).setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.cancel();
                                startActivityForResult(popUpIntent, 1);
                            }
                        });
                        AlertDialog alert = alert_builder.create();
                        alert.show();
                    }
                }
                return;
            }
            case MY_PERMISSIONS_REQUEST_POST_NOTIFICATIONS: {
                showWelcomePopUpIfNeeded();
                return;
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        mSearchMenuItem = menu.findItem(R.id.action_search);
        mSearchView = (SearchView) MenuItemCompat.getActionView(mSearchMenuItem);
        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        mSearchView.setSearchableInfo(searchManager.getSearchableInfo(getComponentName()));
        ImageView closeButton = (ImageView)mSearchView.findViewById(androidx.appcompat.R.id.search_close_btn);
        searchEditText = (EditText)mSearchView.findViewById(androidx.appcompat.R.id.search_src_text);
        //need to add in BR
        if(0==AddNewItemFlag) {
            mSearchMenuItem.setVisible(false);
        }
        mSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                //Toast.makeText(MainActivity.this,newText,Toast.LENGTH_LONG).show();
                if (null != tabFragment.viewAllEventsFragment) {
                    tabFragment.viewAllEventsFragment.filter(newText);
                }
                if (null != tabFragment.upcomingEventsFragment) {
                    tabFragment.upcomingEventsFragment.filter(newText);
                }
                return false;
            }
        });
        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Toast.makeText(MainActivity.this,"closeButton",Toast.LENGTH_LONG).show();
                mSearchView.onActionViewCollapsed();
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.

        if (mDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        /*if (id == R.id.action_settings) {
            return true;
        }*/

        return super.onOptionsItemSelected(item);
    }

    private void loadBannerAd() {
        if (sharedPreferences != null && mAdView != null) {
            boolean addFree = sharedPreferences.getBoolean("isAddFree", false);
            if (!addFree) {
                AdRequest adRequest = new AdRequest.Builder().build();
                mAdView.loadAd(adRequest);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mAdView != null) {
            mAdView.resume();
        }
        showWelcomePopUpIfNeeded();

        //For AppRating
        int counter = sharedPreferences.getInt("counter", 0);
        Boolean rateApp = sharedPreferences.getBoolean("rateApp", true);
        //Boolean tryPremium = sharedPreferences.getBoolean("tryPremium", true);
        //Boolean isAddFree = sharedPreferences.getBoolean("isAddFree", false);
        //Boolean isPremium = sharedPreferences.getBoolean("isPremium", false);
        if(rateApp){
            if(counter>=50 && 0==counter%25){
                appRater();
            }
        }

        /*if(tryPremium & !isAddFree & !isPremium){
            if(counter>=30 && 0==counter%15){
                showPremiumDialog();
            }
        }*/

        if(rateApp){// || (tryPremium & !isAddFree & !isPremium)){
            editor = sharedPreferences.edit();
            editor.putInt("counter", ++counter);
            editor.commit();
        }

        String userId = sharedPreferences.getString("userId", "");
        // "Go Online" dialog disabled until backend server is available
        /*if("".equalsIgnoreCase(userId) & counter>3 & sharedPreferences.getBoolean("showOnlineDialog", true)){
            showOnlineDialog();
            editor = sharedPreferences.edit();
            editor.putBoolean("showOnlineDialog", false);
            editor.commit();
        }*/

        if(!"".equalsIgnoreCase(userId)){
            if(!"".equals(sharedPreferences.getString("profileName", ""))){
                headerName.setText(sharedPreferences.getString("profileName", ""));
                headerEmail.setText(sharedPreferences.getString("profileEmail", ""));
            }else{
                headerName.setText("Hello");
                headerEmail.setText("Welcome");
            }
            //SharedPreferences mPreferences = getSharedPreferences("com.abhishek.apparpaltd.birthdayreminder.fcmInstance", MODE_PRIVATE);
            if(!"".equals(sharedPreferences.getString("fcmToken",""))
                    && !sharedPreferences.getString("fcmToken","").equals(sharedPreferences.getString("lastFcmToken",""))){
                //System.out.println("fcmToken inside MainActivity updating FCMToken START : ");
                Intent intent1 = new Intent(this,BackgroundService.class);
                intent1.setAction("updateFcmToken");
                intent1.putExtra("userId", userId);
                intent1.putExtra("fcmToken", sharedPreferences.getString("fcmToken",""));
                this.startService(intent1);
            }
        }

        //startActivity(new Intent(this, Pop_up.class));
    }

    public void appRater(){
        AlertDialog.Builder alert = new AlertDialog.Builder(
                MainActivity.this, R.style.StackedAlertDialogStyle);
        alert.setTitle("Rate This App");
        //alert.setIcon(R.mipmap.ic_launcher); //app icon here
        alert.setMessage("Enjoying this app, please take a moment to rate the app. It won't take more than a minute. Thank you for your support!");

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

    /*private void showPremiumDialog() {
        {
            AlertDialog.Builder alert = new AlertDialog.Builder(
                    MainActivity.this, R.style.StackedAlertDialogStyle);
            alert.setTitle("Try Premium");
            //alert.setIcon(R.mipmap.ic_launcher); //app icon here
            alert.setMessage("Enjoying this app!!, Try our Online service and enjoy the app in new way. Click on Try Premium for more detail.");

            alert.setNeutralButton("No, Thanks",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog,
                                            int whichButton) {
                            cancelRatingAndPreminum("tryPremium");
                            //dialog.cancel();
                        }
                    });

            alert.setNegativeButton("Later", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.cancel();
                }
            });

            alert.setPositiveButton("Try Premium",
                    new DialogInterface.OnClickListener() {

                        public void onClick(DialogInterface dialog, int which) {
                            Intent loginIntent = new Intent(getApplicationContext(), InAppBilling.class);
                            loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(loginIntent);
                        }
                    });
            alert.show();
        }
    }*/

    private void showOnlineDialog() {
            AlertDialog.Builder alert = new AlertDialog.Builder(
                    MainActivity.this, R.style.StackedAlertDialogStyle);
            alert.setTitle("Go Online");
            //alert.setIcon(R.mipmap.ic_launcher); //app icon here
            alert.setMessage("Hello Users, Now get all your notifications and reminder from our online server. Just sign Up and enjoy the service.");


            alert.setNeutralButton("No, Thanks", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.cancel();
                }
            });

            alert.setNegativeButton("View Features",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int whichButton) {
                        fragmentTransaction = getSupportFragmentManager().beginTransaction();
                        fragmentTransaction.replace(R.id.main_container, new FeaturesFragment());
                        fragmentTransaction.commit();
                        getSupportActionBar().setTitle("Online Features");
                    }
             });

            alert.setPositiveButton("Sign Up",
                    new DialogInterface.OnClickListener() {

                        public void onClick(DialogInterface dialog, int which) {
                            Intent loginIntent = new Intent(getApplicationContext(), SignUp.class);
                            loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(loginIntent);
                        }
                    });
            alert.show();
    }

    public void cancelRatingAndPreminum(String input){
        editor = sharedPreferences.edit();
        editor.putBoolean("rateApp", false);
        editor.commit();
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if(resultCode == RESULT_OK) {
                popUpImportFlag = data.getStringExtra("popUpFlag");
                if("Import".equalsIgnoreCase(popUpImportFlag)){
                    fragmentTransaction = getSupportFragmentManager().beginTransaction();
                    fragmentTransaction.replace(R.id.main_container, new Import_Export());
                    fragmentTransaction.commit();
                    getSupportActionBar().setTitle("Import/Export");
                }else {
                    if("Add".equalsIgnoreCase(popUpImportFlag)){
                        fragmentTransaction = getSupportFragmentManager().beginTransaction();
                        fragmentTransaction.add(R.id.main_container, new TabFragment(0));
                        fragmentTransaction.commit();
                        getSupportActionBar().setTitle("Home");
                    }
                }
            }
        }
    }

    private void showWelcomePopUpIfNeeded() {
        if (sharedPreferences.getBoolean("firstRun", true)) {
            // On Android 13+, wait until notification permission dialog is answered
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            Intent popUpIntent = new Intent(this, Pop_up.class);
            startActivityForResult(popUpIntent, 1);
            editor = sharedPreferences.edit();
            editor.putBoolean("firstRun", false);
            editor.commit();
        }
    }

    private void checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)) {
                    new AlertDialog.Builder(this)
                            .setTitle("Notification Permission Needed")
                            .setMessage("Birthday Anniversary Reminder needs notification permission so you never miss upcoming birthdays and anniversaries.")
                            .setPositiveButton("Grant", (dialog, which) -> {
                                ActivityCompat.requestPermissions(MainActivity.this,
                                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, MY_PERMISSIONS_REQUEST_POST_NOTIFICATIONS);
                            })
                            .setNegativeButton("Not Now", (dialog, which) -> {
                                showWelcomePopUpIfNeeded();
                            })
                            .setOnCancelListener(dialog -> {
                                showWelcomePopUpIfNeeded();
                            })
                            .show();
                } else {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.POST_NOTIFICATIONS}, MY_PERMISSIONS_REQUEST_POST_NOTIFICATIONS);
                }
            }
        }
    }

    @Override
    protected void onPause() {
        if (mAdView != null) {
            mAdView.pause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (mAdView != null) {
            mAdView.destroy();
        }
        super.onDestroy();
    }
}