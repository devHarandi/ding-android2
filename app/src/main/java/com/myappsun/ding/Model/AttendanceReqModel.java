package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 7/23/2017.
 */

public class AttendanceReqModel {
    long id;
    String action;
    String type;
    boolean is_finished;
    String employee_first_name;
    String employee_last_name;
    String requested_datetime;
    String submitted_datetime;
    String employee_description;
    String owner_description;
    long employee_id;

    public long getEmployee_id() {
        return employee_id;
    }

    public void setEmployee_id(long employee_id) {
        this.employee_id = employee_id;
    }

    public AttendanceReqModel() {
    }

    public AttendanceReqModel(long id, String action, String type, boolean is_finished, String employee_first_name,
                              String employee_last_name, String requested_datetime, String submitted_datetime,
                              String employee_description, String owner_description,long employee_id) {
        this.id = id;
        this.action = action;
        this.type = type;
        this.is_finished = is_finished;
        this.employee_first_name = employee_first_name;
        this.employee_last_name = employee_last_name;
        this.requested_datetime = requested_datetime;
        this.submitted_datetime = submitted_datetime;
        this.employee_description = employee_description;
        this.owner_description = owner_description;
        this.employee_id = employee_id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean is_finished() {
        return is_finished;
    }

    public void setIs_finished(boolean is_finished) {
        this.is_finished = is_finished;
    }

    public String getEmployee_first_name() {
        return employee_first_name;
    }

    public void setEmployee_first_name(String employee_first_name) {
        this.employee_first_name = employee_first_name;
    }

    public String getEmployee_last_name() {
        return employee_last_name;
    }

    public void setEmployee_last_name(String employee_last_name) {
        this.employee_last_name = employee_last_name;
    }

    public String getRequested_datetime() {
        return requested_datetime;
    }

    public void setRequested_datetime(String requested_datetime) {
        this.requested_datetime = requested_datetime;
    }

    public String getSubmitted_datetime() {
        return submitted_datetime;
    }

    public void setSubmitted_datetime(String submitted_datetime) {
        this.submitted_datetime = submitted_datetime;
    }

    public String getEmployee_description() {
        return employee_description;
    }

    public void setEmployee_description(String employee_description) {
        this.employee_description = employee_description;
    }

    public String getOwner_description() {
        return owner_description;
    }

    public void setOwner_description(String owner_description) {
        this.owner_description = owner_description;
    }
}
