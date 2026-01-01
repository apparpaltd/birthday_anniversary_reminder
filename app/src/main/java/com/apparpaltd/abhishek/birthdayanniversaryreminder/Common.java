package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by Abhishek on 2/12/2016.
 */
public class Common {

    //For production
    public static String URL="http://35.239.194.152:8080/ScoolStar/";
    public static String interstitialAddUnit="ca-app-pub-6638824679860636/8229269267";

    //For TestServer
    //public static String URL="http://192.168.1.101:8080/ScoolStar/";
    //public static String interstitialAddUnit="ca-app-pub-3940256099942544/1033173712";

    public static String getMonth(int month1){
        String month = null;
        switch (month1){
            case 1 :
                month = "Jan";
                break;
            case 2 :
                month = "Feb";
                break;
            case 3 :
                month = "Mar";
                break;
            case 4 :
                month = "Apr";
                break;
            case 5 :
                month = "May";
                break;
            case 6 :
                month = "Jun";
                break;
            case 7 :
                month = "Jul";
                break;
            case 8 :
                month = "Aug";
                break;
            case 9 :
                month = "Sep";
                break;
            case 10 :
                month = "Oct";
                break;
            case 11 :
                month = "Nov";
                break;
            case 12 :
                month = "Dec";
                break;
            default:
                month = "0";
                break;
        }
        return month;
    }


    public static String getMonthFullName(int month1){
        String month = null;
        switch (month1){
            case 1 :
                month = "January";
                break;
            case 2 :
                month = "February";
                break;
            case 3 :
                month = "March";
                break;
            case 4 :
                month = "April";
                break;
            case 5 :
                month = "May";
                break;
            case 6 :
                month = "June";
                break;
            case 7 :
                month = "July";
                break;
            case 8 :
                month = "August";
                break;
            case 9 :
                month = "September";
                break;
            case 10 :
                month = "October";
                break;
            case 11 :
                month = "November";
                break;
            case 12 :
                month = "December";
                break;
            default:
                month = "0";
                break;
        }
        return month;
    }

    public int getMonthInInt(String month1){
        int month;
        switch (month1){
            case "Jan" :
                month = 1;
                break;
            case "Feb" :
                month = 2;
                break;
            case "Mar" :
                month = 3;
                break;
            case "Apr" :
                month = 4;
                break;
            case "May" :
                month = 5;
                break;
            case "Jun" :
                month = 6;
                break;
            case "Jul" :
                month = 7;
                break;
            case "Aug" :
                month = 8;
                break;
            case "Sep" :
                month = 9;
                break;
            case "Oct" :
                month = 10;
                break;
            case "Nov" :
                month = 11;
                break;
            case "Dec" :
                month = 12;
                break;
            default:
                month = 0;
                break;
        }
        return month;
    }

    public int noOfDays(int day, int month){
        int noOfDays;

        Calendar calendar = Calendar.getInstance();
        if(month==(calendar.get(Calendar.MONTH)+1)){
            noOfDays=(day-calendar.get(Calendar.DAY_OF_MONTH));
        }else {
            int remainingDays = 0;
            if(month==1 || month==2 || month==4 || month==6 || month==8 || month==9 || month==11){
                remainingDays=31-calendar.get(Calendar.DAY_OF_MONTH);
            }else{
                if(month==5 || month==7 || month==10 || month==12){
                    remainingDays=30-calendar.get(Calendar.DAY_OF_MONTH);
                }else{
                    if(month==3){
                        if(0==calendar.get(Calendar.YEAR)%4){
                            remainingDays=29-calendar.get(Calendar.DAY_OF_MONTH);
                        }else {
                            remainingDays=28-calendar.get(Calendar.DAY_OF_MONTH);
                        }
                    }
                }
            }
            noOfDays=remainingDays+day;
        }
        return noOfDays;
    }

    //For calculating no days till next birthday or anniversary
    private GregorianCalendar today;

