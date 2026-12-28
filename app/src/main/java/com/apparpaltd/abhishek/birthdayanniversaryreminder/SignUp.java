package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Build;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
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


public class SignUp extends AppCompatActivity {

    // Progress Dialog Object
    ProgressDialog prgDialog;
    // Error Msg TextView Object
    TextView errorMsg;
    // Name Edit View Object
    EditText nameET;
    // Email Edit View Object
    EditText emailET;
    // Password Edit View Object
    EditText pwdET, confirmPwdET, contactNoET;
    JSONObject jsonParams;

    //for adds
    private AdView mAdView;
    SharedPreferences sharedPreferences = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.LOLLIPOP){
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(getResources().getColor(R.color.BarkCyan));
        }
        // Find Error Msg Text View control by ID
        errorMsg = (TextView)findViewById(R.id.register_error);
        // Find Name Edit View control by ID
        nameET = (EditText)findViewById(R.id.registerName);
        // Find Email Edit View control by ID
        emailET = (EditText)findViewById(R.id.registerEmail);
        // Find Password Edit View control by ID
        pwdET = (EditText)findViewById(R.id.registerPassword);
        confirmPwdET = (EditText)findViewById(R.id.registerConfirmPassword);
        contactNoET = (EditText)findViewById(R.id.registerContactNo);
        // Instantiate Progress Dialog object
        prgDialog = new ProgressDialog(this);
        // Set Progress Dialog Text
        prgDialog.setMessage("Please wait...");
        // Set Cancelable as False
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
    }

    /**
     * Method gets triggered when Register button is clicked
     *
     * @param view
     */
    public void registerUser(View view){
        InputMethodManager imm = (InputMethodManager) this.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        // Get NAme ET control value
        String name = nameET.getText().toString();
        // Get Email ET control value
        String email = emailET.getText().toString();
        // Get Password ET control value
        String password = pwdET.getText().toString();
        String contactNo = contactNoET.getText().toString();
        String confirmPwd = confirmPwdET.getText().toString();
        // Instantiate Http Request Param Object

        if (Common.isNotNull(name)) {
            if (Common.isNotNull(email) && Common.validate(email)) {
                if (Common.isNotNull(contactNo)) {
                    if (Common.isNotNull(password)) {
                        if(password.equals(confirmPwd)){
                            jsonParams = new JSONObject();
                            try {
                                jsonParams.put("name",name);
                                //jsonParams.put("appName","BirthdayReminderOne");
                                jsonParams.put("emailId",email);
                                jsonParams.put("contactNo",contactNo);
                                jsonParams.put("password",password);
                                //SharedPreferences mPreferences = getSharedPreferences("com.abhishek.apparpaltd.birthdayreminder.fcmInstance", MODE_PRIVATE);
                                String fcmToken = sharedPreferences.getString("fcmToken","");
                                jsonParams.put("fcmToken",fcmToken);
                                System.out.println("jsonParams =" + jsonParams.toString());
                                prgDialog.show();
                                new CheckConnectionAndLogin().execute("");
                                //invokeWS(jsonParams);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }else{
                            Toast.makeText(getApplicationContext(), "Password and confirm password not matched", Toast.LENGTH_LONG).show();
                        }
                    }else{
                        Toast.makeText(getApplicationContext(),"Password is needed",Toast.LENGTH_LONG).show();
                    }
                }else{
                    Toast.makeText(getApplicationContext(),"Contact no is needed",Toast.LENGTH_LONG).show();
                }
            }else{
                Toast.makeText(getApplicationContext(),"Email Id is not valid",Toast.LENGTH_LONG).show();
            }
        }else{
            Toast.makeText(getApplicationContext(),"Name is needed",Toast.LENGTH_LONG).show();
        }

    }

    public void navigateToLoginActivity(View view){
        Intent loginIntent = new Intent(getApplicationContext(),Login.class);
        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(loginIntent);
    }

    /*
    Async task to call checkNetworkConnection to check internet connectivity
    */
    public class CheckConnectionAndLogin extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            boolean status = Common.checkNetworkConnection(getApplicationContext());
            if(status){
                return "success";
            }else{
                return  "fail";
            }
        }

        protected void onPostExecute(String netStatus) {
            if("success".equalsIgnoreCase(netStatus)){
                try {
                    invokeWS(jsonParams);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }else{
                prgDialog.hide();
                Toast.makeText(getApplicationContext(),"No internet connection",Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Method that performs RESTful webservice invocations
     *
     * @param jsonRequest
     */
    public void invokeWS(JSONObject jsonRequest) throws Exception{
        // Show Progress Dialog
        //prgDialog.show();
        // Make RESTful webservice call using AsyncHttpClient object
        AsyncHttpClient client = new AsyncHttpClient();
        System.out.println("Inside invokeWS");
        //Toast.makeText(this,jsonRequest.toString(),Toast.LENGTH_LONG).show();

        StringEntity entity = new StringEntity(jsonRequest.toString());

        client.post(getApplicationContext(), Common.URL+"barusercreate", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                prgDialog.hide();
                try {
                    System.out.println("Inside response : " + response.toString());
                    //System.out.println("tag : "+response.getString("tag"));
                    System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + response);
                    //Toast.makeText(SignUpActivity.this, "JSON Response : " + response, Toast.LENGTH_LONG).show();
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                        Intent homeIntent = new Intent(getApplicationContext(), Login.class);
                        homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(homeIntent);
                        finish();
                        // Navigate to Home screen
                    }
                    // Else display error message
                    else {
                        //login_error.setText(response.getString("msg"));
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(getApplicationContext(), "Error Occured [Server's JSON response might be invalid]!", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
                prgDialog.hide();
                if (statusCode == 404) {
                    Toast.makeText(getApplicationContext(), "Requested resource not found", Toast.LENGTH_LONG).show();
                }
                // When Http response code is '500'
                else if (statusCode == 500) {
                    Toast.makeText(getApplicationContext(), "Something went wrong at server end", Toast.LENGTH_LONG).show();
                }
                // When Http response code other than 404, 500
                else if (statusCode == 405) {
                    Toast.makeText(getApplicationContext(), "Error 405 found", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(getApplicationContext(), "Unexpected Error occurred! [Most common Error: Device might not be connected to Internet or remote server is not up and running]", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable error, JSONObject jsonObject) {
                System.out.println("statusCode : " + statusCode + " headers : " + headers + " jsonObject : " + jsonObject + " error : " + error);
                prgDialog.hide();
                if (statusCode == 404) {
                    Toast.makeText(getApplicationContext(), "Requested resource not found", Toast.LENGTH_LONG).show();
                }
                // When Http response code is '500'
                else if (statusCode == 500) {
                    Toast.makeText(getApplicationContext(), "Something went wrong at server end", Toast.LENGTH_LONG).show();
                }
                // When Http response code other than 404, 500
                else if (statusCode == 405) {
                    Toast.makeText(getApplicationContext(), "Error 405 found", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(getApplicationContext(), "Unexpected Error occurred! [Most common Error: Device might not be connected to Internet or remote server is not up and running]", Toast.LENGTH_LONG).show();
                }
            }
        });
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
        // Write your code here
        super.onBackPressed();
    }

}
