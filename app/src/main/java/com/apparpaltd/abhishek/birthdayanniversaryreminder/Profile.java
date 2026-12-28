package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.LinearGradient;
import android.os.Build;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;

import org.json.JSONException;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.entity.StringEntity;

public class Profile extends AppCompatActivity {

    LinearLayout profileViewLayout,profileEditLayout,pswdViewLayout,pswdEditLayout,logoutLayout;
    TextView textProfileName,textProfileEmail,textProfileContact;
    EditText profileUpdateName,profileUpdateEmail,profileUpdateContactNo,profileCurrentPassword,updateOldPassword,updateNewPassword,updateConfirmPassword;
    ProgressDialog prgDialog;
    private AdView mAdView;
    SharedPreferences sharedPreferences = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.LOLLIPOP){
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(getResources().getColor(R.color.BarkCyan));
        }

        profileViewLayout=(LinearLayout)findViewById(R.id.profileViewLayout);
        profileEditLayout=(LinearLayout)findViewById(R.id.profileEditLayout);
        pswdViewLayout=(LinearLayout)findViewById(R.id.pswdViewLayout);
        pswdEditLayout=(LinearLayout)findViewById(R.id.pswdEditLayout);
        logoutLayout=(LinearLayout)findViewById(R.id.logoutLayout);

        textProfileName=(TextView)findViewById(R.id.textProfileName);
        textProfileEmail=(TextView)findViewById(R.id.textProfileEmail);
        textProfileContact=(TextView)findViewById(R.id.textProfileContact);

        profileUpdateName=(EditText)findViewById(R.id.profileUpdateName);
        profileUpdateEmail=(EditText)findViewById(R.id.profileUpdateEmail);
        profileUpdateContactNo=(EditText)findViewById(R.id.profileUpdateContactNo);
        profileCurrentPassword=(EditText)findViewById(R.id.profileCurrentPassword);
        updateOldPassword=(EditText)findViewById(R.id.updateOldPassword);
        updateNewPassword=(EditText)findViewById(R.id.updateNewPassword);
        updateConfirmPassword=(EditText)findViewById(R.id.updateConfirmPassword);

        prgDialog = new ProgressDialog(this);
        prgDialog.setMessage("Please wait...");
        prgDialog.setCancelable(false);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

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

        if(sharedPreferences.getString("profileName", "").equals("")){
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("userId", sharedPreferences.getString("userId", ""));
                if(Common.isNetworkAvailable(getApplicationContext())){
                    invokeWsToGetUserProfile(jsonObject);
                }else{
                    Toast.makeText(getApplicationContext(),"No internet connection",Toast.LENGTH_LONG).show();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
            //invoke ws to update the field
        }else{
            textProfileName.setText(sharedPreferences.getString("profileName", ""));
            textProfileEmail.setText(sharedPreferences.getString("profileEmail", ""));
            textProfileContact.setText(sharedPreferences.getString("profileContactNo", ""));
        }
    }

    public void showUpdateProfileView(View view){
        profileViewLayout.setVisibility(View.GONE);
        profileEditLayout.setVisibility(View.VISIBLE);
        pswdViewLayout.setVisibility(View.VISIBLE);
        pswdEditLayout.setVisibility(View.GONE);
        profileUpdateName.setText(sharedPreferences.getString("profileName", ""));
        profileUpdateEmail.setText(sharedPreferences.getString("profileEmail", ""));
        profileUpdateContactNo.setText(sharedPreferences.getString("profileContactNo", ""));
    }

    public void hideUpdateProfileView(View view){
        InputMethodManager imm = (InputMethodManager) this.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        profileViewLayout.setVisibility(View.VISIBLE);
        profileEditLayout.setVisibility(View.GONE);
    }

    public void updateProfile(View view){
        InputMethodManager imm = (InputMethodManager) this.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        String name = profileUpdateName.getText().toString();
        String email= profileUpdateEmail.getText().toString();
        String contactNo = profileUpdateContactNo.getText().toString();
        String password = profileCurrentPassword.getText().toString();
        if (Common.isNotNull(name)) {
            if (Common.isNotNull(email) && Common.validate(email)) {
                if (Common.isNotNull(contactNo)) {
                    if (Common.isNotNull(password)) {
                        JSONObject jsonParams = new JSONObject();
                        try {
                            jsonParams.put("userId",Integer.parseInt(sharedPreferences.getString("userId", "")));
                            jsonParams.put("name",name);
                            jsonParams.put("emailId",email);
                            jsonParams.put("contactNo",contactNo);
                            jsonParams.put("password",password);
                            System.out.println("jsonParams =" + jsonParams.toString());
                            prgDialog.show();
                            //new CheckConnectionAndLogin().execute("");
                            if(Common.isNetworkAvailable(getApplicationContext())){
                                invokeWsToUpdateProfile(jsonParams);
                            }else{
                                Toast.makeText(getApplicationContext(),"No internet connection",Toast.LENGTH_LONG).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }else{
                        Toast.makeText(getApplicationContext(),"Current password is blank",Toast.LENGTH_LONG).show();
                    }
                }else{
                    Toast.makeText(getApplicationContext(),"Contact no is blank",Toast.LENGTH_LONG).show();
                }
            }else{
                Toast.makeText(getApplicationContext(),"Email Id is not valid",Toast.LENGTH_LONG).show();
            }
        }else{
            Toast.makeText(getApplicationContext(),"Name is blank",Toast.LENGTH_LONG).show();
        }
    }

    public void showUpdatePasswordView(View view){
        pswdViewLayout.setVisibility(View.GONE);
        pswdEditLayout.setVisibility(View.VISIBLE);
        profileViewLayout.setVisibility(View.VISIBLE);
        profileEditLayout.setVisibility(View.GONE);
    }

    public void hideUpdatePasswordView(View view){
        InputMethodManager imm = (InputMethodManager) this.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        pswdViewLayout.setVisibility(View.VISIBLE);
        pswdEditLayout.setVisibility(View.GONE);
    }

    public void updatePassword(View view){
        InputMethodManager imm = (InputMethodManager) this.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        //Toast.makeText(getApplicationContext(),"Inside updatePassword",Toast.LENGTH_LONG).show();
        String oldPwd = updateOldPassword.getText().toString();
        String newPwd = updateNewPassword.getText().toString();
        String confirmPwd = updateConfirmPassword.getText().toString();
        if (Common.isNotNull(oldPwd)) {
            if (Common.isNotNull(newPwd)){
                if (newPwd.equals(confirmPwd)){
                    JSONObject jsonParams = new JSONObject();
                    try {
                        jsonParams.put("userId",sharedPreferences.getString("userId", ""));
                        jsonParams.put("oldPwd",oldPwd);
                        jsonParams.put("newPwd",newPwd);
                        System.out.println("jsonParams =" + jsonParams.toString());
                        prgDialog.show();
                        //new CheckConnectionAndLogin().execute("");
                        if(Common.isNetworkAvailable(getApplicationContext())){
                            invokeWsToUpdatePassword(jsonParams);
                        }else{
                            Toast.makeText(getApplicationContext(),"No internet connection",Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }else{
                    Toast.makeText(getApplicationContext(), "New Password and confirm password not matched", Toast.LENGTH_LONG).show();
                }
            }else{
                Toast.makeText(getApplicationContext(),"New Password is needed",Toast.LENGTH_LONG).show();
            }
        }else{
            Toast.makeText(getApplicationContext(),"Old Password is needed",Toast.LENGTH_LONG).show();
        }
    }

    public void logout(View view){
        AlertDialog.Builder alert = new AlertDialog.Builder(Profile.this, R.style.StackedAlertDialogStyle);
        alert.setTitle("Confirm Logout");
        alert.setMessage("You are about to Logout from app. Please Confirm.");
        alert.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        alert.setPositiveButton("Logout",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        sharedPreferences.edit().remove("userId").commit();
                        sharedPreferences.edit().remove("profileName").commit();
                        sharedPreferences.edit().remove("profileEmail").commit();
                        sharedPreferences.edit().remove("profileContactNo").commit();
                        Intent homeIntent = new Intent(Profile.this,MainActivity.class);
                        homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(homeIntent);
                    }
                });
        alert.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        //getMenuInflater().inflate(R.menu.menu_profile, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    public void invokeWsToGetUserProfile(JSONObject jsonRequest) throws Exception{
        prgDialog.show();
        AsyncHttpClient client = new AsyncHttpClient();
        System.out.println("Inside invokeWsToGetUserProfile");
        StringEntity entity = new StringEntity(jsonRequest.toString());
        client.post(getApplicationContext(), Common.URL + "barGetUserProfile", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                prgDialog.hide();
                try {
                    System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + response);
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        textProfileName.setText(response.getString("name"));
                        textProfileEmail.setText(response.getString("email"));
                        textProfileContact.setText(response.getString("contactNo"));
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("profileName", response.getString("name"));
                        editor.putString("profileEmail", response.getString("email"));
                        editor.putString("profileContactNo",response.getString("contactNo"));
                        editor.commit();
                    } else {
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(getApplicationContext(), "Error Occurred", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
                prgDialog.hide();
                if (statusCode == 404) {
                    //Toast.makeText(getApplicationContext(), "Requested resource not found", Toast.LENGTH_LONG).show();
                } else if (statusCode == 500) {
                    //Toast.makeText(getApplicationContext(), "Something went wrong at server end", Toast.LENGTH_LONG).show();
                } else if (statusCode == 405) {
                    //Toast.makeText(getApplicationContext(), "Error 405 found", Toast.LENGTH_LONG).show();
                } else {
                    //Toast.makeText(getApplicationContext(), "Unexpected Error occurred! [Most common Error: Device might not be connected to Internet or remote server is not up and running]", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    public void invokeWsToUpdateProfile(JSONObject jsonRequest) throws Exception{
        //prgDialog.show();
        AsyncHttpClient client = new AsyncHttpClient();
        System.out.println("Inside invokeWS");
        StringEntity entity = new StringEntity(jsonRequest.toString());
        client.post(getApplicationContext(), Common.URL + "barUpdateProfile", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                prgDialog.hide();
                try {
                    System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + response);
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        textProfileName.setText(jsonRequest.getString("name"));
                        textProfileEmail.setText(jsonRequest.getString("emailId"));
                        textProfileContact.setText(jsonRequest.getString("contactNo"));

                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("profileName", jsonRequest.getString("name"));
                        editor.putString("profileEmail", jsonRequest.getString("emailId"));
                        editor.putString("profileContactNo",jsonRequest.getString("contactNo"));
                        editor.commit();

                        Toast.makeText(getApplicationContext(), "Successfully updated profile detail.", Toast.LENGTH_LONG).show();
                        profileCurrentPassword.setText("");
                        profileViewLayout.setVisibility(View.VISIBLE);
                        profileEditLayout.setVisibility(View.GONE);

                    }
                    else {
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(getApplicationContext(), "Error Occurred", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
                prgDialog.hide();
                if (statusCode == 404) {
                    //Toast.makeText(getApplicationContext(), "Requested resource not found", Toast.LENGTH_LONG).show();
                }
                else if (statusCode == 500) {
                    //Toast.makeText(getApplicationContext(), "Something went wrong at server end", Toast.LENGTH_LONG).show();
                }
                else if (statusCode == 405) {
                    //Toast.makeText(getApplicationContext(), "Error 405 found", Toast.LENGTH_LONG).show();
                } else {
                    //Toast.makeText(getApplicationContext(), "Unexpected Error occurred! [Most common Error: Device might not be connected to Internet or remote server is not up and running]", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    public void invokeWsToUpdatePassword(JSONObject jsonRequest) throws Exception{
        //prgDialog.show();
        AsyncHttpClient client = new AsyncHttpClient();
        System.out.println("Inside invokeWS");
        StringEntity entity = new StringEntity(jsonRequest.toString());
        client.post(getApplicationContext(), Common.URL + "barUpdatePassword", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                prgDialog.hide();
                try {
                    System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + response);
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        Toast.makeText(getApplicationContext(), "Password successfully updated.", Toast.LENGTH_LONG).show();
                        updateOldPassword.setText("");
                        updateNewPassword.setText("");
                        updateConfirmPassword.setText("");
                        pswdViewLayout.setVisibility(View.VISIBLE);
                        pswdEditLayout.setVisibility(View.GONE);
                    }
                    else {
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(getApplicationContext(), "Error Occurred", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
                prgDialog.hide();
                if (statusCode == 404) {
                    //Toast.makeText(getApplicationContext(), "Requested resource not found", Toast.LENGTH_LONG).show();
                }
                else if (statusCode == 500) {
                    //Toast.makeText(getApplicationContext(), "Something went wrong at server end", Toast.LENGTH_LONG).show();
                }
                else if (statusCode == 405) {
                    //Toast.makeText(getApplicationContext(), "Error 405 found", Toast.LENGTH_LONG).show();
                } else {
                    //Toast.makeText(getApplicationContext(), "Unexpected Error occurred! [Most common Error: Device might not be connected to Internet or remote server is not up and running]", Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