    private GregorianCalendar dayOnly(GregorianCalendar date)
    {
        date.set(Calendar.HOUR, 0);
        date.set(Calendar.MINUTE, 0);
        date.set(Calendar.SECOND, 0);
        date.set(Calendar.MILLISECOND, 0);
        return date;
    }

    private GregorianCalendar birthday(int day, int month)
    {
        GregorianCalendar birthday;
        //String bDate[] = dob.split(delimeter,3);
        birthday = new GregorianCalendar(new GregorianCalendar().get(Calendar.YEAR),
                month, day);
        return dayOnly(birthday);
    }

    int calculateDays(int day, int month)
    {
        GregorianCalendar today = dayOnly(new GregorianCalendar());
        //today.add(Calendar.MONTH,1);
        //System.out.println("Month : "+today.get(Calendar.MONTH)+" | day : "+today.get(Calendar.DAY_OF_MONTH)+" Year : "+today.get(Calendar.YEAR));
        long todayMs = today.getTimeInMillis();

        GregorianCalendar nextBirthday = birthday(day, month-1);
        //System.out.println("nextBirthday Month : "+nextBirthday.get(Calendar.MONTH)+" | day : "+nextBirthday.get(Calendar.DAY_OF_MONTH)+" Year : "+nextBirthday.get(Calendar.YEAR));

        if (nextBirthday.getTimeInMillis() < todayMs)
            nextBirthday.add(Calendar.YEAR, 1);
        // NOW you can do the conversion
        return (int) ((nextBirthday.getTimeInMillis() - todayMs) / 86400000L);
    }

    //Convert 24 hour format to 12 hour format
    public static String convertTime(String _24HourTime){
        try {
            //String _24HourTime = "22:15";
            SimpleDateFormat _24HourSDF = new SimpleDateFormat("HH:mm");
            SimpleDateFormat _12HourSDF = new SimpleDateFormat("hh:mm a");
            Date _24HourDt = _24HourSDF.parse(_24HourTime);
            //System.out.println(_24HourDt);
            return _12HourSDF.format(_24HourDt);
        } catch (Exception e) {
            return _24HourTime;
        }
    }

    //For Online parts

    private static Pattern pattern;
    private static Matcher matcher;
    //Email Pattern
    private static final String EMAIL_PATTERN =
            //"^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$";
            "^[_A-Za-z0-9-+]+(\\.[_A-Za-z0-9-]+)*@"
                    + "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";

    /**
     * Validate Email with regular expression
     *
     * @param email
     * @return true for Valid Email and false for Invalid Email
     */
    public static boolean validate(String email) {
        pattern = Pattern.compile(EMAIL_PATTERN);
        matcher = pattern.matcher(email);
        return matcher.matches();

    }
    /**
     * Checks for Null String object
     *
     * @param txt
     * @return true for not null and false for null String object
     */
    public static boolean isNotNull(String txt){
        return txt!=null && txt.trim().length()>0 ? true: false;
    }

    public static boolean checkNetworkConnection(Context context){
        boolean connectivityStatus=false;
        if(isNetworkAvailable(context)){
            if(isInternetWorking()){
                connectivityStatus=true;
            }
            else {
                connectivityStatus=false;
            }
        }
        else {
            connectivityStatus=false;
        }
        return connectivityStatus;
    }

    // Check if network is available
    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = cm.getActiveNetworkInfo();
        return networkInfo != null && networkInfo.isConnected();
    }

    // ping the google server to check if internet is really working or not
    public static boolean isInternetWorking() {
        boolean success = false;
        HttpURLConnection connection = null;
        try {
            URL url = new URL("https://google.com");
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(5000); // 5000 for 20 sec
            connection.connect();
            success = connection.getResponseCode() == 200;
        } catch (IOException e) {
            e.printStackTrace();
        }finally {
            if(null!=connection){
                connection.disconnect();
            }
        }
        return success;
    }
}
