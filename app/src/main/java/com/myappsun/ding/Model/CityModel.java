package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-14.
 */

public class CityModel {
    int id;
    int state_id;
    String title;

    public CityModel() {
    }

    public CityModel(int id, int state_id, String title) {
        this.id = id;
        this.state_id = state_id;
        this.title = title;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getState_id() {
        return state_id;
    }

    public void setState_id(int state_id) {
        this.state_id = state_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
