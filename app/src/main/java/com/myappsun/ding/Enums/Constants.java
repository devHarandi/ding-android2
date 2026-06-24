package com.myappsun.ding.Enums;

import com.myappsun.ding.R;

/**
 * Created by APPSUN101 on 2017-02-19.
 */

public class Constants {
    //API Type

    //MODE TYPE
    public static String MODE_SIMPLE = "simple";
    public static String MODE_ADVANCE = "advanced";
    //TYPE OF ATTENDANCE WEATHER
    public static String SUNNY_WEATHER = "sunny";
    public static String CLELAR_WEATHER = "clear";
    public static String RAINY_WEATHER = "rainy";
    public static String SCATTERED_RAINY_WEATHER = "scattered_rainy";
    public static String CLOUDY_WEATHER = "cloudy";
    public static String MOSTLY_CLOUDY_WEATHER = "mostly_cloudy";
    public static String PARTLY_CLOUDY_WEATHER = "partly_cloudy";
    public static String WINDY_WEATHER = "windy";
    public static String SNOWY_WEATHER = "snowy";
    public static String STORMY_WEATHER = "stormy";
    public static String FOGGY_WEATHER = "foggy";
    //ICON OF ATTENDANCE WEATHER
    public static int SUNNY_ICON = R.drawable.ic_whether_sunny;
    public static int CLELAR_ICON = R.drawable.ic_weather_clear;
    public static int RAINY_ICON = R.drawable.ic_weather_rain;
    public static int SCATTERED_RAINY_ICON = R.drawable.ic_weather_sprinkle;
    public static int CLOUDY_ICON = R.drawable.ic_weather_cloudy;
    public static int MOSTLY_CLOUDY_ICON = R.drawable.ic_weather_cloudy;
    public static int PARTLY_CLOUDY_ICON = R.drawable.ic_weather_cloudy;
    public static int WINDY_ICON = R.drawable.ic_weather_windy;
    public static int SNOWY_ICON = R.drawable.ic_weather_snowy;
    public static int STORMY_ICON = R.drawable.ic_weather_stormy;
    public static int FOGGY_ICON = R.drawable.ic_weather_foggy;
    //TYPE OF USER INFO
    public static String NODE_TYPE_OWNER = "owner";
    public static String NODE_TYPE_INVITED = "invited";
    public static String NODE_TYPE_ACTIVATED = "activated";
    public static String NODE_TYPE_ACCEPTED = "accepted";
    // EMPLOYEE ANSWERS TO INVITE
    public static String EMPLOYEE_ACTION_ACCEPT = "accepted";
    public static String EMPLOYEE_ACTION_REJECT = "rejected";
    public static String EMPLOYEE_ACTION_INVITE = "invited";
    public static String EMPLOYEE_ACTION_ACTIVE = "activated";
    // REQUEST TAG CONSTANT
    public static String TAG_RETOKEN_REQUEST = "RETOKEN_REQUEST";
    public static String TAG_GETINFO_REQUEST = "GETINFO_REQ";
    public static String TAG_CONFIRM_REQUEST = "CONFIRM_REQUEST";
    public static String TAG_REGISTER_REQUEST = "REGISTER_REQUEST";
    public static String TAG_CALLREGISTER_REQUEST = "CALL_REGISTER_REQUEST";
    public static String TAG_GETCHECKED_REQUEST = "GETCHECKED_REQ";
    public static String TAG_BASICINFO_REQUEST = "BASICINFO_REQ";
    public static String TAG_ADDNODE_REQUEST = "ADD_NODE_REQ";
    public static String TAG_EMPLYEE_APPROVE_REQUEST = "EMPLYEE_APPROVE_REQ";
    public static String TAG_EMPLYEE_ACTIVE_REQUEST = "EMPLYEE_ACTIVE_REQ";
    public static String TAG_EMPLYEE_LIST_REQUEST = "MANAGER_EMPLYEE_LIST_REQ";
    public static String TAG_SHIFT_LIST_REQUEST = "MANAGER_SHIFT_LIST_REQ";
    public static String TAG_OFFHOLIDAY_REQUEST = "MANAGER_OFF_HOLIDAY_REQ";
    public static String TAG_ADDSHIFT_REQUEST = "MANAGER_ADD_SHIFT_REQ";
    public static String TAG_EDITSHIFT_REQUEST = "MANAGER_EDIT_SHIFT_REQ";
    public static String TAG_REMOVESHIFT_REQUEST = "MANAGER_REMOVE_SHIFT_REQ";
    public static String TAG_GETSHIFT_REQUEST = "MANAGER_GET_SHIFT_REQ";
    public static String TAG_GETSHIFT_INTHOL_REQUEST = "MANAGER_GET_SHIFT_INTHOL_REQ";
    public static String TAG_GETSHIFT_OFFHOL_REQUEST = "MANAGER_GET_SHIFT_OFFHOL_REQ";
    public static String TAG_MANAGE_ADD_EPLOYEE = "MANAGER_ADD_EMPLOYEE";
    public static String TAG_MANAGE_GET_EPLOYEE_INFO = "MANAGER_GET_EMPLOYEE_INFO";
    public static String TAG_MANAGE_PUT_EPLOYEE_PROP = "MANAGER_PUT_EMPLOYEE_PROP";
    public static String TAG_MANAGE_PUT_EPLOYEE_SHIFT = "MANAGER_PUT_EMPLOYEE_SHIFT";
    public static String TAG_MANAGE_REMOVE_EPLOYEE = "MANAGER_REMOVE_EMPLOYEE";
    public static String TAG_MANAGE_REMOVE_USER = "MANAGER_REMOVE_USER";
    public static String TAG_MANAGE_READD_EPLOYEE = "MANAGER_READD_EMPLOYEE";
    public static String TAG_MANAGE_LIVE_LIST = "MANAGE_LIVE_LIST";
    public static String TAG_EMPLOYEE_SEND_ATTENDANCE = "EMPLOYEE_SEND_ATTENDANCE";
    public static String TAG_REPORT_GET_SUMMARY = "REPORT_GET_SUMMARY";
    public static String TAG_REPORT_GET_DETAILED = "REPORT_GET_DETAILED";
    public static String TAG_REPORT_GET_ONEDAY = "REPORT_GET_ONEDAY";
    public static String TAG_REPORT_REMOVE_ONEDAYTIME = "REPORT_REMOVE_ONEDAYTIME";
    public static String TAG_REPORT_EDIT_ONEDAYTIME = "REPORT_EDIT_ONEDAYTIME";
    public static String TAG_REPORT_ADD_ONEDAYTIME = "REPORT_ADD_ONEDAYTIME";
    public static String TAG_REQUEST_LEAVEMISSION_LEAVE = "REQUEST_LEAVEMISSION_LEAVE";
    public static String TAG_REQUEST_LEAVEMISSION_ATTENDANCE = "REQUEST_LEAVEMISSION_ATTENDANCE";
    public static String TAG_REQUEST_LEAVE_TYPE = "REQUEST_LEAVE_TYPE";
    public static String TAG_REQUEST_LEAVE_POSTADD = "REQUEST_LEAVE_POSTADD";
    public static String TAG_REQUEST_ATTENDANCE_POSTADD = "REQUEST_ATTENDANCE_POSTADD";
    public static String TAG_REQUEST_LEAVE_PUT = "REQUEST_LEAVE_PUT";
    public static String TAG_PUT_ATTENDANCE_REQ_CHANGE= "CHANGE_ATTENDANCE_REQUEST";
    public static String TAG_REMOVE_ATTENDANCE_REQ_CHANGE= "REMOVE_ATTENDANCE_REQUEST";
    public static String TAG_LOGOUT = "REQUEST_USER_LOGOUT";
    public static String TAG_CALL_SUPPORT = "REQUEST_USER_CALLSUPPORT";
    public static String TAG_SEND_TOKEN_NOTIFICATION = "SEND_TOKEN_NOTIFICATION";
    public static String TAG_EMPLOYEE_GET_SHIFT = "EMPLOYEE_GET_SHIFT";
    public static String TAG_POST_TOS = "USER_POST_TOS";

