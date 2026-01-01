package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Build;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import org.json.JSONException;
import org.json.JSONObject;
import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.entity.StringEntity;

public class Login extends AppCompatActivity {

    // Progress Dialog Object
    ProgressDialog prgDialog;
    // Error Msg TextView Object
    TextView errorMsg;
    // Email Edit View Object
    EditText emailET;
    // Password Edit View Object
    EditText pwdET;
    JSONObject jsonParams;
    private SharedPreferences mPreferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.LOLLIPOP){
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(getResources().getColor(R.color.BarkCyan));
        }
        setContentView(R.layout.activity_login);
        // Find Error Msg Text View control by ID
        errorMsg = findViewById(R.id.login_error);
        // Find Email Edit View control by ID
        emailET = findViewById(R.id.loginEmail);
        // Find Password Edit View control by ID
        pwdET = findViewById(R.id.loginPassword);
        // Instantiate Progress Dialog object
        prgDialog = new ProgressDialog(this);
        // Set Progress Dialog Text
        prgDialog.setMessage("Please wait...");
        // Set Cancelable as False
        prgDialog.setCancelable(false);

        mPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    /**
     * Method gets triggered when Login button is clicked
     *
     * @param view
     */
    public void loginUser(View view){
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.isAcceptingText();
        imm.hideSoftInputFromWindow(emailET.getWindowToken(), 0);
        imm.hideSoftInputFromWindow(pwdET.getWindowToken(), 0);
        // Get Email Edit View Value
        String email = emailET.getText().toString();
        // Get Password Edit View Value
        String password = pwdET.getText().toString();
        // Instantiate Http Request Param Object
        jsonParams = new JSONObject();
        // When Email Edit View and Password Edit View have values other than Null
        if(Common.isNotNull(email) && Common.validate(email)){
            // When Email entered is Valid
            if(Common.isNotNull(password)){
                // Put Http parameter username with value of Email Edit View control
                try {
                    jsonParams.put("emailId", email);
                    // Put Http parameter password with value of Password Edit Value control
                    jsonParams.put("password", password);
                    //SharedPreferences mPreferences = getSharedPreferences("com.abhishek.apparpaltd.birthdayreminder.fcmInstance", MODE_PRIVATE);
                    String fcmToken = mPreferences.getString("fcmToken","");
                    System.out.println("fcmToken : "+ fcmToken);
                    jsonParams.put("fcmToken", fcmToken);
                    // Invoke RESTful Web Service with Http parameters
                    prgDialog.show();
                    new CheckConnectionAndLogin().execute("");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            // When Email is invalid
            else{
                Toast.makeText(getApplicationContext(),"Please enter the password" , Toast.LENGTH_LONG).show();
            }
        } else{
            Toast.makeText(getApplicationContext(), "Please enter valid email", Toast.LENGTH_LONG).show();
        }

    }

    /*
    Async task to call checkNetworkConnection to check internet connectivity
    */
    public class CheckConnectionAndLogin extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            //boolean status = Common.checkNetworkConnection(getApplicationContext());
            boolean status = Common.isNetworkAvailable(getApplicationContext());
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
        client.setConnectTimeout(30000);
        client.setResponseTimeout(30000);
        System.out.println("Inside invokeWS Login");
        //Toast.makeText(this,jsonRequest.toString(),Toast.LENGTH_LONG).show();

        StringEntity entity = new StringEntity(jsonRequest.toString());

        client.post(getApplicationContext(), Common.URL+"barlogin", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                prgDialog.hide();
                try {
                    System.out.println("Inside response : " + response.toString());
                    //System.out.println("tag : "+response.getString("tag"));
                    System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + response);
                    // Toast.makeText(MainActivity.this, "JSON Response : " + response, Toast.LENGTH_LONG).show();
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        JSONObject jObject = new JSONObject(response.getString("msg"));
                        SharedPreferences.Editor editor = mPreferences.edit();
                        //Toast.makeText(getApplicationContext(), "User_ID : " + response.getString("userId"), Toast.LENGTH_LONG).show();
                        editor.putString("userId", response.getString("userId"));
                        editor.putString("profileName", jObject.getString("name"));
                        editor.putString("profileEmail", jObject.getString("email"));
                        editor.putString("profileContactNo",jObject.getString("contactNo"));
                        editor.commit();
                        Toast.makeText(getApplicationContext(), "You are successfully logged in!", Toast.LENGTH_LONG).show();
                        // Navigate to Home screen
                        if (response.getBoolean("firstLogin")) {
                            Toast.makeText(getApplicationContext(), "Online backup start", Toast.LENGTH_LONG).show();
                            Intent intent1 = new Intent(getApplicationContext(), BackgroundService.class);
                            intent1.setAction("onlineBackup");
                            intent1.putExtra("userId", response.getString("userId"));
                            startService(intent1);
                        } else {
                            /*AlertDialog.Builder alert_builder =  new AlertDialog.Builder(Login.this);
                            alert_builder.setMessage("Welcome Back to Online service of Birthday Reminder").setCancelable(false)
                                    .setPositiveButton("SYNC UP", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {

                                        }
                                    }).setNegativeButton("HOME", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    dialog.cancel();
                                    navigateToHomeActivity();
                                }
                            });
                            AlertDialog alert = alert_builder.create();
                            alert.setTitle("Login Successful");
                            alert.show();*/
                            //Toast.makeText(getApplicationContext(), "Online backup start", Toast.LENGTH_LONG).show();
                            Intent intent1 = new Intent(getApplicationContext(), BackgroundService.class);
                            intent1.setAction("loginSyncUp");
                            intent1.putExtra("userId", response.getString("userId"));
                            startService(intent1);
                        }
                        navigateToHomeActivity();
                    }
                    // Else display error message
                    else {
                        //login_error.setText(response.getString("msg"));
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(getApplicationContext(), "Error Occurred [Server's JSON response might be invalid]!", Toast.LENGTH_LONG).show();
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

    /**
     * Method which navigates from Login Activity to Home Activity
     */
    public void navigateToHomeActivity(){
        /*Intent homeIntent = new Intent(getApplicationContext(),MainActivity.class);
        homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(homeIntent);*/
        Intent intent = new Intent(getApplicationContext(),MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("AddNewItemFlag", 0);
        startActivity(intent);
    }

    /**
     * Method gets triggered when Register button is clicked
     *
     * @param view
     */
    public void navigatetoRegisterActivity(View view){
        Intent loginIntent = new Intent(getApplicationContext(),SignUp.class);
        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(loginIntent);
    }

    /**
     * Method gets triggered when Forget password button is clicked
     *
     * @param view
     */
    public void forgetPassword(View view){
        Intent loginIntent = new Intent(getApplicationContext(),ForgetPassword.class);
        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(loginIntent);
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
