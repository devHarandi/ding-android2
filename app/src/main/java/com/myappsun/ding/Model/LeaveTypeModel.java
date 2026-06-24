package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-12.
 */

public class LeaveTypeModel {
    long id;
    String title;

    public LeaveTypeModel() {
    }

    public LeaveTypeModel(long id, String title) {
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
}
