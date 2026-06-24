package com.myappsun.ding.Services;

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

/**
 * Created by APPSUN101 on 2017-02-13.
 */

public class GetRequest {
    protected final String baseUrl = DingApplication.getInstance().getBaseUrl(0);
    private String secondUrl;
    private final static String TAG = "VOLLEY-DING";
    private String TAG_JSON_REQ = "json_obj_req";
    private Map<String, String> params;
    private SendRequestDeligate listener = null;
    private String token;
    private static final String ACTIOB_GET = "get", ACTION_REMOVE = "remove", ACTION_AUTH_GET = "authget";
    private String ServiceAction;


    public GetRequest(String secondUrl, String TAG_JSON_REQ, Map<String, String> params, String token,
                      final SendRequestDeligate listener) {
        this.secondUrl = secondUrl;
        this.TAG_JSON_REQ = TAG_JSON_REQ;
        this.params = params;
        this.listener = listener;
        this.token = token;
    }

    private void getRetoken() {
        AppHelper.reTokenCount = AppHelper.reTokenCount + 1;
        if (AppHelper.reTokenCount > 3) {
            AppHelper.reTokenCount = 0;
            AppHelper.cleareRegisterData();
            listener.onSendRequestListener(true, "logout");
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
                            token = model.getToken();
                            if (ServiceAction.equals(ACTIOB_GET)) {
                                AppHelper.reTokenCount = 0;
                                get();
                            } else {
                                AppHelper.reTokenCount = 0;
                                remove();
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

    public void getData() {
        ServiceAction = ACTIOB_GET;
        get();
    }

    private void get() {
        String address = baseUrl + secondUrl;
        JSONObject parameters = null;
        if (params != null)
            parameters = new JSONObject(params);
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(Request.Method.GET,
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
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty()
                                || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.request_denied_msg));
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
                    if (volleyError.networkResponse.statusCode == 428) {

                        listener.onSendRequestListener(true, "toserror");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 410) {
                        listener.onSendRequestListener(true, "resetnodes");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 401) {
                        getRetoken();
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
                    if (volleyError.networkResponse.statusCode == 423) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.process_denied_request_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 424) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.item_is_used_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 416) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.addrequest_error_416));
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
                        getRetoken();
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

    public void removeData() {
        ServiceAction = ACTION_REMOVE;
        remove();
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
                    if (volleyError.networkResponse.statusCode == 400) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.service_error_400));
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
                    if (volleyError.networkResponse.statusCode == 428) {
                        listener.onSendRequestListener(true, "toserror");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 410) {
                        listener.onSendRequestListener(true, "resetnodes");
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 401) {
                        getRetoken();
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 423) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.process_denied_request_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    if (volleyError.networkResponse.statusCode == 424) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.item_is_used_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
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
                    if (volleyError.networkResponse.statusCode == 500) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.try_again_msg));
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
                    if (volleyError.networkResponse.statusCode == 444) {
                        if (newerror.getMessage() == null || newerror.getMessage().isEmpty() || newerror.getMessage().replace("\"","").isEmpty())
                            listener.onSendRequestListener(true, DingApplication.getInstance().getContext().getResources().getString(R.string.no_data_available_error_msg));
                        else
                            listener.onSendRequestListener(true, convertTochar(newerror.getMessage()));
                        return;
                    }
                    VolleyError error = new VolleyError(new String(volleyError.networkResponse.data));
                    volleyError = error;
                } else {
                    if (volleyError.getMessage() != null && volleyError.getMessage().contains("authentication")) {
                        getRetoken();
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

    private String convertTochar(String uniCode){
        uniCode = uniCode.replace("\"","").replace("!","");
        try{
            String total = "";
            String[] str = uniCode.split(" ");
            for (int j = 0; j < str.length;j++){
                String conv = str[j].replace("\\","");
                String[] arr = conv.split("u");
                String text = "";
                for(int i = 1; i < arr.length; i++){
                    if(arr[i].contains(".")){
                        String p  = arr[i].replace(".","");
                        if (p.contains("/")){
                            String k  = p.replace("/","");
                            int hexVal = Integer.parseInt(k, 16);
                            text += (char)hexVal + "/";
                        }else{
                            int hexVal = Integer.parseInt(p, 16);
                            text += (char)hexVal;
                        }
                    }else{
                        if (arr[i].contains("/")){
                            String k  = arr[i].replace("/","");
                            int hexVal = Integer.parseInt(k, 16);
                            text += (char)hexVal + "/";
                        }else{
                            int hexVal = Integer.parseInt(arr[i], 16);
                            text += (char)hexVal;
                        }
                    }


                }
                total = total + text + " ";
            }

            return total;
        }catch (Exception ex){
            return uniCode;
        }
    }

}
