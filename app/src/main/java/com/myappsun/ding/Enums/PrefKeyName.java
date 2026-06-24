package com.myappsun.ding.Enums;

/**
 * Created by APPSUN101 on 2017-02-13.
 */

public enum PrefKeyName {
    PRIVATE_NUMBER {
        public String toString() {
            return "Private_Number";
        }
    },
    MOBILE_NUMBER {
        public String toString() {
            return "Mobile_Number";
        }
    },
    LOGIN_STATE {
        public String toString() {
            return "Login_State";
        }
    },
    TOKEN_STRING {
        public String toString() {
            return "Token";
        }
    },
    UPDATE_KEY {
        public String toString() {
            return "UpdateKey";
        }
    },
    USER_INFO {
        public String toString() {
            return "User_Info";
        }
    },
    DEVICE_QR_INFO {
        public String toString() {
            return "Device_QECode_Pass";
        }
    },
    EXPIRE_DATE {
        public String toString() {
            return "Expire_Date";
        }
    },
    User_TYPE{
        public String toString() {
            return "user_type";
        }
    },
    USER_NODE{
        public String toString() {
            return "user_node";
        }
    },
    DRAFT_SHIFT_NAME{
        public String toString() {
            return "draft_shift_name";
        }
    },
    DRAFT_SHIFT{
        public String toString() {
            return "draft_shift";
        }
    },
    HAS_DRAFT_SHIFT{
        public String toString() {
            return "has_draft_shift";
        }
    },
    FCM_TOKEN_VALUE{
        public String toString() {
            return "fcm_token_value";
        }
    },
    FCM_IS_ENABLED{
        public String toString() {
            return "fcm_is_enabled";
        }
    },
    FCM_IS_REGISTERED{
        public String toString() {
            return "fcm_is_registered";
        }
    },
    VIEW_TOUR_GUID_INSERT{
        public String toString() {
            return "view_tour_guid_insert";
        }
    },
    VIEW_TOUR_GUID_DRAWER{
        public String toString() {
            return "view_tour_guid_drawer";
        }
    },
    VIEW_TOUR_GUID_SHIFT{
        public String toString() {
            return "view_tour_guid_shift";
        }
    },
    VIEW_TOUR_GUID_MANAGER{
        public String toString() {
            return "view_tour_guid_manager";
        }
    },
    VIEW_TOUR_GUID_EMPLOYEE_LIST{
        public String toString() {
            return "view_tour_guid_shift_list";
        }
    },
    VIEW_TOUR_GUID_SHIFT_LIST{
        public String toString() {
            return "view_tour_guid_employee_list";
        }
    },
    VIEW_TOUR_GUID_REPORT{
        public String toString() {
            return "view_tour_guid_report";
        }
    },
    VIEW_TOUR_GUID_REQUEST{
        public String toString() {
            return "view_tour_guid_request";
        }
    },
    APP_RUN_COUNTER{
        public String toString() {
            return "app_run_counter";
        }
    },
    VIEW_TOUR_GUID_REQUEST_MISSION{
        public String toString() {
            return "view_tourguid_mission";
        }
    },
    DEVICE_INFO{
        public String toString() {
            return "device_info";
        }
    },
    REMINDER_ALARM{
        public String toString() {
            return "reminder_alarm_in";
        }
    },LAST_ATTENDANCE_IN{
        public String toString() {
            return "last_attendance_info_in";
        }
    },LAST_ATTENDANCE_OUT{
        public String toString() {
            return "last_attendance_info_out";
        }
    },REMINDER_MODEL{
        public String toString() {
            return "reminder_model";
        }
    },ACTIVE_NODE{
        public String toString() {
            return "active_node";
        }
    },LAST_PENDING_ID{
        public String toString() {
            return "last_pending_id";
        }
    },LAST_UPDATE_USERINFO{
        public String toString() {
            return "last_userinfo";
        }
    },WIFI_ERROR_COUNTER{
        public String toString() {
            return "wifi_error_counter";
        }
    },WIFI_CHECK{
        public String toString() {
            return "is_wifi_check";
        }
    }

}
