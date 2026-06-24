package com.myappsun.ding.Model;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-13.
 */

public class UserNode {
    int id;
    String title;
    String type;
    String first_name;
    String last_name;
    String internal_code;
    String verification_code;
    boolean can_view_node_report;
    boolean can_attendance;
    String expire_date;
    String remain_days;
    String business_title;
    String mode;
    ReminderModel reminder;
    List<MachineModel> machines;
    Boolean is_selfie_required;
    Boolean can_location_attendance;
    String profile_image;

    public UserNode() {
    }

    public UserNode(int id, String title, String type, String first_name, String last_name, String internal_code,
                    boolean can_view_node_report,boolean can_attendance,String verification_code,
                    String expire_date,String remain_days,String business_title,
                    String mode,ReminderModel reminder,List<MachineModel> machines,
                    Boolean is_selfie_required,Boolean can_location_attendance,String profile_image) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.first_name = first_name;
        this.last_name = last_name;
        this.internal_code = internal_code;
        this.can_view_node_report = can_view_node_report;
        this.can_attendance = can_attendance;
        this.verification_code = verification_code;
        this.expire_date = expire_date;
        this.remain_days = remain_days;
        this.business_title = business_title;
        this.mode = mode;
        this.reminder = reminder;
        this.machines = machines;
        this.is_selfie_required = is_selfie_required;
        this.can_location_attendance = can_location_attendance;
        this.profile_image = profile_image;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getInternal_code() {
        return internal_code;
    }

    public void setInternal_code(String internal_code) {
        this.internal_code = internal_code;
    }
    public boolean isCan_view_node_report() {
        return can_view_node_report;
    }

    public void setCan_view_node_report(boolean can_view_node_report) {
        this.can_view_node_report = can_view_node_report;
    }

    public boolean isCan_attendance() {
        return can_attendance;
    }

    public void setCan_attendance(boolean can_attendance) {
        this.can_attendance = can_attendance;
    }

    public String getVerification_code() {
        return verification_code;
    }

    public void setVerification_code(String verification_code) {
        this.verification_code = verification_code;
    }



    public String getExpire_date() {
        return expire_date;
    }

    public void setExpire_date(String expire_date) {
        this.expire_date = expire_date;
    }

    public String getRemain_days() {
        return remain_days;
    }

    public void setRemain_days(String remain_days) {
        this.remain_days = remain_days;
    }

    public String getBusiness_title() {
        return business_title;
    }

    public void setBusiness_title(String business_title) {
        this.business_title = business_title;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public ReminderModel getReminder() {
        return reminder;
    }

    public void setReminder(ReminderModel reminder) {
        this.reminder = reminder;
    }

    public List<MachineModel> getMachines() {
        return machines;
    }

    public void setMachines(List<MachineModel> machines) {
        this.machines = machines;
    }

    public Boolean getIs_selfie_required() {
        return is_selfie_required;
    }

    public void setIs_selfie_required(Boolean is_selfie_required) {
        this.is_selfie_required = is_selfie_required;
    }

    public Boolean getCan_location_attendance() {
        return can_location_attendance;
    }

    public void setCan_location_attendance(Boolean can_location_attendance) {
        this.can_location_attendance = can_location_attendance;
    }

    public String getProfile_image() {
        return profile_image;
    }

    public void setProfile_image(String profile_image) {
        this.profile_image = profile_image;
    }
}
