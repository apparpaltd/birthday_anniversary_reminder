package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.IntentService;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;
import android.util.Log;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.entity.StringEntity;

/**
 * Created by IBM_ADMIN on 12/6/2016.
 */
public class BackgroundService extends IntentService {
    /**
     * Creates an IntentService.  Invoked by your subclass's constructor.
     *
     */

    Common common;
    Handler mHandler;
    DataBaseHelper db;
    FileWriter fw;
    BufferedWriter bw;
    String toastMessage = "";
    SharedPreferences sharedPreferences;

    public BackgroundService() {
        super("BackgroundService");
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mHandler = new Handler(Looper.getMainLooper());
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        String action = intent.getAction();
        if("importFromContacts".equalsIgnoreCase(action)){
            String alarmStatus=intent.getStringExtra("AlarmStatus");
            String alarmTime=intent.getStringExtra("AlarmTime");
            importFromContacts(alarmStatus, alarmTime);
        }
        if("exportToSDCard".equalsIgnoreCase(action)){
            String method = intent.getStringExtra("method");
            exportToSDCard(method);
        }
        if("importFromSdCard".equalsIgnoreCase(action)){
            String path = intent.getStringExtra("path");
            importFromSdCard(path);
        }
        if("onlineBackup".equalsIgnoreCase(action)){
            String userId = intent.getStringExtra("userId");
            onlineBackup(userId, "Manual");
        }

        if("onlineRestore".equalsIgnoreCase(action)){
            String userId = intent.getStringExtra("userId");
            onlineRestore(userId, "Manual");
        }

        if("addToServer".equalsIgnoreCase(action)){
            //String userId = intent.getStringExtra("userId");
            addEventToServer(intent);
        }

        if("updateDataToServer".equalsIgnoreCase(action)){
            //String userId = intent.getStringExtra("userId");
            updateEventToServer(intent);
        }

        if("deleteDataFromServer".equalsIgnoreCase(action)){
            //String userId = intent.getStringExtra("userId");
            deleteDataFromServer(intent);
        }

        if("loginSyncUp".equalsIgnoreCase(action)){
            String userId = intent.getStringExtra("userId");
            onlineRestore(userId, "Manual");
            onlineBackup(userId, "Manual");
        }

        if("updateFcmToken".equalsIgnoreCase(action)){
            String userId = intent.getStringExtra("userId");
            String fcmToken = intent.getStringExtra("fcmToken");
            updateFcmTokenToServer(userId,fcmToken);
        }
    }

