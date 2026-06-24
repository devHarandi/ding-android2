package com.myappsun.ding.Model;

import java.util.List;

/**
 * Created by APPSUN101 on 7/26/2017.
 */

public class ReminderModel {
    boolean has_reminder;
    String updated_at;
    List<ReminderItemModel> items;

    public ReminderModel() {
    }

    public ReminderModel(boolean has_reminder, String updated_at, List<ReminderItemModel> items) {
        this.has_reminder = has_reminder;
        this.updated_at = updated_at;
        this.items = items;
    }

    public boolean isHas_reminder() {
        return has_reminder;
    }

    public void setHas_reminder(boolean has_reminder) {
        this.has_reminder = has_reminder;
    }

    public String getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(String updated_at) {
        this.updated_at = updated_at;
    }

    public List<ReminderItemModel> getItems() {
        return items;
    }

    public void setItems(List<ReminderItemModel> items) {
        this.items = items;
    }
}