    public static String TAG_EMPLOYEE_GET_EMPLOYEELIST = "REQUEST_EMPLOYEE_GET_EMPOLOYEELIST";
    public static String TAG_OWNER_AS_EMPLOYEE = "REQUEST_SETOWNER_AS_EMPOLOYEE";
    public static String TAG_MANAGER_GET_LIVEDETAILE = "MANAGER_GET_LIVEDETAILE";
    public static String TAG_ATTENDANCE_GET_INFO = "ATTENDANCE_GET_INFO";
    public static String TAG_POST_TELEGRAM_STATUS = "TELEGRAM_PHOTO_STATUS";
    public static String TAG_POST_UPDATE_DEVICE_INFO = "UPDATE_DEVICE_INFO";
    public static String TAG_PUT_CHANGE_APP_MODE= "CHANGE_APP_MODE";
    public static String TAG_POST_DAILYNOTIF_STATE= "CHANGE_DAILYNOTIF_STATE";
    public static String TAG_POST_REMINDER_STATE= "CHANGE_REMINDER_STATE";
    public static String TAG_EMPLOYEE_SEND_ATTANDANCEERROR= "SEND_ATTENDANCE_ERROR";
    public static String TAG_POST_USER_PROFILE_IMAGE= "user_profile_image";
    //API ROUTE NAME
    public static String URL_LOGOUT_USER = "user/logout";
    public static String URL_CALLSUPPORT_USER = "callrequest";
    public static String URL_REGISTER_USER = "user/register";
    public static String URL_CALLREGISTER_USER = "user/registerviacall";
    public static String URL_ACTIVE_USER = "user/activate";
    public static String URL_GETINFO_USER = "user/info";
    public static String URL_RETOKEN_USER = "user/token";
    public static String URL_BASICINFO_OWNER = "owner/basicinfo";
    public static String URL_NODE_OWNER = "owner/node";

