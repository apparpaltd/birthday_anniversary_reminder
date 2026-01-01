package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import java.util.Objects;

/**
 * Created by Abhishek on 6/23/2016.
 */
public class UpcomingAndAllDto implements Comparable{
    String name,date,textUp,textDown,year,occasion,contactNo,smsData;
    int imageId,noOfDays,month;

    public void setMonth(int month) {
        this.month = month;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public void setOccasion(String occasion) {
        this.occasion = occasion;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public int getImageId() {
        return imageId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

    public void setTextUp(String textUp) {
        this.textUp = textUp;
    }

    public void setTextDown(String textDown) {
        this.textDown = textDown;
    }

    public String getTextUp() {
        return textUp;
    }

    public String getTextDown() {
        return textDown;
    }

    public UpcomingAndAllDto(String name,String date, int id) {
        this.name = name;
        this.imageId = id;
        this.date = date;
    }

    //for custom events
    public UpcomingAndAllDto(String name,String date, String occasion) {
        this.name = name;
        this.occasion = occasion;
        this.date = date;
    }


    public UpcomingAndAllDto(String name,String date, int id, String textUp,String textDown) {
        this.name = name;
        this.imageId = id;
        this.date = date;
        this.textUp = textUp;
        this.textDown = textDown;
    }

    //for custom events
    public UpcomingAndAllDto(String name,String date, String occasion, String textUp,String textDown) {
        this.name = name;
        this.occasion = occasion;
        this.date = date;
        this.textUp = textUp;
        this.textDown = textDown;
    }

    //for noOfDaysBugFix
    public UpcomingAndAllDto(String name,String date, String occasion, int noOfDays) {
        this.name = name;
        this.occasion = occasion;
        this.date = date;
        this.noOfDays=noOfDays;
    }

    //For options to call, SMS and WhatsApp
    public UpcomingAndAllDto(String name,String date, String occasion, int noOfDays, String contactNo, String smsData) {
        this.name = name;
        this.occasion = occasion;
        this.date = date;
        this.noOfDays=noOfDays;
        this.contactNo=contactNo;
        this.smsData=smsData;
    }

    @Override
    public int compareTo(Object o) {
        int i=0;
        if(this.noOfDays>((UpcomingAndAllDto)o).noOfDays){
            i=1;
        }else if(this.noOfDays<((UpcomingAndAllDto)o).noOfDays){
            i=-1;
        }else{
            i=0;
        }
        return i;
    }
}
