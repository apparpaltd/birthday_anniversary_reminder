package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.FirebaseInstanceIdService;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;

import org.json.JSONException;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.entity.StringEntity;

/**
 * Created by Abhishek on 14-04-2019.
 */
public class FcmInstanceIdService extends FirebaseInstanceIdService {

    SharedPreferences sharedPreferences;

    @Override
    public void onTokenRefresh(){
        String recentToken = FirebaseInstanceId.getInstance().getToken();
        //System.out.println("fcmToken inside onTokenRefresh : " + recentToken);
        sharedPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("fcmToken",recentToken);
        editor.commit();


        //SharedPreferences mPreferences = getSharedPreferences("com.abhishek.apparpaltd.birthdayreminder", MODE_PRIVATE);
        String userId = sharedPreferences.getString("userId","");
        //System.out.println("fcmToken User ID : " + userId);
        if(!"".equals(userId)){
            Intent intent1 = new Intent(this,BackgroundService.class);
            intent1.setAction("updateFcmToken");
            intent1.putExtra("userId", userId);
            intent1.putExtra("fcmToken", recentToken);
            getApplicationContext().startService(intent1);
        }
    }
}
