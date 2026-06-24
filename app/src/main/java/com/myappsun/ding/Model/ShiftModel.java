package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-22.
 */

public class ShiftModel {
    long id;
    String title;
    Boolean has_overtime_in_holiday;
    public ShiftModel() {
    }

    public ShiftModel(long id, String title,Boolean has_overtime_in_holiday) {
        this.id = id;
        this.title = title;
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
    public Boolean getHas_overtime_in_holiday() {
        return has_overtime_in_holiday == null?false:has_overtime_in_holiday;
    }

    public void setHas_overtime_in_holiday(Boolean has_overtime_in_holiday) {
        this.has_overtime_in_holiday = has_overtime_in_holiday;
    }
}
