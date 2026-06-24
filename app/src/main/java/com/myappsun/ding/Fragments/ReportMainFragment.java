package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.fragment.app.Fragment;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import com.myappsun.ding.Activities.ReportActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Controlers.ReportController;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.ReportFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.PersianDatePicker;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Model.EmployeListModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.View.MySpinnerAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import me.toptas.fancyshowcase.FancyShowCaseView;
import me.toptas.fancyshowcase.FocusShape;
import me.toptas.fancyshowcase.OnViewInflateListener;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportMainFragment extends Fragment {
    private List<String> employeeNameData = new ArrayList<>();
    private CatLoadingView mView;
    private List<EmployeListModel> dataList = new ArrayList<>();
    private Spinner nameSpinner;
    private MySpinnerAdapter nameAdapter;
    private Date fromDate, toDate;
    private String persianYearMonth;


    private String reportType = Constants.REPORT_MONTHLY;
    private String sendData;
    private long selectEmployeeId = 0;
    private String selectedemployeName = "";
    private FancyShowCaseView fancyShowCaseView1, fancyShowCaseView2, fancyShowCaseView3, fancyShowCaseView4, fancyShowCaseView5;
    private View myView;

    public static final ReportMainFragment newInstance() {
        ReportMainFragment f = new ReportMainFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.report_main_fragment, container, false);

        mView = new CatLoadingView();
        if (DingApplication.getInstance().isManager()) {
            getEmployeeList();
        }
        if (!DingApplication.getInstance().isManager() && AppHelper.canViewAllReport()) {
            getEmployeeListByEmployee();
        }

        employeeNameData.clear();
        employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title2));

        nameSpinner = (Spinner) v.findViewById(R.id.eploye_name_spinner);
        TextView employeNameTxt = (TextView) v.findViewById(R.id.employee_name);

        if (DingApplication.getInstance().isManager()) {
            employeNameTxt.setVisibility(View.GONE);
            nameSpinner.setVisibility(View.VISIBLE);
            nameAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                    R.layout.spinner_item, employeeNameData);
            nameAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
            nameSpinner.setAdapter(nameAdapter);
            nameSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (position == 0) {
                        selectEmployeeId = 0;

                        selectedemployeName = "";
                    } else {
                        selectEmployeeId = dataList.get(position - 1).getId();
                        selectedemployeName = dataList.get(position - 1).getFirst_name() + " " +
                                dataList.get(position - 1).getLast_name();
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });

        } else {
            if (!AppHelper.canViewAllReport()) {
                nameSpinner.setVisibility(View.GONE);
                employeNameTxt.setVisibility(View.VISIBLE);
                employeNameTxt.setText(DingApplication.getInstance().getEmployeeName());
                selectEmployeeId = 0;
                selectedemployeName = DingApplication.getInstance().getEmployeeName();

                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        showGuid();
                    }
                }, 1000);
            } else {
                employeNameTxt.setVisibility(View.GONE);
                nameSpinner.setVisibility(View.VISIBLE);
                nameAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                        R.layout.spinner_item, employeeNameData);
                nameAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
                nameSpinner.setAdapter(nameAdapter);
                nameSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (position == 0) {
                            selectEmployeeId = 0;
                            selectedemployeName = "";
                        } else {
                            selectEmployeeId = dataList.get(position - 1).getId();
                            selectedemployeName = dataList.get(position - 1).getFirst_name() + " " +
                                    dataList.get(position - 1).getLast_name();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {

                    }
                });

            }

        }

        final LinearLayout monthlyLayout = (LinearLayout) v.findViewById(R.id.monthly_layout);
        final LinearLayout specialLayout = (LinearLayout) v.findViewById(R.id.special_layout);

        final ToggleButton monthlyToggele = (ToggleButton) v.findViewById(R.id.monthly_toggle);
        final ToggleButton specialToggele = (ToggleButton) v.findViewById(R.id.special_toggle);
        if (AppHelper.isModeSimple()) {
            specialToggele.setVisibility(View.GONE);
            monthlyToggele.setChecked(true);
            monthlyToggele.setEnabled(false);
            reportType = Constants.REPORT_MONTHLY;
            ((ReportActivity)getActivity()).reportTypeSelect =  Constants.REPORT_MONTHLY;
        } else {
            specialToggele.setVisibility(View.VISIBLE);
            monthlyToggele.setEnabled(true);
        }
        monthlyToggele.setChecked(true);
        specialToggele.setChecked(false);
        monthlyLayout.setVisibility(View.VISIBLE);
        specialLayout.setVisibility(View.GONE);
        monthlyToggele.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    specialToggele.setChecked(false);
                    monthlyLayout.setVisibility(View.VISIBLE);
                    specialLayout.setVisibility(View.GONE);
                    reportType = Constants.REPORT_MONTHLY;
                    ((ReportActivity)getActivity()).reportTypeSelect =  Constants.REPORT_MONTHLY;

                } else {
                    if (!AppHelper.isModeSimple()) {
                        specialToggele.setChecked(true);
                        monthlyLayout.setVisibility(View.GONE);
                        specialLayout.setVisibility(View.VISIBLE);
                        reportType = Constants.REPORT_SPECIAL;
                        ((ReportActivity)getActivity()).reportTypeSelect =  Constants.REPORT_SPECIAL;
                    }

                }
            }
        });
        specialToggele.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    monthlyToggele.setChecked(false);
                    monthlyLayout.setVisibility(View.GONE);
                    specialLayout.setVisibility(View.VISIBLE);
                    reportType = Constants.REPORT_SPECIAL;
                    ((ReportActivity)getActivity()).reportTypeSelect =  Constants.REPORT_SPECIAL;
                } else {
                    monthlyToggele.setChecked(true);
                    monthlyLayout.setVisibility(View.VISIBLE);
                    specialLayout.setVisibility(View.GONE);
                    reportType = Constants.REPORT_MONTHLY;
                    ((ReportActivity)getActivity()).reportTypeSelect =  Constants.REPORT_MONTHLY;
                }
            }
        });
        if (((ReportActivity)getActivity()).reportTypeSelect ==  Constants.REPORT_MONTHLY){
            monthlyToggele.setChecked(true);
            monthlyLayout.setVisibility(View.VISIBLE);
            specialLayout.setVisibility(View.GONE);
            reportType = Constants.REPORT_MONTHLY;
        }else{
            monthlyToggele.setChecked(false);
            monthlyLayout.setVisibility(View.GONE);
            specialLayout.setVisibility(View.VISIBLE);
            reportType = Constants.REPORT_SPECIAL;
        }
        final AppCompatButton monthSelectBtn = (AppCompatButton) v.findViewById(R.id.select_year_btn);
        String savedDate = ((ReportActivity) getActivity()).savedYearMonth;
        if (savedDate != null && !savedDate.isEmpty()) {
            String[] per = savedDate.split("-");
            monthSelectBtn.setText(AppHelper.getPersianMothName(Integer.parseInt(per[1])) + "/" + per[0]);
            persianYearMonth = savedDate;
        }
        monthSelectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(monthSelectBtn, false, getActivity().getResources().getString(R.string.select_month_title));
            }
        });
        final AppCompatButton fromSelectBtn = (AppCompatButton) v.findViewById(R.id.from_btn);
        fromSelectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(fromSelectBtn, true, getActivity().getResources().getString(R.string.select_startdate_title));
            }
        });
        final AppCompatButton toSelectBtn = (AppCompatButton) v.findViewById(R.id.to_btn);
        toSelectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(toSelectBtn, true, getActivity().getResources().getString(R.string.select_enddate_title));
            }
        });

        final AppCompatButton summaryBtn = (AppCompatButton) v.findViewById(R.id.special_btn);
        final AppCompatButton specialBtn = (AppCompatButton) v.findViewById(R.id.summary_btn);
        summaryBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectEmployeeId == 0) {
                    if (DingApplication.getInstance().isManager() ||
                            (!DingApplication.getInstance().isManager() && AppHelper.canViewAllReport())) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_employee_msg), Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                String sendData = String.valueOf(selectEmployeeId) + "," + selectedemployeName;
                if (reportType.equals(Constants.REPORT_MONTHLY)) {
                    if (checkDate(monthSelectBtn.getText().toString())) {
                        sendData = sendData + "," + persianYearMonth + "," + Constants.REPORT_MONTHLY;
                    } else {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_month_msg), Toast.LENGTH_SHORT).show();
                        return;
                    }
                } else if (reportType.equals(Constants.REPORT_SPECIAL)) {
                    if (fromDate == null || toDate == null) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_date_range_msg), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String fromDateSt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(fromDate.getTime());
                    String toDateSt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(toDate.getTime());
                    sendData = sendData + "," + fromDateSt + "," + toDateSt + "," + Constants.REPORT_SPECIAL;

                }
                if (isAdded())
                    ((ReportActivity) getActivity()).employeeId = selectEmployeeId;
                ((ReportActivity) getActivity()).changeFragment(ReportFragmentEnum.REPORT_SUMMARY_FRAGMENT, sendData, false, false);
            }
        });
        specialBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectEmployeeId == 0) {
                    if (DingApplication.getInstance().isManager() ||
                            (!DingApplication.getInstance().isManager() && AppHelper.canViewAllReport())) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_employee_msg2), Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
                String sendData = String.valueOf(selectEmployeeId) + "," + selectedemployeName;
                if (reportType.equals(Constants.REPORT_MONTHLY)) {
                    if (checkDate(monthSelectBtn.getText().toString())) {
                        sendData = sendData + "," + persianYearMonth + "," + Constants.REPORT_MONTHLY;
                    } else {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_month_msg), Toast.LENGTH_SHORT).show();
                        return;
                    }
                } else if (reportType.equals(Constants.REPORT_SPECIAL)) {
                    if (fromDate == null || toDate == null) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_date_range_msg), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String fromDateSt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(fromDate.getTime());
                    String toDateSt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(toDate.getTime());
                    sendData = sendData + "," + fromDateSt + "," + toDateSt + "," + Constants.REPORT_SPECIAL;

                }
                if (isAdded())
                    ((ReportActivity) getActivity()).employeeId = selectEmployeeId;
                ((ReportActivity) getActivity()).changeFragment(ReportFragmentEnum.REPORT_ALL_FRAGMENT, sendData, false, false);
            }
        });

        if (((ReportActivity)getActivity()).savedFromDate != null){
            fromDate = ((ReportActivity)getActivity()).savedFromDate;
            fromSelectBtn.setText(((ReportActivity)getActivity()).fromDateString);
        }
        if (((ReportActivity)getActivity()).savedToDate != null){
            toDate = ((ReportActivity)getActivity()).savedToDate;
            toSelectBtn.setText(((ReportActivity)getActivity()).toDateString);
        }
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.reporting_title)
                + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());

        AppHelper.changeFont(v);

        myView = v;
        return v;
    }
    private void initNameSelect(){
        if (isAdded() && ((ReportActivity) getActivity()).employeeId != 0 &&
                dataList != null && dataList.size() > 0){
            int index = 0;
            long savedId = ((ReportActivity) getActivity()).employeeId;
            for(int i = 0;i<dataList.size();i++){
                if (dataList.get(i).getId() == savedId){
                    index = i + 1;
                    selectEmployeeId = dataList.get(i).getId();
                    selectedemployeName = dataList.get(i).getFirst_name() + " " +
                            dataList.get(i).getLast_name();
                }
            }

            nameSpinner.setSelection(index);
        }
    }
    private void showGuid() {
        try {
            DrawerLayout drawer = (DrawerLayout) getActivity().findViewById(R.id.drawer_layout);
            if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT) && !drawer.isDrawerOpen(Gravity.RIGHT)) {
                fancyShowCaseView1 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(myView.findViewById(R.id.top_layout))
                        .focusShape(FocusShape.ROUNDED_RECTANGLE)
                        .roundRectRadius(50)
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.employee_report_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        fancyShowCaseView1.removeView();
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
                        .build();

                fancyShowCaseView2 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(myView.findViewById(R.id.toggle_layout))
                        .focusShape(FocusShape.ROUNDED_RECTANGLE)
                        .roundRectRadius(50)
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.type_report_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                            /*RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            params.addRule(RelativeLayout.CENTER_IN_PARENT);
                            params.setMargins(5,40,0,0);
                            ((TextView) view.findViewById(R.id.guid_desc)).setLayoutParams(params);*/
                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        fancyShowCaseView2.removeView();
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
                        .build();
                fancyShowCaseView3 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(myView.findViewById(R.id.monthly_layout))
                        .focusShape(FocusShape.ROUNDED_RECTANGLE)
                        .roundRectRadius(50)
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.time_report_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                           /* RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            params.addRule(RelativeLayout.CENTER_IN_PARENT);
                            params.setMargins(5,40,0,0);
                            ((TextView) view.findViewById(R.id.guid_desc)).setLayoutParams(params);*/
                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        fancyShowCaseView3.removeView();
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
                        .build();
                fancyShowCaseView4 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(myView.findViewById(R.id.special_btn))
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.spec_report_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());


                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        fancyShowCaseView4.removeView();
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
                        .build();
                fancyShowCaseView5 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(myView.findViewById(R.id.summary_btn))
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.all_report_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());


                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        fancyShowCaseView5.removeView();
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
                                RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                                params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);

                                view.findViewById(R.id.btn_action_1).setLayoutParams(params);
                            }
                        })
                        .closeOnTouch(false)
                        .build();


                if (fancyShowCaseView1 != null) {
                    fancyShowCaseView1.show();
                }
                fancyShowCaseView1.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()) {
                            fancyShowCaseView1.removeView();
                        }
                        if (fancyShowCaseView2 != null) {
                            fancyShowCaseView2.show();
                        }
                    }
                });
                fancyShowCaseView2.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView2 != null && fancyShowCaseView2.isShown()) {
                            fancyShowCaseView2.removeView();
                        }
                        if (fancyShowCaseView3 != null) {
                            fancyShowCaseView3.show();
                        }


                    }
                });
                fancyShowCaseView3.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
                            fancyShowCaseView3.removeView();
                        }
                        if (fancyShowCaseView4 != null) {
                            fancyShowCaseView4.show();
                        }


                    }
                });
                fancyShowCaseView4.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView4 != null && fancyShowCaseView4.isShown()) {
                            fancyShowCaseView4.removeView();
                        }
                        if (fancyShowCaseView5 != null) {
                            fancyShowCaseView5.show();
                        }


                    }
                });
                fancyShowCaseView5.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView5 != null && fancyShowCaseView5.isShown()) {
                            fancyShowCaseView5.removeView();
                        }

                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                    }
                });
            }
        } catch (Exception ex) {

        }

    }

    private boolean checkDate(String date) {
        String[] dateList = date.split("/");
        if (dateList.length > 1) {
            if (dateList[1].equals("سال") || dateList[1].equals("ماه")) {
                return false;
            }
            return true;
        } else {
            return false;
        }
    }

    private void getEmployeeList() {
        String token = DingApplication.getInstance().getToken();
        int nodeid = DingApplication.getInstance().getNodId();
        if (!mView.isAdded())
            mView.show(getActivity().getSupportFragmentManager(), "");

        ReportController.getEmployeeList(token, nodeid, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                showGuid();
                try {
                    mView.dismiss();
                    if (!error) {
                        try {
                            JSONArray employeeArray = new JSONObject(message).getJSONArray("items");
                            if (employeeArray.length() > 0) {
                                employeeNameData.clear();
                                employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title));
                                for (int i = 0; i < employeeArray.length(); i++) {
                                    EmployeListModel model = (new GsonHelper<EmployeListModel>()).
                                            ConvertStringToModel(employeeArray.getJSONObject(i).toString(),
                                                    EmployeListModel.class);
                                    dataList.add(model);
                                    employeeNameData.add(model.getFirst_name() + " " + model.getLast_name());
                                    nameAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                                            R.layout.spinner_item, employeeNameData);
                                    nameAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
                                    nameSpinner.setAdapter(nameAdapter);

                                }
                                initNameSelect();
                            } else {
                                employeeNameData.clear();
                                employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title));
                                Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.reporting_noemployee_error), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            employeeNameData.clear();
                            employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title));
                        }
                    } else {
                        if (message.contains("toserror")) {
                            employeeNameData.clear();
                            employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title));
                            Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else if (message.contains("logout")) {
                            AppHelper.clearData();
                            Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            intent.putExtra("EXIT", true);
                            startActivity(intent);
                        } else if (message.contains("resetnodes")) {
                            Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(mainIntent);
                        } else {
                            employeeNameData.clear();
                            employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title));

                            Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                        }

                    }
                } catch (Exception ex) {

                }

            }
        });

    }

    private void getEmployeeListByEmployee() {
        String token = DingApplication.getInstance().getToken();
        int nodeid = DingApplication.getInstance().getNodId();
        if (!mView.isAdded())
            mView.show(getActivity().getSupportFragmentManager(), "");

        ReportController.getEmployeeListByEmployee(token, nodeid, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                showGuid();
                try {
                    mView.dismiss();
                    if (!error) {
                        try {
                            JSONArray employeeArray = new JSONObject(message).getJSONArray("items");
                            if (employeeArray.length() > 0) {
                                employeeNameData.clear();
                                employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title2));
                                for (int i = 0; i < employeeArray.length(); i++) {
                                    EmployeListModel model = (new GsonHelper<EmployeListModel>()).
                                            ConvertStringToModel(employeeArray.getJSONObject(i).toString(),
                                                    EmployeListModel.class);
                                    dataList.add(model);
                                    employeeNameData.add(model.getFirst_name() + " " + model.getLast_name());
                                    nameAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                                            R.layout.spinner_item, employeeNameData);
                                    nameAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
                                    nameSpinner.setAdapter(nameAdapter);

                                }
                                initNameSelect();
                            } else {
                                employeeNameData.clear();
                                employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title2));
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            employeeNameData.clear();
                            employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title2));
                        }
                    } else {
                        if (message.contains("toserror")) {
                            employeeNameData.clear();
                            employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title2));
                            Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else if (message.contains("logout")) {
                            AppHelper.clearData();
                            Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            intent.putExtra("EXIT", true);
                            startActivity(intent);
                        } else if (message.contains("resetnodes")) {
                            Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(mainIntent);
                        } else {
                            employeeNameData.clear();
                            employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title2));
                            Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                        }

                    }
                } catch (Exception ex) {

                }

            }
        });

    }


    private void showDatePicker(final AppCompatButton button, final boolean hasDay, final String title) {
        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.date_picker_dialog);


        final PersianDatePicker datePicker = (PersianDatePicker) dialog.findViewById(R.id.persian_datepicker);
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.set(Calendar.HOUR_OF_DAY, 7);
        cal.set(Calendar.MINUTE, 30);
        cal.set(Calendar.SECOND, 30);
        PersianCalendar pCal = new PersianCalendar(cal.getTimeInMillis());
        int current = pCal.getPersianYear();

        datePicker.setMinMaxYear(1395, current);
        datePicker.setMaxMinMonth(1, pCal.getPersianMonth());
        datePicker.setMaxMinDay(1, pCal.getPersianDay());

        if (!hasDay) {
            datePicker.setOnlyYearMonth();
            if (persianYearMonth != null && !persianYearMonth.isEmpty()) {
                String yearM = persianYearMonth.split("-")[0];
                String monthM = persianYearMonth.split("-")[1];
                PersianCalendar calP = new PersianCalendar();
                calP.setPersianDate(Integer.parseInt(yearM), Integer.parseInt(monthM), 1);
                datePicker.setDisplayPersianDate(calP);
            }
        }
        if (title.contains(getActivity().getResources().getString(R.string.start_title))) {
            if (fromDate != null) {
                String fromDateSt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(fromDate.getTime());
                Calendar gCal = Calendar.getInstance(Locale.US);
                gCal.set(Calendar.YEAR, Integer.parseInt(fromDateSt.split("-")[0]));
                gCal.set(Calendar.MONTH, Integer.parseInt(fromDateSt.split("-")[1]) - 1);
                gCal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(fromDateSt.split("-")[2]));
                gCal.set(Calendar.HOUR_OF_DAY, 7);
                gCal.set(Calendar.MINUTE, 30);
                gCal.set(Calendar.SECOND, 30);
                datePicker.setDisplayPersianDate(new PersianCalendar(gCal.getTimeInMillis()));
            }
        } else if (title.contains("پایان")) {
            if (toDate != null) {
                String toDateSt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(toDate.getTime());
                Calendar gCal = Calendar.getInstance(Locale.US);
                gCal.set(Calendar.YEAR, Integer.parseInt(toDateSt.split("-")[0]));
                gCal.set(Calendar.MONTH, Integer.parseInt(toDateSt.split("-")[1]) - 1);
                gCal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(toDateSt.split("-")[2]));
                gCal.set(Calendar.HOUR_OF_DAY, 7);
                gCal.set(Calendar.MINUTE, 30);
                gCal.set(Calendar.SECOND, 30);
                datePicker.setDisplayPersianDate(new PersianCalendar(gCal.getTimeInMillis()));

            }
        }
        EditText titleHolTxt = (EditText) dialog.findViewById(R.id.holiday_title);
        titleHolTxt.setVisibility(View.GONE);
        ImageView cancelBtn = (ImageView) dialog.findViewById(R.id.time_clos_btn);
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        ImageView setBtn = (ImageView) dialog.findViewById(R.id.time_check_btn);
        setBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PersianCalendar pCal = datePicker.getDisplayPersianDate();
                if (!hasDay) {
                    String year = String.valueOf(pCal.getPersianYear());
                    String month = pCal.getPersianMonthName();
                    button.setText(month + "/" + year);
                    persianYearMonth = year + "-" + String.valueOf(pCal.getPersianMonth());
                    ((ReportActivity) getActivity()).savedYearMonth = year + "-" + String.valueOf(pCal.getPersianMonth());
                    //fromDate = datePicker.getDisplayDate();
                    String formattedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(datePicker.getDisplayDate().getTime());
                    //Toast.makeText(getActivity().getApplicationContext(), formattedDate.toString(), Toast.LENGTH_SHORT).show();
                } else {
                    if (title.contains(getActivity().getResources().getString(R.string.start_title))) {

                        if (toDate != null) {
                            String time1 = new SimpleDateFormat("yyyyMMdd", Locale.US).format(toDate.getTime());
                            String time2 = new SimpleDateFormat("yyyyMMdd", Locale.US).format(datePicker.getDisplayDate().getTime());
                            if (Integer.parseInt(time1) < Integer.parseInt(time2)) {
                                Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.end_less_start), Toast.LENGTH_SHORT).show();
                                return;
                            }
                        }
                        fromDate = datePicker.getDisplayDate();
                        ((ReportActivity)getActivity()).savedFromDate = fromDate;
                        ((ReportActivity)getActivity()).fromDateString = pCal.getPersianShortDate();
                    } else {
                        if (fromDate != null) {
                            String time3 = new SimpleDateFormat("yyyyMMdd", Locale.US).format(datePicker.getDisplayDate().getTime());
                            String time4 = new SimpleDateFormat("yyyyMMdd", Locale.US).format(fromDate.getTime());
                            if (Integer.parseInt(time3) < Integer.parseInt(time4)) {
                                Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.end_less_start), Toast.LENGTH_SHORT).show();
                                return;
                            }
                        }
                        toDate = datePicker.getDisplayDate();
                        ((ReportActivity)getActivity()).savedToDate = toDate;
                        ((ReportActivity)getActivity()).toDateString = pCal.getPersianShortDate();
                        //String formattedDate = new SimpleDateFormat("yyyy-MM-dd").format(toDate.getTime());
                        //Toast.makeText(getActivity().getApplicationContext(), formattedDate.toString(), Toast.LENGTH_SHORT).show();
                    }
                    button.setText(pCal.getPersianShortDate());
                }
                dialog.dismiss();
            }
        });


        TextView titleTxt = (TextView) dialog.findViewById(R.id.time_bar_title);
        titleTxt.setText(title);

        ViewGroup view = (ViewGroup) dialog.getWindow().getDecorView();
        AppHelper.changeFont(view);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }

    private void getUserInfo() {
        final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
        String lastUpdate = localData.getStringValue(PrefKeyName.LAST_UPDATE_USERINFO.toString());

        RegisterControler.getUserInfo(new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                if (!error) {
                    localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                    AppHelper.saveRemonderModel();
                } else {
                    if (message.contains("toserror")) {
                        Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        mainIntent.putExtra("toserror", "true");
                        startActivity(mainIntent);
                    } else if (message.contains("logout")) {
                        AppHelper.clearData();
                        Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent.putExtra("EXIT", true);
                        startActivity(intent);
                    } else if (message.contains("resetnodes")) {
                        Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(mainIntent);
                    } else {
                        Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
        String lastUpdate = localData.getStringValue(PrefKeyName.LAST_UPDATE_USERINFO.toString());
        String token = DingApplication.getInstance().getToken();
        if (lastUpdate == null || lastUpdate.isEmpty()) {
            getUserInfo();
        } else {
            long lastmili = Long.parseLong(lastUpdate);
            Calendar cal = Calendar.getInstance();
            long nowmili = cal.getTimeInMillis();
            long def = nowmili - nowmili;
            if (def / 1000 >= 7200) {
                getUserInfo();
            }
        }
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    if (getActivity() == null) {
                        Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ReportActivity.class);
                        DingApplication.getInstance().getContext().startActivity(managerIntent);
                    } else {
                        getActivity().onBackPressed();
                    }
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onPause() {
        if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()) {
            fancyShowCaseView1.removeView();
        }
        if (fancyShowCaseView2 != null && fancyShowCaseView2.isShown()) {
            fancyShowCaseView2.removeView();
        }
        if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
            fancyShowCaseView3.removeView();
        }
        if (fancyShowCaseView4 != null && fancyShowCaseView4.isShown()) {
            fancyShowCaseView4.removeView();
        }
        if (fancyShowCaseView5 != null && fancyShowCaseView5.isShown()) {
            fancyShowCaseView5.removeView();
        }

        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        super.onPause();
    }
}
