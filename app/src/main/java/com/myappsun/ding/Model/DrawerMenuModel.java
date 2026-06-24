package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-03-11.
 */

public class DrawerMenuModel {
    int id;
    String title;
    int imageRes;
    boolean footer;
    boolean isAdvance;

    public DrawerMenuModel() {
    }

    public DrawerMenuModel(int id, String title, int imageRes,boolean footer,boolean isAdvance) {
        this.id = id;
        this.title = title;
        this.imageRes = imageRes;
        this.footer = footer;
        this.isAdvance = isAdvance;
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

    public int getImageRes() {
        return imageRes;
    }

    public void setImageRes(int imageRes) {
        this.imageRes = imageRes;
    }

    public boolean isFooter() {
        return footer;
    }

    public void setFooter(boolean footer) {
        this.footer = footer;
    }

    public boolean isAdvance() {
        return isAdvance;
    }

    public void setAdvance(boolean advance) {
        isAdvance = advance;
    }
}
