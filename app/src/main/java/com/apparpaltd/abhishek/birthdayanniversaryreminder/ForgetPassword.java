package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Build;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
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

public class ForgetPassword extends AppCompatActivity {

    // Progress Dialog Object
    ProgressDialog prgDialog;
    // Email Edit View Object
    EditText emailET;
    JSONObject jsonParams;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.LOLLIPOP){
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(getResources().getColor(R.color.BarkCyan));
        }
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setContentView(R.layout.activity_forget_password);
        emailET = findViewById(R.id.loginEmail);
        prgDialog = new ProgressDialog(this);
        // Set Progress Dialog Text
        prgDialog.setMessage("Please wait...");
        // Set Cancelable as False
        prgDialog.setCancelable(false);

    }

    /**
     * Method gets triggered when Reset password button is clicked
     *
     * @param view
     */
    public void resetPassword(View view){
        InputMethodManager imm = (InputMethodManager) this.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        String email = emailET.getText().toString();
        jsonParams = new JSONObject();
        if(Common.isNotNull(email) && Common.validate(email)){
            try {
                jsonParams.put("emailId", email);
                AlertDialog.Builder alert_builder = new AlertDialog.Builder(this);
                alert_builder.setMessage("A temporary password will be send to your Email id. Use same for login and change password to secure one for safety.").setCancelable(true)
                        .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                prgDialog.show();
                                new CheckConnectionAndInvokeWs().execute("");
                            }
                        });
                AlertDialog alert = alert_builder.create();
                //alert.setTitle("Count");
                alert.show();
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else{
            Toast.makeText(getApplicationContext(), "Please enter valid email", Toast.LENGTH_LONG).show();
        }
    }

    /*
    Async task to call checkNetworkConnection to check internet connectivity
    */
    public class CheckConnectionAndInvokeWs extends AsyncTask<String, Void, String> {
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
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setResponseTimeout(30000);
        //System.out.println("Inside invokeWS Reset Password");
        //Toast.makeText(this,jsonRequest.toString(),Toast.LENGTH_LONG).show();

        StringEntity entity = new StringEntity(jsonRequest.toString());

        client.post(getApplicationContext(), Common.URL + "barResetPassword", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                prgDialog.hide();
                try {
                    //System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + response);
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        Toast.makeText(getApplicationContext(), "Password send successfully!", Toast.LENGTH_LONG).show();
                        backToLogin(new View(getApplicationContext()));
                    } else {
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                //System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
                prgDialog.hide();
                if (statusCode == 404) {
                    //Toast.makeText(getApplicationContext(), "Requested resource not found", Toast.LENGTH_LONG).show();
                }
                // When Http response code is '500'
                else if (statusCode == 500) {
                    //Toast.makeText(getApplicationContext(), "Something went wrong at server end", Toast.LENGTH_LONG).show();
                }
                // When Http response code other than 404, 500
                else if (statusCode == 405) {
                    //Toast.makeText(getApplicationContext(), "Error 405 found", Toast.LENGTH_LONG).show();
                } else {
                    //Toast.makeText(getApplicationContext(), "Unexpected Error occurred! [Most common Error: Device might not be connected to Internet or remote server is not up and running]", Toast.LENGTH_LONG).show();
                }
            }
        });
    }


    public void backToLogin(View view){
        Intent loginIntent = new Intent(getApplicationContext(), Login.class);
        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(loginIntent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (prgDialog != null) {
            prgDialog.dismiss();
            prgDialog = null;
        }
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
}
