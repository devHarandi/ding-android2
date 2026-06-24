package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-07.
 */

public class EmployeeAtendanceModel {
    String datetime;
    String action;
    String type;
    String code;
    Long machine_id;
    String image;
    String machine_type;
    String latitude;
    String longitude;
    public EmployeeAtendanceModel() {
    }

    public EmployeeAtendanceModel(String datetime, String action, String type,String code,Long machineId,String selfie,
                                  String machineType,String latitude,String longitude) {
        this.datetime = datetime;
        this.action = action;
        this.type = type;
        this.code = code;
        this.machine_id = machineId;
        this.image = selfie;
        this.machine_type = machineType;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getDatetime() {
        return datetime;
    }

    public void setDatetime(String datetime) {
        this.datetime = datetime;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Long getMachineId() {
        return machine_id;
    }

    public void setMachineId(Long machineId) {
        this.machine_id = machineId;
    }

    public String getSelfie() {
        return image;
    }

    public void setSelfie(String selfie) {
        this.image = selfie;
    }

    public String getMachine_type() {
        return machine_type;
    }

    public void setMachine_type(String machine_type) {
        this.machine_type = machine_type;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }
}
