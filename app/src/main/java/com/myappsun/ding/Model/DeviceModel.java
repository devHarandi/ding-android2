package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-04-05.
 */

public class DeviceModel {
    String device_id;
    String major;
    String minor;
    String uuid;

    public DeviceModel() {
    }

    public DeviceModel(String name, String major, String minor, String uuid) {
        this.device_id = name;
        this.major = major;
        this.minor = minor;
        this.uuid = uuid;
    }

    public String getName() {
        return device_id;
    }

    public void setName(String name) {
        this.device_id = name;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getMinor() {
        return minor;
    }

    public void setMinor(String minor) {
        this.minor = minor;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
}
