package com.myappsun.ding.Services;

import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Model.AuthModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;


public class SendRequest {

    protected final String baseUrl = DingApplication.getInstance().getBaseUrl(0);
    private String secondUrl;
    private final static String TAG = "VOLLEY-DING";
    private String TAG_JSON_REQ = "json_obj_req";
    private Map<String, String> params;
    private SendRequestDeligate listener = null;
    private JSONObject paramsObj;
    private static final String ACTIOB_POST = "post", ACTION_PUT = "put", ACTION_AUTH_POST = "authpost", PUT_AUTH_ATTENDANCE = "authattendance";
    private String ServiceAction;

    private AttendanceResult listenerAttendance = null;

    public SendRequest(String secondUrl, String TAG_JSON_REQ, Map<String, String> params,
                       final SendRequestDeligate listener) {
        this.secondUrl = secondUrl;
        this.TAG_JSON_REQ = TAG_JSON_REQ;
        this.params = params;
        this.listener = listener;
    }

    public SendRequest(String secondUrl, String TAG_JSON_REQ, JSONObject params,
                       final SendRequestDeligate listener) {
        this.secondUrl = secondUrl;
        this.TAG_JSON_REQ = TAG_JSON_REQ;
        this.paramsObj = params;
        this.listener = listener;
    }
    public SendRequest(String secondUrl, String TAG_JSON_REQ, JSONObject params,
                       final AttendanceResult listener) {
        this.secondUrl = secondUrl;
        this.TAG_JSON_REQ = TAG_JSON_REQ;
        this.paramsObj = params;
        this.listenerAttendance = listener;
    }

