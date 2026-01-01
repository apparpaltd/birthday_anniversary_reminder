package com.apparpaltd.abhishek.birthdayanniversaryreminder;

/**
 * Created by Abhishek on 2/24/2016.
 */
public class BirthDto {
    private String occasion,name,birthDate,alarmFlag,alarmTime,activity,contactNo,smsFlag,smsData;
    private int alarmDay,alarmMonth;

    public String getActivity() {
        return activity;
    }

    public void setActivity(String activity) {
        this.activity = activity;
    }

    public String getOccasion() {
        return occasion;
    }

    public String getName() {
        return name;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getAlarmFlag() {
        return alarmFlag;
    }

    public String getAlarmTime() {
        return alarmTime;
    }

    public int getAlarmDay() {
        return alarmDay;
    }

    public int getAlarmMonth() {
        return alarmMonth;
    }

    public void setOccasion(String occasion) {

        this.occasion = occasion;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public void setAlarmFlag(String alarmFlag) {
        this.alarmFlag = alarmFlag;
    }

    public void setAlarmTime(String alarmTime) {
        this.alarmTime = alarmTime;
    }

    public void setAlarmDay(int alarmDay) {
        this.alarmDay = alarmDay;
    }

    public void setAlarmMonth(int alarmMonth) {
        this.alarmMonth = alarmMonth;
    }

    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    public void setSmsFlag(String smsFlag) {
        this.smsFlag = smsFlag;
    }

    public void setSmsData(String smsData) {
        this.smsData = smsData;
    }

    public String getContactNo() {
        return contactNo;
    }

    public String getSmsFlag() {
        return smsFlag;
    }

    public String getSmsData() {
        return smsData;
    }
}
