package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.DialogFragment;
import android.view.View;

/**
 * Created by Abhishek on 5/30/2016.
 */
public class DatePickerFragment extends DialogFragment {
    private int year, month, day;
    String method;
    DatePickerDialog.OnDateSetListener ondateSet;
    DatePickerDialog dlg;

    public void setCallBack(DatePickerDialog.OnDateSetListener ondate) {
        ondateSet = ondate;
    }

    @Override
    public void setArguments(Bundle args) {
        super.setArguments(args);
        year = args.getInt("year");
        month = args.getInt("month");
        day = args.getInt("day");
        method = args.getString("method");
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        //System.out.println("inside onCreateDialog "+savedInstanceState.toString());
        /*Calendar cal = Calendar.getInstance();
        year = cal.get(Calendar.YEAR);
        month = cal.get(Calendar.MONTH);
        day = cal.get(Calendar.DAY_OF_MONTH);*/
        if("birthDate".equalsIgnoreCase(method)) {
            //For angular view
            //dlg = new DatePickerDialog(getActivity(),ondateSet , year, month, day);

            //For digital view
            //This is deprecated in android 23
            //dlg = new DatePickerDialog(getActivity(), AlertDialog.THEME_HOLO_LIGHT,ondateSet , year, month, day);
            //This one dark theme. It is also deprecated in android 28
            //dlg = new DatePickerDialog(getActivity(), android.R.style.Theme_Holo_Panel,ondateSet , year, month, day);
            //This one is for light theme.
            try {
                dlg = new DatePickerDialog(getActivity(), android.R.style.Theme_Holo_Light_Panel, ondateSet, year, month, day);
            }catch (Exception e){
                dlg = new DatePickerDialog(getActivity(),ondateSet , year, month, day);
            }
            /*dlg = new DatePickerDialog(getActivity(),ondateSet , year, month, day){
                @Override
                protected void onCreate(Bundle savedInstanceState)
                {
                    super.onCreate(savedInstanceState);
                    int year = getContext().getResources()
                            .getIdentifier("android:id/year", null, null);
                    if(year != 0){
                        View yearPicker = findViewById(year);
                        if(yearPicker != null){
                            yearPicker.setVisibility(View.GONE);
                        }
                    }
                }
            };*/
            dlg.setTitle("Event Date");
        }
        else{
            if("alarmDate".equalsIgnoreCase(method)){
                //dlg = new DatePickerDialog(getActivity(),ondateSet , year, month, day){
                //dlg = new DatePickerDialog(getActivity(),AlertDialog.THEME_HOLO_LIGHT,ondateSet , year, month, day){
                dlg = new DatePickerDialog(getActivity(),android.R.style.Theme_Holo_Light_Panel,ondateSet , year, month, day){
                    @Override
                    protected void onCreate(Bundle savedInstanceState)
                    {
                        super.onCreate(savedInstanceState);
                        int year = getContext().getResources()
                                .getIdentifier("android:id/year", null, null);
                        if(year != 0){
                            View yearPicker = findViewById(year);
                            if(yearPicker != null){
                                yearPicker.setVisibility(View.GONE);
                            }
                        }
                    }
                };
                dlg.setTitle("Alarm Date");
            }
        }
        return dlg;
    }
}
