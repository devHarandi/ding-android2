package com.myappsun.ding.Utils;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.Dialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myappsun.ding.Activities.AboutDingActivity;
import com.myappsun.ding.Activities.ConnectDingActivity;
import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Activities.ReportActivity;
import com.myappsun.ding.Activities.SettingsActivity;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.ReportFragmentEnum;
import com.myappsun.ding.Enums.TokenStatus;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendarConstants;
import com.myappsun.ding.MainActivity;
import com.myappsun.ding.Model.AuthInfoModel;
import com.myappsun.ding.Model.DrawerMenuModel;
import com.myappsun.ding.Model.ReminderModel;
import com.myappsun.ding.Model.UserNode;
import com.myappsun.ding.R;
import com.myappsun.ding.Services.OnAlarmReceiver;
import com.myappsun.ding.Services.OnBootReceiver;
import com.myappsun.ding.View.DrawerAdapter;
import com.myappsun.ding.View.MyGridLayoutManager;
import com.myappsun.ding.View.MySpinnerAdapter;

import net.glxn.qrgen.android.QRCode;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import me.toptas.fancyshowcase.FancyShowCaseView;
import me.toptas.fancyshowcase.OnViewInflateListener;


/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class AppHelper {

    private static int helpCounter = 0;
    public static int reTokenCount = 0;
    private static String requestType = "leave";

    public static String getRequestType() {
        return requestType;
    }

    public static void setRequestType(String type) {
        requestType = type;
    }

    public static boolean isCameraPermission = false;
    public static String tempDate = "";

    public static boolean isNet = false;


    public final static void changeFont(View finalView) {
        try {
            if (finalView instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) finalView;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View child = vg.getChildAt(i);
                    changeFont(child);
                }
            } else if (finalView instanceof TextView) {
                ((TextView) finalView).setTypeface(DingApplication.getInstance().getCustomFont());
                if (finalView.getTag() != null && finalView.getTag().toString().contains("bold")) {
                    ((TextView) finalView).setTypeface(DingApplication.getInstance().getBoldCustomFont());
                }
                if (finalView.getTag() != null && finalView.getTag().toString().contains("farsi")) {
                    ((TextView) finalView).setTypeface(DingApplication.getInstance().getCustomFontFarsiDigit());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showRefreshNet() {
        Log.d("ContextStatus", "CallMainActivityFromAppHelper");
        Intent mainIntent = new Intent(DingApplication.getInstance().getContext(), MainActivity.class);
        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        DingApplication.getInstance().getContext().startActivity(mainIntent);
    }

    public static String getValueFromJsonString(String json, String key) {
        JsonParser jsonParser = new JsonParser();
        JsonObject jo = (JsonObject) jsonParser.parse(json);
        return jo.get(key).getAsString();
    }

    public static JsonObject getObjectValueFromJsonString(String json, String key) {
        JsonParser jsonParser = new JsonParser();
        JsonObject jo = (JsonObject) jsonParser.parse(json);
        return jo.get(key).getAsJsonObject();
    }

    public final static void changeNumericFont(View finalView) {
        try {
            if (finalView instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) finalView;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View child = vg.getChildAt(i);
                    changeFont(child);
                }
            } else if (finalView instanceof TextView) {
                ((TextView) finalView).setTypeface(DingApplication.getInstance().getCustomFontFarsiDigit());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void hideSoftKeyboard(Activity activity) {
        InputMethodManager inputMethodManager =
                (InputMethodManager) activity.getSystemService(
                        Activity.INPUT_METHOD_SERVICE);
        if (activity.getCurrentFocus() != null)
            inputMethodManager.hideSoftInputFromWindow(
                    activity.getCurrentFocus().getWindowToken(), 0);
    }

    public static boolean canViewAllReport() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        for (int i = 0; i < authmodel.getNodes().size(); i++) {
            if (authmodel.getNodes().get(i).getId() == DingApplication.getInstance().getNodId()) {
                return authmodel.getNodes().get(i).isCan_view_node_report();
            }
        }
        return false;
    }

    public static boolean canAttendance() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        for (int i = 0; i < authmodel.getNodes().size(); i++) {
            if (authmodel.getNodes().get(i).getId() == DingApplication.getInstance().getNodId()) {
                return authmodel.getNodes().get(i).isCan_attendance();
            }
        }
        return false;
    }

    public static String getVerificationCode() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        for (int i = 0; i < authmodel.getNodes().size(); i++) {
            if (authmodel.getNodes().get(i).getId() == DingApplication.getInstance().getNodId()) {
                return authmodel.getNodes().get(i).getVerification_code();
            }
        }
        return "";
    }

    public static String farsiDigitToFarsi(String farsiDigit) {
        return farsiDigit.replaceAll("۱", "1").replaceAll("۲", "2").replaceAll("۳", "3")
                .replaceAll("۴", "4").replaceAll("۵", "5").replaceAll("۶", "6").replaceAll("۷", "7")
                .replaceAll("۸", "8").replaceAll("۹", "9").replaceAll("۰", "0");
    }

    public static String englishDigitToFarsi(String englishDigit) {
        return englishDigit.replaceAll("1", "١").replaceAll("2", "٢").replaceAll("3", "٣")
                .replaceAll("4", "۴").replaceAll("5", "۵").replaceAll("6", "۶").replaceAll("7", "۷")
                .replaceAll("8", "۸").replaceAll("9", "۹").replaceAll("0", "۰");
    }

    public static TokenStatus checkTokenExpiry(Context ctx) {
        final SaveLocalData localData = new SaveLocalData(ctx);
        if (localData.getBooleanValue(PrefKeyName.LOGIN_STATE.toString())) {
            String expire = localData.getStringValue(PrefKeyName.EXPIRE_DATE.toString());
            String[] date = expire.split(" ")[0].split("-");
            String[] time = expire.split(" ")[1].split(":");
            Calendar cal = Calendar.getInstance(Locale.US);
            long nowMilis = cal.getTimeInMillis();
            Calendar cal2 = Calendar.getInstance(Locale.US);

            cal2.set(Integer.parseInt(date[0]), Integer.parseInt(date[1]) - 1, Integer.parseInt(date[2]),
                    Integer.parseInt(time[0]), Integer.parseInt(time[1]), Integer.parseInt(time[2]));
            long expireMilis = cal2.getTimeInMillis();

            if (nowMilis >= expireMilis) {
                return TokenStatus.TOKEN_EXPIRE;
            } else {
                return TokenStatus.TOKEN_VALID;
            }
        } else {
            return TokenStatus.NOT_LOGIN;
        }
    }

    public static String convertGDateToPDate(String gDateSt, boolean shortDate) {
        String[] dates = gDateSt.split("-");
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.set(Calendar.YEAR, Integer.parseInt(dates[0]));
        cal.set(Calendar.MONTH, Integer.parseInt(dates[1]) - 1);
        cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(dates[2]));
        cal.set(Calendar.HOUR_OF_DAY, 7);
        cal.set(Calendar.MINUTE, 30);
        cal.set(Calendar.SECOND, 30);
        PersianCalendar persianCalendar = new PersianCalendar(cal.getTimeInMillis());
        if (shortDate) {
            return persianCalendar.getPersianShortDate();
        } else {
            return persianCalendar.getPersianLongDate();
        }

    }

    public static String getPersianMothName(int month) {
        return PersianCalendarConstants.persianMonthNames[month - 1];
    }

    public static void setManagerDrawer(NavigationView navView, final Activity activity, final DrawerLayout drawer,
                                        final boolean isReport, final boolean isSettings) {
        TextView headertitle = (TextView) navView.findViewById(R.id.nav_header_title);
        headertitle.setText(DingApplication.getInstance().getNodTitle());
        headertitle.setVisibility(View.GONE);
        headertitle.setTypeface(DingApplication.getInstance().getCustomFont());

        final Spinner nodesSpinner = (Spinner) navView.findViewById(R.id.header_spinner);
        nodesSpinner.setVisibility(View.VISIBLE);

        List<String> nodesTitle = new ArrayList<>();
        final List<UserNode> nodesList = AppHelper.getUserNodes();
        int selectPos = 0;
        for (int i = 0; i < nodesList.size(); i++) {
            nodesTitle.add(nodesList.get(i).getTitle());
            if (nodesList.get(i).getId() == DingApplication.getInstance().getNodId()) {
                selectPos = i;
            }
        }

        MySpinnerAdapter catAdapter = new MySpinnerAdapter(DingApplication.getInstance().getApplicationContext(),
                R.layout.drawer_spinner_light, nodesTitle);
        catAdapter.setDropDownViewResource(R.layout.drawer_spinner_item_drop);
        nodesSpinner.setAdapter(catAdapter);

        nodesSpinner.setSelection(selectPos);
        nodesSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int selectedId = nodesList.get(position).getId();
                if (DingApplication.getInstance().getNodId() != selectedId)
                    changeNode(selectedId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        final RecyclerView recyclerView = (RecyclerView) navView.findViewById(R.id.drawer_listview);
        final List<DrawerMenuModel> drawerMenuModels = new ArrayList<>();
        drawerMenuModels.add(new DrawerMenuModel(0, DingApplication.getInstance().getContext().getResources().getString(R.string.live_title_drawermenu), R.drawable.ic_nav_today, false, false));
        drawerMenuModels.add(new DrawerMenuModel(1, DingApplication.getInstance().getContext().getResources().getString(R.string.employee_title_drawermenu), R.drawable.ic_nav_users, false, false));
        drawerMenuModels.add(new DrawerMenuModel(2, DingApplication.getInstance().getContext().getResources().getString(R.string.report_title_drawermenu), R.drawable.ic_nav_report, false, false));

        drawerMenuModels.add(new DrawerMenuModel(3, DingApplication.getInstance().getContext().getResources().getString(R.string.attendance_title_drawermenu), R.drawable.ic_nav_enterexit, false, false));
        drawerMenuModels.add(new DrawerMenuModel(4, DingApplication.getInstance().getContext().getResources().getString(R.string.addding_title_drawermenu), R.drawable.ic_nav_addding, false, false));
        drawerMenuModels.add(new DrawerMenuModel(5, DingApplication.getInstance().getContext().getResources().getString(R.string.setting_title_drawermenu), R.drawable.ic_nav_settings, false, false));
        drawerMenuModels.add(new DrawerMenuModel(6, DingApplication.getInstance().getContext().getResources().getString(R.string.aboutding_title_drawermenu), R.drawable.ic_nav_abut, false, false));
        if (!AppHelper.isModeSimple()) {
            drawerMenuModels.add(new DrawerMenuModel(7, DingApplication.getInstance().getContext().getResources().getString(R.string.aboutapp_title_drawermenu), R.drawable.ic_nav_abut, false, true));
            drawerMenuModels.add(new DrawerMenuModel(8, DingApplication.getInstance().getContext().getResources().getString(R.string.active_employee_qrcode_drawer), R.drawable.ic_nav_qrcode, false, false));
            drawerMenuModels.add(new DrawerMenuModel(9, DingApplication.getInstance().getContext().getResources().getString(R.string.shift_title), R.drawable.ic_nav_shifts, false, false));
            drawerMenuModels.add(new DrawerMenuModel(10, DingApplication.getInstance().getContext().getResources().getString(R.string.request_title_drawermenu), R.drawable.ic_nav_requests, false, false));
        }

        drawerMenuModels.add(new DrawerMenuModel(11, DingApplication.getInstance().getContext().getResources().getString(R.string.aboutapp_title_drawermenu), R.drawable.ic_nav_abut, true, false));

        final DrawerAdapter drawerAdapter = new DrawerAdapter(drawerMenuModels);
        recyclerView.setAdapter(drawerAdapter);

        final MyGridLayoutManager llm = new MyGridLayoutManager(DingApplication.getInstance().getContext());
        llm.setOrientation(LinearLayoutManager.VERTICAL);

        recyclerView.setLayoutManager(llm);


        final ImageView logoutBtn = (ImageView) navView.findViewById(R.id.logout_btn);
        drawer.setDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {

            }

            @Override
            public void onDrawerOpened(View drawerView) {
                if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER)) {
                    final List<FancyShowCaseView> guidsList = new ArrayList<FancyShowCaseView>();

                    guidsList.add(new FancyShowCaseView.Builder(activity)
                            .focusOn(nodesSpinner)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.active_node_drawer_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    view.findViewById(R.id.btn_action_1).setOnClickListener(v -> {
                                        guidsList.get(0).removeView();
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                    });
                                    ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                                }
                            })
                            .closeOnTouch(false)
                            .build());

                    guidsList.add(new FancyShowCaseView.Builder(activity)
                            .focusOn(logoutBtn)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).
                                            setText(DingApplication.getInstance().getContext().getResources().getString(R.string.logout_drawer_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            guidsList.get(1).removeView();
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                        }
                                    });
                                    ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                                }
                            })
                            .closeOnTouch(false)
                            .build());

                    for (int i = 0; i < drawerMenuModels.size() - 1; i++) {
                        final int counter = i;

                        if (i != 7) {
                            String description = "";
                            final DrawerAdapter.DrawerViewHolder viewHolder = (DrawerAdapter.DrawerViewHolder) recyclerView.findViewHolderForAdapterPosition(i);
                            if (viewHolder != null && viewHolder.nameTxt != null) {

                                switch (i) {
                                    case 0:
                                        description = DingApplication.getInstance().getContext().getResources().getString(R.string.live_drawer_guid);
                                        break;
                                    case 1:
                                        description = DingApplication.getInstance().getContext().getResources().getString(R.string.employee_drawer_guid);
                                        break;
                                    case 2:
                                        description = DingApplication.getInstance().getContext().getResources().getString(R.string.report_drawer_guid);
                                        break;
                                    case 3:

                                        description = DingApplication.getInstance().getContext().getResources().getString(R.string.attendance_drawer_guid);
                                        break;
                                    case 4:
                                        description = DingApplication.getInstance().getContext().getResources().getString(R.string.addding_drawer_guid);
                                        break;
                                    case 5:
                                        description = DingApplication.getInstance().getContext().getResources().getString(R.string.setting_drawer_guid);
                                        break;
                                    case 6:
                                        description = DingApplication.getInstance().getContext().getResources().getString(R.string.about_drawer_guid);
                                        break;
                                    case 8:
                                        if (!AppHelper.isModeSimple()) {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.manage_qrcode_guid);
                                        }
                                        break;
                                    case 9:
                                        if (!AppHelper.isModeSimple()) {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.manager_shift_drawer_guid);
                                        }

                                        break;
                                    case 10:
                                        if (!AppHelper.isModeSimple()) {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.request_drawer_guid2);
                                        }

                                        break;
                                }
                                final String finalDesc = description;

                                guidsList.add(new FancyShowCaseView.Builder(activity)
                                        .focusOn(viewHolder.menuImage)
                                        .fitSystemWindows(true)
                                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                            @Override
                                            public void onViewInflated(View view) {
                                                ((TextView) view.findViewById(R.id.guid_desc)).
                                                        setText(finalDesc);
                                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());
                                                RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                                params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                                                params.addRule(RelativeLayout.CENTER_HORIZONTAL);
                                                params.setMargins(0, 50, 0, 0);
                                                view.findViewById(R.id.guid_desc).setLayoutParams(params);
                                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                                    @Override
                                                    public void onClick(View v) {
                                                        try{
                                                            guidsList.get(counter + 2).removeView();
                                                        }catch (Exception ex){
                                                            Log.d("FancyError",ex.getMessage());
                                                        }

                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                                    }
                                                });
                                                ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                                            }
                                        })
                                        .closeOnTouch(false)
                                        .build());

                            }

                        } else {
                            if (recyclerView == null) {
                                Log.d("ریسایکلر ویو هولدر", String.valueOf(i));
                            }
                            Log.d("نال ویو هولدر", String.valueOf(i));
                        }

                    }

                    showHelp(guidsList,drawer);

                }
            }

            @Override
            public void onDrawerClosed(View drawerView) {

            }

            @Override
            public void onDrawerStateChanged(int newState) {
                llm.scrollToPositionWithOffset(0, 0);
            }
        });
        ItemClickSupport.addTo(recyclerView).setOnItemClickListener(new ItemClickSupport.OnItemClickListener() {
            @Override
            public void onItemClicked(RecyclerView recyclerView, int position, View v) {

                switch (position) {
                    case 0:
                        if (AppHelper.getNodeExpiryDays() <= 0) {
                            drawer.closeDrawer(Gravity.RIGHT);
                            String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                    DingApplication.getInstance().getNodTitle());
                            Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                        } else {
                            if (!isReport) {
                                if (!isSettings) {
                                    ((ManagerActivity) activity).changeFragment(ManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
                                } else {
                                    Intent managerIntent = new Intent(activity.getApplicationContext(), ManagerActivity.class);
                                    managerIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    managerIntent.putExtra("firstfragment", "MANAGE_LIST_FRAGMENT");
                                    activity.startActivity(managerIntent);
                                }

                            } else {
                                Intent managerIntent = new Intent(activity.getApplicationContext(), ManagerActivity.class);
                                managerIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                managerIntent.putExtra("firstfragment", "MANAGE_LIST_FRAGMENT");
                                activity.startActivity(managerIntent);
                            }
                        }

                        break;
                    case 1:
                        if (AppHelper.getNodeExpiryDays() <= 0) {
                            drawer.closeDrawer(Gravity.RIGHT);
                            String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                    DingApplication.getInstance().getNodTitle());
                            Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                        } else {
                            if (!isReport) {
                                if (!isSettings) {
                                    ((ManagerActivity) activity).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYEE_LIST_FRAGMENT, "");
                                } else {
                                    Intent managerIntent = new Intent(activity.getApplicationContext(), ManagerActivity.class);
                                    managerIntent.putExtra("firstfragment", "MANAGE_EMPLOYEE_LIST_FRAGMENT");
                                    activity.startActivity(managerIntent);
                                }

                            } else {
                                Intent managerIntent = new Intent(activity.getApplicationContext(), ManagerActivity.class);
                                managerIntent.putExtra("firstfragment", "MANAGE_EMPLOYEE_LIST_FRAGMENT");
                                activity.startActivity(managerIntent);
                            }
                        }

                        break;
                    case 2:
                        if (AppHelper.getNodeExpiryDays() <= 0) {
                            drawer.closeDrawer(Gravity.RIGHT);
                            String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                    DingApplication.getInstance().getNodTitle());
                            Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                        } else {
                            if (!isReport) {
                                Intent reportIntent = new Intent(activity, ReportActivity.class);
                                activity.startActivity(reportIntent);
                            } else {
                                ((ReportActivity) activity).changeFragment(ReportFragmentEnum.REPORT_MAIN_FRAGMENT, "", false, false);
                            }
                        }

                        break;
                    case 3:

                        if (AppHelper.getNodeExpiryDays() <= 0) {
                            drawer.closeDrawer(Gravity.RIGHT);
                            String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                    DingApplication.getInstance().getNodTitle());
                            Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                        } else {
                            if (AppHelper.canAttendance()) {
                                Intent reportIntent = new Intent(activity.getApplicationContext(), EmployeeManageActivity.class);
                                activity.startActivity(reportIntent);
                            } else {
                                Toast.makeText(activity, DingApplication.getInstance().getContext().getResources().getString(R.string.access_denied_msg), Toast.LENGTH_SHORT).show();
                            }
                        }
                        break;
                    case 4:
                        Intent connectIntent = new Intent(activity.getApplicationContext(), ConnectDingActivity.class);
                        activity.startActivity(connectIntent);

                        break;
                    case 5:
                        if (AppHelper.getNodeExpiryDays() <= 0) {
                            drawer.closeDrawer(Gravity.RIGHT);
                            String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                    DingApplication.getInstance().getNodTitle());
                            Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                        } else {
                            Intent settingtIntent = new Intent(activity.getApplicationContext(), SettingsActivity.class);
                            settingtIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            activity.startActivity(settingtIntent);
                        }
                        break;
                    case 6:
                        Intent aboutIntent = new Intent(activity.getApplicationContext(), AboutDingActivity.class);
                        activity.startActivity(aboutIntent);

                        break;
                    case 8:
                        if (!AppHelper.isModeSimple()) {
                            if (DingApplication.getInstance().isManager()) {
                                showUnitEmployeeQrCode(activity);
                            } else {
                                Toast.makeText(activity, DingApplication.getInstance().getContext().getResources().getString(R.string.access_denied_msg), Toast.LENGTH_SHORT).show();
                            }
                        }

                        break;
                    case 9:
                        if (!AppHelper.isModeSimple()) {
                            if (AppHelper.getNodeExpiryDays() <= 0) {
                                drawer.closeDrawer(Gravity.RIGHT);
                                String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                        DingApplication.getInstance().getNodTitle());
                                Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                            } else {
                                if (!isReport) {
                                    if (!isSettings) {
                                        ((ManagerActivity) activity).changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "");
                                    } else {
                                        Intent managerIntent = new Intent(activity.getApplicationContext(), ManagerActivity.class);
                                        managerIntent.putExtra("firstfragment", "MANAGE_SHIFT_FRAGMENT");
                                        activity.startActivity(managerIntent);
                                    }

                                } else {
                                    Intent managerIntent = new Intent(activity.getApplicationContext(), ManagerActivity.class);
                                    managerIntent.putExtra("firstfragment", "MANAGE_SHIFT_FRAGMENT");
                                    activity.startActivity(managerIntent);
                                }
                            }
                        }

                        break;
                    case 10:
                        if (!AppHelper.isModeSimple()) {
                            if (AppHelper.getNodeExpiryDays() <= 0) {
                                drawer.closeDrawer(Gravity.RIGHT);
                                String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                        DingApplication.getInstance().getNodTitle());
                                Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                            } else {
                                if (!isReport) {
                                    if (!isSettings) {
                                        AppHelper.setRequestType("leave");
                                        ((ManagerActivity) activity).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                                    } else {
                                        AppHelper.setRequestType("leave");
                                        Intent managerIntent = new Intent(activity.getApplicationContext(), ManagerActivity.class);
                                        managerIntent.putExtra("firstfragment", "MANAGE_REQUEST_MAIN_FRAGMENT");
                                        activity.startActivity(managerIntent);
                                    }

                                } else {
                                    AppHelper.setRequestType("leave");
                                    Intent managerIntent = new Intent(activity.getApplicationContext(), ManagerActivity.class);
                                    managerIntent.putExtra("firstfragment", "MANAGE_REQUEST_MAIN_FRAGMENT");
                                    activity.startActivity(managerIntent);
                                }
                            }
                        }

                        break;
                }
                drawer.closeDrawer(Gravity.RIGHT);
            }
        });


    }

    public static void showHelp(final List<FancyShowCaseView> guidsList,final DrawerLayout drawer) {

        if (drawer.isDrawerOpen(Gravity.RIGHT)){
            if (helpCounter < guidsList.size()) {
                if (guidsList.get(helpCounter) != null){
                    guidsList.get(helpCounter).show();
                }
                guidsList.get(helpCounter).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (guidsList.get(helpCounter) != null && guidsList.get(helpCounter).isShown()){
                            guidsList.get(helpCounter).removeView();
                        }
                        helpCounter = helpCounter + 1;
                        if (helpCounter < guidsList.size()) {
                            showHelp(guidsList,drawer);
                        } else {
                            helpCounter = 0;
                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                        }
                    }
                });
            }
        }else{
            if (guidsList != null && guidsList.size() > 0){
                for(int i = 0; i < guidsList.size(); i++){
                    if (guidsList.get(i) != null && guidsList.get(i).isShown()){
                        guidsList.get(i).removeView();
                    }
                }
            }
        }
    }

    private static void showUnitEmployeeQrCode(final Activity activity) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.activation_qrcode_dialog);
        ImageView cancelBtn = (ImageView) dialog.findViewById(R.id.time_clos_btn);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());

        AppCompatImageView qrImage = (AppCompatImageView) dialog.findViewById(R.id.qrcode_img);

        String verificaTionCode = AppHelper.getVerificationCode();
        if (!verificaTionCode.isEmpty()) {
            Bitmap myBitmap = QRCode.from(verificaTionCode).bitmap();
            qrImage.setImageBitmap(myBitmap);
        }

        ViewGroup view = (ViewGroup) dialog.getWindow().getDecorView();
        AppHelper.changeFont(view);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }

    public static void showTelegramDialog(final Activity activity) {
        /*final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.telegram_photo_check);
        ImageView cancelBtn = (ImageView) dialog.findViewById(R.id.time_clos_btn);
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        AppCompatButton yesBtn = (AppCompatButton) dialog.findViewById(R.id.yes_btn);
        yesBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SaveLocalData data = new SaveLocalData(activity.getApplicationContext());
                final String token = data.getStringValue(PrefKeyName.TOKEN_STRING.toString());
                //mView.show(activity.getSupportFragmentManager(), "");
                RegisterControler.sendTelegramStatus( true, (error, message) -> {
                    try {
                        if (!error) {
                            Toast.makeText(activity.getApplicationContext(),
                                    DingApplication.getInstance().getContext().getResources().getString(R.string.proccess_success_msg),
                                    Toast.LENGTH_SHORT).show();
                            AppHelper.changeTelegramStatusLocaly(true);
                        } else {
                            if (message.contains("toserror")) {
                                Intent mainIntent = new Intent(activity.getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mainIntent.putExtra("toserror", "true");
                                activity.startActivity(mainIntent);
                            } else if (message.contains("logout")) {
                                AppHelper.clearData();
                                Intent intent = new Intent(activity.getApplicationContext(), SplashActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                intent.putExtra("EXIT", true);
                                activity.startActivity(intent);
                            } else if (message.contains("resetnodes")) {
                                Intent mainIntent = new Intent(activity.getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                activity.startActivity(mainIntent);
                            } else {
                                Toast.makeText(activity.getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                activity.finish();
                            }

                        }
                    } catch (Exception ex) {

                    }

                });
                dialog.dismiss();
            }
        });
        ViewGroup view = (ViewGroup) dialog.getWindow().getDecorView();
        AppHelper.changeFont(view);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.MATCH_PARENT;
        dialog.show();
        dialog.getWindow().setAttributes(lp);*/
    }

    public static void setEmployeeDrawer(NavigationView navView, final Activity activity, final DrawerLayout drawer,
                                         final boolean isReport, final boolean isAbout) {
        final List<UserNode> nodesList = AppHelper.getUserNodes();
        TextView headertitle = (TextView) navView.findViewById(R.id.nav_header_title);
        headertitle.setText(nodesList.get(0).getTitle());
        headertitle.setVisibility(View.VISIBLE);
        headertitle.setTypeface(DingApplication.getInstance().getCustomFont());

        Spinner nodesSpinner = (Spinner) navView.findViewById(R.id.header_spinner);
        nodesSpinner.setVisibility(View.GONE);

        final RecyclerView recyclerView = (RecyclerView) navView.findViewById(R.id.drawer_listview);
        final List<DrawerMenuModel> drawerMenuModels = new ArrayList<>();
        if (AppHelper.canViewAllReport()) {
            drawerMenuModels.add(new DrawerMenuModel(0, DingApplication.getInstance().getContext().getResources().getString(R.string.live_title_drawermenu), R.drawable.ic_nav_today, false, false));
        }
        drawerMenuModels.add(new DrawerMenuModel(0, DingApplication.getInstance().getContext().getResources().getString(R.string.attendance_title_drawermenu), R.drawable.ic_nav_enterexit, false, false));
        drawerMenuModels.add(new DrawerMenuModel(1, DingApplication.getInstance().getContext().getResources().getString(R.string.report_title_drawermenu), R.drawable.ic_nav_report, false, false));

        drawerMenuModels.add(new DrawerMenuModel(2, DingApplication.getInstance().getContext().getResources().getString(R.string.aboutding_title_drawermenu), R.drawable.ic_nav_abut, false, false));
        drawerMenuModels.add(new DrawerMenuModel(3, DingApplication.getInstance().getContext().getResources().getString(R.string.setting_title_drawermenu), R.drawable.ic_nav_settings, false, false));
        if (!AppHelper.isModeSimple()) {
            drawerMenuModels.add(new DrawerMenuModel(4, DingApplication.getInstance().getContext().getResources().getString(R.string.aboutapp_title_drawermenu), R.drawable.ic_nav_abut, false, true));
            drawerMenuModels.add(new DrawerMenuModel(5, DingApplication.getInstance().getContext().getResources().getString(R.string.shift_title_drawermenu), R.drawable.ic_nav_shifts, false, false));
            drawerMenuModels.add(new DrawerMenuModel(6, DingApplication.getInstance().getContext().getResources().getString(R.string.request_title_drawermenu), R.drawable.ic_nav_requests, false, false));
        }
        drawerMenuModels.add(new DrawerMenuModel(7, DingApplication.getInstance().getContext().getResources().getString(R.string.aboutapp_title_drawermenu), R.drawable.ic_nav_abut, true, false));

        DrawerAdapter drawerAdapter = new DrawerAdapter(drawerMenuModels);
        recyclerView.setAdapter(drawerAdapter);

        final MyGridLayoutManager llm = new MyGridLayoutManager(DingApplication.getInstance().getContext());
        llm.setOrientation(LinearLayoutManager.VERTICAL);

        recyclerView.setLayoutManager(llm);

        final ImageView logoutBtn = (ImageView) navView.findViewById(R.id.logout_btn);
        drawer.setDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {

            }

            @Override
            public void onDrawerOpened(View drawerView) {
                if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER)) {
                    final List<FancyShowCaseView> guidsList = new ArrayList<FancyShowCaseView>();

                    guidsList.add(new FancyShowCaseView.Builder(activity)
                            .focusOn(logoutBtn)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).
                                            setText(DingApplication.getInstance().getContext().getResources().getString(R.string.logout_drawer_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    view.findViewById(R.id.btn_action_1).setOnClickListener(v -> {
                                        guidsList.get(0).removeView();
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                    });
                                    ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());
                                }
                            })
                            .closeOnTouch(false)
                            .build());
                    for (int i = 0; i < drawerMenuModels.size() - 1; i++) {
                        String title = "";
                        final int counter = i;
                        if ((AppHelper.canViewAllReport() && i != 5) || (!AppHelper.canViewAllReport() && i != 4)) {
                            String description = "";
                            final DrawerAdapter.DrawerViewHolder viewHolder = (DrawerAdapter.DrawerViewHolder) recyclerView.findViewHolderForAdapterPosition(i);
                            if (viewHolder != null && viewHolder.nameTxt != null) {
                                title = viewHolder.nameTxt.getText().toString();

                                switch (i) {
                                    case 0:
                                        if (AppHelper.canViewAllReport()) {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.live_drawer_guid);
                                        } else {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.attendance_drawer_guid);
                                        }

                                        break;
                                    case 1:
                                        if (AppHelper.canViewAllReport()) {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.attendance_drawer_guid);
                                        } else {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.report_drawer_guid);
                                        }
                                        break;
                                    case 2:
                                        if (AppHelper.canViewAllReport()) {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.report_drawer_guid);
                                        } else {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.about_drawer_guid);

                                        }
                                        break;
                                    case 3:
                                        if (AppHelper.canViewAllReport()) {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.about_drawer_guid);
                                        } else {

                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.setting_drawer_guid);
                                        }

                                        break;
                                    case 4:
                                        if (AppHelper.canViewAllReport()) {
                                            description = DingApplication.getInstance().getContext().getResources().getString(R.string.setting_drawer_guid);
                                        } else {

                                        }
                                        break;

                                    case 5:
                                        if (!AppHelper.isModeSimple()) {
                                            if (AppHelper.canViewAllReport()) {

                                            } else {
                                                description = DingApplication.getInstance().getContext().getResources().getString(R.string.shift_drawer_guid);
                                            }
                                        }

                                        break;
                                    case 6:
                                        if (!AppHelper.isModeSimple()) {
                                            if (AppHelper.canViewAllReport()) {
                                                description = DingApplication.getInstance().getContext().getResources().getString(R.string.shift_drawer_guid);
                                            } else {
                                                description = DingApplication.getInstance().getContext().getResources().getString(R.string.request_drawer_guid2);
                                            }
                                        }

                                        break;
                                    case 7:
                                        if (!AppHelper.isModeSimple()) {
                                            if (AppHelper.canViewAllReport()) {
                                                description = DingApplication.getInstance().getContext().getResources().getString(R.string.request_drawer_guid2);
                                            }
                                        }

                                        break;
                                }
                            }

                            final String finalDesc = description;
                            final int lastIndedex = guidsList.size();
                            guidsList.add(new FancyShowCaseView.Builder(activity)
                                    .focusOn(viewHolder.menuImage)
                                    .fitSystemWindows(true)
                                    .customView(R.layout.custom_showcase_view, view -> {
                                        ((TextView) view.findViewById(R.id.guid_desc)).
                                                setText(finalDesc);
                                        ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());
                                        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                        params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                                        params.addRule(RelativeLayout.CENTER_HORIZONTAL);
                                        params.setMargins(0, 50, 0, 0);
                                        view.findViewById(R.id.guid_desc).setLayoutParams(params);
                                        view.findViewById(R.id.btn_action_1).setOnClickListener(v -> {
                                            try {
                                                if ((AppHelper.canViewAllReport() && counter > 5) || (!AppHelper.canViewAllReport() && counter > 4)) {
                                                    guidsList.get(counter).removeView();
                                                } else {
                                                    guidsList.get(counter + 1).removeView();
                                                }

                                            } catch (Exception ex) {
                                                ex.printStackTrace();
                                            }

                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                        });
                                        ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    })
                                    .closeOnTouch(false)
                                    .build());
                        }

                    }

                    showHelp(guidsList,drawer);

                }
            }

            @Override
            public void onDrawerClosed(View drawerView) {

            }

            @Override
            public void onDrawerStateChanged(int newState) {
                llm.scrollToPositionWithOffset(0, 0);
            }
        });
        ItemClickSupport.addTo(recyclerView).setOnItemClickListener(new ItemClickSupport.OnItemClickListener() {
            @Override
            public void onItemClicked(RecyclerView recyclerView, int position, View v) {
                switch (position) {
                    case 0:
                        if (AppHelper.canViewAllReport()) {
                            if (!isReport && !isAbout) {
                                ((EmployeeManageActivity) activity).changeFragment(EmployeeManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
                            } else {
                                Intent reportIntent = new Intent(activity.getApplicationContext(), EmployeeManageActivity.class);
                                reportIntent.putExtra("firstfragment", "SHOW_TODAY_LIST");
                                activity.startActivity(reportIntent);
                            }

                        } else {
                            if (!isReport && !isAbout) {
                                ((EmployeeManageActivity) activity).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                            } else {
                                Intent reportIntent = new Intent(activity.getApplicationContext(), EmployeeManageActivity.class);
                                reportIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                activity.startActivity(reportIntent);
                            }
                        }


                        break;
                    case 1:
                        if (AppHelper.canViewAllReport()) {
                            if (!isReport && !isAbout) {
                                ((EmployeeManageActivity) activity).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                            } else {
                                Intent reportIntent = new Intent(activity.getApplicationContext(), EmployeeManageActivity.class);
                                reportIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                activity.startActivity(reportIntent);
                            }
                        } else {
                            if (AppHelper.getNodeExpiryDays() > 0) {
                                if (!isReport || isAbout) {
                                    Intent reportIntent = new Intent(activity.getApplicationContext(), ReportActivity.class);
                                    activity.startActivity(reportIntent);
                                } else {
                                    ((ReportActivity) activity).changeFragment(ReportFragmentEnum.REPORT_MAIN_FRAGMENT, "", false, false);
                                }
                            } else {
                                String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                        DingApplication.getInstance().getNodTitle());
                                Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                            }
                        }

                        break;
                    case 2:
                        if (AppHelper.canViewAllReport()) {
                            if (AppHelper.getNodeExpiryDays() > 0) {
                                if (!isReport || isAbout) {
                                    Intent reportIntent = new Intent(activity.getApplicationContext(), ReportActivity.class);
                                    activity.startActivity(reportIntent);
                                } else {
                                    ((ReportActivity) activity).changeFragment(ReportFragmentEnum.REPORT_MAIN_FRAGMENT, "", false, false);
                                }
                            } else {
                                String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                        DingApplication.getInstance().getNodTitle());
                                Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                            }
                        } else {

                            Intent aboutIntent = new Intent(activity.getApplicationContext(), AboutDingActivity.class);
                            activity.startActivity(aboutIntent);
                        }


                        break;
                    case 3:
                        if (AppHelper.canViewAllReport()) {

                            Intent aboutIntent = new Intent(activity.getApplicationContext(), AboutDingActivity.class);
                            activity.startActivity(aboutIntent);
                        } else {
                            Intent settingIntent = new Intent(activity.getApplicationContext(), SettingsActivity.class);
                            settingIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            activity.startActivity(settingIntent);

                        }
                        break;
                    case 4:
                        if (AppHelper.canViewAllReport()) {
                            Intent settingIntent = new Intent(activity.getApplicationContext(), SettingsActivity.class);
                            settingIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            activity.startActivity(settingIntent);

                        } else {

                        }

                        break;
                    case 5:
                        if (AppHelper.canViewAllReport()) {

                        } else {
                            if (!AppHelper.isModeSimple()) {
                                if (AppHelper.getNodeExpiryDays() > 0) {
                                    if (!isReport && !isAbout) {
                                        ((EmployeeManageActivity) activity).changeFragment(EmployeeManageFragmentEnum.EMPLOYEE_SHIFT_LIST_FRAGMENT, "");
                                    } else {
                                        Intent managerIntent = new Intent(activity.getApplicationContext(), EmployeeManageActivity.class);
                                        managerIntent.putExtra("firstfragment", "EMPLOYEE_SHIFT_LIST_FRAGMENT");
                                        activity.startActivity(managerIntent);
                                    }
                                } else {
                                    String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                            DingApplication.getInstance().getNodTitle());
                                    Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                                }
                            }

                        }
                        break;
                    case 6:
                        if (AppHelper.canViewAllReport()) {
                            if (!AppHelper.isModeSimple()) {
                                if (AppHelper.getNodeExpiryDays() > 0) {
                                    if (!isReport && !isAbout) {
                                        ((EmployeeManageActivity) activity).changeFragment(EmployeeManageFragmentEnum.EMPLOYEE_SHIFT_LIST_FRAGMENT, "");
                                    } else {
                                        Intent managerIntent = new Intent(activity.getApplicationContext(), EmployeeManageActivity.class);
                                        managerIntent.putExtra("firstfragment", "EMPLOYEE_SHIFT_LIST_FRAGMENT");
                                        activity.startActivity(managerIntent);
                                    }
                                } else {
                                    String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                            DingApplication.getInstance().getNodTitle());
                                    Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                                }
                            }
                        } else {
                            if (!AppHelper.isModeSimple()) {
                                if (AppHelper.getNodeExpiryDays() > 0) {
                                    if (!isReport && !isAbout) {
                                        AppHelper.setRequestType("leave");
                                        ((EmployeeManageActivity) activity).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                                    } else {
                                        AppHelper.setRequestType("leave");
                                        Intent managerIntent = new Intent(activity.getApplicationContext(), EmployeeManageActivity.class);
                                        managerIntent.putExtra("firstfragment", "MANAGE_REQUESTMAIN_FRAGMENT");
                                        activity.startActivity(managerIntent);
                                    }
                                } else {
                                    String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                            DingApplication.getInstance().getNodTitle());
                                    Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                                }
                            }

                        }
                        break;
                    case 7:
                        if (AppHelper.canViewAllReport()) {
                            if (!AppHelper.isModeSimple()) {
                                if (AppHelper.getNodeExpiryDays() > 0) {
                                    if (!isReport && !isAbout) {
                                        AppHelper.setRequestType("leave");
                                        ((EmployeeManageActivity) activity).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                                    } else {
                                        AppHelper.setRequestType("leave");
                                        Intent managerIntent = new Intent(activity.getApplicationContext(), EmployeeManageActivity.class);
                                        managerIntent.putExtra("firstfragment", "MANAGE_REQUESTMAIN_FRAGMENT");
                                        activity.startActivity(managerIntent);
                                    }
                                } else {
                                    String msgSt = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.unit_expire_date_msg),
                                            DingApplication.getInstance().getNodTitle());
                                    Toast.makeText(activity, msgSt, Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                        break;
                }
                drawer.closeDrawer(Gravity.RIGHT);
            }
        });
    }

    public static List<UserNode> getUserNodes() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        return authmodel.getNodes();
    }

    public static boolean getTelegramStatus() {
        try {
            SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
            return authmodel.isUse_telegram_photo();
        } catch (Exception ex) {
            return false;
        }

    }

    public static String getTelegramPhotoKey() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        return authmodel.getTelegram_photo_key();
    }

    public static String getUserPhoto(){
       return DingApplication.getInstance().getCurrentNode().getProfile_image();
    }
    public static boolean hasPushNotification() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        return authmodel.isHas_push_notification();
    }

    public static String getCellPhone() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        return authmodel.getCellphone();
    }

    public static void changeTelegramStatusLocaly(boolean status) {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));

        String modelString = (new GsonHelper<AuthInfoModel>()).convertModelToString(authmodel);
        localData.setStringValue(PrefKeyName.USER_INFO.toString(), modelString);
    }

    /*public static AntennasModel getNodeAntenna() {
        try {
            SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
            if (authmodel.getNodes() != null) {
                for (int i = 0; i < authmodel.getNodes().size(); i++) {
                    if (authmodel.getNodes().get(i).getId() == DingApplication.getInstance().getNodId()) {

                        return authmodel.getNodes().get(i).getAntennas();
                    }
                }
            } else {
                return null;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }*/

    /*public static DeviceModel getDeviceInfo() {
        try {
            SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
            if (authmodel.getNodes() != null) {
                for (int i = 0; i < authmodel.getNodes().size(); i++) {
                    if (authmodel.getNodes().get(i).getId() == DingApplication.getInstance().getNodId()) {
                        return authmodel.getNodes().get(i).getBeacon();
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }*/
    public static void turnGPSOn(Activity activity) {
        String provider = Settings.Secure.getString(activity.getContentResolver(), Settings.Secure.LOCATION_PROVIDERS_ALLOWED);

        if (!provider.contains("gps")) { //if gps is disabled
            final Intent poke = new Intent();
            poke.setClassName("com.android.settings", "com.android.settings.widget.SettingsAppWidgetProvider");
            poke.addCategory(Intent.CATEGORY_ALTERNATIVE);
            poke.setData(Uri.parse("3"));
            activity.sendBroadcast(poke);
        }
    }
    public static boolean canToggleGPS(Context ctx) {
        PackageManager pacman = ctx.getPackageManager();
        PackageInfo pacInfo;

        try {
            pacInfo = pacman.getPackageInfo("com.android.settings", PackageManager.GET_RECEIVERS);
        } catch (PackageManager.NameNotFoundException e) {
            return false; //package not found
        }

        if (pacInfo != null) {
            for (ActivityInfo actInfo : pacInfo.receivers) {
                //test if recevier is exported. if so, we can toggle GPS.
                if (actInfo.name.equals("com.android.settings.widget.SettingsAppWidgetProvider") && actInfo.exported) {
                    return true;
                }
            }
        }

        return false;
    }
    public static boolean checkReqiredVersion() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        try {
            /*float currentVersion = Float.parseFloat(DingApplication.getInstance().getClientVersion());
            float requiredVersion = Float.parseFloat(authmodel.getRequired_android_version());*/
            String currentVersion = DingApplication.getInstance().getClientVersion();
            String requiredVersion = authmodel.getRequired_android_version();
            return compareVersionNames(currentVersion, requiredVersion) >= 0 ? true : false;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return true;
    }

    public static int compareVersionNames(String oldVersionName, String newVersionName) {
        int res = 0;

        String[] oldNumbers = oldVersionName.split("\\.");
        String[] newNumbers = newVersionName.split("\\.");

        // To avoid IndexOutOfBounds
        int maxIndex = Math.min(oldNumbers.length, newNumbers.length);

        for (int i = 0; i < maxIndex; i++) {
            int oldVersionPart = Integer.valueOf(oldNumbers[i]);
            int newVersionPart = Integer.valueOf(newNumbers[i]);

            if (oldVersionPart < newVersionPart) {
                res = -1;
                break;
            } else if (oldVersionPart > newVersionPart) {
                res = 1;
                break;
            }
        }

        // If versions are the same so far, but they have different length...
        if (res == 0 && oldNumbers.length != newNumbers.length) {
            res = (oldNumbers.length > newNumbers.length) ? 1 : -1;
        }

        return res;
    }

    public static boolean checkLatestVersion() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        try {
            String currentVersion = DingApplication.getInstance().getClientVersion();
            String requiredVersion = authmodel.getRequired_android_version();
            return compareVersionNames(currentVersion, requiredVersion) >= 0 ? true : false;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return true;
    }

    public static int getNodeExpiryDays() {
        try {
            SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
            for (int i = 0; i < authmodel.getNodes().size(); i++) {
                if (authmodel.getNodes().get(i).getId() == DingApplication.getInstance().getNodId()) {
                    return Integer.parseInt(authmodel.getNodes().get(i).getRemain_days());
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return 0;
    }

    public static void changeNode(int nodeid) {
        if (DingApplication.getInstance().getNodId() != nodeid) {
            SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            localData.setIntegerValue(PrefKeyName.USER_NODE.toString(), nodeid);
            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ManagerActivity.class);
            managerIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            managerIntent.putExtra("firstfragment", "MANAGE_LIST_FRAGMENT");
            DingApplication.getInstance().getContext().startActivity(managerIntent);
        }
    }

    public static boolean isViewTourGuid(PrefKeyName prefName) {
        return false;
    }

    public static void SetViewTourGuid(PrefKeyName prefName) {
        SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
        local.setBooleanValue(prefName.toString(), false);
    }

    public static void cleareRegisterData(){
        SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
        local.setStringValue(PrefKeyName.TOKEN_STRING.toString(), "");
        local.setStringValue(PrefKeyName.User_TYPE.toString(), "");
        local.setStringValue(PrefKeyName.DEVICE_QR_INFO.toString(), "");
        local.setStringValue(PrefKeyName.USER_INFO.toString(), "");
        local.setIntegerValue(PrefKeyName.ACTIVE_NODE.toString(), 0);
        local.setStringValue(PrefKeyName.REMINDER_MODEL.toString(), "");
        local.setStringValue(PrefKeyName.UPDATE_KEY.toString(), "");
        local.setStringValue(PrefKeyName.EXPIRE_DATE.toString(), "");
        local.setBooleanValue(PrefKeyName.LOGIN_STATE.toString(), false);
        local.setIntegerValue(PrefKeyName.USER_NODE.toString(), -1);
        local.setStringValue(PrefKeyName.PRIVATE_NUMBER.toString(), "");
        local.setStringValue(PrefKeyName.MOBILE_NUMBER.toString(), "");
        local.setBooleanValue(PrefKeyName.FCM_IS_REGISTERED.toString(), false);
        local.setBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString(), false);
        local.setStringValue(PrefKeyName.DRAFT_SHIFT.toString(), "");
        local.setStringValue(PrefKeyName.DRAFT_SHIFT_NAME.toString(), "");
        local.setIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString(), -1);

        DingApplication.getInstance().cleareImageLoadeCache();
        DingApplication.getInstance().cleareImageLoderInstance();
    }
    public static void clearData() {
        SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
        local.setStringValue(PrefKeyName.TOKEN_STRING.toString(), "");
        local.setStringValue(PrefKeyName.User_TYPE.toString(), "");
        local.setStringValue(PrefKeyName.DEVICE_QR_INFO.toString(), "");
        local.setStringValue(PrefKeyName.USER_INFO.toString(), "");
        local.setIntegerValue(PrefKeyName.ACTIVE_NODE.toString(), 0);
        local.setStringValue(PrefKeyName.REMINDER_MODEL.toString(), "");
        local.setStringValue(PrefKeyName.UPDATE_KEY.toString(), "");
        local.setStringValue(PrefKeyName.EXPIRE_DATE.toString(), "");
        local.setBooleanValue(PrefKeyName.LOGIN_STATE.toString(), false);
        local.setIntegerValue(PrefKeyName.USER_NODE.toString(), -1);
        local.setStringValue(PrefKeyName.PRIVATE_NUMBER.toString(), "");
        local.setStringValue(PrefKeyName.MOBILE_NUMBER.toString(), "");
        local.setBooleanValue(PrefKeyName.FCM_IS_REGISTERED.toString(), false);
        local.setBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString(), false);
        local.setStringValue(PrefKeyName.DRAFT_SHIFT.toString(), "");
        local.setStringValue(PrefKeyName.DRAFT_SHIFT_NAME.toString(), "");
        local.setIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString(), -1);

        local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_DRAWER.toString(), true);
        local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST.toString(), true);
        local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_INSERT.toString(), true);
        local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_MANAGER.toString(), true);
        local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_REPORT.toString(), true);
        local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_REQUEST.toString(), true);
        local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST.toString(), true);
        local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION.toString(), true);
        local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_SHIFT.toString(), true);
        DingApplication.getInstance().cleareImageLoadeCache();
        DingApplication.getInstance().cleareImageLoderInstance();
        /*try {
            FirebaseInstanceId.getInstance().deleteInstanceId();
        } catch (IOException e) {
            e.printStackTrace();
        }*/
    }

    public static String getGlobalLastName() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        return authmodel.getGlobal_last_name();
    }

    public static String getGlobalName() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        return authmodel.getGlobal_first_name();
    }

    public static boolean hasDailyNotification() {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        return authmodel.isHas_daily_notification();
    }

    public static boolean hasReminder() {
        try{
            SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            String infoModel = localData.getStringValue(PrefKeyName.REMINDER_MODEL.toString());
            ReminderModel authmodel = (new GsonHelper<ReminderModel>().ConvertStringToModel(infoModel, ReminderModel.class));
            return authmodel.isHas_reminder();
        }catch (Exception ex){

        }
        return true;
    }

    public static void changeReminderLocal(boolean state) {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.REMINDER_MODEL.toString());
        ReminderModel authmodel = (new GsonHelper<ReminderModel>()).ConvertStringToModel(infoModel, ReminderModel.class);
        authmodel.setHas_reminder(state);
        String authString = (new GsonHelper<ReminderModel>()).convertModelToString(authmodel);
        localData.setStringValue(PrefKeyName.REMINDER_MODEL.toString(), authString);
    }

    public static void changeDailyNotifLocal(boolean state) {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>()).ConvertStringToModel(infoModel, AuthInfoModel.class);
        authmodel.setHas_daily_notification(state);
        String authString = (new GsonHelper<AuthInfoModel>()).convertModelToString(authmodel);
        localData.setStringValue(PrefKeyName.USER_INFO.toString(), authString);
    }

    public static void saveRemonderModel() {
        try{
            SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
            UserNode node = null;
            if (authmodel.getNodes() != null && authmodel.getNodes().size() > 0) {
                for (int i = 0; i < authmodel.getNodes().size(); i++) {
                    if (authmodel.getNodes().get(i).getId() == DingApplication.getInstance().getNodId()) {
                        node = authmodel.getNodes().get(i);
                    }
                }

                ReminderModel lastRemindModel = null;
                String lastReminder = localData.getStringValue(PrefKeyName.REMINDER_MODEL.toString());
                if (lastReminder != null && !lastReminder.isEmpty()) {
                    lastRemindModel = (new GsonHelper<ReminderModel>()).ConvertStringToModel(lastReminder, ReminderModel.class);
                }

                if (node != null) {
                    ReminderModel reminderModel = node.getReminder();
                    if (reminderModel.getUpdated_at() != null && !reminderModel.getUpdated_at().equalsIgnoreCase("null")) {
                        if (localData.getIntegerValue(PrefKeyName.ACTIVE_NODE.toString()) == node.getId()) {
                            if (lastRemindModel != null && reminderModel.getUpdated_at() != null &&
                                    lastRemindModel.getUpdated_at() != null) {
                                if (!lastRemindModel.getUpdated_at().equals(reminderModel.getUpdated_at())) {
                                    setReminderAlarms(reminderModel, node.getId());
                                }
                            } else {
                                setReminderAlarms(reminderModel, node.getId());
                            }
                        } else {
                            setReminderAlarms(reminderModel, node.getId());
                        }
                    } else {
                        SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());

                        String reminderString = (new GsonHelper<ReminderModel>()).convertModelToString(reminderModel);
                        localData.setStringValue(PrefKeyName.REMINDER_MODEL.toString(), reminderString);
                        localData.setIntegerValue(PrefKeyName.ACTIVE_NODE.toString(), node.getId());

                        int total = local.getIntegerValue(PrefKeyName.LAST_PENDING_ID.toString());
                        if (total > 0) {
                            try {
                                for (int i = 0; i < total; i++) {
                                    Intent intent = new Intent(DingApplication.getInstance().getContext(), OnAlarmReceiver.class);
                                    intent.putExtra("id", i);
                                    PendingIntent sender = PendingIntent.getBroadcast(DingApplication.getInstance().getContext(), i, intent, PendingIntent.FLAG_ONE_SHOT);
                                    AlarmManager mgr = (AlarmManager) DingApplication.getInstance().getContext().getSystemService(Context.ALARM_SERVICE);
                                    mgr.cancel(sender);
                                }
                            } catch (Exception ex) {

                            }
                        }
                    }

                } else {
                    SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());


                    int total = local.getIntegerValue(PrefKeyName.LAST_PENDING_ID.toString());
                    if (total > 0) {
                        try {
                            for (int i = 0; i < total; i++) {
                                Intent intent = new Intent(DingApplication.getInstance().getContext(), OnAlarmReceiver.class);
                                intent.putExtra("id", i);
                                PendingIntent sender = PendingIntent.getBroadcast(DingApplication.getInstance().getContext(), i, intent, PendingIntent.FLAG_ONE_SHOT);
                                AlarmManager mgr = (AlarmManager) DingApplication.getInstance().getContext().getSystemService(Context.ALARM_SERVICE);
                                mgr.cancel(sender);
                            }
                        } catch (Exception ex) {

                        }
                    }

                }
            }
            if (hasReminder()) {
                DingApplication.getInstance().getApplicationContext()
                        .sendBroadcast(new Intent(DingApplication.getInstance().getApplicationContext(), OnBootReceiver.class));
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }

    }

    private static void setReminderAlarms(ReminderModel reminderModel, int nodeid) {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String reminderString = (new GsonHelper<ReminderModel>()).convertModelToString(reminderModel);
        localData.setStringValue(PrefKeyName.REMINDER_MODEL.toString(), reminderString);
        localData.setIntegerValue(PrefKeyName.ACTIVE_NODE.toString(), nodeid);
        if (hasReminder()) {
            DingApplication.getInstance().getApplicationContext()
                    .sendBroadcast(new Intent(DingApplication.getInstance().getApplicationContext(), OnBootReceiver.class));

        }
    }
    public static boolean isModeSimple() {
        try {
            SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
            for (int i = 0; i < authmodel.getNodes().size(); i++) {
                if (authmodel.getNodes().get(i).getId() == DingApplication.getInstance().getNodId()) {
                    if (authmodel.getNodes().get(i).getMode() == null ||
                            authmodel.getNodes().get(i).getMode().isEmpty() ||
                            authmodel.getNodes().get(i).getMode().equals(Constants.MODE_SIMPLE)) {
                        return true;
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public static String getGlobalGender() {
        try {
            SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
            return (authmodel.getGender().equals("male") ? DingApplication.getInstance().getContext().getResources().getString(R.string.male_title) :
                    DingApplication.getInstance().getContext().getResources().getString(R.string.female_title));
        } catch (Exception ex) {
            return "";
        }

    }

    public static String createErrorMessage(String message){
        if (message.contains("neterror")) {
            message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
        } else if (message.contains("timeouterror")) {
            message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
        } else if (message.contains("servererror")) {
            message = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
        }
        return message;
    }
    /**
     * reduces the size of the image
     *
     * @param image   Original Image Bitmap
     * @param maxSize Max Size in Width
     * @return Converted Image Bitmap
     */
    public static Bitmap getResizedBitmap(Bitmap image, int maxSize) {
        int width = image.getWidth();
        int height = image.getHeight();

        float bitmapRatio = (float) width / (float) height;
        if (bitmapRatio > 1) {
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(image, width, height, true);
    }

}