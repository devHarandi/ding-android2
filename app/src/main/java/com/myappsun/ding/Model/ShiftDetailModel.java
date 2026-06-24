package com.myappsun.ding.Model;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-01.
 */

public class ShiftDetailModel {
    String title;
    int nodeId;
    List<DayOfWeekModel> work_of_days;
    List<Integer> holiday_exceptions;
    List<InternalHolidayModel> shift_holidays;

    public ShiftDetailModel() {
    }

    public ShiftDetailModel(String title, int nodeId, List<DayOfWeekModel> work_of_days, List<Integer> holiday_exceptions,
                            List<InternalHolidayModel> shift_holidays) {
        this.title = title;
        this.nodeId = nodeId;
        this.work_of_days = work_of_days;
        this.holiday_exceptions = holiday_exceptions;
        this.shift_holidays = shift_holidays;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public List<DayOfWeekModel> getWork_of_days() {
        return work_of_days;
    }

    public void setWork_of_days(List<DayOfWeekModel> work_of_days) {
        this.work_of_days = work_of_days;
    }

    public List<Integer> getHoliday_exceptions() {
        return holiday_exceptions;
    }

    public void setHoliday_exceptions(List<Integer> holiday_exceptions) {
        this.holiday_exceptions = holiday_exceptions;
    }

    public List<InternalHolidayModel> getShift_holidays() {
        return shift_holidays;
    }

    public void setShift_holidays(List<InternalHolidayModel> shift_holidays) {
        this.shift_holidays = shift_holidays;
    }
}
