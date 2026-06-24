package com.myappsun.ding.Controlers;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Model.ReportTimeModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Services.GetRequest;
import com.myappsun.ding.Services.SendRequest;
import com.myappsun.ding.Services.SendRequestDeligate;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;

import org.json.JSONObject;

/**
 * Created by APPSUN101 on 2017-03-08.
 */

public class ReportController {
    public static void getEmployeeList(String token, int nodid, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_GET_EMPLOYEE_LIST, nodid);
        GetRequest getData = new GetRequest(url, Constants.TAG_EMPLYEE_LIST_REQUEST, null, token, new SendRequestDeligate() {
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
                employeeListListener.onRegisterResultListener(error, message);
            }
        });

        getData.getData();
    }

    public static void getEmployeeListByEmployee(String token, int nodid, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_EMPLOYEE_GET_EMPLOYEELIST, nodid);
        GetRequest getData = new GetRequest(url, Constants.TAG_EMPLOYEE_GET_EMPLOYEELIST, null, token, new SendRequestDeligate() {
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
                employeeListListener.onRegisterResultListener(error, message);
            }
        });

        getData.getData();
    }


    public static void getSummaryReport(String token, int nodeid, long employeid, String startDate, String endDate, String persianDate,
                                        final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_REPORT_GET_SUMMARY, nodeid, employeid);
        if (!DingApplication.getInstance().isManager()) {
            if (AppHelper.canViewAllReport()) {
                url = String.format(Constants.URL_EMPLOYEE_GET_SUMMARYEMPLOYEE, nodeid, employeid);
            } else {
                url = String.format(Constants.URL_REPORT_GET_SUMMARY_EMPLOYEE, nodeid);
            }

        }
        if (persianDate.isEmpty()) {
            url = url + "?start_date=" + startDate + "&end_date=" + endDate;
        } else {
            url = url + "?persian_year_month=" + persianDate;
        }


        GetRequest getData = new GetRequest(url, Constants.TAG_REPORT_GET_SUMMARY, null, token, new SendRequestDeligate() {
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
                AppHelper.isNet = false;
                employeeListListener.onRegisterResultListener(error, message);
            }
        });
        getData.getData();
    }

    public static void getAllReport(String token, int nodeid, long employeid, String startDate, String endDate, String persianDate,
                                    final GetRegisterControlerListener employeeListListener) {

        DingApplication.getInstance().cancelPendingRequests(Constants.TAG_REPORT_GET_DETAILED);
        String url = String.format(Constants.URL_REPORT_GET_DETAILED, nodeid, employeid);

        if (!DingApplication.getInstance().isManager()) {
            if (AppHelper.canViewAllReport()) {
                url = String.format(Constants.URL_EMPLOYEE_GET_DETAILEDMPLOYEE, nodeid, employeid);
            } else {
                url = String.format(Constants.URL_REPORT_GET_DETAILED_EMPLOYEE, nodeid);
            }

        }
        if (persianDate.isEmpty()) {
            url = url + "?start_date=" + startDate + "&end_date=" + endDate;
        } else {
            url = url + "?persian_year_month=" + persianDate;
        }

        GetRequest getData = new GetRequest(url, Constants.TAG_REPORT_GET_DETAILED, null, token, new SendRequestDeligate() {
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
                AppHelper.isNet = false;
                employeeListListener.onRegisterResultListener(error, message);
            }
        });
        getData.getData();
    }

    public static void getDayReport(String token, int nodeid, long employeid, String date, final GetRegisterControlerListener employeeListListener) {

        String url = String.format(Constants.URL_REPORT_GET_ONEDAY, nodeid, employeid, date);
        if (!DingApplication.getInstance().isManager()) {
            if (AppHelper.canViewAllReport()) {
                url = String.format(Constants.URL_EMPLOYEE_GET_DAYEDMPLOYEE, nodeid, employeid, date);
            } else {
                url = String.format(Constants.URL_REPORT_GET_ONEDAY_EMPLOYEE, nodeid, date);
            }

        }
        GetRequest getData = new GetRequest(url, Constants.TAG_REPORT_GET_ONEDAY, null, token, new SendRequestDeligate() {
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
                AppHelper.isNet = false;
                employeeListListener.onRegisterResultListener(error, message);
            }
        });
        getData.getData();
    }

    public static void removeDayTime(String token, int nodeid, long employeid, String date, long attendanceId,
                                     final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_REPORT_REMOVE_ONEDAYTIME, nodeid, employeid, date, attendanceId);
        GetRequest getData = new GetRequest(url, Constants.TAG_REPORT_REMOVE_ONEDAYTIME, null, token, new SendRequestDeligate() {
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
                AppHelper.isNet = false;
                employeeListListener.onRegisterResultListener(error, message);
            }
        });
        getData.removeData();
    }

    public static void putDayTime(String token, int nodeid, long employeid, String date, long attendanceId, ReportTimeModel model,
                                  final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_REPORT_EDIT_ONEDAYTIME, nodeid, employeid, date, attendanceId);
        JSONObject modelSt = (new GsonHelper<ReportTimeModel>()).convertToJson(model);
        SendRequest putData = new SendRequest(url, Constants.TAG_REPORT_EDIT_ONEDAYTIME, modelSt,
                new SendRequestDeligate() {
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
                        AppHelper.isNet = false;
                        employeeListListener.onRegisterResultListener(error, message);
                    }
                });
        putData.putAuthData(token);
    }

    public static void postDayTime(String token, int nodeid, long employeid, String date, ReportTimeModel model,
                                   final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_REPORT_ADD_ONEDAYTIME, nodeid, employeid, date);
        JSONObject modelSt = (new GsonHelper<ReportTimeModel>()).convertToJson(model);
        SendRequest putData = new SendRequest(url, Constants.TAG_REPORT_ADD_ONEDAYTIME, modelSt,
                new SendRequestDeligate() {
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
                        AppHelper.isNet = false;
                        employeeListListener.onRegisterResultListener(error, message);
                    }
                });
        putData.postAuthData(token);
    }
}
