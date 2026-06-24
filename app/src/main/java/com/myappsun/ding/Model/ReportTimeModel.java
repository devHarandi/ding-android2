package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportTimeModel {
    long id;
    String in_time;
    String out_time;
    String in_type;
    String out_type;

    public ReportTimeModel() {
    }

    public ReportTimeModel(long id ,String enterTime, String exitTime, String enterTypr, String exitType) {
        this.in_time = enterTime;
        this.out_time = exitTime;
        this.in_type = enterTypr;
        this.out_type = exitType;
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getEnterTime() {
        return in_time;
    }

    public void setEnterTime(String enterTime) {
        this.in_time = enterTime;
    }

    public String getExitTime() {
        return out_time;
    }

    public void setExitTime(String exitTime) {
        this.out_time = exitTime;
    }

    public String getEnterTypr() {
        return in_type;
    }

    public void setEnterTypr(String enterTypr) {
        this.in_type = enterTypr;
    }

    public String getExitType() {
        return out_type;
    }

    public void setExitType(String exitType) {
        this.out_type = exitType;
    }
}