    private void getRetoken(final String token, final String url) {
        AppHelper.reTokenCount = AppHelper.reTokenCount + 1;
        if (AppHelper.reTokenCount > 3) {
            AppHelper.cleareRegisterData();
            if (listener == null){
                listenerAttendance.getAttendanceResult(true, "logout",0);
            }else{
                listener.onSendRequestListener(true, "logout");
            }

        } else {
            final SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            RegisterControler.getNewToken( new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try{
                        if (!error) {
                            DingApplication.getInstance().cleareImageLoderInstance();
                            AuthModel model = (new GsonHelper<AuthModel>()).ConvertStringToModel(message, AuthModel.class);
                            localData.setStringValue(PrefKeyName.TOKEN_STRING.toString(), model.getToken());
                            localData.setStringValue(PrefKeyName.UPDATE_KEY.toString(), model.getUpdate_key());
                            localData.setStringValue(PrefKeyName.EXPIRE_DATE.toString(), model.getExpiry());
                            localData.setBooleanValue(PrefKeyName.LOGIN_STATE.toString(), true);
                            if (ServiceAction.equals(ACTIOB_POST)) {
                                post();
                            } else if (ServiceAction.equals(ACTION_AUTH_POST)) {
                                AppHelper.reTokenCount = 0;
                                postAuth(model.getToken());
                            } else if (ServiceAction.equals(ACTION_PUT)) {
                                AppHelper.reTokenCount = 0;
                                putAuth(model.getToken());
                            } else {
                                AppHelper.reTokenCount = 0;
                                putAuthAttenDance(model.getToken(), url);
                            }
                        } else {
                            listener.onSendRequestListener(true, message);
                        }
                    }catch (Exception ex){
                        ex.printStackTrace();
                    }

                }
            });
        }

    }

    public void postData() {
        ServiceAction = ACTIOB_POST;
        post();
    }

    private void post() {
        String address = baseUrl + secondUrl;
        JSONObject parameters;
        if (params != null) {
            parameters = new JSONObject(params);
        } else {
            parameters = paramsObj;
        }

        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.POST,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                            listener.onSendRequestListener(false, response.toString());
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
                    VolleyError newerror = new VolleyError(new String(volleyError.networkResponse.data));
                    if (volleyError.networkResponse.statusCode == 429) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.request_denied_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 444) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.no_data_available_error_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 403) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.access_denied_request_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 500) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 412) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.lastdata_incomplete_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 409) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.lastdata_equal_current_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 428) {
                        listener.onSendRequestListener(true, "toserror");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 401) {
                        getRetoken("", "");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 423) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.process_denied_request_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 410) {
                        listener.onSendRequestListener(true, "resetnodes");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 416) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addrequest_error_416));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 406) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_406));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));

                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 400) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_400));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 417) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_417));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 405) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_405));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    VolleyError error = new VolleyError(new String(volleyError.networkResponse.data));
                    volleyError = error;
                } else {
                    if (volleyError.getMessage() != null && volleyError.getMessage().contains("authentication")) {
                        getRetoken("", "");
                        return;
                    }
                }
                String message = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                if (volleyError instanceof NetworkError) {
                    message = "neterror";
                } else if (volleyError instanceof ServerError) {
                    message = "servererror";
                } else if (volleyError instanceof AuthFailureError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof ParseError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                } else if (volleyError instanceof NoConnectionError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof TimeoutError) {
                    message = "timeouterror";
                }
                listener.onSendRequestListener(true, message);
            }
        });

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, TAG_JSON_REQ);
    }

    public void postAuthData(final String token) {

        ServiceAction = ACTION_AUTH_POST;
        postAuth(token);
    }

    private void postAuth(final String token) {
        String address = baseUrl + secondUrl;

        JSONObject parameters;
        if (params != null) {
            parameters = new JSONObject(params);
        } else {
            parameters = paramsObj;
            Log.d("jsonString", paramsObj.toString());
        }
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.POST,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        listener.onSendRequestListener(false, response.toString());
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
                    VolleyError newerror = new VolleyError(new String(volleyError.networkResponse.data));
                    if (volleyError.networkResponse.statusCode == 429) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.request_denied_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 444) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.no_data_available_error_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 403) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.access_denied_request_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 500) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 412) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.lastdata_incomplete_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 409) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.lastdata_equal_current_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 428) {
                        listener.onSendRequestListener(true, "toserror");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 401) {
                        getRetoken(token, "");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 423) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.process_denied_request_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 410) {
                        listener.onSendRequestListener(true, "resetnodes");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 416) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addrequest_error_416));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 406) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_406));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));

                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 417) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_417));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 400) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_400));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 405) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_405));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    VolleyError error = new VolleyError(new String(volleyError.networkResponse.data));
                    volleyError = error;

                } else {
                    if (volleyError.getMessage() != null && volleyError.getMessage().contains("authentication")) {
                        getRetoken(token, "");
                        return;
                    }
                }
                String message = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                if (volleyError instanceof NetworkError) {
                    message = "neterror";
                } else if (volleyError instanceof ServerError) {
                    message = "servererror";
                } else if (volleyError instanceof AuthFailureError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof ParseError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                } else if (volleyError instanceof NoConnectionError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof TimeoutError) {
                    message = "timeouterror";
                }
                listener.onSendRequestListener(true, message);
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> params = new HashMap<String, String>();
                params.put("Content-Type", "application/json");
                params.put("authorization", "Bearer " + token);

                return params;
            }
        };

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, TAG_JSON_REQ);
    }

    public void putAuthData(final String token) {
        ServiceAction = ACTION_PUT;

        putAuth(token);
    }

    private void putAuth(final String token) {
        String address = baseUrl + secondUrl;

        JSONObject parameters;
        if (params != null) {
            parameters = new JSONObject(params);
        } else {
            parameters = paramsObj;
            Log.d("jsonString", paramsObj.toString());
        }
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.PUT,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        listener.onSendRequestListener(false, response.toString());
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
                    VolleyError newerror = new VolleyError(new String(volleyError.networkResponse.data));
                    if (volleyError.networkResponse.statusCode == 429) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.request_denied_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 444) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.no_data_available_error_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 500) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 403) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.access_denied_request_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 412) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.lastdata_incomplete_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 409) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.lastdata_equal_current_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 428) {
                        listener.onSendRequestListener(true, "toserror");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 401) {
                        getRetoken(token, "");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 423) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.process_denied_request_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 410) {
                        listener.onSendRequestListener(true, "resetnodes");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 416) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addrequest_error_416));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 406) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_406));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));

                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 417) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_417));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 400) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_400));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 405) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_405));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    VolleyError error = new VolleyError(new String(volleyError.networkResponse.data));
                    volleyError = error;
                } else {
                    if (volleyError.getMessage() != null && volleyError.getMessage().contains("authentication")) {
                        getRetoken(token, "");
                        return;
                    }
                }
                String message = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                if (volleyError instanceof NetworkError) {
                    message = "neterror";
                } else if (volleyError instanceof ServerError) {
                    message = "servererror";
                } else if (volleyError instanceof AuthFailureError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof ParseError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                } else if (volleyError instanceof NoConnectionError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof TimeoutError) {
                    message = "timeouterror";
                }
                listener.onSendRequestListener(true, message);
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> params = new HashMap<String, String>();
                params.put("Content-Type", "application/json");
                params.put("authorization", "Bearer " + token);

                return params;
            }
        };

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, TAG_JSON_REQ);
    }

    public void putAuthDataAttendance(final String token, final String url) {
        ServiceAction = PUT_AUTH_ATTENDANCE;
        putAuthAttenDance(token, url);
    }

    private void putAuthAttenDance(final String token, final String url) {

        String address = url + secondUrl;

        JSONObject parameters;
        if (params != null) {
            parameters = new JSONObject(params);
        } else {
            parameters = paramsObj;
            Log.d("jsonString", paramsObj.toString());
        }
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.POST,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        listenerAttendance.getAttendanceResult(false, response.toString(),0);
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
                    VolleyError newerror = new VolleyError(new String(volleyError.networkResponse.data));
                    if (volleyError.networkResponse.statusCode == 429) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.request_denied_msg),429);
                        else {
                            listenerAttendance.getAttendanceResult(true,convertTochar(newerror.getMessage()), 429);
                        }
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 403) {

                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.access_denied_request_msg),403);
                        else
                            listenerAttendance.getAttendanceResult(true,convertTochar(newerror.getMessage()),403);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 412) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("/","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.lastdata_incomplete_msg),412);
                        else
                            listenerAttendance.getAttendanceResult(true,convertTochar(newerror.getMessage()),412);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 500) {
                        try{
                            if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                                listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg),500);
                            else
                                listenerAttendance.getAttendanceResult(true, convertTochar(newerror.getMessage()),500);
                            return;
                        }catch (Exception ex){
                            ex.printStackTrace();
                        }

                    }
                    if (volleyError.networkResponse.statusCode == 409) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.lastdata_equal_current_msg),409);
                        else
                            listenerAttendance.getAttendanceResult(true,convertTochar(newerror.getMessage()),409);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 444) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.no_data_available_error_msg),444);
                        else
                            listenerAttendance.getAttendanceResult(true, convertTochar(newerror.getMessage()),444);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 428) {
                        listenerAttendance.getAttendanceResult(true, "toserror",428);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 401) {
                        getRetoken(token, url);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 423) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.process_denied_request_msg),423);
                        else
                            listenerAttendance.getAttendanceResult(true,convertTochar(newerror.getMessage()),423);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 410) {
                        listenerAttendance.getAttendanceResult(true, "resetnodes",410);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 416) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addrequest_error_416),416);
                        else
                            listenerAttendance.getAttendanceResult(true,convertTochar(newerror.getMessage()),416);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 406) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_406),406);
                        else
                            listenerAttendance.getAttendanceResult(true,convertTochar(newerror.getMessage()),406);

                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 417) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_417),417);
                        else
                            listenerAttendance.getAttendanceResult(true,convertTochar(newerror.getMessage()),417);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 400) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_400),400);
                        else
                            listenerAttendance.getAttendanceResult(true, convertTochar(newerror.getMessage()),400);
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 405) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listenerAttendance.getAttendanceResult(true, DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_405),405);
                        else
                            listenerAttendance.getAttendanceResult(true, convertTochar(newerror.getMessage()),405);
                        return;
                    }
                    VolleyError error = new VolleyError(new String(volleyError.networkResponse.data));
                    volleyError = error;
                } else {
                    if (volleyError.getMessage() != null && volleyError.getMessage().contains("authentication")) {
                        getRetoken(token, url);
                        return;
                    }
                }

                String message = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                if (volleyError instanceof NetworkError) {
                    message = "neterror";
                } else if (volleyError instanceof ServerError) {
                    message = "servererror";
                } else if (volleyError instanceof AuthFailureError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof ParseError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                } else if (volleyError instanceof NoConnectionError) {
                    message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof TimeoutError) {
                    message = "timeouterror";
                }
                listenerAttendance.getAttendanceResult(true, message,500);
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> params = new HashMap<String, String>();
                params.put("Content-Type", "application/json");
                params.put("authorization", "Bearer " + token);

                return params;
            }
        };

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, TAG_JSON_REQ);
    }

    private String convertTochar(String uniCode){
        try{
            uniCode = uniCode.replace("\"","");
            String total = "";
            String[] str = uniCode.split(" ");
            for (int j = 0; j < str.length;j++){
                String conv = str[j].replace("\\","");
                String[] arr = conv.split("u");
                String text = "";
                for(int i = 1; i < arr.length; i++){
                    if (arr[i].contains("/")){
                        String k  = arr[i].replace("/","");
                        int hexVal = Integer.parseInt(k, 16);
                        text += (char)hexVal + "/";
                    }else{
                        String hh = arr[i].replace("!","");
                        int hexVal = Integer.parseInt(hh, 16);
                        text += (char)hexVal;
                    }

                }
                total = total + text + " ";
            }

            return total;
        }catch(Exception ex){
            return uniCode;
        }

    }
}
