package com.myappsun.ding.Services;

public interface RestAPIListener {
    void Error(String message,Object data);
    void Success(String message,Object data);
}
