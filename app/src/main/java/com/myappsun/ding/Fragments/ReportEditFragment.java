package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Paint;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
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
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import com.myappsun.ding.Activities.ReportActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Controlers.ReportController;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.ReportFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.ReportTimeModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.View.MySpinnerAdapter;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Created by APPSUN101 on 2017-02-28.
 */

public class ReportEditFragment extends Fragment {
    String modelString;
    private List<String> exitType = new ArrayList<>();
    private List<String> engType = new ArrayList<>();
    private List<String> enterType = new ArrayList<>();
    private boolean editMode = false;
    private static final int CURRECT_TIME=0,TIME_ERROR_START_NOTFILL=1,TIME_ERROR_END_NOTFILL=2,START_GREATER_THAN_END=3;
    private AppCompatButton startBtn;
    private AppCompatButton endBtn;
    private ReportTimeModel timeModel;
    private long employeid;
    private CatLoadingView mView;
    private String sendDate;
    private TimePicker picker;

    public static final ReportEditFragment newInstance(String data) {
        ReportEditFragment f = new ReportEditFragment();
        Bundle bdl = new Bundle();
        bdl.putString("modelstring", data);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        modelString = getArguments().get("modelstring").toString();
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.report_edit_fragment, container, false);
        final String[] models = modelString.split("!");

        mView = new CatLoadingView();

        if (!models[1].isEmpty()) {
            editMode = true;
            timeModel= (new GsonHelper<ReportTimeModel>()).ConvertStringToModel(models[1], ReportTimeModel.class);
        }
        sendDate = models[3];
        employeid = Long.parseLong( models[2]);


        //exitType.add(getActivity().getResources().getString(R.string.exit_type_attendance_title));
        exitType.add(getActivity().getResources().getString(R.string.normal_attendance_title));
        exitType.add(getActivity().getResources().getString(R.string.leave_attendance_title));
        exitType.add(getActivity().getResources().getString(R.string.mission_attendance_title));

        //enterType.add(getActivity().getResources().getString(R.string.enter_type_attendance_title));
        enterType.add(getActivity().getResources().getString(R.string.normal_attendance_title));
        enterType.add(getActivity().getResources().getString(R.string.leave_attendance_title));
        enterType.add(getActivity().getResources().getString(R.string.mission_attendance_title));

        //engType.add("select");
        engType.add("normal");
        engType.add("leave");
        engType.add("mission");

