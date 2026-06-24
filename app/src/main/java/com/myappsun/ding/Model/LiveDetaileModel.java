package com.myappsun.ding.Model;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-16.
 */

public class LiveDetaileModel {
    String first_name;
    String last_name;
    List<SubShiftModel> sub_shifts;
    List<ReportTimeModel> attendances;

    public LiveDetaileModel() {
    }

    public LiveDetaileModel(String first_name, String last_name, List<SubShiftModel> sub_shifts, List<ReportTimeModel> attendances) {
        this.first_name = first_name;
        this.last_name = last_name;
        this.sub_shifts = sub_shifts;
        this.attendances = attendances;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public List<SubShiftModel> getSub_shifts() {
        return sub_shifts;
    }

    public void setSub_shifts(List<SubShiftModel> sub_shifts) {
        this.sub_shifts = sub_shifts;
    }

    public List<ReportTimeModel> getAttendances() {
        return attendances;
    }

    public void setAttendances(List<ReportTimeModel> attendances) {
        this.attendances = attendances;
    }
}
