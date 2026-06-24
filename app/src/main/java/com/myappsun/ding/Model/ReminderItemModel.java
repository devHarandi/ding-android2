package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 7/26/2017.
 */

public class ReminderItemModel {
    String date;
    String type;

    public ReminderItemModel() {
    }

    public ReminderItemModel(String date, String type) {
        this.date = date;
        this.type = type;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }


}
