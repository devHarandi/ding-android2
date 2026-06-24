package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-07.
 */

public class InfoModel {
    String category;
    String job;
    String type;
    String unitName;
    String yourName;
    String yourLastName;
    String gender;
    String state;
    String city;

    int categoryId;
    int jobId;
    int typeId;
    int stateId;
    int cityId;

    public InfoModel() {
    }

    public InfoModel(String category, String job, String type, String unitName, String yourName, String yourLastName,
                     String gender, String state, String city, int categoryId, int jobId, int typeId, int stateId, int cityId) {
        this.category = category;
        this.job = job;
        this.type = type;
        this.unitName = unitName;
        this.yourName = yourName;
        this.yourLastName = yourLastName;
        this.gender = gender;
        this.state = state;
        this.city = city;
        this.categoryId = categoryId;
        this.jobId = jobId;
        this.typeId = typeId;
        this.stateId = stateId;
        this.cityId = cityId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getYourName() {
        return yourName;
    }

    public void setYourName(String yourName) {
        this.yourName = yourName;
    }

    public String getYourLastName() {
        return yourLastName;
    }

    public void setYourLastName(String yourLastName) {
        this.yourLastName = yourLastName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public int getStateId() {
        return stateId;
    }

    public void setStateId(int stateId) {
        this.stateId = stateId;
    }

    public int getCityId() {
        return cityId;
    }

    public void setCityId(int cityId) {
        this.cityId = cityId;
    }
}
