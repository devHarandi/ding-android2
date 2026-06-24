package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Paint;
import android.os.Bundle;
import androidx.annotation.IdRes;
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
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.EmployeeControler;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.PersianDatePicker;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Model.AttendanceLiveModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.View.MySpinnerAdapter;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/**
 * Created by APPSUN101 on 7/24/2017.
 */

public class RequestAttendanceAddFragment extends Fragment {
    private CatLoadingView mView;
    private String type = "in";
    private Date reqDate;
    private List<String> enterType = new ArrayList<>();
    private AppCompatButton timeBtn;
    private TimePicker picker;
    private List<String> engType = new ArrayList<>();
    private String timeString = "";
    private boolean editMode = false;
    private Dialog timedialog, datedialog;
    private LinearLayout attendanceType;

    public static final RequestAttendanceAddFragment newInstance() {
        RequestAttendanceAddFragment f = new RequestAttendanceAddFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.request_attendance_add, container, false);
        Log.d("ContextStatus","RequestAttendanceAddFragment");
        mView = new CatLoadingView();
        attendanceType = (LinearLayout) v.findViewById(R.id.start_type_layout);
        attendanceType.setVisibility(View.GONE);
        getInfo();

        enterType.add(getActivity().getResources().getString(R.string.normal_attendance_title));
        enterType.add(getActivity().getResources().getString(R.string.leave_attendance_title));
        enterType.add(getActivity().getResources().getString(R.string.mission_attendance_title));

