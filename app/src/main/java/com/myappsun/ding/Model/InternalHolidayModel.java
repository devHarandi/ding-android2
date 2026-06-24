package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-01.
 */

public class InternalHolidayModel {
    int id;
    String title;
    String date;
    boolean deleted;
    String persianYear;

    public InternalHolidayModel() {
    }

    public InternalHolidayModel(int id, String title, String date,boolean deleted,String persianYear) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.deleted = deleted;
        this.persianYear = persianYear;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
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

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public String getPersianYear() {
        return persianYear;
    }

    public void setPersianYear(String persianYear) {
        this.persianYear = persianYear;
    }
}
