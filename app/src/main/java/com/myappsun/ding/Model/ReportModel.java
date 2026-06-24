package com.myappsun.ding.Model;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportModel {
    String date;
    List<ReportTimeModel> attendances;
    String total_work;
    String status;
    boolean day_leave;
    boolean is_mission;

    public ReportModel() {
    }

    public ReportModel(String date, List<ReportTimeModel> timeList, String totalWorked,String status,
                       boolean day_leave,boolean is_mission) {
        this.date = date;
        this.attendances = timeList;
        this.total_work = totalWorked;
        this.status = status;
        this.day_leave = day_leave;
        this.is_mission = is_mission;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public List<ReportTimeModel> getTimeList() {
        return attendances;
    }

    public void setTimeList(List<ReportTimeModel> timeList) {
        this.attendances = timeList;
    }


    public String getTotalWorked() {
        return total_work;
    }

    public void setTotalWorked(String totalWorked) {
        this.total_work = totalWorked;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isDay_leave() {
        return day_leave;
    }

    public void setDay_leave(boolean day_leave) {
        this.day_leave = day_leave;
    }

    public boolean is_mission() {
        return is_mission;
    }

    public void setIs_mission(boolean is_mission) {
        this.is_mission = is_mission;
    }
}
