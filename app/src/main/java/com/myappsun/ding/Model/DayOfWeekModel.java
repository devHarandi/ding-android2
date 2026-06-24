package com.myappsun.ding.Model;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-01.
 */

public class DayOfWeekModel {
    int day;
    boolean is_holiday;

    List<SubShiftModel> sub_shifts;

    public DayOfWeekModel() {
    }

    public DayOfWeekModel(int day, boolean is_holiday, List<SubShiftModel> sub_shifts) {
        this.day = day;
        this.is_holiday = is_holiday;
        this.sub_shifts = sub_shifts;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public boolean is_holiday() {
        return is_holiday;
    }

    public void setIs_holiday(boolean is_holiday) {
        this.is_holiday = is_holiday;
    }

    public List<SubShiftModel> getSub_shifts() {
        return sub_shifts;
    }

    public void setSub_shifts(List<SubShiftModel> sub_shifts) {
        this.sub_shifts = sub_shifts;
    }


}
