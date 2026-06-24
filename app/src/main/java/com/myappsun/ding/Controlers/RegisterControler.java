package com.myappsun.ding.Controlers;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.RestClassEnum;
import com.myappsun.ding.Model.SendImageProfile;
import com.myappsun.ding.Services.RestAPIListener;
import com.myappsun.ding.Services.RestClass;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.ParamsCreator;
import com.myappsun.ding.Utils.SaveLocalData;

import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by APPSUN101 on 2017-02-13.
 */

public class RegisterControler {

    public static void sendMobileInfo(String mobileNumber, final RestAPIListener privateCodeListener) {

        String url = Constants.URL_REGISTER_USER;
        HashMap<String, String> params = ParamsCreator.mobileInfoParams(mobileNumber);

        RestClass sendRegister = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_REGISTER_REQUEST, params,
                null, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                String sendMsg = AppHelper.createErrorMessage(message);
                privateCodeListener.Error(sendMsg, null);
            }

            @Override
            public void Success(String message, Object data) {
                String code = AppHelper.getValueFromJsonString(message, "private_code");
                privateCodeListener.Success(message, code);
            }
        });
        sendRegister.runApi();

    }

    public static void sendCallMobileInfo(String mobileNumber, final RestAPIListener privateCodeListener) {
        String url = Constants.URL_CALLREGISTER_USER;
        HashMap<String, String> params = ParamsCreator.mobileInfoParams(mobileNumber);
        RestClass restClass = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_CALLREGISTER_REQUEST, params,
                null, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                String sendMsg = AppHelper.createErrorMessage(message);
                privateCodeListener.Error(sendMsg, null);
            }

            @Override
            public void Success(String message, Object data) {
                String code = AppHelper.getValueFromJsonString(message, "private_code");
                privateCodeListener.Success(code, code);
            }
        });

        restClass.runApi();
    }

    public static void sendConfirmCode(String confirmCode, String privateCode, final GetRegisterControlerListener confirmListener) {
        String url = Constants.URL_ACTIVE_USER;

        HashMap<String, String> params = ParamsCreator.deviceInfoParams(confirmCode, privateCode);
        RestClass sendConfirmCode = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_CONFIRM_REQUEST, params,
                null, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                message = AppHelper.createErrorMessage(message);
                confirmListener.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                confirmListener.onRegisterResultListener(false, message);
            }
        });
        sendConfirmCode.runApi();

    }

    public static void sendDeviceInfo(final GetRegisterControlerListener infoLisener) {
        String url = Constants.URL_POST_DEVICE_INFO;
        String token = DingApplication.getInstance().getToken();
        HashMap<String, String> params = ParamsCreator.deviceInfoParams(null, null);
        RestClass sendDeviceInfo = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_CONFIRM_REQUEST, params,
                token, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                message = AppHelper.createErrorMessage(message);
                infoLisener.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                infoLisener.onRegisterResultListener(false, message);
            }
        });
        sendDeviceInfo.setHasRetoken(true);
        sendDeviceInfo.runApi();

    }

    public static void getUserInfo(final GetRegisterControlerListener infoLisener) {
        String url = Constants.URL_GETINFO_USER;
        url = url + ParamsCreator.getUserInfoQueryParam();
        String token = DingApplication.getInstance().getToken();
        RestClass getUserInfoReq = new RestClass(RestClassEnum.ACTION_GET, url, Constants.TAG_GETINFO_REQUEST,
                (Map<String, String>) null, token, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                infoLisener.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                Calendar cal = Calendar.getInstance();
                long mili = cal.getTimeInMillis();
                SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
                localData.setStringValue(PrefKeyName.LAST_UPDATE_USERINFO.toString(), String.valueOf(mili));
                infoLisener.onRegisterResultListener(false, message);
            }
        });
        getUserInfoReq.setHasRetoken(true);
        getUserInfoReq.runApi();

    }

    public static void getNewToken(final GetRegisterControlerListener tokenListener) {
        String url = Constants.URL_RETOKEN_USER;
        String imei = DingApplication.getInstance().getIMEICode();
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String updateKey = localData.getStringValue(PrefKeyName.UPDATE_KEY.toString());
        HashMap<String, String> params = ParamsCreator.getRetokrnParams(updateKey, imei);

        RestClass getNewTokenReq = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_RETOKEN_REQUEST, params, null,
                new RestAPIListener() {
                    @Override
                    public void Error(String message, Object data) {
                        tokenListener.onRegisterResultListener(true, message);
                    }

                    @Override
                    public void Success(String message, Object data) {
                        tokenListener.onRegisterResultListener(false, message);
                    }
                });
        getNewTokenReq.runApi();

    }

    public static void sendSupportMessge(final GetRegisterControlerListener tokenListener) {
        String url = Constants.URL_CALLSUPPORT_USER;
        String token = DingApplication.getInstance().getToken();
        RestClass sendSupportReq = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_CALL_SUPPORT, (Map<String, String>) null,
                token, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                message = AppHelper.createErrorMessage(message);
                tokenListener.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                tokenListener.onRegisterResultListener(false, message);
            }
        });
        sendSupportReq.setHasRetoken(true);
        sendSupportReq.runApi();

    }

    public static void sendLogOut(final GetRegisterControlerListener tokenListener) {
        String url = Constants.URL_LOGOUT_USER;
        String token = DingApplication.getInstance().getToken();
        RestClass getLogoutRea = new RestClass(RestClassEnum.ACTION_GET, url, Constants.TAG_LOGOUT, (Map<String, String>) null,
                token, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                message = AppHelper.createErrorMessage(message);
                tokenListener.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                tokenListener.onRegisterResultListener(false, message);
            }

        });
        getLogoutRea.setHasRetoken(true);
        getLogoutRea.runApi();
    }

    public static void sendPushToken(boolean isEnableds, String fcmtoken, final GetRegisterControlerListener tokenListener) {
        String url = Constants.URL_SEND_TOKEN_NOTIFICATION;
        JSONObject obj = ParamsCreator.getPushNotifParams(isEnableds, fcmtoken);
        String token = DingApplication.getInstance().getToken();
        RestClass getLogoutRea = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_SEND_TOKEN_NOTIFICATION,
                obj, token, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                tokenListener.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                tokenListener.onRegisterResultListener(false, message);
            }

        });
        getLogoutRea.setHasRetoken(true);
        getLogoutRea.runApi();
    }

    public static void sendTelegramStatus(boolean isEnabled, final GetRegisterControlerListener listent) {
        String url = Constants.URL_POST_TELEGRAM_STATUS;
        String token = DingApplication.getInstance().getToken();
        JSONObject obj = ParamsCreator.sendSwichableValueParams(isEnabled);

        RestClass sendTelegramReq = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_POST_TELEGRAM_STATUS,
                obj, token, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                message = AppHelper.createErrorMessage(message);
                listent.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                listent.onRegisterResultListener(false, message);
            }

        });
        sendTelegramReq.setHasRetoken(true);
        sendTelegramReq.runApi();
    }

    public static void sendDailyNotifStatus(boolean isEnabled, final GetRegisterControlerListener listent) {
        String url = Constants.URL_POST_DAILYNOTIF_STATUS;
        String token = DingApplication.getInstance().getToken();
        JSONObject obj = ParamsCreator.sendSwichableValueParams(isEnabled);

        RestClass sendDailyNotifReq = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_POST_DAILYNOTIF_STATE,
                obj, token, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                message = AppHelper.createErrorMessage(message);
                listent.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                listent.onRegisterResultListener(false, message);
            }

        });
        sendDailyNotifReq.setHasRetoken(true);
        sendDailyNotifReq.runApi();
    }

    public static void sendReminderNotifStatus(int nodeid, boolean isEnabled, final GetRegisterControlerListener listent) {
        String url = String.format(Constants.URL_POST_REMINCER_STATUS, nodeid);
        String token = DingApplication.getInstance().getToken();
        JSONObject obj = ParamsCreator.sendSwichableValueParams(isEnabled);


        RestClass sendReminderNotifReq = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_POST_REMINDER_STATE,
                obj, token, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                message = AppHelper.createErrorMessage(message);
                listent.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                listent.onRegisterResultListener(false, message);
            }

        });
        sendReminderNotifReq.setHasRetoken(true);
        sendReminderNotifReq.runApi();
    }

    public static void sendAcceptTos(final GetRegisterControlerListener tokenListener) {
        String url = Constants.URL_POST_TOS;
        String token = DingApplication.getInstance().getToken();
        RestClass sendAcceptTosReq = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_POST_TOS,
                new JSONObject(), token, new RestAPIListener() {
            @Override
            public void Error(String message, Object data) {
                message = AppHelper.createErrorMessage(message);
                tokenListener.onRegisterResultListener(true, message);
            }

            @Override
            public void Success(String message, Object data) {
                tokenListener.onRegisterResultListener(false, message);
            }
        });
        sendAcceptTosReq.setHasRetoken(true);
        sendAcceptTosReq.runApi();
    }

    public static void sendAppMode(String nodeid, String mode, final GetRegisterControlerListener tokenListener) {
        String url = String.format(Constants.URL_PUT_APP_MODE, nodeid);
        JSONObject obj = ParamsCreator.sendModeParams(mode);
        String token = DingApplication.getInstance().getToken();
        try {
            RestClass sendAppModeReq = new RestClass(RestClassEnum.ACTION_PUT, url, Constants.TAG_PUT_CHANGE_APP_MODE, obj,
                    token, new RestAPIListener() {
                @Override
                public void Error(String message, Object data) {
                    if (DingApplication.getInstance().isManager()) {
                        if (message.contains("neterror") || message.contains("timeouterror") ||
                                message.contains("servererror")) {
                            AppHelper.isNet = true;
                            AppHelper.showRefreshNet();
                            return;
                        }
                    } else {
                        message = AppHelper.createErrorMessage(message);
                    }
                    AppHelper.isNet = false;
                    tokenListener.onRegisterResultListener(true, message);
                }

                @Override
                public void Success(String message, Object data) {
                    AppHelper.isNet = false;
                    tokenListener.onRegisterResultListener(false, message);
                }

            });
            sendAppModeReq.setHasRetoken(true);
            sendAppModeReq.runApi();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    public static void sendProfileImage(SendImageProfile model, final GetRegisterControlerListener tokenListener) {
        String url = Constants.URL_POST_USER_PROFILE_IMAGE;
        JSONObject obj = (new GsonHelper<SendImageProfile>()).convertToJson(model);
        String token = DingApplication.getInstance().getToken();
        try {
            RestClass sendAppModeReq = new RestClass(RestClassEnum.ACTION_POST, url, Constants.TAG_POST_USER_PROFILE_IMAGE, obj,
                    token, new RestAPIListener() {
                @Override
                public void Error(String message, Object data) {
                    if (DingApplication.getInstance().isManager()) {
                        if (message.contains("neterror") || message.contains("timeouterror") ||
                                message.contains("servererror")) {
                            AppHelper.isNet = true;
                            AppHelper.showRefreshNet();
                            return;
                        }
                    } else {
                        message = AppHelper.createErrorMessage(message);
                    }
                    AppHelper.isNet = false;
                    tokenListener.onRegisterResultListener(true, message);
                }

                @Override
                public void Success(String message, Object data) {
                    AppHelper.isNet = false;
                    tokenListener.onRegisterResultListener(false, message);
                }

            });
            sendAppModeReq.setHasRetoken(true);
            sendAppModeReq.runApi();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }
}
