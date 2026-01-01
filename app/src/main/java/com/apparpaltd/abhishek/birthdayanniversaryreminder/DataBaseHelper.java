package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Created by Abhishek on 1/16/2016.
 */
public class DataBaseHelper extends SQLiteOpenHelper{

    private String tableName="Reminder_data2";
    private String col1="OCCASION";
    private String col2="NAME";
    private String col3="DATE";
    private String col4="DAY";
    private String col5="MONTH";
    private String col6="ALARM_FLAG";
    private String col7="ALARM_DAY";
    private String col8="ALARM_MONTH";
    private String col9="ALARM_TIME";
    private String col10="CONTACT_NO";
    private String col11="SMS_FLAG";
    private String col12="SMS_DATA";

    private String tablename2="Reminder_setting";
    private String t2col1="SETTING_PARAM_NAME";
    private String t2col2="SETTING_PARAM_VALUE";
    private String query = "create table "+tablename2+" ( SETTING_PARAM_NAME TEXT NOT NULL, SETTING_PARAM_VALUE TEXT NOT NULL)";


    public DataBaseHelper(Context context) {
        super(context, "Reminder.db", null, 4);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table " + tableName + " (OCCASION TEXT NOT NULL," +
                "NAME TEXT NOT NULL, DATE TEXT NOT NULL, DAY INTEGER NOT NULL, MONTH INTEGER NOT NULL, " +
                "ALARM_FLAG TEXT NOT NULL, ALARM_DAY INTEGER NOT NULL, ALARM_MONTH INTEGER NOT NULL, ALARM_TIME TEXT NOT NULL, CONTACT_NO TEXT, " +
                "SMS_FLAG TEXT, SMS_DATA TEXT)");
        db.execSQL(query);
        db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('RingtonePath','Default')");
        db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('RingtoneName','Default')");
        db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('AutomaticBackup','Yes')");
        db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('CancelAllAlarm','No')");
        db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('MuteAllAlarm','No')");
        //, DAY INTEGER NOT NULL, MONTH INTEGER NOT NULL
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        System.out.println("oldVersion = " + oldVersion + "| newVersion = " + newVersion);
        switch (oldVersion) {
            case 1: {
                db.execSQL(query);
                db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('RingtonePath','Default')");
                db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('RingtoneName','Default')");
                break;
            }
            case 2:{
                db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('AutomaticBackup','Yes')");
                break;
            }
            case 3: {
                db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('CancelAllAlarm','No')");
                db.execSQL("insert into Reminder_setting (SETTING_PARAM_NAME,SETTING_PARAM_VALUE) values('MuteAllAlarm','No')");
                break;
            }


        }
        /*db.execSQL("DROP TABLE IF EXITS" + tableName);
        onCreate(db);*/
//        if(newVersion == 2)
//            db.execSQL("ALTER TABLE "+tableName+" ADD COLUMN DAY INTEGER NOT NULL");
//        if(newVersion == 3)
//            db.execSQL("ALTER TABLE "+tableName+" ADD COLUMN MONTH INTEGER NOT NULL");

    }

    public boolean addData(String Occasion, String Name,String Date,int Day,int Month,String alarmFlag,int alarm_day,int alarm_month,String alarm_time,String ContactNo,String SMSFlag,String SMSData){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(col1,Occasion);
        values.put(col2,Name);
        values.put(col3, Date);
        values.put(col4, Day);
        values.put(col5,Month);
        values.put(col6,alarmFlag);
        values.put(col7, alarm_day);
        values.put(col8, alarm_month);
        values.put(col9, alarm_time);
        values.put(col10,ContactNo);
        values.put(col11,SMSFlag);
        values.put(col12,SMSData);
        long result=db.insert(tableName, null, values);
        db.close();
        if(result==-1)
            return false;
        else
            return  true;
    }

    public boolean updateData(BirthDto oldData,String Occasion, String Name,String Date,int Day,int Month,String alarmFlag,int alarm_day,int alarm_month,String alarm_time,String ContactNo,String SMSFlag,String SMSData){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(col1,Occasion);
        values.put(col2,Name);
        values.put(col3, Date);
        values.put(col4, Day);
        values.put(col5,Month);
        values.put(col6,alarmFlag);
        values.put(col7, alarm_day);
        values.put(col8, alarm_month);
        values.put(col9,alarm_time);
        values.put(col10,ContactNo);
        values.put(col11,SMSFlag);
        values.put(col12,SMSData);

        int result= db.update(tableName, values, "OCCASION = ? AND NAME = ? AND DATE = ? AND ALARM_FLAG = ? AND ALARM_DAY = ? AND ALARM_MONTH =? " +
                "AND ALARM_TIME = ? AND CONTACT_NO = ? AND SMS_FLAG =? AND SMS_DATA = ?\n", new String[]{oldData.getOccasion(), oldData.getName(), oldData.getBirthDate(), oldData.getAlarmFlag(),
                oldData.getAlarmDay() + "", oldData.getAlarmMonth() + "", oldData.getAlarmTime(), oldData.getContactNo(), oldData.getSmsFlag(), oldData.getSmsData()
        });
       // long result=db.insert(tableName,null,values);
        db.close();
        if(result<=0)
            return false;
        else
            return  true;
    }