        //engType.add("select");
        engType.add("normal");
        engType.add("leave");
        engType.add("mission");
        final Spinner enterSpiner = (Spinner) v.findViewById(R.id.starttime_spinner);
        MySpinnerAdapter enterAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, enterType);

        enterAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        enterSpiner.setAdapter(enterAdapter);
        final LinearLayout enterLayout = (LinearLayout) v.findViewById(R.id.start_time_layout);

        timeBtn = (AppCompatButton) v.findViewById(R.id.start_time_btn);
        timeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!timeString.isEmpty()) {
                    String h = timeString.split(":")[0];
                    String m = timeString.split(":")[1];
                    editMode = true;
                    showTimePicker(enterLayout, Integer.parseInt(h), Integer.parseInt(m));
                } else {
                    editMode = false;
                    showTimePicker(enterLayout, 0, 0);
                }

            }
        });

        AppCompatButton okBtn = (AppCompatButton) v.findViewById(R.id.continue_btn);
        okBtn.setText("ثبت");
        final AppCompatButton dateBtn = (AppCompatButton) v.findViewById(R.id.date_btn);
        dateBtn.setText(getActivity().getResources().getString(R.string.request_attendance_date));

        TextView nameTxt = (TextView) v.findViewById(R.id.employee_name);

        nameTxt.setVisibility(View.VISIBLE);
        nameTxt.setText(DingApplication.getInstance().getEmployeeName());

        dateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(dateBtn);
            }
        });

        RadioGroup inoutRadio = (RadioGroup) v.findViewById(R.id.inout_radio);
        inoutRadio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, @IdRes int checkedId) {
                if (checkedId == R.id.in_radio) {
                    type = "in";
                } else {
                    type = "out";
                }
            }
        });


        final AppCompatEditText employeDescTxt = (AppCompatEditText) v.findViewById(R.id.lastname_edttxt);
        TextInputLayout unitnameLayout = (TextInputLayout) v.findViewById(R.id.name_layout);
        unitnameLayout.setTypeface(DingApplication.getInstance().getCustomFont());

        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (reqDate == null) {
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_attendance_date_start), Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!validateTime(timeBtn.getText().toString())) {
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.requestattendance_time_error), Toast.LENGTH_SHORT).show();
                    return;
                }

                HashMap<String, String> params = new HashMap<>();

                //params.put("employee_id", String.valueOf(selectEmployeeId));
                params.put("employee_description", employeDescTxt.getText().toString());

                String fromDateSt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(reqDate.getTime());
                fromDateSt = fromDateSt + " " + timeString;
                params.put("requested_datetime", fromDateSt);
                int typeEnter = enterSpiner.getSelectedItemPosition();
                params.put("type", engType.get(typeEnter));
                params.put("action", type);

                String token = DingApplication.getInstance().getToken();
                int nodeid = DingApplication.getInstance().getNodId();
                if (!mView.isAdded())
                    mView.show(getActivity().getSupportFragmentManager(), "");
                if (isAdded()) {
                    ManagerControler.postAttendanceRequest(token, nodeid, params, new GetRegisterControlerListener() {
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
                                ex.printStackTrace();
                            }

                        }
                    });
                }
            }
        });

        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.request_attendance_text) +
                System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());


        AppHelper.changeFont(v);
        AppHelper.changeNumericFont(((TextView) toolbar.findViewById(R.id.toolbar_title)));
        return v;
    }

    private boolean validateTime(String time) {
        String[] startSplit = time.split(":");
        if (startSplit.length <= 1) {
            return false;
        }
        return true;
    }

    @Override
    public void onResume() {
        super.onResume();
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    if (getActivity() != null) {
                        ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                    } else {
                        Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), EmployeeManageActivity.class);
                        DingApplication.getInstance().getContext().startActivity(managerIntent);
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void showDatePicker(final AppCompatButton button) {
        if (isAdded()) {
            datedialog = new Dialog(getActivity());
            datedialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            datedialog.setContentView(R.layout.date_picker_dialog);

            final PersianDatePicker datePicker = (PersianDatePicker) datedialog.findViewById(R.id.persian_datepicker);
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

            EditText titleHolTxt = (EditText) datedialog.findViewById(R.id.holiday_title);
            titleHolTxt.setVisibility(View.GONE);
            ImageView cancelBtn = (ImageView) datedialog.findViewById(R.id.time_clos_btn);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    datedialog.dismiss();
                }
            });

            ImageView setBtn = (ImageView) datedialog.findViewById(R.id.time_check_btn);
            setBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PersianCalendar pCal = datePicker.getDisplayPersianDate();
                    reqDate = datePicker.getDisplayDate();
                    button.setText(pCal.getPersianLongDate());
                    datedialog.dismiss();
                }
            });


            TextView titleTxt = (TextView) datedialog.findViewById(R.id.time_bar_title);

            titleTxt.setText(getActivity().getResources().getString(R.string.request_attendance_date));


            ViewGroup view = (ViewGroup) datedialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(datedialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            datedialog.show();
            datedialog.getWindow().setAttributes(lp);
        }
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        if (timedialog != null && timedialog.isShowing()) {
            timedialog.dismiss();
        }
        if (datedialog != null && datedialog.isShowing()) {
            datedialog.dismiss();
        }

        super.onPause();
    }

    private void showTimePicker(final LinearLayout clickedBtn, int h, int m) {
        if (isAdded()) {
            timedialog = new Dialog(getActivity());
            timedialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            timedialog.setContentView(R.layout.time_picker_dialog);

            ViewGroup view = (ViewGroup) timedialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            picker = (TimePicker) timedialog.findViewById(R.id.timePicker1);

            picker.setIs24HourView(true);
            set_timepicker_text_colour(picker);
            String time = ((AppCompatButton) clickedBtn.getChildAt(1)).getText().toString();
            String[] times = time.split(":");
            if (times.length > 1) {
                int oldH = Integer.parseInt(times[0]);
                int oldM = Integer.parseInt(times[1]);
                picker.setCurrentHour(oldH);
                picker.setCurrentMinute(oldM);
            }
            ImageView closeDialog = (ImageView) timedialog.findViewById(R.id.time_clos_btn);
            closeDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    timedialog.dismiss();
                }
            });

            ImageView okDialog = (ImageView) timedialog.findViewById(R.id.time_check_btn);
            okDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int hour = picker.getCurrentHour();
                    int min = picker.getCurrentMinute();
                    String hourSt = String.valueOf(hour).length() == 1 ? "0" + String.valueOf(hour) : String.valueOf(hour);
                    String minSt = String.valueOf(min).length() == 1 ? "0" + String.valueOf(min) : String.valueOf(min);
                    ((AppCompatButton) clickedBtn.getChildAt(1)).setText(hourSt + ":" + minSt);
                    timeString = hourSt + ":" + minSt;
                    clickedBtn.getChildAt(0).setVisibility(View.VISIBLE);
                    timedialog.dismiss();
                }
            });
            if (editMode) {
                picker.setCurrentHour(h);
                picker.setCurrentMinute(m);
            }
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(timedialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            timedialog.show();
            timedialog.getWindow().setAttributes(lp);
        }
    }

    private void set_timepicker_text_colour(TimePicker time_picker) {
        if (isAdded()) {
            Resources system = Resources.getSystem();
            int hour_numberpicker_id = system.getIdentifier("hour", "id", "android");
            int minute_numberpicker_id = system.getIdentifier("minute", "id", "android");
            int ampm_numberpicker_id = system.getIdentifier("amPm", "id", "android");

            NumberPicker hour_numberpicker = (NumberPicker) time_picker.findViewById(hour_numberpicker_id);
            NumberPicker minute_numberpicker = (NumberPicker) time_picker.findViewById(minute_numberpicker_id);
            NumberPicker ampm_numberpicker = (NumberPicker) time_picker.findViewById(ampm_numberpicker_id);

            if (hour_numberpicker != null) {
                set_numberpicker_text_colour(hour_numberpicker);
            }
            if (minute_numberpicker != null) {
                set_numberpicker_text_colour(minute_numberpicker);
            }
            if (ampm_numberpicker != null) {
                set_numberpicker_text_colour(ampm_numberpicker);
            }
        }
    }

    private void set_numberpicker_text_colour(NumberPicker number_picker) {
        if (isAdded()) {
            final int count = number_picker.getChildCount();
            final int color = getResources().getColor(R.color.text_color);


            for (int i = 0; i < count; i++) {
                View child = number_picker.getChildAt(i);
                AppHelper.changeNumericFont(child);
                try {
                    Field wheelpaint_field = number_picker.getClass().getDeclaredField("mSelectorWheelPaint");
                    wheelpaint_field.setAccessible(true);
                    ((Paint) wheelpaint_field.get(number_picker)).setTypeface(DingApplication.getInstance().getCustomFontFarsiDigit());
                    ((Paint) wheelpaint_field.get(number_picker)).setColor(color);
                    ((EditText) child).setTextColor(color);
                    ((EditText) child).setTypeface(DingApplication.getInstance().getCustomFontFarsiDigit());
                    number_picker.invalidate();
                } catch (NoSuchFieldException e) {
                    Log.w("setNumberTextColor", e);
                } catch (IllegalAccessException e) {
                    Log.w("setNumberextColor", e);
                } catch (IllegalArgumentException e) {
                    Log.w("setNumberextColor", e);
                } catch (ClassCastException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void getInfo() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            EmployeeControler.getAttendanceInfo(token, nodeid, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {
                            AttendanceLiveModel infoModel = (new GsonHelper<AttendanceLiveModel>()).ConvertStringToModel(message, AttendanceLiveModel.class);
                            if (infoModel.isHas_shift()) {
                                if (!AppHelper.isModeSimple()) {
                                    attendanceType.setVisibility(View.VISIBLE);
                                } else {
                                    attendanceType.setVisibility(View.GONE);
                                }
                            } else {
                                attendanceType.setVisibility(View.GONE);
                            }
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
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }
}
