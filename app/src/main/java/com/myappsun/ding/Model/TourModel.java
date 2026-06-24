package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-04-10.
 */

public class TourModel {
    String name;
    boolean firstShow;

    public TourModel() {
    }

    public TourModel(String name, boolean firstShow) {
        this.name = name;
        this.firstShow = firstShow;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isFirstShow() {
        return firstShow;
    }

    public void setFirstShow(boolean firstShow) {
        this.firstShow = firstShow;
    }
}