    public void importFromContacts(String alarmFlag, String alarmTime){
        DataBaseHelper dataBaseHelper = new DataBaseHelper(BackgroundService.this);
        boolean isEventsAdded = false;
        Cursor eventCount = dataBaseHelper.viewdata();
        if(eventCount.getCount()>0){
            isEventsAdded=true;
        }else{
            isEventsAdded = false;
        }
        eventCount.close();

        ContentResolver cr = getContentResolver();
        Cursor cur = cr.query(ContactsContract.Contacts.CONTENT_URI, null, null, null, null);
        System.out.println("Inside Onclick");
        /*mHandler.post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(getApplicationContext(), "Inside importFromContacts", Toast.LENGTH_LONG).show();
                //Toast.makeText(getApplicationContext(),"cur.getCount() : " + cur.getCount(),Toast.LENGTH_LONG).show();
            }
        });*/
        Integer insertCount =0;
        common = new Common();
        if (cur.getCount() > 0) {
            System.out.println("cur.getCount() : " + cur.getCount());
            while (cur.moveToNext()) {
                String id = cur.getString(cur.getColumnIndex(ContactsContract.Contacts._ID));
                final String name = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
                /*mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(getApplicationContext(), "id : " + id + " | name " + name, Toast.LENGTH_LONG).show();
                    }
                });*/
                ContentResolver bd = getContentResolver();
                Cursor bdc = bd.query(android.provider.ContactsContract.Data.CONTENT_URI, new String[] { ContactsContract.CommonDataKinds.Event.DATA }, android.provider.ContactsContract.Data.CONTACT_ID+" = "+id+" AND "+ ContactsContract.Data.MIMETYPE+" = '"+ ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE+"' AND "+ ContactsContract.CommonDataKinds.Event.TYPE+" = "+ ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY, null, android.provider.ContactsContract.Data.DISPLAY_NAME);
                if (bdc.getCount() > 0) {
                    System.out.println("bdc.getCount() : " + bdc.getCount());
                    while (bdc.moveToNext()) {
                        final String birth_date = bdc.getString(0);
                        String birth_array[] = birth_date.split("-");
                        //System.out.println("birth_date : " + birth_date +" length "+birth_array.length+" | "+birth_array[2]+" | "+birth_array[1]+" | "+birth_array[0]);
                        String DOB = "";
                        int length = birth_array.length;
                        Log.i("birth date", "Birth date while importing from contact : "+birth_date+" | Length : "+length);
                        int day=0,month=0;
                        try{
                            if(3==length){
                                day = Integer.parseInt((birth_array[--length]).trim());
                                month = Integer.parseInt(birth_array[--length]);
                                DOB = day+"-"+common.getMonth(month)+"-"+Integer.parseInt(birth_array[--length]);
                            }else{
                                if(4==length || 2==length){
                                    day = Integer.parseInt((birth_array[--length]).trim());
                                    month = Integer.parseInt(birth_array[--length]);
                                    DOB = day+"-"+common.getMonth(month);
                                }
                            }
                        }catch(Exception e){
                            continue;
                        }

                        //start
                        /*mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getApplicationContext(), "Birthday date : " + birth_date, Toast.LENGTH_LONG).show();
                            }
                        });*/
                        String cNumber="";
                        String hasPhone =
                                cur.getString(cur.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER));
                        if (hasPhone.equalsIgnoreCase("1")) {
                            Cursor phones = getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id, null, null);
                            phones.moveToFirst();
                            cNumber = phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                            cNumber = cNumber.replaceAll(" ","");
                            //Toast.makeText(getApplicationContext(), cNumber, Toast.LENGTH_SHORT).show();
                        }
                        //End
                        System.out.println("Birthday date : " + birth_date + " Name : " + name + " Ocassion :  Birthday" + " cNumber : " + cNumber);
                        final String finalCNumber = cNumber;
                        /*mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getApplicationContext(), "Birthday date : " + birth_date + " Name : " + name + " Ocassion :  Birthday" + " cNumber : " + finalCNumber, Toast.LENGTH_LONG).show();
                            }
                        });*/
                        //Cursor cursor = dataBaseHelper.eventCountForSyncing("Birthday",name,DOB,Integer.parseInt(birth_array[2]),Integer.parseInt(birth_array[1]),"Yes",Integer.parseInt(birth_array[2]),Integer.parseInt(birth_array[1]),"0:0",cNumber,"No","");
                        /*Cursor cursor = dataBaseHelper.eventCountForSyncing("Birthday",name,day,month,"Yes",day,month,"0:0",cNumber,"No","");
                        int count = cursor.getCount();*/

                        //int count = dataBaseHelper.eventCountForSyncing("Birthday", name, day, month, "Yes", day, month, "0:0", cNumber, "No", "");
                        //Calling eventCountForSyncingForContacts
                        if(isEventsAdded){
                            int count = dataBaseHelper.eventCountForSyncingForContacts("Birthday", name, day, month);
                            System.out.println("Birthday Count of Duplicate : "+count);
                            if(count==0 && day!=0 && month!=0) {
                                //dataBaseHelper.addData("Birthday", name, DOB, day, month, "Yes", day, month, "0:0", cNumber, "No", "");
                                dataBaseHelper.addData("Birthday", name, DOB, day, month, alarmFlag, day, month, alarmTime, cNumber, "No", "");
                                insertCount++;
                            }
                        }else{
                            System.out.println("Birthday No event added : " + isEventsAdded);
                            //dataBaseHelper.addData("Birthday", name, DOB, day, month, "Yes", day, month, "0:0", cNumber, "No", "");
                            dataBaseHelper.addData("Birthday", name, DOB, day, month, alarmFlag, day, month, alarmTime, cNumber, "No", "");
                            insertCount++;
                        }
                        //Toast.makeText(getActivity(),"Birthday date : "+birthday,Toast.LENGTH_LONG).show();
                        // now "id" is the user's unique ID, "name" is his full name and "birthday" is the date and time of his birth
                    }
                }
                bdc.close();

                //Anniversary
                Cursor anc = bd.query(android.provider.ContactsContract.Data.CONTENT_URI, new String[] { ContactsContract.CommonDataKinds.Event.DATA }, android.provider.ContactsContract.Data.CONTACT_ID+" = "+id+" AND "+ ContactsContract.Data.MIMETYPE+" = '"+ ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE+"' AND "+ ContactsContract.CommonDataKinds.Event.TYPE+" = "+ ContactsContract.CommonDataKinds.Event.TYPE_ANNIVERSARY, null, android.provider.ContactsContract.Data.DISPLAY_NAME);
                if (anc.getCount() > 0) {
                    System.out.println("anc.getCount() : " + anc.getCount());
                    while (anc.moveToNext()) {
                        final String ani_date = anc.getString(0);
                        String ani_array[] = ani_date.split("-");
                        String DOA = "";
                        int length = ani_array.length;
                        int day=0,month=0;
                        try{
                            if(3==length){
                                day = Integer.parseInt((ani_array[--length]).trim());
                                month = Integer.parseInt(ani_array[--length]);
                                DOA = day+"-"+common.getMonth(month)+"-"+Integer.parseInt(ani_array[--length]);
                            }else{
                                if(4==length || 2==length){
                                    day = Integer.parseInt((ani_array[--length]).trim());
                                    month = Integer.parseInt(ani_array[--length]);
                                    DOA = day+"-"+common.getMonth(month);
                                }
                            }
                        }catch (Exception e){
                            continue;
                        }
                        //String DOA = Integer.parseInt(ani_array[2])+"-"+common.getMonth(Integer.parseInt(ani_array[1]))+"-"+Integer.parseInt(ani_array[0]);
                        //start
                        /*mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getApplicationContext(), "Birthday date : " + birth_date, Toast.LENGTH_LONG).show();
                            }
                        });*/
                        String cNumber="";
                        String hasPhone =
                                cur.getString(cur.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER));
                        if (hasPhone.equalsIgnoreCase("1")) {
                            Cursor phones = getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id, null, null);
                            phones.moveToFirst();
                            cNumber = phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                            cNumber = cNumber.replaceAll(" ","");
                            //Toast.makeText(getApplicationContext(), cNumber, Toast.LENGTH_SHORT).show();
                        }
                        //End
                        System.out.println("Anniversary date : " + ani_date + " Name : " + name + " Occasion :  Anniversary" + " cNumber : " + cNumber);
                        final String finalCNumber = cNumber;
                        /*mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getApplicationContext(), "Birthday date : " + birth_date + " Name : " + name + " Ocassion :  Birthday" + " cNumber : " + finalCNumber, Toast.LENGTH_LONG).show();
                            }
                        });*/
                        //Cursor cursor = dataBaseHelper.eventCountForSyncing("Birthday",name,DOB,Integer.parseInt(birth_array[2]),Integer.parseInt(birth_array[1]),"Yes",Integer.parseInt(birth_array[2]),Integer.parseInt(birth_array[1]),"0:0",cNumber,"No","");
                        //Cursor cursor = dataBaseHelper.eventCountForSyncing("Anniversary",name,Integer.parseInt(ani_array[2]),Integer.parseInt(ani_array[1]),"Yes",Integer.parseInt(ani_array[2]),Integer.parseInt(ani_array[1]),"0:0",cNumber,"No","");
                        /*Cursor cursor = dataBaseHelper.eventCountForSyncing("Anniversary",name,day,month,"Yes",day,month,"0:0",cNumber,"No","");
                        int count = cursor.getCount();*/

                        //int count = dataBaseHelper.eventCountForSyncing("Anniversary",name,day,month,"Yes",day,month,"0:0",cNumber,"No","");
                        //Calling eventCountForSyncingForContacts
                        if(isEventsAdded){
                            int count = dataBaseHelper.eventCountForSyncingForContacts("Anniversary", name, day, month);
                            System.out.println("Birthday Count of Duplicate : "+count);
                            if(count==0 && day!=0 && month!=0) {
                                //dataBaseHelper.addData("Anniversary", name, DOA, Integer.parseInt(ani_array[2]), Integer.parseInt(ani_array[1]), "Yes", Integer.parseInt(ani_array[2]), Integer.parseInt(ani_array[1]), "0:0", cNumber, "No", "");
                                //dataBaseHelper.addData("Anniversary", name, DOA, day, month, "Yes", day, month, "0:0", cNumber, "No", "");
                                dataBaseHelper.addData("Anniversary", name, DOA, day, month, alarmFlag, day, month, alarmTime, cNumber, "No", "");
                                insertCount++;
                            }
                        }else{
                            System.out.println("Birthday No event added : " + isEventsAdded);
                            //dataBaseHelper.addData("Anniversary", name, DOA, day, month, "Yes", day, month, "0:0", cNumber, "No", "");
                            dataBaseHelper.addData("Anniversary", name, DOA, day, month, alarmFlag, day, month, alarmTime, cNumber, "No", "");
                            insertCount++;
                        }
                        //Toast.makeText(getActivity(),"Birthday date : "+birthday,Toast.LENGTH_LONG).show();
                        // now "id" is the user's unique ID, "name" is his full name and "birthday" is the date and time of his birth
                    }
                }
                anc.close();
            }
            System.out.println("Afetr Imorting ...");
            if(insertCount<2){
                toastMessage = insertCount + " Event Imported";
            } else{
                toastMessage = insertCount + " Events Imported";
            }
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(BackgroundService.this, toastMessage, Toast.LENGTH_LONG).show();
                }
            });
        }
        cur.close();
    }

    public void exportToSDCard(String method){
        db = new DataBaseHelper(BackgroundService.this);
        Cursor cursor = db.viewdata();
        File myDirectory = new File(Environment.getExternalStorageDirectory(), "BirthdayAnniversaryReminder");
        if(!myDirectory.exists()) {
            myDirectory.mkdirs();
        }
        String path = Environment.getExternalStorageDirectory().getPath() + "/BirthdayAnniversaryReminder/BAR.txt";
        System.out.println("path : "+path);
        File file = new File(path);
        try {
            fw = new FileWriter(file.getAbsoluteFile(),false);
            bw = new BufferedWriter(fw);
            while(cursor.moveToNext()){
                bw.append(cursor.getString(0)+"," +cursor.getString(1)+"," +cursor.getString(2)+"," +cursor.getString(3)+","
                        +cursor.getString(4)+"," +cursor.getString(5)+"," +cursor.getString(6)+"," +cursor.getString(7)+","
                        +cursor.getString(8)+"," +cursor.getString(9)+"," +cursor.getString(10)+"," +cursor.getString(11));
                bw.append("\n");
            }
            bw.close();
            if("Manual".equalsIgnoreCase(method)) {
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(BackgroundService.this, "Export Finished ...", Toast.LENGTH_LONG).show();
                    }
                });
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void importFromSdCard(String path){
        String csvFileToRead = Environment.getExternalStorageDirectory().getPath() + "/BAR.csv";
        BufferedReader br = null;
        String line = "";
        String splitBy = ",";
        DataBaseHelper dataBaseHelper = new DataBaseHelper(BackgroundService.this);
        Integer insertCount =0;

        try {
            br = new BufferedReader(new FileReader(path));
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
                        toastMessage="Wrong file selected. Please select BAR.txt file.";
                        break;
                    }
                }
                System.out.println(req[0]+" | "+req[1]+" | "+req[2]+" | "+req[4]+" | "+req[5]+" | "+req[6]+" | "+req[7]
                        +" | "+req[8]+" | "+req[9]+" | "+req[10]);
                //Cursor cursor = dataBaseHelper.eventCountForSyncing(req[0],req[1],req[2],Integer.parseInt(req[3]),Integer.parseInt(req[4]),req[5],Integer.parseInt(req[6]),Integer.parseInt(req[7]),req[8],req[9],req[10],smsData);
                /*Cursor cursor = dataBaseHelper.eventCountForSyncing(req[0],req[1],Integer.parseInt(req[3]),Integer.parseInt(req[4]),req[5],Integer.parseInt(req[6]),Integer.parseInt(req[7]),req[8],req[9],req[10],smsData);
                int count = cursor.getCount();*/

                int count = dataBaseHelper.eventCountForSyncing(req[0], req[1], Integer.parseInt(req[3]), Integer.parseInt(req[4]), req[5], Integer.parseInt(req[6]), Integer.parseInt(req[7]), req[8], req[9], req[10], smsData);

                System.out.println("Count of Duplicate : "+count);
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
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(BackgroundService.this, toastMessage, Toast.LENGTH_LONG).show();
                }
            });
        }catch (FileNotFoundException e){
            Toast.makeText(BackgroundService.this, "Wrong file selected. Please select BAR.txt file.", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }catch (IOException e){
            Toast.makeText(BackgroundService.this, "Wrong file selected. Please select BAR.txt file.", Toast.LENGTH_LONG).show();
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

    public void onlineBackup(String userId, String method){
        db = new DataBaseHelper(BackgroundService.this);
        Cursor cursor = db.viewdata();

        try {
            //jsonObject.put("userId", userId);
            JSONArray jsonArray = new JSONArray();
            JSONObject userData;
            while (cursor.moveToNext()) {
                userData = new JSONObject();
                userData.put("userId", userId);
                userData.put(Constant.col1, cursor.getString(0));
                userData.put(Constant.col2, cursor.getString(1));
                userData.put(Constant.col3, cursor.getString(2));
                userData.put(Constant.col4, cursor.getInt(3));
                userData.put(Constant.col5, cursor.getInt(4));
                userData.put(Constant.col6, cursor.getString(5));
                userData.put(Constant.col7, cursor.getInt(6));
                userData.put(Constant.col8, cursor.getInt(7));
                userData.put(Constant.col9, cursor.getString(8));
                userData.put(Constant.col10, cursor.getString(9));
                userData.put(Constant.col11, cursor.getString(10));
                userData.put(Constant.col12, cursor.getString(11));
                jsonArray.put(userData);
            }
            //jsonObject.put("userData", jsonArray);
            System.out.println(jsonArray.toString());

            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        invokeWSForOnlineBacupAndAddNewEvent(jsonArray, method);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            /*if ("Manual".equalsIgnoreCase(method)) {
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(BackgroundService.this, "Online backup Finished ...", Toast.LENGTH_LONG).show();
                    }
                });
            }*/
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void invokeWSForOnlineBacupAndAddNewEvent(JSONArray jsonRequest, String method) throws Exception{
        AsyncHttpClient client = new AsyncHttpClient();
        StringEntity entity = new StringEntity(jsonRequest.toString());
        client.setResponseTimeout(30000);

        client.post(getApplicationContext(), Common.URL+"baronlinebackup", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                //prgDialog.hide();
                try {
                    //System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + response);
                    //Toast.makeText(SignUpActivity.this, "JSON Response : " + response, Toast.LENGTH_LONG).show();
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        if("Manual".equalsIgnoreCase(method)){
                            Toast.makeText(BackgroundService.this, "Online backup Finished ...", Toast.LENGTH_LONG).show();
                        }
                    }
                    else {
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    //Toast.makeText(getApplicationContext(), "Error Occured [Server's JSON response might be invalid]!", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                //System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
                Toast.makeText(getApplicationContext(), "Something went wrong at server end", Toast.LENGTH_LONG).show();
                //prgDialog.hide();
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

    public void onlineRestore(String userId, String method){
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    invokeWSToRestoreData(userId);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void invokeWSToRestoreData(String userId) throws Exception{
        AsyncHttpClient client = new AsyncHttpClient();
        StringEntity entity = new StringEntity(userId);

        client.post(getApplicationContext(), Common.URL+"baronlinerestore", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                //prgDialog.hide();
                try {
                    onlineDataRestore(response);
                } catch (Exception e) {
                    //Toast.makeText(getApplicationContext(), "Error Occured [Server's JSON response might be invalid]!", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                //System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
                Toast.makeText(getApplicationContext(), "Something went wrong at server end", Toast.LENGTH_LONG).show();
                //prgDialog.hide();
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


    public void onlineDataRestore(JSONArray dataArray){
        String toastMessage = "";
        DataBaseHelper dataBaseHelper = new DataBaseHelper(getApplicationContext());
        Integer insertCount =0;

        //dataArray.length()
        try {
            for (int i =0; i<dataArray.length(); i++) {
                JSONObject obj = dataArray.getJSONObject(i);

                int count = dataBaseHelper.eventCountForSyncingForContacts(obj.getString("occasion"), obj.getString("name"), obj.getInt("day"), obj.getInt("month"));

                if(count==0) {
                    dataBaseHelper.addData(obj.getString("occasion"), obj.getString("name"),obj.getString("date"),obj.getInt("day"), obj.getInt("month"),
                            obj.getString("alarmFlag"),obj.getInt("alarmDay"), obj.getInt("alarmMonth"),obj.getString("alarmTime"),obj.getString("contactNo"),obj.getString("smsFlag"),obj.getString("smsData"));
                    insertCount++;
                }
            }
            if(insertCount<2){
                toastMessage = insertCount + " Event Imported";
            } else{
                toastMessage = insertCount + " Events Imported";
            }
            Toast.makeText(getApplicationContext(),toastMessage , Toast.LENGTH_LONG).show();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void addEventToServer(Intent intent) {
        try {
            //jsonObject.put("userId", userId);
            JSONArray jsonArray = new JSONArray();
            JSONObject userData;
            userData = new JSONObject();
            userData.put("userId", intent.getStringExtra("userId"));
            userData.put(Constant.col1, intent.getStringExtra("eventText"));
            userData.put(Constant.col2, intent.getStringExtra("name"));
            userData.put(Constant.col3, intent.getStringExtra("date"));
            userData.put(Constant.col4, intent.getIntExtra("birth_day",0));
            userData.put(Constant.col5, intent.getIntExtra("birth_month", 0));
            userData.put(Constant.col6, intent.getStringExtra("alarmFlag"));
            userData.put(Constant.col7, intent.getIntExtra("alarm_day",0));
            userData.put(Constant.col8, intent.getIntExtra("alarm_month",0));
            userData.put(Constant.col9, intent.getStringExtra("alarm_time"));
            userData.put(Constant.col10, intent.getStringExtra("contactNo"));
            userData.put(Constant.col11, intent.getStringExtra("SMSFlag"));
            userData.put(Constant.col12, intent.getStringExtra("SMSData"));
            jsonArray.put(userData);
            System.out.println(jsonArray.toString());

            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        invokeWSForOnlineBacupAndAddNewEvent(jsonArray,"AUTO");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateEventToServer(Intent intent) {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    invokeWSForUpdateEvent(intent.getStringExtra("jsonData"));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void invokeWSForUpdateEvent(String jsonData) throws Exception{
        AsyncHttpClient client = new AsyncHttpClient();
        StringEntity entity = new StringEntity(jsonData);

        client.post(getApplicationContext(), Common.URL+"barUpdateEvent", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    //System.out.println("Inside response : " + response.toString());
                    //System.out.println("tag : "+response.getString("tag"));
                    //System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + response);
                    //Toast.makeText(SignUpActivity.this, "JSON Response : " + response, Toast.LENGTH_LONG).show();
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        //Toast.makeText(BackgroundService.this, "Online Update Finished ...", Toast.LENGTH_LONG).show();
                    }
                    // Else display error message
                    else {
                        //login_error.setText(response.getString("msg"));
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    //Toast.makeText(getApplicationContext(), "Error Occured [Server's JSON response might be invalid]!", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                //System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
                //prgDialog.hide();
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

    private void deleteDataFromServer(Intent intent) {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    invokeWSForDeleteEvent(intent.getStringExtra("jsonData"));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void invokeWSForDeleteEvent(String jsonData) throws Exception{
        AsyncHttpClient client = new AsyncHttpClient();
        StringEntity entity = new StringEntity(jsonData);

        client.post(getApplicationContext(), Common.URL+"barDeleteEvent", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                //prgDialog.hide();
                try {
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        Toast.makeText(BackgroundService.this, "Online Update Finished ...", Toast.LENGTH_LONG).show();
                    }
                    // Else display error message
                    else {
                        //login_error.setText(response.getString("msg"));
                        Toast.makeText(getApplicationContext(), response.getString("msg"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    //Toast.makeText(getApplicationContext(), "Error Occured [Server's JSON response might be invalid]!", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                //System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
                //prgDialog.hide();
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

    private void updateFcmTokenToServer(String userId, String fcmToken) {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    invokeWStoUpdateFcmToken(userId,fcmToken);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void invokeWStoUpdateFcmToken(String userId, String recentToken) throws Exception{
        AsyncHttpClient client = new AsyncHttpClient();
        //System.out.println("Inside invokeWS");
        JSONObject jsonParams = new JSONObject();
        jsonParams.put("fcmToken",recentToken);
        jsonParams.put("userId", userId);
        //System.out.println("fcmToken inside Backgroundservice invoking ws : " + jsonParams.toString());
        StringEntity entity = new StringEntity(jsonParams.toString());

        client.post(getApplicationContext(), Common.URL+"updateBarFcmColumn", entity, "application/json", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    //System.out.println("fcmToken inside Backgroundservice onSuccess : " + response.toString());
                    SharedPreferences mPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);
                    SharedPreferences.Editor editor = mPreferences.edit();
                    editor.putString("lastFcmToken",recentToken);
                    editor.commit();
                    //System.out.println("Inside response : " + response.toString());
                    //System.out.println("tag : "+response.getString("tag"));
                    //System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + response);
                    if (response.getString("status").equalsIgnoreCase("success")) {
                        //Toast.makeText(getApplicationContext(), "Successfully stored FCM token", Toast.LENGTH_LONG).show();
                    }
                    else {
                        // Toast.makeText(getApplicationContext(), "Failed to store FCM token", Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    //Toast.makeText(getApplicationContext(), "Error Occurred [Server's JSON response might be invalid]!", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String res, Throwable error) {
                System.out.println("statusCode : " + statusCode + " headers : " + headers + " responseBody : " + res + " error : " + error);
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

}
