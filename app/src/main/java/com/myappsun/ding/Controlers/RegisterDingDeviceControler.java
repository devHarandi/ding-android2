package com.myappsun.ding.Controlers;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Model.InfoModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Services.GetRequest;
import com.myappsun.ding.Services.SendRequest;
import com.myappsun.ding.Services.SendRequestDeligate;

import java.util.HashMap;

/**
 * Created by APPSUN101 on 2017-02-14.
 */

public class RegisterDingDeviceControler {

    public static void getChckedQrCode(String qrCode,String passWord,String token,final GetRegisterControlerListener checkedListener){
        String url = String.format(Constants.URL_CHECKDING_OWNER,qrCode,passWord);
        GetRequest getChecked = new GetRequest(url, Constants.TAG_GETCHECKED_REQUEST, null, token, new SendRequestDeligate() {
            @Override
            public void onSendRequestListener(boolean error, String message) {
                checkedListener.onRegisterResultListener(error,message);
            }
        });
        getChecked.getData();
    }

    public static void  getBasicInfo(String token,final GetRegisterControlerListener basicInfoListener){
        String url = Constants.URL_BASICINFO_OWNER;
        GetRequest getChecked = new GetRequest(url, Constants.TAG_BASICINFO_REQUEST, null, token, new SendRequestDeligate() {
            @Override
            public void onSendRequestListener(boolean error, String message) {
                basicInfoListener.onRegisterResultListener(error,message);
            }
        });
        getChecked.getData();
    }

    public static void addNode(InfoModel model,String token,String qr,String passWord,
                                final GetRegisterControlerListener addNodeListener){
        String url = Constants.URL_NODE_OWNER;
        HashMap<String,String> params = new HashMap<>();
        params.put("qr", qr);
        params.put("password", passWord);
        params.put("title", model.getUnitName());
        params.put("category_id", String.valueOf(model.getCategoryId()));
        params.put("business_id", String.valueOf(model.getJobId()));
        if (model.getTypeId() > 0)
             params.put("type_id", String.valueOf(model.getTypeId()));
        params.put("city_id", String.valueOf(model.getCityId()));
        params.put("first_name", model.getYourName());
        params.put("last_name", model.getYourLastName());
        String g = "";
        if (model.getGender().contains(DingApplication.getInstance().getContext().getResources().getString(R.string.male_title)))
            g = "male";
        else
            g="female";
        params.put("gender", g);
        params.put("email", "");
        SendRequest addNodeReq = new SendRequest(url, Constants.TAG_ADDNODE_REQUEST, params, new SendRequestDeligate() {
            @Override
            public void onSendRequestListener(boolean error, String message) {
                addNodeListener.onRegisterResultListener(error,message);
            }
        });
        addNodeReq.postAuthData(token);
    }
}