    public boolean deletedta(BirthDto oldData){
        SQLiteDatabase db = this.getWritableDatabase();
        int isDeleted=db.delete(tableName, "OCCASION = ? AND NAME = ? AND DATE = ? AND ALARM_FLAG = ? AND ALARM_DAY = ? AND ALARM_MONTH =? " +
                "AND ALARM_TIME = ? AND CONTACT_NO = ? AND SMS_FLAG =? AND SMS_DATA = ?\n", new String[]{oldData.getOccasion(), oldData.getName(), oldData.getBirthDate(), oldData.getAlarmFlag(),
                oldData.getAlarmDay() + "", oldData.getAlarmMonth() + "", oldData.getAlarmTime(), oldData.getContactNo(), oldData.getSmsFlag(), oldData.getSmsData()
        });
        //System.out.println("isDeleted = "+isDeleted);
        db.close();
        if(isDeleted!=0)
            return true;
        else
            return false;
    }

    public Cursor viewdata(){
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("select * from " + tableName + " ORDER BY MONTH, DAY ASC", null);
        //Cursor cursor = db.rawQuery("SELECT * FROM Reminder_data2 ORDER BY MONTH,DAY ASC", null);
        return cursor;
    }

    public Cursor viewUpcomingdata(int day, int month){
        //System.out.println("Day = "+day+" Month = "+month);
        int nextMonth;
        if(12==month) {
            nextMonth = 1;
        }else{
            nextMonth = month + 1;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        //Cursor cursor = db.rawQuery("select * from " + tableName + " where (MONTH=3 AND DAY>=4) OR (MONTH=2 AND DAY=17)", null);
        String query = "select * from " + tableName + " where (MONTH="+month+" AND DAY>="+day+") OR (MONTH="+nextMonth+" AND DAY<="+day+") ORDER BY MONTH, DAY ASC";
        Cursor cursor = db.rawQuery(query, null);
        return cursor;
    }

    public Cursor eventCount(String event,int day, int month){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "select * from " + tableName + " where MONTH="+month+" AND (DAY>="+day+" AND DAY<=31) AND OCCASION='"+event+"' ORDER BY MONTH, DAY ASC";
        Cursor cursor = db.rawQuery(query, null);
        return cursor;
    }

    public Cursor viewDetail(String occasion, String name, int day, int month){
        SQLiteDatabase db = this.getWritableDatabase();
        System.out.println("Before replace name = "+name);
        int index=0;
        while(name.indexOf("'",index)>index){
            index=name.indexOf("'",index);
            System.out.println("index : "+index);
            name = name.replace("'","''");
            System.out.println("' Found in name");
        }
        System.out.println("After replace name = "+name);
        String query = "select * from " + tableName + " where OCCASION='"+occasion+"' AND NAME='"+name+"' AND MONTH="+month+" AND DAY="+day;
        //String query = "select * from " + tableName + " where OCCASION='"+occasion+"' AND NAME='Abhi''s' AND MONTH="+month+" AND DAY="+day;
        Cursor cursor = db.rawQuery(query, null);
        return cursor;
    }

    public Cursor serviceData( ){
        SQLiteDatabase db = this.getWritableDatabase();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(new GregorianCalendar().getTimeInMillis());
        //cal.set(Calendar.DAY_OF_MONTH, cal.get(Calendar.DAY_OF_MONTH) + 1);
        //String query = "select * from " + tableName + " where ALARM_MONTH="+(cal.get(Calendar.MONTH)+1)+" AND ALARM_DAY IN ("+cal.get(Calendar.DAY_OF_MONTH)+","+(cal.get(Calendar.DAY_OF_MONTH)+1)+")";
        String query = "select * from " + tableName + " where MONTH = "+(cal.get(Calendar.MONTH)+1)+" AND DAY = "+cal.get(Calendar.DAY_OF_MONTH);
        System.out.println("Date in serviceData = " +(cal.get(Calendar.MONTH)+1)+"|"+cal.get(Calendar.DAY_OF_MONTH));
        Cursor cursor = db.rawQuery(query, null);
        return cursor;
    }

    public Cursor alarmServiceData( ){
        SQLiteDatabase db = this.getWritableDatabase();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(new GregorianCalendar().getTimeInMillis());
        //cal.set(Calendar.DAY_OF_MONTH,cal.get(Calendar.DAY_OF_MONTH)+1);
        //String query = "select * from " + tableName + " where ALARM_MONTH="+(cal.get(Calendar.MONTH)+1)+" AND ALARM_DAY IN ("+cal.get(Calendar.DAY_OF_MONTH)+","+(cal.get(Calendar.DAY_OF_MONTH)+1)+")";
          String query = "select * from " + tableName + " where ALARM_MONTH="+(cal.get(Calendar.MONTH)+1)+" AND ALARM_DAY = "+cal.get(Calendar.DAY_OF_MONTH);
        System.out.println("Date in alarmServiceData = " +(cal.get(Calendar.MONTH)+1)+"|"+cal.get(Calendar.DAY_OF_MONTH));
        Cursor cursor = db.rawQuery(query, null);
        return cursor;
    }

    //public Cursor eventCountForSyncing(String Occasion, String Name,String Date,int Day,int Month,int alarm_day,int alarm_month){
    public Cursor eventCountForSyncing(String Occasion, String Name,String Date,int Day,int Month,String alarmFlag,int alarm_day,int alarm_month,String alarm_time,String contactNo,String SMSFlag,String SMSData){
        SQLiteDatabase db = this.getWritableDatabase();
        //cal.set(Calendar.DAY_OF_MONTH,cal.get(Calendar.DAY_OF_MONTH)+1);
        //String query = "select * from " + tableName + " where ALARM_MONTH="+(cal.get(Calendar.MONTH)+1)+" AND ALARM_DAY IN ("+cal.get(Calendar.DAY_OF_MONTH)+","+(cal.get(Calendar.DAY_OF_MONTH)+1)+")";
        String query = "select * from " + tableName + " where OCCASION = '"+Occasion+"' AND NAME = '"+Name+"' AND DATE='"+Date+"' AND DAY="+Day+" AND MONTH="+Month+" AND ALARM_FLAG='"+alarmFlag+"' AND ALARM_DAY="+alarm_day+
                " AND ALARM_MONTH="+alarm_month+" AND ALARM_TIME='"+alarm_time+"' AND CONTACT_NO='"+contactNo+"' AND SMS_FLAG='"+SMSFlag+"' AND SMS_DATA='"+SMSData+"'";
        Cursor cursor = db.rawQuery(query, null);
        return cursor;
    }

    public int eventCountForSyncing(String Occasion, String Name,int Day,int Month,String alarmFlag,int alarm_day,int alarm_month,String alarm_time,String contactNo,String SMSFlag,String SMSData){
        SQLiteDatabase db = this.getReadableDatabase();
        //cal.set(Calendar.DAY_OF_MONTH,cal.get(Calendar.DAY_OF_MONTH)+1);
        //String query = "select * from " + tableName + " where ALARM_MONTH="+(cal.get(Calendar.MONTH)+1)+" AND ALARM_DAY IN ("+cal.get(Calendar.DAY_OF_MONTH)+","+(cal.get(Calendar.DAY_OF_MONTH)+1)+")";
        String query = "select * from " + tableName + " where OCCASION = '"+Occasion+"' AND NAME = '"+Name+"' AND DAY="+Day+" AND MONTH="+Month+" AND ALARM_FLAG='"+alarmFlag+"' AND ALARM_DAY="+alarm_day+
                " AND ALARM_MONTH="+alarm_month+" AND ALARM_TIME='"+alarm_time+"' AND CONTACT_NO='"+contactNo+"' AND SMS_FLAG='"+SMSFlag+"' AND SMS_DATA='"+SMSData+"'";
        Cursor cursor = db.rawQuery(query, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }


    //For Import from contacts only
    public int eventCountForSyncingForContacts(String Occasion, String Name,int Day,int Month){
        SQLiteDatabase db = this.getReadableDatabase();
        //cal.set(Calendar.DAY_OF_MONTH,cal.get(Calendar.DAY_OF_MONTH)+1);
        //String query = "select * from " + tableName + " where ALARM_MONTH="+(cal.get(Calendar.MONTH)+1)+" AND ALARM_DAY IN ("+cal.get(Calendar.DAY_OF_MONTH)+","+(cal.get(Calendar.DAY_OF_MONTH)+1)+")";
        String query = "select * from " + tableName + " where OCCASION = '"+Occasion+"' AND NAME = '"+Name+"' AND DAY="+Day+" AND MONTH="+Month;
        Cursor cursor = db.rawQuery(query, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    public Cursor settingData(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "select * from "+tablename2;
        Cursor cursor = db.rawQuery(query, null);
        return cursor;
    }

    public boolean configUpdate(String paramName, String paramValue){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(t2col2,paramValue);

        int result= db.update(tablename2, values, "SETTING_PARAM_NAME = ?\n", new String[]{paramName});
        // long result=db.insert(tableName,null,values);
        if(result<=0)
            return false;
        else
            return  true;
    }

    public Cursor getRingTonePath(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "select SETTING_PARAM_VALUE from "+tablename2+" where SETTING_PARAM_NAME='RingtonePath'";
        Cursor cursor = db.rawQuery(query, null);
        return cursor;
    }

    public Cursor getConfigParamValue(String paramName){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "select SETTING_PARAM_VALUE from "+tablename2+" where SETTING_PARAM_NAME='"+paramName+"'";
        Cursor cursor = db.rawQuery(query, null);
        return cursor;
    }
}
