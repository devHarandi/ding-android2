package com.myappsun.ding.Model;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-13.
 */

public class AuthInfoModel {
    boolean can_add_node;
    String global_first_name;
    String global_last_name;
    String gender;
    List<UserNode> nodes;
    String verification_code;
    String latest_android_version;
    String required_android_version;
    String sms_center;
    boolean use_telegram_photo;
    String telegram_photo_key;
    String cellphone;
    boolean has_push_notification;
    boolean has_daily_notification;

    public boolean isHas_daily_notification() {
        return has_daily_notification;
    }

    public void setHas_daily_notification(boolean has_daily_notification) {
        this.has_daily_notification = has_daily_notification;
    }

    public AuthInfoModel() {
    }

    public AuthInfoModel(boolean can_add_node, String global_first_name, String global_last_name, String gender,
                         List<UserNode> nodes,String verification_code,String latest_android_version,
                         String required_android_version,String sms_center,boolean use_telegram_photo,String telegram_photo_key,
                         String cellphone,boolean has_push_notification,boolean has_daily_notification) {
        this.can_add_node = can_add_node;
        this.global_first_name = global_first_name;
        this.global_last_name = global_last_name;
        this.gender = gender;
        this.nodes = nodes;
        this.verification_code = verification_code;
        this.latest_android_version = latest_android_version;
        this.required_android_version = required_android_version;
        this.sms_center = sms_center;
        this.use_telegram_photo = use_telegram_photo;
        this.telegram_photo_key = telegram_photo_key;
        this.cellphone = cellphone;
        this.has_push_notification = has_push_notification;
        this.has_daily_notification = has_daily_notification;
    }

    public boolean isCan_add_node() {
        return can_add_node;
    }

    public void setCan_add_node(boolean can_add_node) {
        this.can_add_node = can_add_node;
    }

    public String getGlobal_first_name() {
        return global_first_name;
    }

    public void setGlobal_first_name(String global_first_name) {
        this.global_first_name = global_first_name;
    }

    public String getGlobal_last_name() {
        return global_last_name;
    }

    public void setGlobal_last_name(String global_last_name) {
        this.global_last_name = global_last_name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public List<UserNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<UserNode> nodes) {
        this.nodes = nodes;
    }

    public String getVerification_code() {
        return verification_code;
    }

    public void setVerification_code(String verification_code) {
        this.verification_code = verification_code;
    }

    public String getLatest_android_version() {
        return latest_android_version;
    }

    public void setLatest_android_version(String latest_android_version) {
        this.latest_android_version = latest_android_version;
    }

    public String getRequired_android_version() {
        return required_android_version;
    }

    public void setRequired_android_version(String required_android_version) {
        this.required_android_version = required_android_version;
    }

    public String getSms_center() {
        return sms_center;
    }

    public void setSms_center(String sms_center) {
        this.sms_center = sms_center;
    }

    public boolean isUse_telegram_photo() {
        return use_telegram_photo;
    }

    public void setUse_telegram_photo(boolean use_telegram_photo) {
        this.use_telegram_photo = use_telegram_photo;
    }

    public String getTelegram_photo_key() {
        return telegram_photo_key;
    }

    public void setTelegram_photo_key(String telegram_photo_key) {
        this.telegram_photo_key = telegram_photo_key;
    }

    public String getCellphone() {
        return cellphone;
    }

    public void setCellphone(String cellphone) {
        this.cellphone = cellphone;
    }

    public boolean isHas_push_notification() {
        return has_push_notification;
    }

    public void setHas_push_notification(boolean has_push_notification) {
        this.has_push_notification = has_push_notification;
    }
}
