package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-25.
 */

public class OfficialHolidayModel {
    long id;
    String title;
    String date;
    boolean is_holiday;

    public OfficialHolidayModel() {
    }

    public OfficialHolidayModel(long id, String title, String date, boolean is_holiday) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.is_holiday = is_holiday;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean is_holiday() {
        return is_holiday;
    }

    public void setIs_holiday(boolean is_holiday) {
        this.is_holiday = is_holiday;
    }
}
