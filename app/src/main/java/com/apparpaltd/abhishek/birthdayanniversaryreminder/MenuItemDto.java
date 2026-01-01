package com.apparpaltd.abhishek.birthdayanniversaryreminder;

/**
 * Created by Abhishek on 6/29/2016.
 */
public class MenuItemDto {

    private int icon;
    private String title;

    public void setIcon(int icon) {
        this.icon = icon;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getIcon() {
        return icon;
    }

    public String getTitle() {
        return title;
    }

    public MenuItemDto(int icon, String title){
        this.icon = icon;
        this.title = title;

    }
}
