package com.myappsun.ding.Controlers;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Model.EmployeeAtendanceModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Services.AttendanceResult;
import com.myappsun.ding.Services.GetRequest;
import com.myappsun.ding.Services.SendRequest;
import com.myappsun.ding.Services.SendRequestDeligate;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;

import org.json.JSONObject;

import java.util.HashMap;

/**
 * Created by APPSUN101 on 2017-02-19.
 */

public class EmployeeControler {

    public static void sendEmployeeApprove(String state,int nodeid,String token,final GetRegisterControlerListener stateListener){
        String url = String.format(Constants.URL_ANSWER_EMPLOYEE,nodeid);
        HashMap<String,String> params = new HashMap<>();
        params.put("action", state);
        SendRequest addNodeReq = new SendRequest(url, Constants.TAG_EMPLYEE_APPROVE_REQUEST, params, new SendRequestDeligate() {
            @Override
            public void onSendRequestListener(boolean error, String message) {
                stateListener.onRegisterResultListener(error,message);
            }
        });
        addNodeReq.postAuthData(token);
    }

    public static void sendEmployeeQrCode(String qrData,int nodeid,String token,final GetRegisterControlerListener stateListener){
        String url = String.format(Constants.URL_SENDQR_EMPLOYEE,nodeid);
        HashMap<String,String> params = new HashMap<>();
        params.put("verification_code", qrData);
        SendRequest addNodeReq = new SendRequest(url, Constants.TAG_EMPLYEE_ACTIVE_REQUEST, params, new SendRequestDeligate() {
            @Override
            public void onSendRequestListener(boolean error, String message) {
                stateListener.onRegisterResultListener(error,message);
            }
        });
        addNodeReq.postAuthData(token);
    }

    public static void sendAttendance(String token, int nodeid,String baseurl, EmployeeAtendanceModel model,final AttendanceResult stateListener){

        String url = String.format(Constants.URL_EMPLOYEE_SEND_ATTANDANCE,nodeid);
        JSONObject obj = (new GsonHelper<EmployeeAtendanceModel>()).convertToJson(model);
        SendRequest getData = new SendRequest(url, Constants.TAG_EMPLOYEE_SEND_ATTENDANCE, obj, new AttendanceResult() {
            @Override
            public void getAttendanceResult(boolean error, String message, int code) {
                stateListener.getAttendanceResult(error, message,code);
            }
        });
        getData.putAuthDataAttendance(token,baseurl);
    }

    public static void sendAttendanceError(String token, int nodeid, String errorMsg,final GetRegisterControlerListener stateListener){

        String url = String.format(Constants.URL_EMPLOYEE_SEND_ATTANDANCEERROR,nodeid);

        HashMap<String,String> params = new HashMap<>();
        params.put("data", errorMsg);
        SendRequest addNodeReq = new SendRequest(url, Constants.TAG_EMPLOYEE_SEND_ATTANDANCEERROR, params, new SendRequestDeligate() {
            @Override
            public void onSendRequestListener(boolean error, String message) {
                stateListener.onRegisterResultListener(error,message);
            }
        });
        addNodeReq.postAuthData(token);
    }

    public static void getAttendanceInfo(String token,int nodeid,final GetRegisterControlerListener stateListener){
        String url = String.format(Constants.URL_ATTENDANCE_GET_INFO,nodeid);
        GetRequest getData = new GetRequest(url, Constants.TAG_ATTENDANCE_GET_INFO, null, token, new SendRequestDeligate() {
            @Override
            public void onSendRequestListener(boolean error, String message) {
                stateListener.onRegisterResultListener(error, message);
            }
        });
        getData.getData();
    }

    public static void getEmployeeShifts(String token,int nodeid,final GetRegisterControlerListener stateListener){
        String url = String.format(Constants.URL_EMPLOYEE_GET_SHIFT,nodeid);
        GetRequest getData = new GetRequest(url, Constants.TAG_EMPLOYEE_GET_SHIFT, null, token, new SendRequestDeligate() {
            @Override
            public void onSendRequestListener(boolean error, String message) {
                if (error && DingApplication.getInstance().isManager()){
                    if (message.contains("neterror")){
                        AppHelper.isNet = true;
                        AppHelper.showRefreshNet();
                        return;
                    }else if (message.contains("timeouterror")){
                        AppHelper.isNet = true;
                        AppHelper.showRefreshNet();
                        return;
                    }else if (message.contains("servererror")){
                        AppHelper.isNet = true;
                        AppHelper.showRefreshNet();
                        return;
                    }
                }else if (error && !DingApplication.getInstance().isManager()){
                    if (message.contains("neterror")){
                        message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                    }else if (message.contains("timeouterror")){
                        message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                    }else if (message.contains("servererror")){
                        message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                    }
                }
                stateListener.onRegisterResultListener(error, message);
            }
        });
        getData.getData();
    }

}
