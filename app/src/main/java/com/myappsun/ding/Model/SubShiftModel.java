package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-25.
 */

public class SubShiftModel {
    long id;
    String start_time;
    String end_time;
    String premitted_start;
    boolean has_overtime;
    String start_over_time;
    String premitted_end;
    boolean end_overtime_after_end;
    boolean is_advanced;
    Boolean has_start_overtime;
    Boolean coverable_delay;

    public SubShiftModel() {
    }

    public SubShiftModel(long id, String startTime, String endTime, String startDelayTime,
                         boolean hasEzafe,  String startEzafeTime, String forjeTime,boolean endOver,
                         boolean is_advances, boolean has_start_overtime,boolean coverable_delay) {
        this.id = id;
        this.start_time = startTime;
        this.end_time = endTime;
        this.premitted_start = startDelayTime;
        this.has_overtime = hasEzafe;
        this.start_over_time = startEzafeTime;
        this.premitted_end = forjeTime;
        this.end_overtime_after_end = endOver;
        this.is_advanced = is_advances;
        this.has_start_overtime = has_start_overtime;
        this.coverable_delay = coverable_delay;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getStartTime() {
        return start_time;
    }

    public void setStartTime(String startTime) {
        this.start_time = startTime;
    }

    public String getEndTime() {
        return end_time;
    }

    public void setEndTime(String endTime) {
        this.end_time = endTime;
    }

    public String getStartDelayTime() {
        return premitted_start;
    }

    public void setStartDelayTime(String startDelayTime) {
        this.premitted_start = startDelayTime;
    }

    public boolean isHasEzafe() {
        return has_overtime;
    }

    public void setHasEzafe(boolean hasEzafe) {
        this.has_overtime = hasEzafe;
    }

    public String getStartEzafeTime() {
        return start_over_time;
    }

    public void setStartEzafeTime(String startEzafeTime) {
        this.start_over_time = startEzafeTime;
    }

    public String getForjeTime() {
        return premitted_end;
    }

    public void setForjeTime(String forjeTime) {
        this.premitted_end = forjeTime;
    }

    public boolean isEnd_overtime_aferend() {
        return end_overtime_after_end;
    }

    public void setEnd_overtime_afterend(boolean end_over_time) {
        this.end_overtime_after_end = end_over_time;
    }

    public boolean is_advances() {
        return is_advanced;
    }

    public void setIs_advances(boolean is_advances) {
        this.is_advanced = is_advances;
    }

    public boolean isHas_start_overtime() {
        return has_start_overtime == null?false:has_start_overtime;
    }

    public void setHas_start_overtime(boolean has_start_overtime) {
        this.has_start_overtime = has_start_overtime;
    }

    public boolean isCoverable_delay() {
        return coverable_delay == null?false:coverable_delay;
    }

    public void setCoverable_delay(boolean coverable_delay) {
        this.coverable_delay = coverable_delay;
    }
}
