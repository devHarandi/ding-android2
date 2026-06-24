package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-15.
 */

public class AntennasModel {
    String password;
    String bssid;
    String ssid;

    public AntennasModel() {
    }

    public AntennasModel(String password, String bssid, String ssid) {
        this.password = password;
        this.bssid = bssid;
        this.ssid = ssid;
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
