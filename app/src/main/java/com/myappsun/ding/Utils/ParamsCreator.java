package com.myappsun.ding.Utils;

import android.os.Build;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Model.DeviceInfo;
import com.myappsun.ding.Model.ReminderModel;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

public class ParamsCreator {
    public static HashMap<String, String> mobileInfoParams(String mobileNumber){
        String imei = DingApplication.getInstance().getIMEICode();
        HashMap<String, String> params = new HashMap<>();
        params.put("cellphone", mobileNumber);
        params.put("device_unique_code", imei);
        return params;
    }

    public static HashMap<String, String> deviceInfoParams(String confirmCode,String privateCode){
        HashMap<String, String> params = new HashMap<>();
        if (confirmCode != null){
            params.put("otp", confirmCode);
        }
        if (privateCode != null){
            params.put("private_code", privateCode);
        }
        String imsi = DingApplication.getInstance().getIMSICode();
        DeviceInfo deviceInfo = new DeviceInfo();
        if (imsi != null && !imsi.isEmpty()) {
            params.put("imsi", imsi);
            deviceInfo.setImsi(imsi);
        }
        deviceInfo.setImsi("");
        deviceInfo.setImei(DingApplication.getInstance().getIMEICode());
        params.put("os", "android");
        deviceInfo.setOs("android");
        params.put("brand", Build.BRAND);
        deviceInfo.setBrand(Build.BRAND);
        params.put("model", Build.MODEL);
        deviceInfo.setModel(Build.MODEL);
        params.put("os_version", Build.VERSION.SDK);
        deviceInfo.setOs_version(Build.VERSION.SDK);
        params.put("client_version", DingApplication.getInstance().getClientVersion());
        deviceInfo.setClient_version(DingApplication.getInstance().getClientVersion());
        String deviceInfoSt = new GsonHelper<DeviceInfo>().convertModelToString(deviceInfo);
        SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
        local.setStringValue(PrefKeyName.DEVICE_INFO.toString(), deviceInfoSt);
        return params;
    }

    public static String getUserInfoQueryParam(){
        String url = "";
        SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
        if (local.getIntegerValue(PrefKeyName.USER_NODE.toString()) > 0){
            url = url + "?active_node_id=" + String.valueOf(local.getIntegerValue(PrefKeyName.USER_NODE.toString()));
            if (local.getStringValue(PrefKeyName.REMINDER_MODEL.toString()) != null &&
                    !local.getStringValue(PrefKeyName.REMINDER_MODEL.toString()).isEmpty()){
                ReminderModel model = (new GsonHelper<ReminderModel>()).ConvertStringToModel(local.getStringValue(PrefKeyName.REMINDER_MODEL.toString()),ReminderModel.class);
                if (model.getUpdated_at() != null &&
                        !model.getUpdated_at().isEmpty() &&
                        !model.getUpdated_at().equalsIgnoreCase("null")){
                    url = url + "&reminder_update_at=" + model.getUpdated_at().replace(" ","%20");
                }
            }
        }
        return url;
    }

    public static HashMap<String, String> getRetokrnParams(String updateKey,String imei){
        HashMap<String, String> params = new HashMap<>();
        params.put("update_key", updateKey);
        params.put("device_unique_code", imei);
        return params;
    }
    public static JSONObject getPushNotifParams(boolean isEnableds, String fcmtoken){
        JSONObject obj = new JSONObject();
        try {
            obj.put("token", fcmtoken);
            obj.put("is_enabled", isEnableds);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return obj;
    }

    public static JSONObject sendSwichableValueParams(boolean isEnableds){
        String statusSt = "disable";
        if (isEnableds) {
            statusSt = "enable";
        }
        JSONObject obj = new JSONObject();
        try {
            obj.put("status", statusSt);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return obj;
    }
    public static JSONObject sendModeParams(String mode){

        JSONObject obj = new JSONObject();
        try {
            obj.put("mode", mode);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return obj;
    }
}
