package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.textfield.TextInputLayout;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Controlers.ReportController;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.PersianDatePicker;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Model.EmployeListModel;
import com.myappsun.ding.Model.LeaveTypeModel;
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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/**
 * Created by APPSUN101 on 2017-03-12.
 */

public class RequetAddLeaveFragment extends Fragment {
    private CatLoadingView mView;
    private Spinner employeeSpinne;
    private Spinner typeSpinne;
    private List<String> employeeNameData = new ArrayList<>();
    private List<String> typeeNameData = new ArrayList<>();
    private List<EmployeListModel> dataList = new ArrayList<>();
    private List<LeaveTypeModel> typeList = new ArrayList<>();

    private MySpinnerAdapter nameAdapter;
    private MySpinnerAdapter typeAdapter;
    private long selectEmployeeId = 0;
    private String selectedemployeName = "";
    private Date reqDate;

    public static final RequetAddLeaveFragment newInstance() {
        RequetAddLeaveFragment f = new RequetAddLeaveFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.request_leave_add, container, false);
        Log.d("ContextStatus","RequetAddLeaveFragment");
        mView = new CatLoadingView();
        employeeSpinne = (Spinner) v.findViewById(R.id.employee_spinner);
        typeSpinne = (Spinner) v.findViewById(R.id.type_spinner);
        AppCompatButton okBtn = (AppCompatButton) v.findViewById(R.id.continue_btn);
        okBtn.setText("ثبت");
        final AppCompatButton dateBtn = (AppCompatButton) v.findViewById(R.id.date_btn);
        if (AppHelper.getRequestType().equals("leave")) {
            dateBtn.setText(getActivity().getResources().getString(R.string.leave_date_title));
            typeSpinne.setVisibility(View.VISIBLE);
        } else {
            dateBtn.setText(getActivity().getResources().getString(R.string.mission_date_title));
            typeSpinne.setVisibility(View.GONE);
        }

        TextView nameTxt = (TextView) v.findViewById(R.id.employee_name);
        if (DingApplication.getInstance().isManager()) {
            nameTxt.setVisibility(View.GONE);
            okBtn.setText(getActivity().getResources().getString(R.string.request_manager_btn));
            getEmployeeList();
        } else {
            employeeSpinne.setVisibility(View.GONE);
            nameTxt.setVisibility(View.VISIBLE);
            nameTxt.setText(DingApplication.getInstance().getEmployeeName());
            if (AppHelper.getRequestType().equals("leave")) {
                if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
                getLeaveType();
            }

        }


