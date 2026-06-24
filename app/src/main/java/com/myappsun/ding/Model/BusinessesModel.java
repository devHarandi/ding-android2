package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-14.
 */

public class BusinessesModel {
    int id;
    int has_type;
    int category_id;
    String title;

    public BusinessesModel() {
    }

    public BusinessesModel(int id, int has_type, int category_id, String title) {
        this.id = id;
        this.has_type = has_type;
        this.category_id = category_id;
        this.title = title;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getHas_type() {
        return has_type;
    }

    public void setHas_type(int has_type) {
        this.has_type = has_type;
    }

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
