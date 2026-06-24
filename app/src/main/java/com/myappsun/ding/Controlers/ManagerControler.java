package com.myappsun.ding.Controlers;

import android.util.Log;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Model.DayOfWeekModel;
import com.myappsun.ding.Model.EmployeeAddModel;
import com.myappsun.ding.Model.InternalHolidayModel;
import com.myappsun.ding.Model.OfficialHolidayEditModel;
import com.myappsun.ding.Model.OfficialHolidayModel;
import com.myappsun.ding.Model.SubShiftModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Services.GetRequest;
import com.myappsun.ding.Services.SendRequest;
import com.myappsun.ding.Services.SendRequestDeligate;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-01.
 */

public class ManagerControler {
    public static List<OfficialHolidayModel> globalOfficialList = new ArrayList<>();
    public static List<DayOfWeekModel> daysOfWeekList = new ArrayList<>();
    public static List<Long> officialRxceptionData = new ArrayList<>();
    public static List<InternalHolidayModel> internalData = new ArrayList<>();
    public static boolean hasHoliday = true;
    public static String shiftTitle = "";
    public static boolean hasHolidayOverLoad = false;
    public static boolean isEdit = false;
    public static long editShiftId = 0;

    public static boolean isDraft = false;

    public static List<OfficialHolidayEditModel> officialEditException = new ArrayList<>();
    public static List<InternalHolidayModel> internalEditList = new ArrayList<>();


