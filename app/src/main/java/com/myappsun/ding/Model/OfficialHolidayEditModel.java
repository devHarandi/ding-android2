package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-05.
 */

public class OfficialHolidayEditModel {
    long id;
    boolean is_holiday;

    public OfficialHolidayEditModel() {
    }

    public OfficialHolidayEditModel(long id, boolean status) {
        this.id = id;
        this.is_holiday = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean isStatus() {
        return is_holiday;
    }

    public void setStatus(boolean status) {
        this.is_holiday = status;
    }
}
