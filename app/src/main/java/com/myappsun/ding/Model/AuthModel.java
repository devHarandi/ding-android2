package com.myappsun.ding.Model;

/**
 * Created by APPSUN101 on 2017-02-13.
 */

public class AuthModel {
    String token;
    String update_key;
    String expiry;

    public AuthModel() {
    }

    public AuthModel(String token, String update_key, String expiry) {
        this.token = token;
        this.update_key = update_key;
        this.expiry = expiry;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUpdate_key() {
        return update_key;
    }

    public void setUpdate_key(String update_key) {
        this.update_key = update_key;
    }

    public String getExpiry() {
        return expiry;
    }

    public void setExpiry(String expiry) {
        this.expiry = expiry;
    }
}
