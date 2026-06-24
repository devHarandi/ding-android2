package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-11.
 */

public class LeaveModel {
    long id;
    String datetime;
    String status;
    long type_id;
    String type_title;
    String employee_first_name;
    String employee_last_name;
    String submitted_datetime;
    String employee_message;
    String description;

    public LeaveModel() {
    }

    public LeaveModel(long id, String date, String status,long type_id,
                      String type, String name,String lastName, String sendDate, String employeeDescript, String ownerDescript) {
        this.id = id;
        this.datetime = date;
        this.status = status;
        this.type_id = type_id;
        this.type_title = type;
        this.employee_first_name = name;
        this.employee_last_name = lastName;
        this.submitted_datetime = sendDate;
        this.employee_message = employeeDescript;
        this.description = ownerDescript;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getDate() {
        return datetime;
    }

    public void setDate(String date) {
        this.datetime = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getTypeId() {
        return type_id;
    }

    public void setTypeId(long type) {
        this.type_id = type;
    }

    public String getType() {
        return type_title;
    }

    public void setType(String type) {
        this.type_title = type;
    }

    public String getName() {
        return employee_first_name;
    }

    public void setName(String name) {
        this.employee_first_name = name;
    }

    public String getLastName() {
        return employee_last_name;
    }

    public void setLastName(String lastname) {
        this.employee_last_name = lastname;
    }

    public String getSendDate() {
        return submitted_datetime;
    }

    public void setSendDate(String sendDate) {
        this.submitted_datetime = sendDate;
    }

    public String getEmployeeDescript() {
        return employee_message;
    }

    public void setEmployeeDescript(String employeeDescript) {
        this.employee_message = employeeDescript;
    }

    public String getOwnerDescript() {
        return description;
    }

    public void setOwnerDescript(String ownerDescript) {
        this.description = ownerDescript;
    }
}