    public static void getEmployeeList(String token, int nodid, final GetRegisterControlerListener employeeListListener) {
        DingApplication.getInstance().cancelPendingRequests(Constants.TAG_EMPLYEE_LIST_REQUEST);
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
                AppHelper.isNet = false;
                employeeListListener.onRegisterResultListener(error, message);
            }
        });

        getData.getData();
    }

    public static void getShiftList(String token, int nodid, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_GET_SHIFT_LIST, nodid);
        GetRequest getData = new GetRequest(url, Constants.TAG_SHIFT_LIST_REQUEST, null, token, new SendRequestDeligate() {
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

    public static void getOfficialHoliday(String token, int nodid, int year, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_GET_OFFHOLIDAY_LIST, nodid, year);
        GetRequest getData = new GetRequest(url, Constants.TAG_OFFHOLIDAY_REQUEST, null, token, new SendRequestDeligate() {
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

    public static void removeShift(String token, int nodid, long shiftid, final GetRegisterControlerListener listener) {
        String url = String.format(Constants.URL_MANAGER_REMOVE_SHIFT, nodid, shiftid);
        GetRequest getData = new GetRequest(url, Constants.TAG_REMOVESHIFT_REQUEST, null, token, new SendRequestDeligate() {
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
                listener.onRegisterResultListener(error, message);
            }
        });
        getData.removeData();
    }
    public static void removeEmployee(String token, int nodid, long employeeId, final GetRegisterControlerListener listener) {
        String url = String.format(Constants.URL_MANAGER_REMOVE_EMPLYEE, nodid, employeeId);
        GetRequest getData = new GetRequest(url, Constants.TAG_MANAGE_REMOVE_EPLOYEE, null, token, new SendRequestDeligate() {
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
                listener.onRegisterResultListener(error, message);
            }
        });
        getData.removeData();
    }

    public static void removeUser(String token, final GetRegisterControlerListener listener) {
        String url = String.format(Constants.URL_MANAGER_REMOVE_USER);
        GetRequest getData = new GetRequest(url, Constants.TAG_MANAGE_REMOVE_USER, null, token, new SendRequestDeligate() {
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
                listener.onRegisterResultListener(error, message);
            }
        });
        getData.getData();
    }
    public static void recoverEmployee(String token, int nodid, long employeeId, final GetRegisterControlerListener listener) {
        String url = String.format(Constants.URL_MANAGER_REMOVE_EMPLYEE, nodid, employeeId);
        GetRequest getData = new GetRequest(url, Constants.TAG_MANAGE_REMOVE_EPLOYEE, null, token, new SendRequestDeligate() {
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
                listener.onRegisterResultListener(error, message);
            }
        });
        getData.removeData();
    }

    public static boolean checkNeedDraft(){
        if (officialRxceptionData != null && officialRxceptionData.size() > 0 ){
            return true;
        }
        if(internalData != null && internalData.size() > 0){
            return true;
        }
        if(daysOfWeekList != null && daysOfWeekList.size() > 0){
            for (int i = 0; i < daysOfWeekList.size(); i++) {
                if (daysOfWeekList.get(i).is_holiday() && (daysOfWeekList.get(i).getSub_shifts() == null ||
                        daysOfWeekList.get(i).getSub_shifts().size() == 0)) {
                    return true;
                }
                if (!daysOfWeekList.get(i).is_holiday() && daysOfWeekList.get(i).getSub_shifts() != null &&
                        daysOfWeekList.get(i).getSub_shifts().size() > 0) {
                    return true;
                }
            }
        }
        if (shiftTitle != null && !shiftTitle.isEmpty()){
            return true;
        }
        return false;
    }

    public static void saveShiftLocal() {
        if (!isEdit){
            try {
                JSONArray officialHolidayArray = new JSONArray();

                if (officialRxceptionData.size() > 0) {
                    for (int i = 0; i < officialRxceptionData.size(); i++) {
                        JSONObject obj = new JSONObject();
                        obj.put("id", officialRxceptionData.get(i));
                        officialHolidayArray.put(obj);
                    }
                }


                JSONArray internalHolidayArray = new JSONArray();
                if (internalData.size() > 0) {
                    for (int i = 0; i < internalData.size(); i++) {
                        JSONObject obj = new JSONObject();
                        obj.put("date", internalData.get(i).getDate());
                        obj.put("title", internalData.get(i).getTitle());
                        obj.put("persianYear", internalData.get(i).getPersianYear());
                        internalHolidayArray.put(obj);
                    }
                }

                JSONArray shiftsArray = new JSONArray();
                JSONArray subArray = new JSONArray();

                for (int i = 0; i < daysOfWeekList.size(); i++) {
                    JSONObject weekObj = new JSONObject();
                    DayOfWeekModel weekModel = new DayOfWeekModel();
                    weekModel = daysOfWeekList.get(i);
                    if (daysOfWeekList.get(i).is_holiday() || daysOfWeekList.get(i).getSub_shifts() == null ||
                            daysOfWeekList.get(i).getSub_shifts().size() == 0) {
                        weekModel.setSub_shifts(new ArrayList<SubShiftModel>());
                        subArray = new JSONArray();
                    } else {
                        if (!daysOfWeekList.get(i).is_holiday() && daysOfWeekList.get(i).getSub_shifts() != null &&
                                daysOfWeekList.get(i).getSub_shifts().size() > 0) {
                            subArray = new JSONArray();
                            for (int j = 0; j < daysOfWeekList.get(i).getSub_shifts().size(); j++) {
                                SubShiftModel subModel = new SubShiftModel();
                                subModel = daysOfWeekList.get(i).getSub_shifts().get(j);
                                JSONObject subObj = (new GsonHelper<SubShiftModel>()).convertToJson(subModel);
                                subArray.put(subObj);
                            }
                        }
                    }
                    weekObj.put("day", weekModel.getDay());
                    weekObj.put("is_holiday", weekModel.is_holiday());
                    weekObj.put("sub_shifts", subArray);
                    shiftsArray.put(weekObj);
                }


                JSONObject finalObj = new JSONObject();
                finalObj.put("title", shiftTitle);
                finalObj.put("has_overtime_in_holiday", hasHolidayOverLoad);
                finalObj.put("shifts", shiftsArray);
                finalObj.put("holiday_exceptions", officialHolidayArray);
                finalObj.put("shift_holidays", internalHolidayArray);
                finalObj.put("has_holiday", hasHoliday);
                String obSt = finalObj.toString();
                SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
                local.setStringValue(PrefKeyName.DRAFT_SHIFT.toString(), obSt);
                local.setBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString(), true);
                if (shiftTitle.isEmpty() || shiftTitle == null){
                    local.setStringValue(PrefKeyName.DRAFT_SHIFT_NAME.toString(),
                            DingApplication.getInstance().getContext().getResources().getString(R.string.draft_shift_title));
                }else{
                    local.setStringValue(PrefKeyName.DRAFT_SHIFT_NAME.toString(),shiftTitle);
                }
                Log.d("SAVE DATA", obSt);
                //Toast.makeText(DingApplication.getInstance().getContext(), obSt, Toast.LENGTH_SHORT).show();

            } catch (JSONException e) {
                e.printStackTrace();
            }
            internalData = new ArrayList<>();
            officialRxceptionData = new ArrayList<>();
            internalEditList = new ArrayList<>();
            shiftTitle = "";
            daysOfWeekList = new ArrayList<>();
            globalOfficialList = new ArrayList<>();
            hasHolidayOverLoad = false;
        }

    }
    public static void removeAttendanceRequest(String token, int nodid, long reqid, final GetRegisterControlerListener listener) {
        String url = String.format(Constants.URL_REQUEST_ATTENDANCE_REMOVE, nodid, reqid);
        GetRequest getData = new GetRequest(url, Constants.TAG_REMOVE_ATTENDANCE_REQ_CHANGE, null, token, new SendRequestDeligate() {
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
                listener.onRegisterResultListener(error, message);
            }
        });
        getData.removeData();
    }
    public static void getSavesData() {
        SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
        if (local.getBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString())) {
            String jsonString = local.getStringValue(PrefKeyName.DRAFT_SHIFT.toString());
            try {
                JSONObject mainObj = new JSONObject(jsonString);
                shiftTitle = mainObj.getString("title");
                hasHoliday = mainObj.getBoolean("has_holiday");
                hasHolidayOverLoad = mainObj.getBoolean("has_overtime_in_holiday");
                JSONArray dayArray = mainObj.getJSONArray("shifts");
                if (dayArray.length() > 0) {
                    daysOfWeekList = new ArrayList<DayOfWeekModel>();
                    for (int i = 0; i < dayArray.length(); i++) {
                        String jsonSt = dayArray.getJSONObject(i).toString();
                        DayOfWeekModel model = (new GsonHelper<DayOfWeekModel>()).ConvertStringToModel(jsonSt, DayOfWeekModel.class);
                        daysOfWeekList.add(model);
                    }
                }
                JSONArray offHol = mainObj.getJSONArray("holiday_exceptions");
                officialRxceptionData.clear();
                if (offHol.length() > 0) {
                    for(int i = 0; i < offHol.length();i++){
                        officialRxceptionData.add(offHol.getJSONObject(i).getLong("id"));
                    }
                }
                JSONArray intHol = mainObj.getJSONArray("shift_holidays");
                internalData.clear();
                if (intHol.length() > 0){
                    for(int j = 0; j < intHol.length(); j++){
                        InternalHolidayModel m = (new GsonHelper<InternalHolidayModel>()).
                                ConvertStringToModel(intHol.getJSONObject(j).toString(),InternalHolidayModel.class);
                        internalData.add(m);
                    }
                }
                isDraft = true;
            } catch (JSONException e) {
                e.printStackTrace();
            }

        }
    }

    public static void sendAddShift(String token, int nodid, String shiftTitle,boolean hasovertimeinholiday, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_POST_SHIFT, nodid);
        if (isEdit) {
            url = String.format(Constants.URL_MANAGER_PUT_SHIFT, nodid, editShiftId);
        }
        try {
            JSONArray officialHolidayArray = new JSONArray();
            if (isEdit) {
                if (officialEditException.size() > 0) {
                    for (int i = 0; i < officialEditException.size(); i++) {
                        JSONObject obj = new JSONObject();
                        obj.put("id", officialEditException.get(i).getId());
                        obj.put("is_holiday", officialEditException.get(i).isStatus());
                        officialHolidayArray.put(obj);
                    }
                }
            } else {
                if (officialRxceptionData.size() > 0) {
                    for (int i = 0; i < officialRxceptionData.size(); i++) {
                        JSONObject obj = new JSONObject();
                        obj.put("id", officialRxceptionData.get(i));
                        obj.put("is_holiday",false);
                        officialHolidayArray.put(obj);
                    }
                }
            }


            JSONArray internalHolidayArray = new JSONArray();
            if (isEdit) {
                if (internalEditList.size() > 0) {
                    for (int i = 0; i < internalEditList.size(); i++) {
                        JSONObject obj = new JSONObject();
                        obj.put("id", internalEditList.get(i).getId());
                        obj.put("date", internalEditList.get(i).getDate());
                        obj.put("title", internalEditList.get(i).getTitle());
                        obj.put("deleted", internalEditList.get(i).isDeleted());
                        internalHolidayArray.put(obj);
                    }
                }
            } else {
                if (internalData.size() > 0) {
                    for (int i = 0; i < internalData.size(); i++) {
                        JSONObject obj = new JSONObject();
                        obj.put("date", internalData.get(i).getDate());
                        obj.put("title", internalData.get(i).getTitle());
                        internalHolidayArray.put(obj);
                    }
                }
            }


            JSONArray shiftsArray = new JSONArray();
            JSONArray subArray = new JSONArray();
            if (daysOfWeekList.size() > 0) {
                for (int i = 0; i < daysOfWeekList.size(); i++) {
                    String dayName = "";
                    switch (i){
                        case 0:
                            dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.sat_day_title);
                            break;
                        case 1:
                            dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.sun_day_title);
                            break;
                        case 2:
                            dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.mon_day_title);
                            break;
                        case 3:
                            dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.thu_day_title);
                            break;
                        case 4:
                            dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.wed_day_title);
                            break;
                        case 5:
                            dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.tus_day_title);
                            break;
                        case 6:
                            dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.fri_day_title);
                            break;
                    }
                    JSONObject weekObj = new JSONObject();
                    DayOfWeekModel weekModel = new DayOfWeekModel();
                    weekModel = daysOfWeekList.get(i);
                    if (daysOfWeekList.get(i).is_holiday() || daysOfWeekList.get(i).getSub_shifts() == null ||
                            daysOfWeekList.get(i).getSub_shifts().size() == 0) {
                        weekModel.setSub_shifts(new ArrayList<SubShiftModel>());
                        subArray = new JSONArray();
                    } else {
                        if (!daysOfWeekList.get(i).is_holiday() && daysOfWeekList.get(i).getSub_shifts() != null &&
                                daysOfWeekList.get(i).getSub_shifts().size() > 0) {
                            subArray = new JSONArray();
                            for (int j = 0; j < daysOfWeekList.get(i).getSub_shifts().size(); j++) {
                                SubShiftModel subModel = new SubShiftModel();
                                subModel = daysOfWeekList.get(i).getSub_shifts().get(j);
                                JSONObject subObj = (new GsonHelper<SubShiftModel>()).convertToJson(subModel);
                                subArray.put(subObj);
                            }
                        }else{
                            String msgError = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.subshift_days_incomplete_error),
                                    dayName);
                            employeeListListener.onRegisterResultListener(true,msgError);
                        }
                    }
                    weekObj.put("day", weekModel.getDay());
                    weekObj.put("is_holiday", weekModel.is_holiday());
                    weekObj.put("sub_shifts", subArray);
                    shiftsArray.put(weekObj);
                }
            } else {
                employeeListListener.onRegisterResultListener(true,
                        DingApplication.getInstance().getContext().getResources().getString(R.string.add_shift_error_msg));
                return;
            }

            JSONObject finalObj = new JSONObject();
            finalObj.put("title", shiftTitle);
            finalObj.put("has_overtime_in_holiday", hasovertimeinholiday);
            finalObj.put("shifts", shiftsArray);
            finalObj.put("holiday_exceptions", officialHolidayArray);
            finalObj.put("shift_holidays", internalHolidayArray);
            finalObj.put("has_holiday", hasHoliday);
            if (isEdit) {
                SendRequest getData = new SendRequest(url, Constants.TAG_EDITSHIFT_REQUEST, finalObj, new SendRequestDeligate() {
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
                        if (!error) {
                            //isEdit = false;
                            editShiftId = 0;
                        }
                        employeeListListener.onRegisterResultListener(error, message);
                    }
                });
                getData.putAuthData(token);
            } else {
                SendRequest getData = new SendRequest(url, Constants.TAG_ADDSHIFT_REQUEST, finalObj, new SendRequestDeligate() {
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
                getData.postAuthData(token);
            }


        } catch (JSONException e) {
            e.printStackTrace();
            employeeListListener.onRegisterResultListener(true, "خطا در اطلاعات ارسالی");
        }

    }

    public static void getEditShift(String token, int nodid, final long shiftid, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_GET_SHIFT, nodid, shiftid);

        GetRequest getData = new GetRequest(url, Constants.TAG_GETSHIFT_REQUEST, null, token, new SendRequestDeligate() {
            @Override
            public void onSendRequestListener(boolean error, String message) {


                if (!error) {
                    AppHelper.isNet = false;
                    try {
                        isEdit = true;
                        editShiftId = shiftid;
                        JSONObject obj = new JSONObject(message);
                        shiftTitle = obj.getString("title");
                        hasHolidayOverLoad =  obj.getBoolean("has_overtime_in_holiday");
                        hasHoliday = obj.getBoolean("has_holiday");
                        JSONArray dayArray = obj.getJSONArray("shifts");
                        if (dayArray.length() > 0) {
                            daysOfWeekList = new ArrayList<DayOfWeekModel>();
                            for (int i = 0; i < dayArray.length(); i++) {
                                String jsonSt = dayArray.getJSONObject(i).toString();
                                DayOfWeekModel model = (new GsonHelper<DayOfWeekModel>()).ConvertStringToModel(jsonSt, DayOfWeekModel.class);
                                daysOfWeekList.add(model);
                            }
                            employeeListListener.onRegisterResultListener(false, "");
                        } else {
                            employeeListListener.onRegisterResultListener(true, "خطا در فرمت اطلاعات دریافتی");
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        employeeListListener.onRegisterResultListener(true, "خطا در فرمت اطلاعات دریافتی");
                    }

                } else {
                    if (DingApplication.getInstance().isManager()) {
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
            }
        });
        getData.getData();
    }

    public static void getEditShiftInternalHoliday(String token, int nodid, long shiftid, int year, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_GET_SHIFT_INTHOL, nodid, shiftid, year);

        GetRequest getData = new GetRequest(url, Constants.TAG_GETSHIFT_INTHOL_REQUEST, null, token, new SendRequestDeligate() {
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

    public static void getEditShiftOfficialHoliday(String token, int nodid, long shiftid, int year, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_GET_SHIFT_OFFHOL, nodid, shiftid, year);

        GetRequest getData = new GetRequest(url, Constants.TAG_GETSHIFT_OFFHOL_REQUEST, null, token, new SendRequestDeligate() {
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

    public static void addEmployee(String token, int nodeid, EmployeeAddModel model, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_POST_EMPOYEE, nodeid);
        JSONObject obj = (new GsonHelper<EmployeeAddModel>()).convertToJson(model);
        SendRequest getData = new SendRequest(url, Constants.TAG_MANAGE_ADD_EPLOYEE, obj, new SendRequestDeligate() {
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
        getData.postAuthData(token);
    }

    public static void getEmployeeInfo(String token, int nodeid, long employeeid, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_GET_EMPOYEE_INFO, nodeid, employeeid);
        GetRequest getData = new GetRequest(url, Constants.TAG_MANAGE_GET_EPLOYEE_INFO, null, token, new SendRequestDeligate() {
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

    public static void putEmployeePropSpec(String token, int nodeid, long employeid, EmployeeAddModel model, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_PUT_EMPOYEE_PROP, nodeid, employeid);
        JSONObject obj = (new GsonHelper<EmployeeAddModel>()).convertToJson(model);
        SendRequest getData = new SendRequest(url, Constants.TAG_MANAGE_PUT_EPLOYEE_PROP, obj, new SendRequestDeligate() {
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
        getData.putAuthData(token);
    }

    public static void putEmployeeCoprated(String token, int nodeid, long employeid, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_READD_EMPLYEE, nodeid, employeid);

        SendRequest getData = new SendRequest(url, Constants.TAG_MANAGE_READD_EPLOYEE, new JSONObject(), new SendRequestDeligate() {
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
        getData.putAuthData(token);
    }
    public static void putOwnerAsEmployee(String token, int nodeid, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_OWNER_SENDAS_EMPLOYEE, nodeid);

        SendRequest getData = new SendRequest(url, Constants.TAG_OWNER_AS_EMPLOYEE, new JSONObject(), new SendRequestDeligate() {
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
        getData.postAuthData(token);
    }
    public static void putAttendanceRequest(String token, int nodeid, long requestid,
                                            String description ,final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_REQUEST_ATTENDANCE_PUT, nodeid, requestid);
        HashMap<String, String> params = new HashMap<>();
        params.put("owner_description", description);

        SendRequest getData = new SendRequest(url, Constants.TAG_PUT_ATTENDANCE_REQ_CHANGE, params, new SendRequestDeligate() {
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
        getData.putAuthData(token);
    }
    public static void putEmployeePropShift(String token, int nodeid, long employeid, long shiftid, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_MANAGER_PUT_EMPOYEE_SHIFT, nodeid, employeid);

        try {
            JSONObject obj = new JSONObject();
            if (shiftid == 0) {
                obj.put("id", null);
            } else {
                obj.put("id", shiftid);
            }
            SendRequest getData = new SendRequest(url, Constants.TAG_MANAGE_PUT_EPLOYEE_SHIFT, obj, new SendRequestDeligate() {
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
            getData.putAuthData(token);
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    public static void getLiveList(String token, int nodeid, final GetRegisterControlerListener employeeListListener) {
        DingApplication.getInstance().cancelPendingRequests(Constants.TAG_MANAGE_LIVE_LIST);
        String url = String.format(Constants.URL_MANAGER_LIVE_LIST, nodeid);
        if (!DingApplication.getInstance().isManager()){
            url = String.format(Constants.URL_EMPLOYEE_LIVE_LIST, nodeid);
        }

        GetRequest getData = new GetRequest(url, Constants.TAG_MANAGE_LIVE_LIST, null, token, new SendRequestDeligate() {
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

    public static void getLeaveMissionList(String token, int nodid, String type,String page, final GetRegisterControlerListener employeeListListener) {
        DingApplication.getInstance().cancelPendingRequests(Constants.TAG_REQUEST_LEAVEMISSION_LEAVE);

        String url = String.format(Constants.URL_REQUEST_LEAVEMISSION_LIST, nodid, type);
        if (!DingApplication.getInstance().isManager()) {
            url = String.format(Constants.URL_REQUEST_LEAVEMISSIONEMPLOYEE_LIST, nodid, type);
        }
        url = url + "?page=" + page;
        GetRequest getData = new GetRequest(url, Constants.TAG_REQUEST_LEAVEMISSION_LEAVE, null, token, new SendRequestDeligate() {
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
    public static void getRequestAttendanceList(String token, int nodid,String page, final GetRegisterControlerListener employeeListListener) {
        DingApplication.getInstance().cancelPendingRequests(Constants.TAG_REQUEST_LEAVEMISSION_LEAVE);

        String url = String.format(Constants.URL_REQUEST_ATTENDANCE_LIST, nodid);
        if (!DingApplication.getInstance().isManager()) {
            url = String.format(Constants.URL_REQUEST_ATTENDANCEEMPLOYEE_LIST, nodid);
        }
        url = url + "?page=" + page;
        GetRequest getData = new GetRequest(url, Constants.TAG_REQUEST_LEAVEMISSION_ATTENDANCE, null, token, new SendRequestDeligate() {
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
    public static void getLeaveTypeList(String token, int nodid, String type, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_REQUEST_LEAVEMISSIONE_TYPELIST, nodid, type);
        if (!DingApplication.getInstance().isManager()) {
            url = String.format(Constants.URL_REQUESTEMPLOYEE_LEAVEMISSION_TYPELIST, nodid, type);
        }
        GetRequest getData = new GetRequest(url, Constants.TAG_REQUEST_LEAVE_TYPE, null, token, new SendRequestDeligate() {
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

    public static void postLeave(String token, int nodid, String type, HashMap<String, String> model, final GetRegisterControlerListener addLeaveListener) {
        String url = String.format(Constants.URL_REQUEST_LEAVEMISSION_POSTADD, nodid, type);
        if (!DingApplication.getInstance().isManager()) {
            url = String.format(Constants.URL_REQUEST_LEAVEMISSIONEMPLOYEE_POSTADD, nodid, type);
        }
        SendRequest getData = new SendRequest(url, Constants.TAG_REQUEST_LEAVE_POSTADD, model, new SendRequestDeligate() {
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
                addLeaveListener.onRegisterResultListener(error, message);
            }
        });
        getData.postAuthData(token);
    }

    public static void postAttendanceRequest(String token, int nodid,  HashMap<String, String> model, final GetRegisterControlerListener addLeaveListener) {
        String url = String.format(Constants.URL_REQUEST_ATTENDANCE_POSTADD, nodid);

        SendRequest getData = new SendRequest(url, Constants.TAG_REQUEST_ATTENDANCE_POSTADD, model, new SendRequestDeligate() {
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
                addLeaveListener.onRegisterResultListener(error, message);
            }
        });
        getData.postAuthData(token);
    }

    public static void getLeave(String token, int nodid, String type, long leaveid, final GetRegisterControlerListener addLeaveListener) {
        String url = String.format(Constants.URL_REQUEST_LEAVEMISSION_GETBYID, nodid, type, leaveid);
        if (!DingApplication.getInstance().isManager()) {
            url = String.format(Constants.URL_REQUEST_LEAVEMISSIONEMPLOYEE_GETBYID, nodid, type, leaveid);
        }
        GetRequest getData = new GetRequest(url, Constants.TAG_REQUEST_LEAVE_TYPE, null, token, new SendRequestDeligate() {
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
                addLeaveListener.onRegisterResultListener(error, message);
            }
        });

        getData.getData();
    }

    public static void putManagerLeave(String token, int nodeid, long requestId, String status, String desc, String type, final GetRegisterControlerListener employeeListListener) {
        String url = String.format(Constants.URL_REQUEST_LEAVEMISSION_PUT, nodeid, type, requestId);

        try {
            JSONObject obj = new JSONObject();
            obj.put("status", status);
            obj.put("description", desc);
            SendRequest getData = new SendRequest(url, Constants.TAG_REQUEST_LEAVE_PUT, obj, new SendRequestDeligate() {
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
            getData.putAuthData(token);
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    public static void getLiveDetaile(String token, int nodid, long employeeid, final GetRegisterControlerListener addLeaveListener) {
        String url = String.format(Constants.URL_MANAGER_GET_LIVEDETAILES, nodid,employeeid);
        if (!DingApplication.getInstance().isManager()){
            url = String.format(Constants.URL_EMPLOYEE_GET_LIVEDETAILES, nodid,employeeid);
        }
        GetRequest getData = new GetRequest(url, Constants.TAG_MANAGER_GET_LIVEDETAILE, null, token, new SendRequestDeligate() {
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
                addLeaveListener.onRegisterResultListener(error, message);
            }
        });

        getData.getData();
    }
}
