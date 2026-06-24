package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-08.
 */

public class EmplyeeModel {
    long id;
    String first_name;
    String last_name;
    String last_action;
    String last_action_type;
    String last_action_time;
    String status;
    String expected_time;
    String imageName;
    int imageRes;
    String profile_image;

    public EmplyeeModel() {
    }

    public EmplyeeModel(long id, String first_name, String last_name, String last_action,
                        String last_action_type, String last_action_time, String status, String expected_time,
                        String imageName, int imageRes,String telegram_photo_key) {
        this.id = id;
        this.first_name = first_name;
        this.last_name = last_name;
        this.last_action = last_action;
        this.last_action_type = last_action_type;
        this.last_action_time = last_action_time;
        this.status = status;
        this.expected_time = expected_time;
        this.imageName = imageName;
        this.imageRes = imageRes;
        this.profile_image = telegram_photo_key;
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

    public String getLast_action() {
        return last_action;
    }

    public void setLast_action(String last_action) {
        this.last_action = last_action;
    }

    public String getLast_action_type() {
        return last_action_type;
    }

    public void setLast_action_type(String last_action_type) {
        this.last_action_type = last_action_type;
    }

    public String getLast_action_time() {
        return last_action_time;
    }

    public void setLast_action_time(String last_action_time) {
        this.last_action_time = last_action_time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getExpected_time() {
        return expected_time;
    }

    public void setExpected_time(String expected_time) {
        this.expected_time = expected_time;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public int getImageRes() {
        return imageRes;
    }

    public void setImageRes(int imageRes) {
        this.imageRes = imageRes;
    }

    public String getTelegram_photo_key() {
        return profile_image;
    }

    public void setTelegram_photo_key(String telegram_photo_key) {
        this.profile_image = telegram_photo_key;
    }
}
