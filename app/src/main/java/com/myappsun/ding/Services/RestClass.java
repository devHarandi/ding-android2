package com.myappsun.ding.Services;

import androidx.annotation.Nullable;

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
import com.myappsun.ding.Enums.RestClassEnum;
import com.myappsun.ding.Model.AuthModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RestClass {
    protected final String baseUrl = DingApplication.getInstance().getBaseUrl(0);
    private String secondUrl;
    private final static String TAG = "VOLLEY-DING";
    private String tagRequest = "json_obj_req";
    private Map<String, String> params;
    private String token;
    private int ServiceAction;
    private RestAPIListener deligate;
    private boolean hasRetoken = false;
    private int attendanceCode = 500;
    private JSONObject jsonParams;

    /**
     * Constructor for RestClass
     *
     * @param type      Int Type of request can be POST,GET,DELETE,PUT {@link RestClassEnum}
     * @param secondUrl String. The URL of Api that add to base URL
     * @param tag       String. A Tag of the Request
     * @param params    Map<String, String> Request Parameters
     * @param token     Nullabe String. Token for auth. can be null
     * @param deligate  RestAPIListener delegate for return result{@link RestAPIListener}
     */
    public RestClass(int type, String secondUrl, String tag,@Nullable Map<String, String> params, @Nullable String token,
                     final RestAPIListener deligate) {
        this.ServiceAction = type;
        this.deligate = deligate;
        this.token = token;
        this.params = params;
        this.tagRequest = tag;
        this.secondUrl = secondUrl;
    }

    /**
     * Constructor for RestClass
     *
     * @param type      Int Type of request can be POST,GET,DELETE,PUT {@link RestClassEnum}
     * @param secondUrl String. The URL of Api that add to base URL
     * @param tag       String. A Tag of the Request
     * @param params    JSONObject Request Parameters
     * @param token     Nullabe String. Token for auth. can be null
     * @param deligate  RestAPIListener delegate for return result{@link RestAPIListener}
     */
    public RestClass(int type, String secondUrl, String tag, @Nullable JSONObject params, @Nullable String token,
                     final RestAPIListener deligate) {
        this.ServiceAction = type;
        this.deligate = deligate;
        this.token = token;
        this.jsonParams = params;
        this.tagRequest = tag;
        this.secondUrl = secondUrl;
    }

    public boolean isHasRetoken() {
        return hasRetoken;
    }

    public void setHasRetoken(boolean hasRetoken) {
        this.hasRetoken = hasRetoken;
    }

    public int getAttendanceCode() {
        return attendanceCode;
    }

    public void setAttendanceCode(int attendanceCode) {
        this.attendanceCode = attendanceCode;
    }

    public void runApi() {
        switch (ServiceAction) {
            case RestClassEnum.ACTION_GET:
                if (token != null && !token.isEmpty()) {
                    getAuth();
                } else {
                    get();
                }
                break;
            case RestClassEnum.ACTION_POST:
                if (null != token && !token.isEmpty()) {
                    postAuth();
                } else {
                    post();
                }
                break;
            case RestClassEnum.ACTION_PUT:
                put();
                break;
            case RestClassEnum.ACTION_DELETE:
                remove();
                break;
        }
    }

    private void getAuth() {
        String address = baseUrl + secondUrl;
        JSONObject parameters = null;
        if (params != null) {
            parameters = new JSONObject(params);
        } else {
            if (jsonParams != null) {
                parameters = jsonParams;
            }
        }
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.GET,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        deligate.Success(response.toString(), null);
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                deligate.Error(errorMessage(volleyError), attendanceCode);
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

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, tagRequest);
    }

    private void get() {
        String address = baseUrl + secondUrl;
        JSONObject parameters = null;
        if (params != null) {
            parameters = new JSONObject(params);
        } else {
            if (jsonParams != null) {
                parameters = jsonParams;
            }
        }
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.GET,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        deligate.Success(response.toString(), null);
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                deligate.Error(errorMessage(volleyError), attendanceCode);
            }
        });

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, tagRequest);
    }

    private void remove() {
        String address = baseUrl + secondUrl;
        JSONObject parameters = null;
        if (params != null)
            parameters = new JSONObject(params);
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.DELETE,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        deligate.Success(response.toString(), attendanceCode);
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                deligate.Error(errorMessage(volleyError), attendanceCode);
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

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, tagRequest);
    }

    private String errorMessage(VolleyError volleyError) {
        String resultMessage = "";
        if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
            VolleyError newerror = new VolleyError(new String(volleyError.networkResponse.data));
            switch (volleyError.networkResponse.statusCode) {
                case 429:
                    attendanceCode = 429;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty()
                            || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.request_denied_msg);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 412:
                    attendanceCode = 412;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.lastdata_incomplete_msg);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 400:
                    attendanceCode = 400;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_400);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 444:
                    attendanceCode = 444;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.no_data_available_error_msg);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 403:
                    attendanceCode = 403;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.access_denied_request_msg);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 428:
                    attendanceCode = 428;
                    resultMessage = "toserror";
                    break;
                case 401:
                    attendanceCode = 401;
                    if (hasRetoken)
                        getRetoken();
                    break;
                case 410:
                    attendanceCode = 410;
                    resultMessage = "resetnodes";
                    break;
                case 417:
                    attendanceCode = 417;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_417);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 406:
                    attendanceCode = 406;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.addding_error_406);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 423:
                    attendanceCode = 423;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.process_denied_request_msg);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 424:
                    attendanceCode = 424;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.item_is_used_msg);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 500:
                    attendanceCode = 500;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 416:
                    attendanceCode = 416;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.addrequest_error_416);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
                case 405:
                    attendanceCode = 405;
                    if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"", "").isEmpty())
                        resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_405);
                    else
                        resultMessage = convertTochar(newerror.getMessage());
                    break;
            }

            VolleyError error = new VolleyError(new String(volleyError.networkResponse.data));
            volleyError = error;

        } else {
            if (volleyError.getMessage() != null && volleyError.getMessage().contains("authentication")) {
                if (hasRetoken)
                    getRetoken();
                return "";
            }
            if (resultMessage == null || resultMessage.isEmpty()) {
                resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                if (volleyError instanceof NetworkError) {
                    resultMessage = "neterror";
                } else if (volleyError instanceof ServerError) {
                    resultMessage = "servererror";
                } else if (volleyError instanceof AuthFailureError) {
                    resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof ParseError) {
                    resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg);
                } else if (volleyError instanceof NoConnectionError) {
                    resultMessage = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                } else if (volleyError instanceof TimeoutError) {
                    resultMessage = "timeouterror";
                }
            }
        }


        return resultMessage;
    }

    private void getRetoken() {
        AppHelper.reTokenCount = AppHelper.reTokenCount + 1;
        if (AppHelper.reTokenCount > 3) {
            AppHelper.reTokenCount = 0;
            AppHelper.cleareRegisterData();
            deligate.Error("logout", attendanceCode);
        } else {
            final SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            RegisterControler.getNewToken(new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        if (!error) {
                            DingApplication.getInstance().cleareImageLoderInstance();
                            AuthModel model = (new GsonHelper<AuthModel>()).ConvertStringToModel(message, AuthModel.class);
                            localData.setStringValue(PrefKeyName.TOKEN_STRING.toString(), model.getToken());
                            localData.setStringValue(PrefKeyName.UPDATE_KEY.toString(), model.getUpdate_key());
                            localData.setStringValue(PrefKeyName.EXPIRE_DATE.toString(), model.getExpiry());
                            localData.setBooleanValue(PrefKeyName.LOGIN_STATE.toString(), true);
                            token = model.getToken();
                            AppHelper.reTokenCount = 0;
                            runApi();
                        } else {
                            deligate.Error(message, attendanceCode);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }

    private void post() {
        String address = baseUrl + secondUrl;
        JSONObject parameters;
        if (params != null) {
            parameters = new JSONObject(params);
        } else {
            parameters = jsonParams;
        }

        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.POST,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        deligate.Success(response.toString(), attendanceCode);
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                deligate.Error(errorMessage(volleyError), attendanceCode);
            }
        });

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, tagRequest);
    }

    private void postAuth() {
        String address = baseUrl + secondUrl;
        JSONObject parameters;
        if (params != null) {
            parameters = new JSONObject(params);
        } else {
            parameters = jsonParams;
        }

        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.POST,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        deligate.Success(response.toString(), attendanceCode);
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                deligate.Error(errorMessage(volleyError), attendanceCode);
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
        ;

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, tagRequest);
    }

    private void put() {
        String address = baseUrl + secondUrl;
        JSONObject parameters;
        if (params != null) {
            parameters = new JSONObject(params);
        } else {
            parameters = jsonParams;
        }

        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.PUT,
                address, parameters,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        deligate.Success(response.toString(), attendanceCode);
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError volleyError) {
                deligate.Error(errorMessage(volleyError), attendanceCode);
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
        ;

        DingApplication.getInstance().addToRequestQueue(jsonObjReq, tagRequest);
    }

    private String convertTochar(String uniCode) {
        uniCode = uniCode.replace("\"", "").replace("!", "");
        try {
            String total = "";
            String[] str = uniCode.split(" ");
            for (int j = 0; j < str.length; j++) {
                String conv = str[j].replace("\\", "");
                String[] arr = conv.split("u");
                String text = "";
                for (int i = 1; i < arr.length; i++) {
                    if (arr[i].contains(".")) {
                        String p = arr[i].replace(".", "");
                        if (p.contains("/")) {
                            String k = p.replace("/", "");
                            int hexVal = Integer.parseInt(k, 16);
                            text += (char) hexVal + "/";
                        } else {
                            int hexVal = Integer.parseInt(p, 16);
                            text += (char) hexVal;
                        }
                    } else {
                        if (arr[i].contains("/")) {
                            String k = arr[i].replace("/", "");
                            int hexVal = Integer.parseInt(k, 16);
                            text += (char) hexVal + "/";
                        } else {
                            int hexVal = Integer.parseInt(arr[i], 16);
                            text += (char) hexVal;
                        }
                    }


                }
                total = total + text + " ";
            }

            return total;
        } catch (Exception ex) {
            return uniCode;
        }
    }
}
