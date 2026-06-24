package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-01.
 */

public class EmployeListModel {

    long id;
    String first_name;
    String last_name;
    String profile_image;
    String status;
    boolean is_deleted;

    public EmployeListModel() {
    }

    public EmployeListModel(long id, String first_name, String last_name,String telegram_photo_key,
                            String status,boolean is_deleted) {
        this.id = id;
        this.first_name = first_name;
        this.last_name = last_name;
        this.profile_image = telegram_photo_key;
        this.is_deleted = is_deleted;
        this.status = status;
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

    public String getTelegram_photo_key() {
        return profile_image;
    }

    public void setTelegram_photo_key(String telegram_photo_key) {
        this.profile_image = telegram_photo_key;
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
}
