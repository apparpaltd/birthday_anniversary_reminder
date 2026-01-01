package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.DialogFragment;

/**
 * Created by Abhishek on 6/2/2016.
 */
public class TimePickerFragment extends DialogFragment {

    TimePickerDialog.OnTimeSetListener onTimeSet;

    public void setCallBack(TimePickerDialog.OnTimeSetListener ondTime) {
        onTimeSet = ondTime;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        return new TimePickerDialog(getActivity(),onTimeSet,0,0,false);
    }
}
