package com.myappsun.ding.Utils;

import com.myappsun.ding.Model.MachineModel;

/**
 * Listener for Checking Device Async Class
 */
public interface DeviceCheckerNewListener {
    void getDeviceCheckNewResult(String message, boolean isError, String status, String sendError, MachineModel machie);
    void getDeviceCheckResult(String message, boolean isError, String status, String sendError, MachineModel machie);
    void getDingCheckResult(String message, boolean isError, String status, String sendError, MachineModel machie);
}
