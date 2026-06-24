package com.myappsun.ding.Model;

public class MachineModel {
    Long id;
    String device_id;
    String major;
    String minor;
    String uuid;
    String password;
    String bssid;
    String ssid;

    public MachineModel() {
    }

    public MachineModel(Long id, String device_id, String major, String minor, String uuid, String password,
                        String bssid, String ssid) {
        this.id = id;
        this.device_id = device_id;
        this.major = major;
        this.minor = minor;
        this.uuid = uuid;
        this.password = password;
        this.bssid = bssid;
        this.ssid = ssid;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDevice_id() {
        return device_id;
    }

    public void setDevice_id(String device_id) {
        this.device_id = device_id;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getBssid() {
        return bssid;
    }

    public void setBssid(String bssid) {
        this.bssid = bssid;
    }

    public String getSsid() {
        return ssid;
    }

    public void setSsid(String ssid) {
        this.ssid = ssid;
    }
}
