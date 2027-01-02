package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.Application;
import com.google.android.gms.ads.MobileAds;

public class ReminderApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        MobileAds.initialize(this);
        ThemeManager.applyTheme(this);
    }
}
