package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-06.
 */

public class EmployeeAddModel {
    long id;
    String first_name;
    String last_name;
    String cellphone;
    long shift_id;
    boolean is_physical_required;
    boolean can_view_node_report;
    String invitation_date_time;
    String acception_date_time;
    String activation_date_time;
    String shift_title;
    String gender;
    String status;
    boolean is_deleted;
    Boolean is_selfie_required;

    public EmployeeAddModel() {
    }

    public EmployeeAddModel(long id, String first_name, String last_name, String cellphone, long shift_id,
                            boolean is_physical_required, String invitation_date_time, String acception_date_time,
                            String activation_date_time, String shiftTitle,String gender,boolean can_view_node_report,
                            String status,boolean is_deleted,Boolean is_selfie_required) {
        this.id = id;
        this.first_name = first_name;
        this.last_name = last_name;
        this.cellphone = cellphone;
        this.shift_id = shift_id;
        this.is_physical_required = is_physical_required;
        this.invitation_date_time = invitation_date_time;
        this.acception_date_time = acception_date_time;
        this.activation_date_time = activation_date_time;
        this.shift_title = shiftTitle;
        this.gender = gender;
        this.can_view_node_report = can_view_node_report;
        this.is_deleted = is_deleted;
        this.status = status;
        this.is_selfie_required = is_selfie_required;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public String getCellphone() {
        return cellphone;
    }

    public void setCellphone(String cellphone) {
        this.cellphone = cellphone;
    }

    public long getShift_id() {
        return shift_id;
    }

    public void setShift_id(long shift_id) {
        this.shift_id = shift_id;
    }

    public boolean is_physical_required() {
        return is_physical_required;
    }

    public void setIs_physical_required(boolean is_physical_required) {
        this.is_physical_required = is_physical_required;
    }

    public String getInvitation_date_time() {
        return invitation_date_time;
    }

    public void setInvitation_date_time(String invitation_date_time) {
        this.invitation_date_time = invitation_date_time;
    }

    public String getAcception_date_time() {
        return acception_date_time;
    }

    public void setAcception_date_time(String acception_date_time) {
        this.acception_date_time = acception_date_time;
    }

    public String getActivation_date_time() {
        return activation_date_time;
    }

    public void setActivation_date_time(String activation_date_time) {
        this.activation_date_time = activation_date_time;
    }

    public String getShiftTitle() {
        return shift_title;
    }

    public void setShiftTitle(String shiftTitle) {
        this.shift_title = shiftTitle;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public boolean isCan_view_node_report() {
        return can_view_node_report;
    }

    public void setCan_view_node_report(boolean can_view_node_report) {
        this.can_view_node_report = can_view_node_report;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean is_deleted() {
        return is_deleted;
    }

    public void setIs_deleted(boolean is_deleted) {
        this.is_deleted = is_deleted;
    }

    public boolean isIs_selfie_required() {
        return is_selfie_required == null?false:is_selfie_required;
    }

    public void setIs_selfie_required(boolean is_selfie_required) {
        this.is_selfie_required = is_selfie_required;
    }
}
