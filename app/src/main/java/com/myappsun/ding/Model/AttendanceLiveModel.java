package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-17.
 */

public class AttendanceLiveModel {
    String date;
    String time;
    String weather;
    String temperature;
    String city;
    String last_action;
    String last_action_type;
    String last_action_time;
    boolean has_shift;

    public AttendanceLiveModel() {
    }

    public AttendanceLiveModel(String date, String time, String weather, String temperature, String city,
                               String last_action, String last_action_type, String last_action_time,boolean has_shift) {
        this.date = date;
        this.time = time;
        this.weather = weather;
        this.temperature = temperature;
        this.city = city;
        this.last_action = last_action;
        this.last_action_type = last_action_type;
        this.last_action_time = last_action_time;
        this.has_shift = has_shift;
    }


    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getWeather() {
        return weather;
    }

    public void setWeather(String weather) {
        this.weather = weather;
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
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

    public boolean isHas_shift() {
        return has_shift;
    }

    public void setHas_shift(boolean has_shift) {
        this.has_shift = has_shift;
    }
}