    public static String URL_CHECKDING_OWNER = "owner/checkding?qr=%s&password=%s";
    public static String URL_ANSWER_EMPLOYEE = "employee/node/%s/approve";
    public static String URL_SENDQR_EMPLOYEE = "employee/node/%s/activate";

    public static String URL_MANAGER_GET_EMPLOYEE_LIST = "owner/node/%s/employee";
    public static String URL_MANAGER_GET_SHIFT_LIST = "owner/node/%s/shift";
    public static String URL_MANAGER_GET_OFFHOLIDAY_LIST = "owner/node/%s/shift/officallholidays/%s";
    public static String URL_MANAGER_POST_SHIFT = "owner/node/%s/shift";
    public static String URL_MANAGER_GET_SHIFT = "owner/node/%s/shift/%s";
    public static String URL_MANAGER_GET_SHIFT_OFFHOL = "owner/node/%s/shift/%s/officallholidays/%s";
    public static String URL_MANAGER_GET_SHIFT_INTHOL = "owner/node/%s/shift/%s/internalholidays/%s";
    public static String URL_MANAGER_PUT_SHIFT = "owner/node/%s/shift/%s";

    public static String URL_MANAGER_REMOVE_SHIFT = "owner/node/%s/shift/%s";

    public static String URL_MANAGER_POST_EMPOYEE = "owner/node/%s/employee";
    public static String URL_MANAGER_GET_EMPOYEE_INFO = "owner/node/%s/employee/%s";
    public static String URL_MANAGER_PUT_EMPOYEE_PROP = "owner/node/%s/employee/%s";
    public static String URL_MANAGER_REMOVE_EMPLYEE = "owner/node/%s/employee/%s";
    public static String URL_MANAGER_REMOVE_USER = "user/delete";
    public static String URL_MANAGER_READD_EMPLYEE = "owner/node/%s/employee/%s/recover";
    public static String URL_MANAGER_PUT_EMPOYEE_SHIFT = "owner/node/%s/employee/%s/shift";

    public static String URL_MANAGER_LIVE_LIST = "owner/node/%s/live";
    public static String URL_EMPLOYEE_LIVE_LIST = "employee/node/%s/live";

    public static String URL_EMPLOYEE_SEND_ATTANDANCE = "employee/node/%s/attendance";
    public static String URL_EMPLOYEE_SEND_ATTANDANCEERROR = "log/%s";
    public static String URL_REPORT_GET_SUMMARY = "owner/node/%s/report/summary/%s";
    public static String URL_REPORT_GET_SUMMARY_EMPLOYEE = "employee/node/%s/report/summary";
    public static String URL_REPORT_GET_DETAILED = "owner/node/%s/report/detailed/%s";
    public static String URL_REPORT_GET_DETAILED_EMPLOYEE = "employee/node/%s/report/detailed";
    public static String URL_REPORT_GET_ONEDAY = "owner/node/%s/report/employee/%s/%s";
    public static String URL_REPORT_GET_ONEDAY_EMPLOYEE = "employee/node/%s/report/%s";
    public static String URL_REPORT_REMOVE_ONEDAYTIME = "owner/node/%s/employee/%s/attendance/%s/%s";
    public static String URL_REPORT_EDIT_ONEDAYTIME = "owner/node/%s/employee/%s/attendance/%s/%s";
    public static String URL_REPORT_ADD_ONEDAYTIME = "owner/node/%s/employee/%s/attendance/%s";

