package com.myappsun.ding.Model;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-27.
 */

public class EmployeeShiftModel {
    String title;
    List<DayOfWeekModel> shifts;

    public EmployeeShiftModel() {
    }

    public EmployeeShiftModel(String title, List<DayOfWeekModel> shifts) {
        this.title = title;
        this.shifts = shifts;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<DayOfWeekModel> getShifts() {
        return shifts;
    }

    public void setShifts(List<DayOfWeekModel> shifts) {
        this.shifts = shifts;
    }
}