        employeeNameData.clear();
        employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title3));
        typeeNameData.clear();

        typeeNameData.add(getActivity().getResources().getString(R.string.leave_type_title2));


        dateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(dateBtn);
            }
        });

        final AppCompatEditText employeDescTxt = (AppCompatEditText) v.findViewById(R.id.lastname_edttxt);
        TextInputLayout unitnameLayout = (TextInputLayout)v.findViewById(R.id.name_layout);
        unitnameLayout.setTypeface(DingApplication.getInstance().getCustomFont());
        typeAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, typeeNameData);
        typeAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        typeSpinne.setAdapter(typeAdapter);

        if (DingApplication.getInstance().isManager()) {

            employeeSpinne.setVisibility(View.VISIBLE);
            nameTxt.setVisibility(View.GONE);
            nameAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                    R.layout.spinner_item, employeeNameData);
            nameAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
            employeeSpinne.setAdapter(nameAdapter);
            employeeSpinne.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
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
            employeeSpinne.setVisibility(View.GONE);
            nameTxt.setVisibility(View.VISIBLE);
            selectEmployeeId = 0;
            selectedemployeName = DingApplication.getInstance().getEmployeeName();
        }
        // if (AppHelper.getRequestType().equals("leave")){
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (reqDate == null) {
                    if (AppHelper.getRequestType().contains("leave"))
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_leave_date_start), Toast.LENGTH_SHORT).show();
                    else
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_mission_date_start), Toast.LENGTH_SHORT).show();

                    return;
                }
                if (typeSpinne.getSelectedItemPosition() == 0 && AppHelper.getRequestType().equals("leave")) {
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_leave_type_start), Toast.LENGTH_SHORT).show();
                    return;
                }
                if (selectEmployeeId == 0 && DingApplication.getInstance().isManager()) {
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_employee_msg3), Toast.LENGTH_SHORT).show();
                    return;
                }

                HashMap<String, String> params = new HashMap<>();
                if (AppHelper.getRequestType().equals("leave")) {
                    params.put("type_id", String.valueOf(typeList.get(typeSpinne.getSelectedItemPosition() - 1).getId()));
                }

                params.put("employee_id", String.valueOf(selectEmployeeId));
                if (DingApplication.getInstance().isManager()) {
                    params.put("description", employeDescTxt.getText().toString());
                } else {
                    params.put("employee_message", employeDescTxt.getText().toString());
                }

                String fromDateSt = new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(reqDate.getTime());
                params.put("datetime", fromDateSt);

                String token = DingApplication.getInstance().getToken();
                int nodeid = DingApplication.getInstance().getNodId();
                if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
                if (isAdded()) {
                    ManagerControler.postLeave(token, nodeid, AppHelper.getRequestType(), params, new GetRegisterControlerListener() {
                        @Override
                        public void onRegisterResultListener(boolean error, String message) {
                            try {
                                mView.dismiss();
                                if (error) {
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
                                } else {
                                    String type = getActivity().getResources().getString(R.string.mission_attendance_title);
                                    if (AppHelper.getRequestType().equals("leave")) {
                                        type = getActivity().getResources().getString(R.string.leave_attendance_title);
                                    }
                                    Toast.makeText(getActivity().getApplicationContext(), getActivity().getResources().getString(R.string.add_request_success_toast), Toast.LENGTH_SHORT).show();
                                    if (DingApplication.getInstance().isManager()) {
                                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                                    } else {
                                        ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                                    }

                                }
                            } catch (Exception ex) {

                            }

                        }
                    });
                }
            }
        });

        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        if (AppHelper.getRequestType().equals("leave")) {
            ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.add_leave_page_title) +
                    System.getProperty("line.separator") +
                    DingApplication.getInstance().getNodTitle());
        } else {
            ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.add_mission_page_title) +
                    System.getProperty("line.separator") +
                    DingApplication.getInstance().getNodTitle());
        }


        AppHelper.changeFont(v);
        AppHelper.changeNumericFont(((TextView) toolbar.findViewById(R.id.toolbar_title)));
        return v;
    }

    private void getEmployeeList() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");

            ReportController.getEmployeeList(token, nodeid, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        if (!error) {
                            if (isAdded()) {
                                try {
                                    JSONArray employeeArray = new JSONObject(message).getJSONArray("items");
                                    if (employeeArray.length() > 0) {
                                        employeeNameData.clear();
                                        employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title3));
                                        for (int i = 0; i < employeeArray.length(); i++) {
                                            EmployeListModel model = (new GsonHelper<EmployeListModel>()).
                                                    ConvertStringToModel(employeeArray.getJSONObject(i).toString(),
                                                            EmployeListModel.class);
                                            dataList.add(model);
                                            employeeNameData.add(model.getFirst_name() + " " + model.getLast_name());
                                            nameAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                                                    R.layout.spinner_item, employeeNameData);
                                            nameAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
                                            employeeSpinne.setAdapter(nameAdapter);
                                        }
                                    } else {
                                        employeeNameData.clear();
                                        employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title3));
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                    employeeNameData.clear();
                                    employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title3));
                                }
                            }
                        } else {
                            if (message.contains("toserror")) {
                                employeeNameData.clear();
                                employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title3));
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
                                employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title3));
                                Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                            }

                        }
                        if (AppHelper.getRequestType().equals("leave")) {
                            getLeaveType();
                        } else {
                            mView.dismiss();
                        }
                    } catch (Exception ex) {

                    }


                }
            });
        }

    }

    private void getLeaveType() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();

            ManagerControler.getLeaveTypeList(token, nodeid, "leave", new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (error) {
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
                                employeeNameData.clear();
                                employeeNameData.add(getActivity().getResources().getString(R.string.employee_select_title3));
                                Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                            }

                        } else {
                            try {
                                JSONArray typeArray = new JSONObject(message).getJSONArray("items");
                                if (typeArray.length() > 0) {
                                    typeeNameData.clear();
                                    typeeNameData.add(getActivity().getResources().getString(R.string.leave_type_title2));
                                    for (int i = 0; i < typeArray.length(); i++) {
                                        LeaveTypeModel model = (new GsonHelper<LeaveTypeModel>()).
                                                ConvertStringToModel(typeArray.getJSONObject(i).toString(),
                                                        LeaveTypeModel.class);
                                        typeList.add(model);
                                        typeeNameData.add(model.getTitle());
                                        typeAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                                                R.layout.spinner_item, typeeNameData);
                                        typeAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
                                        typeSpinne.setAdapter(typeAdapter);
                                    }
                                } else {
                                    typeeNameData.clear();
                                    typeeNameData.add(getActivity().getResources().getString(R.string.leave_type_title2));
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                                typeeNameData.clear();
                                typeeNameData.add(getActivity().getResources().getString(R.string.leave_type_title2));
                            }

                        }
                    } catch (Exception ex) {

                    }

                }
            });
        }
    }
    private void getUserInfo(){
        if (isAdded()) {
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
    }
    @Override
    public void onResume() {
        super.onResume();
        final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
        String lastUpdate = localData.getStringValue(PrefKeyName.LAST_UPDATE_USERINFO.toString());
        String token = DingApplication.getInstance().getToken();
        if (lastUpdate == null || lastUpdate.isEmpty()){
            getUserInfo();
        }else{
            long lastmili = Long.parseLong(lastUpdate);
            Calendar cal = Calendar.getInstance();
            long nowmili = cal.getTimeInMillis();
            long def = nowmili - nowmili;
            if (def/1000 >= 7200){
                getUserInfo();
            }
        }
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    if (getActivity() != null) {
                        if (DingApplication.getInstance().isManager()) {
                            ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                        } else {
                            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                        }
                    } else {
                        if (DingApplication.getInstance().isManager()) {
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ManagerActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        } else {
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), EmployeeManageActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        }
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void showDatePicker(final AppCompatButton button) {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.date_picker_dialog);

            final PersianDatePicker datePicker = (PersianDatePicker) dialog.findViewById(R.id.persian_datepicker);
            Calendar cal = Calendar.getInstance(Locale.US);
            cal.set(Calendar.HOUR_OF_DAY, 7);
            cal.set(Calendar.MINUTE, 30);
            cal.set(Calendar.SECOND, 30);
            PersianCalendar pcal = new PersianCalendar(cal.getTimeInMillis());
            /*if (pcal.getPersianMonth() == 12) {
                datePicker.setMinMaxYear(pcal.getPersianYear(), pcal.getPersianYear() + 1);
                datePicker.setMaxMinMonth(pcal.getPersianMonth() - 1, 1);

            } else {
                if (pcal.getPersianMonth() == 1) {
                    datePicker.setMinMaxYear(pcal.getPersianYear() - 1, pcal.getPersianYear());
                    datePicker.setMaxMinMonth(12, 2);
                } else {
                    datePicker.setMinMaxYear(pcal.getPersianYear(), pcal.getPersianYear());
                    datePicker.setMaxMinMonth(pcal.getPersianMonth() - 1, pcal.getPersianMonth() + 1);
                }


            }*/
            if (reqDate != null) {
                String fromDateSt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(reqDate.getTime());
                Calendar gCal = Calendar.getInstance(Locale.US);
                gCal.set(Calendar.YEAR, Integer.parseInt(fromDateSt.split("-")[0]));
                gCal.set(Calendar.MONTH, Integer.parseInt(fromDateSt.split("-")[1]) - 1);
                gCal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(fromDateSt.split("-")[2]));
                gCal.set(Calendar.HOUR_OF_DAY, 7);
                gCal.set(Calendar.MINUTE, 30);
                gCal.set(Calendar.SECOND, 30);
                datePicker.setDisplayPersianDate(new PersianCalendar(gCal.getTimeInMillis()));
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
                    reqDate = datePicker.getDisplayDate();
                    button.setText(pCal.getPersianLongDate());
                    dialog.dismiss();
                }
            });


            TextView titleTxt = (TextView) dialog.findViewById(R.id.time_bar_title);

            if (AppHelper.getRequestType().equals("leave")) {
                titleTxt.setText(getActivity().getResources().getString(R.string.leave_date_title));
            } else {
                titleTxt.setText(getActivity().getResources().getString(R.string.mission_date_title));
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
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        super.onPause();
    }
}
