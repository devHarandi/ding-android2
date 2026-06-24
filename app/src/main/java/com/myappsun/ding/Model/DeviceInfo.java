package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-05-10.
 */

public class DeviceInfo {
    String imsi;
    String brand;
    String model;
    String os;
    String os_version;
    String client_version;
    String imei;

    public DeviceInfo() {
    }

    public DeviceInfo(String imsi, String brand, String model, String os, String os_version, String client_version, String imei) {
        this.imsi = imsi;
        this.brand = brand;
        this.model = model;
        this.os = os;
        this.os_version = os_version;
        this.client_version = client_version;
        this.imei = imei;
    }

    public String getImsi() {
        return imsi;
    }

    public void setImsi(String imsi) {
        this.imsi = imsi;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public String getOs_version() {
        return os_version;
    }

    public void setOs_version(String os_version) {
        this.os_version = os_version;
    }

    public String getClient_version() {
        return client_version;
    }

    public void setClient_version(String client_version) {
        this.client_version = client_version;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }
}
