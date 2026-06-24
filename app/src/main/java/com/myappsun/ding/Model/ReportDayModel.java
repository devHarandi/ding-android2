package com.myappsun.ding.Model;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportDayModel {
    String date;
    List<ReportTimeModel> attendance;
    String shift_time;
    String work_time;
    String delay_time;
    String rush_time;
    String absent_time;
    String over_time;
    String mission_time;
    String leave_time;
    boolean leave;
    boolean mission;

    public ReportDayModel() {
    }

    public ReportDayModel( String date, List<ReportTimeModel> timeList, String totalShift, String totalWorked, String totalDelay,
                       String totalExit, String totalAbsende, String totalOver, String totalMission, String totalHourVac,boolean leave,
                           boolean mission) {

        this.date = date;
        this.attendance = timeList;
        this.shift_time = totalShift;
        this.work_time = totalWorked;
        this.delay_time = totalDelay;
        this.rush_time = totalExit;
        this.absent_time = totalAbsende;
        this.over_time = totalOver;
        this.mission_time = totalMission;
        this.leave_time = totalHourVac;
        this.leave = leave;
        this.mission = mission;
    }


    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public List<ReportTimeModel> getTimeList() {
        return attendance;
    }

    public void setTimeList(List<ReportTimeModel> timeList) {
        this.attendance = timeList;
    }


    public String getTotalShift() {
        return shift_time;
    }

    public void setTotalShift(String totalShift) {
        this.shift_time = totalShift;
    }

    public String getTotalWorked() {
        return work_time;
    }

    public void setTotalWorked(String totalWorked) {
        this.work_time = totalWorked;
    }

    public String getTotalDelay() {
        return delay_time;
    }

    public void setTotalDelay(String totalDelay) {
        this.delay_time = totalDelay;
    }

    public String getTotalExit() {
        return rush_time;
    }

    public void setTotalExit(String totalExit) {
        this.rush_time = totalExit;
    }

    public String getTotalAbsende() {
        return absent_time;
    }

    public void setTotalAbsende(String totalAbsende) {
        this.absent_time = totalAbsende;
    }

    public String getTotalOver() {
        return over_time;
    }

    public void setTotalOver(String totalOver) {
        this.over_time = totalOver;
    }

    public String getTotalMission() {
        return mission_time;
    }

    public void setTotalMission(String totalMission) {
        this.mission_time = totalMission;
    }

    public String getTotalHourVac() {
        return leave_time;
    }

    public void setTotalHourVac(String totalHourVac) {
        this.leave_time = totalHourVac;
    }

    public boolean isLeave() {
        return leave;
    }

    public void setLeave(boolean leave) {
        this.leave = leave;
    }

    public boolean isMission() {
        return mission;
    }

    public void setMission(boolean mission) {
        this.mission = mission;
    }
}
