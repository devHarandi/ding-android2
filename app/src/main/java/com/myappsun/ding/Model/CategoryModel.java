package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-14.
 */

public class CategoryModel {
    int id;
    String title;

    public CategoryModel() {
    }

    public CategoryModel(int id, String title) {
        this.id = id;
        this.title = title;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
