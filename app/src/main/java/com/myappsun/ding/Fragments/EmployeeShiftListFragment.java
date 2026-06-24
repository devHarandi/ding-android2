package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Controlers.EmployeeControler;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.DayOfWeekModel;
import com.myappsun.ding.Model.EmployeeShiftModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.View.EmployeeShiftListItem;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-27.
 */

public class EmployeeShiftListFragment extends Fragment{
    CatLoadingView mView;
    TextView toolbarTitle;

    public static final EmployeeShiftListFragment newInstance() {
        EmployeeShiftListFragment f = new EmployeeShiftListFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.employee_shift_list, container, false);
        AppHelper.changeFont(v);
        mView = new CatLoadingView();
        Log.d("ContextStatus","EmployeeShiftListFragment");
        getShif();

        Toolbar toolbar = (Toolbar)getActivity().findViewById(R.id.toolbar);
        toolbarTitle = (TextView)toolbar.findViewById(R.id.toolbar_title);
        toolbarTitle.setText(getActivity().getResources().getString(R.string.shift_title2) + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());
        ImageView refBtn = (ImageView)toolbar.findViewById(R.id.refresh_btn);
        refBtn.setVisibility(View.GONE);
        return v;
    }

    private void getShif(){
        if (isAdded()) {
            int nodid = DingApplication.getInstance().getNodId();
            String token = DingApplication.getInstance().getToken();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            EmployeeControler.getEmployeeShifts(token, nodid, new GetRegisterControlerListener() {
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
                                ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                            }
                        } else {
                            EmployeeShiftModel model = (new GsonHelper<EmployeeShiftModel>()).ConvertStringToModel(message, EmployeeShiftModel.class);
                            toolbarTitle.setText(getActivity().getResources().getString(R.string.shift_title) + " " + model.getTitle() + " " + System.getProperty("line.separator") +
                                    DingApplication.getInstance().getNodTitle());
                            setList(model);
                        }
                    } catch (Exception ex) {

                    }

                }
            });
        }
    }

    private void setList(EmployeeShiftModel model){
        if (isAdded()) {
            List<DayOfWeekModel> daysList = model.getShifts();
            for (DayOfWeekModel dayOfWeek : daysList) {
                switch (dayOfWeek.getDay()) {
                    case 0:
                        LinearLayout layout0 = (LinearLayout) getActivity().findViewById(R.id.day0_layout);
                        TextView holiday0 = (TextView) getActivity().findViewById(R.id.day0_message);
                        if (dayOfWeek.is_holiday()) {
                            holiday0.setVisibility(View.VISIBLE);
                            holiday0.setText(getActivity().getResources().getString(R.string.holiday_checkbox));
                        } else {
                            if (dayOfWeek.getSub_shifts() == null || dayOfWeek.getSub_shifts().size() == 0) {
                                holiday0.setVisibility(View.VISIBLE);
                                holiday0.setText(getActivity().getResources().getString(R.string.has_no_shift_title));
                            } else {
                                holiday0.setVisibility(View.GONE);
                                for (int i = 0; i < dayOfWeek.getSub_shifts().size(); i++) {
                                    EmployeeShiftListItem item = new EmployeeShiftListItem(getActivity());
                                    item.setStartTime(dayOfWeek.getSub_shifts().get(i).getStartTime());
                                    item.setEndTime(dayOfWeek.getSub_shifts().get(i).getEndTime());
                                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.setMargins(0, 5, 0, 5);
                                    item.setLayoutParams(params);
                                    item.setPadding(15, 15, 15, 15);
                                    layout0.addView(item);
                                }
                            }
                        }
                        break;
                    case 1:
                        LinearLayout layout1 = (LinearLayout) getActivity().findViewById(R.id.day1_layout);
                        TextView holiday1 = (TextView) getActivity().findViewById(R.id.day1_message);
                        if (dayOfWeek.is_holiday()) {
                            holiday1.setVisibility(View.VISIBLE);
                            holiday1.setText(getActivity().getResources().getString(R.string.holiday_checkbox));
                        } else {
                            if (dayOfWeek.getSub_shifts() == null || dayOfWeek.getSub_shifts().size() == 0) {
                                holiday1.setVisibility(View.VISIBLE);
                                holiday1.setText(getActivity().getResources().getString(R.string.has_no_shift_title));
                            } else {
                                holiday1.setVisibility(View.GONE);
                                for (int i = 0; i < dayOfWeek.getSub_shifts().size(); i++) {
                                    EmployeeShiftListItem item = new EmployeeShiftListItem(getActivity());
                                    item.setStartTime(dayOfWeek.getSub_shifts().get(i).getStartTime());
                                    item.setEndTime(dayOfWeek.getSub_shifts().get(i).getEndTime());
                                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.setMargins(0, 5, 0, 5);
                                    item.setLayoutParams(params);
                                    item.setPadding(15, 15, 15, 15);
                                    layout1.addView(item);
                                }
                            }
                        }
                        break;
                    case 2:
                        LinearLayout layout2 = (LinearLayout) getActivity().findViewById(R.id.day2_layout);
                        TextView holiday2 = (TextView) getActivity().findViewById(R.id.day2_message);
                        if (dayOfWeek.is_holiday()) {
                            holiday2.setVisibility(View.VISIBLE);
                            holiday2.setText(getActivity().getResources().getString(R.string.holiday_checkbox));
                        } else {
                            if (dayOfWeek.getSub_shifts() == null || dayOfWeek.getSub_shifts().size() == 0) {
                                holiday2.setVisibility(View.VISIBLE);
                                holiday2.setText(getActivity().getResources().getString(R.string.has_no_shift_title));
                            } else {
                                holiday2.setVisibility(View.GONE);
                                for (int i = 0; i < dayOfWeek.getSub_shifts().size(); i++) {
                                    EmployeeShiftListItem item = new EmployeeShiftListItem(getActivity());
                                    item.setStartTime(dayOfWeek.getSub_shifts().get(i).getStartTime());
                                    item.setEndTime(dayOfWeek.getSub_shifts().get(i).getEndTime());
                                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.setMargins(0, 5, 0, 5);
                                    item.setLayoutParams(params);
                                    item.setPadding(15, 15, 15, 15);
                                    layout2.addView(item);
                                }
                            }
                        }
                        break;
                    case 3:
                        LinearLayout layout3 = (LinearLayout) getActivity().findViewById(R.id.day3_layout);
                        TextView holiday3 = (TextView) getActivity().findViewById(R.id.day3_message);
                        if (dayOfWeek.is_holiday()) {
                            holiday3.setVisibility(View.VISIBLE);
                            holiday3.setText(getActivity().getResources().getString(R.string.holiday_checkbox));
                        } else {
                            if (dayOfWeek.getSub_shifts() == null || dayOfWeek.getSub_shifts().size() == 0) {
                                holiday3.setVisibility(View.VISIBLE);
                                holiday3.setText(getActivity().getResources().getString(R.string.has_no_shift_title));
                            } else {
                                holiday3.setVisibility(View.GONE);
                                for (int i = 0; i < dayOfWeek.getSub_shifts().size(); i++) {
                                    EmployeeShiftListItem item = new EmployeeShiftListItem(getActivity());
                                    item.setStartTime(dayOfWeek.getSub_shifts().get(i).getStartTime());
                                    item.setEndTime(dayOfWeek.getSub_shifts().get(i).getEndTime());
                                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.setMargins(0, 5, 0, 5);
                                    item.setLayoutParams(params);
                                    item.setPadding(15, 15, 15, 15);
                                    layout3.addView(item);
                                }
                            }
                        }
                        break;
                    case 4:
                        LinearLayout layout4 = (LinearLayout) getActivity().findViewById(R.id.day4_layout);
                        TextView holiday4 = (TextView) getActivity().findViewById(R.id.day4_message);
                        if (dayOfWeek.is_holiday()) {
                            holiday4.setVisibility(View.VISIBLE);
                            holiday4.setText(getActivity().getResources().getString(R.string.holiday_checkbox));
                        } else {
                            if (dayOfWeek.getSub_shifts() == null || dayOfWeek.getSub_shifts().size() == 0) {
                                holiday4.setVisibility(View.VISIBLE);
                                holiday4.setText(getActivity().getResources().getString(R.string.has_no_shift_title));
                            } else {
                                holiday4.setVisibility(View.GONE);
                                for (int i = 0; i < dayOfWeek.getSub_shifts().size(); i++) {
                                    EmployeeShiftListItem item = new EmployeeShiftListItem(getActivity());
                                    item.setStartTime(dayOfWeek.getSub_shifts().get(i).getStartTime());
                                    item.setEndTime(dayOfWeek.getSub_shifts().get(i).getEndTime());
                                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.setMargins(0, 5, 0, 5);
                                    item.setLayoutParams(params);
                                    item.setPadding(15, 15, 15, 15);
                                    layout4.addView(item);
                                }
                            }
                        }
                        break;
                    case 5:
                        LinearLayout layout5 = (LinearLayout) getActivity().findViewById(R.id.day5_layout);
                        TextView holiday5 = (TextView) getActivity().findViewById(R.id.day5_message);
                        if (dayOfWeek.is_holiday()) {
                            holiday5.setVisibility(View.VISIBLE);
                            holiday5.setText(getActivity().getResources().getString(R.string.holiday_checkbox));
                        } else {
                            if (dayOfWeek.getSub_shifts() == null || dayOfWeek.getSub_shifts().size() == 0) {
                                holiday5.setVisibility(View.VISIBLE);
                                holiday5.setText(getActivity().getResources().getString(R.string.has_no_shift_title));
                            } else {
                                holiday5.setVisibility(View.GONE);
                                for (int i = 0; i < dayOfWeek.getSub_shifts().size(); i++) {
                                    EmployeeShiftListItem item = new EmployeeShiftListItem(getActivity());
                                    item.setStartTime(dayOfWeek.getSub_shifts().get(i).getStartTime());
                                    item.setEndTime(dayOfWeek.getSub_shifts().get(i).getEndTime());
                                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.setMargins(0, 5, 0, 5);
                                    item.setLayoutParams(params);
                                    item.setPadding(15, 15, 15, 15);
                                    layout5.addView(item);
                                }
                            }
                        }
                        break;
                    case 6:
                        LinearLayout layout6 = (LinearLayout) getActivity().findViewById(R.id.day6_layout);
                        TextView holiday6 = (TextView) getActivity().findViewById(R.id.day6_message);
                        if (dayOfWeek.is_holiday()) {
                            holiday6.setVisibility(View.VISIBLE);
                            holiday6.setText(getActivity().getResources().getString(R.string.holiday_checkbox));
                        } else {
                            if (dayOfWeek.getSub_shifts() == null || dayOfWeek.getSub_shifts().size() == 0) {
                                holiday6.setVisibility(View.VISIBLE);
                                holiday6.setText(getActivity().getResources().getString(R.string.has_no_shift_title));
                            } else {
                                holiday6.setVisibility(View.GONE);
                                for (int i = 0; i < dayOfWeek.getSub_shifts().size(); i++) {
                                    EmployeeShiftListItem item = new EmployeeShiftListItem(getActivity());
                                    item.setStartTime(dayOfWeek.getSub_shifts().get(i).getStartTime());
                                    item.setEndTime(dayOfWeek.getSub_shifts().get(i).getEndTime());
                                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.setMargins(0, 5, 0, 5);
                                    item.setLayoutParams(params);
                                    item.setPadding(15, 15, 15, 15);
                                    layout6.addView(item);
                                }
                            }
                        }
                        break;
                }
            }
        }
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
                    ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        super.onPause();
    }
}