    public static String URL_REQUEST_LEAVEMISSION_LIST = "owner/node/%s/request/%s";
    public static String URL_REQUEST_ATTENDANCE_LIST = "owner/node/%s/attendancerequest";
    public static String URL_REQUEST_LEAVEMISSIONEMPLOYEE_LIST = "employee/node/%s/request/%s";
    public static String URL_REQUEST_ATTENDANCEEMPLOYEE_LIST = "employee/node/%s/attendancerequest";
    public static String URL_REQUEST_LEAVEMISSIONE_TYPELIST = "owner/node/%s/requesttypes/%s";
    public static String URL_REQUESTEMPLOYEE_LEAVEMISSION_TYPELIST = "employee/node/%s/requesttypes/%s";
    public static String URL_REQUEST_LEAVEMISSION_POSTADD = "owner/node/%s/request/%s";
    public static String URL_REQUEST_ATTENDANCE_POSTADD = "employee/node/%s/attendancerequest";
    public static String URL_REQUEST_LEAVEMISSIONEMPLOYEE_POSTADD = "employee/node/%s/request/%s";
    public static String URL_REQUEST_LEAVEMISSION_GETBYID = "owner/node/%s/request/%s/%s";
    public static String URL_REQUEST_LEAVEMISSIONEMPLOYEE_GETBYID = "employee/node/%s/request/%s/%s";
    public static String URL_REQUEST_LEAVEMISSION_PUT = "owner/node/%s/request/%s/%s";
    public static String URL_REQUEST_ATTENDANCE_PUT = "owner/node/%s/attendancerequest/%s";
    public static String URL_REQUEST_ATTENDANCE_REMOVE = "employee/node/%s/attendancerequest/%s";

    public static String URL_EMPLOYEE_GET_EMPLOYEELIST = "employee/node/%s/employee";
    public static String URL_EMPLOYEE_GET_SUMMARYEMPLOYEE = "employee/node/%s/report/summary/%s";
    public static String URL_EMPLOYEE_GET_DETAILEDMPLOYEE = "employee/node/%s/report/detailed/%s";

    public static String URL_EMPLOYEE_GET_DAYEDMPLOYEE = "employee/node/%s/report/employee/%s/%s";
    public static String URL_OWNER_SENDAS_EMPLOYEE = "owner/node/%s/addasemployee";
    public static String URL_SEND_TOKEN_NOTIFICATION = "user/pushtoken/fcm";
    public static String URL_MANAGER_GET_LIVEDETAILES = "owner/node/%s/live/%s";
    public static String URL_EMPLOYEE_GET_LIVEDETAILES = "employee/node/%s/live/%s";
    public static String URL_ATTENDANCE_GET_INFO = "employee/node/%s/attendanceinfo";

    public static String URL_EMPLOYEE_GET_SHIFT = "employee/node/%s/shift";

    public static String URL_POST_TELEGRAM_STATUS = "user/telegramphoto";
    public static String URL_GET_IMAGE = "user/telegramphoto/%s";
    public static String URL_POST_TOS = "user/tos";
    public static String URL_POST_DEVICE_INFO = "user/deviceinfo";
    public static String URL_PUT_APP_MODE = "owner/node/%s/mode";
    public static String URL_POST_DAILYNOTIF_STATUS = "user/dailynotification";
    public static String URL_POST_REMINCER_STATUS = "employee/node/%s/reminder";
    public static String URL_POST_USER_PROFILE_IMAGE = "user/profile_image";
    //REPORT TYPE
    public static final String REPORT_MONTHLY = "monthly";
    public static final String REPORT_SPECIAL="special";
    //ADAPTER LISTENER ACTION
    public static int RECYCLER_EDIT_ACTION = 0;
    public static int RECYCLER_REMOVE_ACTION = 1;

}