        final Spinner enterSpiner = (Spinner) v.findViewById(R.id.starttime_spinner);
        final Spinner exitSpiner = (Spinner) v.findViewById(R.id.endtime_spinner);
        MySpinnerAdapter enterAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, enterType);
        MySpinnerAdapter exitAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, exitType);
        enterAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        exitAdapter.setDropDownViewResource(R.layout.spinner_item_drop);

        enterSpiner.setAdapter(enterAdapter);
        exitSpiner.setAdapter(exitAdapter);

        final LinearLayout enterLayout = (LinearLayout) v.findViewById(R.id.start_time_layout);
        final LinearLayout exitLayout = (LinearLayout) v.findViewById(R.id.end_time_layout);

        if (editMode) {
            if (timeModel.getEnterTime() != null && !timeModel.getEnterTime().equals("--:--")){
                enterLayout.getChildAt(0).setVisibility(View.VISIBLE);
                ((AppCompatButton) enterLayout.getChildAt(1)).setText(timeModel.getEnterTime());
            }


            if (timeModel.getExitTime() != null && !timeModel.getExitTime().equals("--:--") &&  !timeModel.getExitTime().isEmpty()){
                exitLayout.getChildAt(0).setVisibility(View.VISIBLE);
                ((AppCompatButton) exitLayout.getChildAt(1)).setText(timeModel.getExitTime());
            }
            if (timeModel.getEnterTypr() != null){
                if (timeModel.getEnterTypr().equalsIgnoreCase("normal")) {
                    enterSpiner.setSelection(0);
                } else if (timeModel.getEnterTypr().equalsIgnoreCase("leave")){
                    enterSpiner.setSelection(1);
                }else if (timeModel.getEnterTypr().equalsIgnoreCase("mission")){
                    enterSpiner.setSelection(2);
                }
            }else{
                enterSpiner.setSelection(0);
            }

            if (timeModel.getExitType() != null){
                if (timeModel.getExitType().equalsIgnoreCase("normal")) {
                    exitSpiner.setSelection(0);
                } else  if (timeModel.getExitType().equalsIgnoreCase("leave")){
                    exitSpiner.setSelection(1);
                } else  if (timeModel.getExitType().equalsIgnoreCase("mission")){
                    exitSpiner.setSelection(2);
                }
            }else{
                exitSpiner.setSelection(0);
            }

        }

        startBtn = (AppCompatButton) v.findViewById(R.id.start_time_btn);
        startBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (editMode && timeModel.getEnterTime() != null && !timeModel.getEnterTime().isEmpty()){
                    String h = timeModel.getEnterTime().split(":")[0];
                    String m = timeModel.getEnterTime().split(":")[1];
                    showDatePicker(enterLayout,Integer.parseInt(h),Integer.parseInt(m));
                }else{
                    showDatePicker(enterLayout,0,0);
                }

            }
        });
        endBtn = (AppCompatButton) v.findViewById(R.id.end_time_btn);
        endBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (editMode && timeModel.getExitTime() != null && !timeModel.getExitTime().isEmpty()){
                    String h = timeModel.getExitTime().split(":")[0];
                    String m = timeModel.getExitTime().split(":")[1];
                    showDatePicker(exitLayout,Integer.parseInt(h),Integer.parseInt(m));
                }else{
                    showDatePicker(exitLayout,0,0);
                }

            }
        });

        AppCompatButton registerBtn = (AppCompatButton)v.findViewById(R.id.register_btn);
        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int result = validateStartEndTime();
                if (result == START_GREATER_THAN_END){
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.start_gt_end_msg), Toast.LENGTH_SHORT).show();
                    return;
                }else if (result == TIME_ERROR_END_NOTFILL){
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.endtime_insert_msg), Toast.LENGTH_SHORT).show();
                    return;
                }else if (result == TIME_ERROR_START_NOTFILL){
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.starttime_insert_msg), Toast.LENGTH_SHORT).show();
                    return;
                }else{
                    int typeEnter = enterSpiner.getSelectedItemPosition();
                    /*if(typeEnter <= 0){
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.set_enter_type_msg), Toast.LENGTH_SHORT).show();
                        return;
                    }*/
                    int typeExit = exitSpiner.getSelectedItemPosition();
                    /*if(typeExit <= 0){
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.set_exit_type_msg), Toast.LENGTH_SHORT).show();
                        return;
                    }*/

                    if(editMode){
                        long addId = timeModel.getId();
                        timeModel = new ReportTimeModel(addId,startBtn.getText().toString(),endBtn.getText().toString(),
                                engType.get(typeEnter),engType.get(typeExit));
                        putEditData();
                        //dataModel.getTimeList().set(pos,timeModel);
                    }else{
                        timeModel = new ReportTimeModel(0,startBtn.getText().toString(),endBtn.getText().toString(),
                                engType.get(typeEnter),engType.get(typeExit));
                        postAddDate();
                        //dataModel.getTimeList().add(timeModel);
                    }

                }
            }
        });
        AppHelper.changeFont(v);
        return v;
    }

    private void putEditData(){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");

            ReportController.putDayTime(token, nodeid, employeid, sendDate, timeModel.getId(), timeModel, new GetRegisterControlerListener() {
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
                            ((ReportActivity) getActivity()).changeFragment(ReportFragmentEnum.REPORT_DAY_FRAGMENT, "", false, false);
                        }
                    } catch (Exception ex) {

                    }

                }
            });
        }
    }

    private void postAddDate(){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");

            ReportController.postDayTime(token, nodeid, employeid, sendDate, timeModel, new GetRegisterControlerListener() {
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
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.add_success_msg), Toast.LENGTH_SHORT).show();
                            ((ReportActivity) getActivity()).changeFragment(ReportFragmentEnum.REPORT_DAY_FRAGMENT, "", false, false);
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

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK){
                    if (getActivity() != null){
                        ((ReportActivity)getActivity()).changeFragment(ReportFragmentEnum.REPORT_DAY_FRAGMENT,"",false,false);
                    }else{
                        Intent reportIntent = new Intent(DingApplication.getInstance().getContext(),ReportActivity.class);
                        DingApplication.getInstance().getContext().startActivity(reportIntent);
                    }
                    return true;
                }
                return false;
            }
        });
    }
    private void showDatePicker(final LinearLayout clickedBtn,int h,int m){
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.time_picker_dialog);

            ViewGroup view = (ViewGroup) dialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            picker = (TimePicker) dialog.findViewById(R.id.timePicker1);
        /*if (Build.VERSION.SDK_INT == 21 || Build.VERSION.SDK_INT == 22) {
            picker = (TimePicker)dialog.findViewById(R.id.timePicker2);
            dialog.findViewById(R.id.timePicker2).setVisibility(View.VISIBLE);
            dialog.findViewById(R.id.timePicker1).setVisibility(View.GONE);
        }else{
            picker = (TimePicker)dialog.findViewById(R.id.timePicker1);
            dialog.findViewById(R.id.timePicker1).setVisibility(View.VISIBLE);
            dialog.findViewById(R.id.timePicker2).setVisibility(View.GONE);
        }*/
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
            ImageView closeDialog = (ImageView) dialog.findViewById(R.id.time_clos_btn);
            closeDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });

            ImageView okDialog = (ImageView) dialog.findViewById(R.id.time_check_btn);
            okDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int hour = picker.getCurrentHour();
                    int min = picker.getCurrentMinute();
                    String hourSt = String.valueOf(hour).length() == 1 ? "0" + String.valueOf(hour) : String.valueOf(hour);
                    String minSt = String.valueOf(min).length() == 1 ? "0" + String.valueOf(min) : String.valueOf(min);
                    ((AppCompatButton) clickedBtn.getChildAt(1)).setText(hourSt + ":" + minSt);
                    clickedBtn.getChildAt(0).setVisibility(View.VISIBLE);
                    dialog.dismiss();
                }
            });
            if (editMode) {
                picker.setCurrentHour(h);
                picker.setCurrentMinute(m);
            }
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(dialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.show();
            dialog.getWindow().setAttributes(lp);
        }
    }

    private void set_timepicker_text_colour(TimePicker time_picker){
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

    private void set_numberpicker_text_colour(NumberPicker number_picker){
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
    private int validateStartEndTime(){
        String[] startSplit = startBtn.getText().toString().split(":");
        if (startSplit.length <= 1){
            return TIME_ERROR_START_NOTFILL;
        }

        String[] endSplit = endBtn.getText().toString().split(":");
        if (endSplit.length <= 1){
            return TIME_ERROR_END_NOTFILL;
        }

        Calendar startCal = Calendar.getInstance(Locale.US);
        startCal.set(Calendar.HOUR_OF_DAY,Integer.parseInt(startSplit[0]));
        startCal.set(Calendar.MINUTE,Integer.parseInt(startSplit[1]));

        Calendar endCal = Calendar.getInstance(Locale.US);
        endCal.set(Calendar.HOUR_OF_DAY,Integer.parseInt(endSplit[0]));
        endCal.set(Calendar.MINUTE,Integer.parseInt(endSplit[1]));

        if (startCal.getTimeInMillis() > endCal.getTimeInMillis()){
            return START_GREATER_THAN_END;
        }

        return CURRECT_TIME;
    }

    private boolean validateTime(String time){
        String[] startSplit = time.split(":");
        if (startSplit.length <= 1){
            return false;
        }
        return true;
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        super.onPause();
    }
}
