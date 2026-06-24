package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.tabs.TabLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.DayOfWeekModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.View.ShiftAddPagerAdapter;

import java.util.ArrayList;

/**
 * Created by APPSUN101 on 2017-02-23.
 */

public class HolidayFragment extends Fragment {
    private ViewPager pager;
    private ShiftAddPagerAdapter pagerAdapt;
    private CatLoadingView mView;
    private TabLayout mTabLayout;
    private boolean isBackPressed = false;
    private boolean isFinishForm = false;
    private String shiftTitle;
    private boolean isPaused = false;
    boolean overloadAtHoliday = false;
    public static final HolidayFragment newInstance() {
        HolidayFragment f = new HolidayFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.holiday_fragment, container, false);
        Log.d("ContextStatus","HolidayFragment");

        mTabLayout = (TabLayout) v.findViewById(R.id.tab_holiday_layout);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.internal_holiday_title)), 0, false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.official_holiday_title)), 1, false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.declare_shift_title)), 2, true);
        if (!ManagerControler.isEdit && !ManagerControler.isDraft) {
            ManagerControler.daysOfWeekList = new ArrayList<>();
            ManagerControler.internalData = new ArrayList<>();
            ManagerControler.officialRxceptionData = new ArrayList<>();
            ManagerControler.globalOfficialList = new ArrayList<>();

            for (int i = 0; i < 7; i++) {
                ManagerControler.daysOfWeekList.add(new DayOfWeekModel());
            }
        }

        pager = (ViewPager) v.findViewById(R.id.sh_viewpager);
        pager.setOffscreenPageLimit(4);
        pagerAdapt = new ShiftAddPagerAdapter(getActivity().getSupportFragmentManager(), 3);
        pager.setAdapter(pagerAdapt);
        pager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(mTabLayout));

        mView = new CatLoadingView();

        mTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (pager != null)
                    pager.setCurrentItem(tab.getPosition());
                else
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "shift");

            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                if (tab.getPosition() == 2) {
                    ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).setLastTabSelect();
                }

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
        pager.setCurrentItem(2);
        AppHelper.changeFont(v);

        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((ImageButton) toolbar.findViewById(R.id.refresh_btn)).setVisibility(View.GONE);
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText("تعطیلات شیفت");
        AppCompatButton addShiftBtn = (AppCompatButton) v.findViewById(R.id.ok_btn);
        addShiftBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                 shiftTitle = ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).getShiftTile();
                overloadAtHoliday = ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).isOverloadAtHoliday();
                ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).setLastTabSelect();
                if (validateSendData(shiftTitle)) {
                    String token = DingApplication.getInstance().getToken();
                    int nodid = DingApplication.getInstance().getNodId();
                    if (!mView.isAdded())
                        mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
                    ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).reSetShftTitle();
                    if (isAdded()) {
                        ManagerControler.sendAddShift(token, nodid, shiftTitle, overloadAtHoliday, new GetRegisterControlerListener() {
                            @Override
                            public void onRegisterResultListener(boolean error, String message) {
                                try {
                                    if (mView != null) {
                                        mView.dismiss();
                                    }

                                    if (error) {
                                        isFinishForm = false;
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
                                            ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).setShftTitle(shiftTitle);
                                            ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).setOverloadAtHoliday(overloadAtHoliday);
                                            Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        if (isAdded()) {
                                            isFinishForm = true;
                                            if (ManagerControler.isDraft) {
                                                SaveLocalData local = new SaveLocalData(getActivity().getApplicationContext());
                                                local.setBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString(), false);
                                                local.setStringValue(PrefKeyName.DRAFT_SHIFT.toString(), "");
                                                local.setStringValue(PrefKeyName.DRAFT_SHIFT_NAME.toString(), "");
                                            }

                                            ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).reSetShftTitle();

                                            resetData();
                                            Toast.makeText(getActivity().getApplicationContext(),
                                                    getActivity().getResources().getString(R.string.shift_success_send_toast), Toast.LENGTH_SHORT).show();
                                            if (((ManagerActivity) getActivity()).isAddEmployee) {
                                                ((ManagerActivity) getActivity()).isAddEmployee = false;
                                                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_EMPLOYEE_FRAGMENT, "");
                                                return;

                                            }
                                            if (((ManagerActivity) getActivity()).isEmployeeEdit) {
                                                ((ManagerActivity) getActivity()).isEmployeeEdit = false;
                                                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYE_SPEC_FRAGMENT,
                                                        String.valueOf(((ManagerActivity) getActivity()).employeId));
                                                return;
                                            }
                                            if (!((ManagerActivity) getActivity()).isAddEmployee && !((ManagerActivity) getActivity()).isEmployeeEdit) {
                                                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "shift");
                                            }
                                        }
                                    }
                                } catch (Exception ex) {

                                }

                            }
                        });
                    }
                }
            }
        });
        AppCompatButton clearShiftBtn = (AppCompatButton) v.findViewById(R.id.correct_btn);
        clearShiftBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMessageDialog();
            }
        });

        return v;
    }

    private void resetForm() {
        if (isAdded()) {
            SaveLocalData local = new SaveLocalData(getActivity().getApplicationContext());
            local.setBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString(), false);
            local.setStringValue(PrefKeyName.DRAFT_SHIFT.toString(), "");
            ManagerControler.shiftTitle = "";
            ManagerControler.hasHolidayOverLoad = false;
            ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).reSetShftTitle();

            resetData();
            mTabLayout.removeAllTabs();
            mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.internal_holiday_title)), 0, false);
            mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.official_holiday_title)), 1, false);
            mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.declare_shift_title)), 2, true);
            if (!ManagerControler.isEdit && !ManagerControler.isDraft) {
                ManagerControler.daysOfWeekList = new ArrayList<>();
                ManagerControler.internalData = new ArrayList<>();
                ManagerControler.officialRxceptionData = new ArrayList<>();
                ManagerControler.globalOfficialList = new ArrayList<>();

                for (int i = 0; i < 7; i++) {
                    ManagerControler.daysOfWeekList.add(new DayOfWeekModel());
                }
            }

            pagerAdapt = new ShiftAddPagerAdapter(getActivity().getSupportFragmentManager(), 3);
            pager.setAdapter(pagerAdapt);
            pager.setOffscreenPageLimit(4);
            pager.setCurrentItem(2);
            pager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(mTabLayout));
        }
    }

    private void showMessageDialog() {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.exit_dialog);

            AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
            okBtn.setText(getActivity().getResources().getString(R.string.yes_add_shift_dialog_message));
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    resetForm();
                    dialog.dismiss();
                }
            });
            AppCompatButton cancelBtn = (AppCompatButton) dialog.findViewById(R.id.cancel_btn);
            cancelBtn.setText(getActivity().getResources().getString(R.string.no_add_shift_dialog_message));
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    return;

                }
            });

            TextView messageTxt = (TextView) dialog.findViewById(R.id.message_txt);
            messageTxt.setText(getActivity().getResources().getString(R.string.add_shift_dialog_message));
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

    private boolean validateSendData(String title) {
        if (title == null || title.trim().isEmpty()) {
            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_shift_name_msg), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (ManagerControler.daysOfWeekList == null || ManagerControler.daysOfWeekList.size() == 0) {
            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.add_subshift_msg), Toast.LENGTH_SHORT).show();
            return false;
        }
        for (int i = 0; i < ManagerControler.daysOfWeekList.size(); i++) {
            String dayName = "";
            switch (i) {
                case 0:
                    dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.sat_day_title);
                    break;
                case 1:
                    dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.sun_day_title);
                    break;
                case 2:
                    dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.mon_day_title);
                    break;
                case 3:
                    dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.thu_day_title);
                    break;
                case 4:
                    dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.wed_day_title);
                    break;
                case 5:
                    dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.tus_day_title);
                    break;
                case 6:
                    dayName = DingApplication.getInstance().getContext().getResources().getString(R.string.fri_day_title);
                    break;
            }
            if (ManagerControler.daysOfWeekList.get(i) == null) {
                ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).setLastTabSelect();
            }
            if (ManagerControler.daysOfWeekList.get(i) == null) {
                Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.add_subshift_msg), Toast.LENGTH_SHORT).show();
                return false;
            }
            if (!ManagerControler.daysOfWeekList.get(i).is_holiday()) {
                if (ManagerControler.daysOfWeekList.get(i).getSub_shifts() == null ||
                        ManagerControler.daysOfWeekList.get(i).getSub_shifts().size() == 0) {
                    String msgError = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.subshift_days_incomplete_error),
                            dayName);
                    Toast.makeText(getActivity().getApplicationContext(), msgError, Toast.LENGTH_SHORT).show();
                    return false;
                }
            }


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
                    isBackPressed = true;
                    if (ManagerControler.isEdit) {
                        ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).reSetShftTitle();
                        resetData();
                        mTabLayout.removeAllTabs();
                        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.internal_holiday_title)), 0, false);
                        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.official_holiday_title)), 1, false);
                        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.declare_shift_title)), 2, true);
                        pagerAdapt = new ShiftAddPagerAdapter(getActivity().getSupportFragmentManager(), 3);
                        pager.setAdapter(pagerAdapt);
                        pager.setOffscreenPageLimit(4);
                        pager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(mTabLayout));
                    }
                    if (((ManagerActivity) getActivity()).isAddEmployee) {
                        ((ManagerActivity) getActivity()).isAddEmployee = false;
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_EMPLOYEE_FRAGMENT, "");
                        return true;
                    }
                    if (((ManagerActivity) getActivity()).isEmployeeEdit) {
                        ((ManagerActivity) getActivity()).isEmployeeEdit = false;
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYE_SPEC_FRAGMENT,
                                String.valueOf(((ManagerActivity) getActivity()).employeId));
                        return true;
                    }
                    if (!((ManagerActivity) getActivity()).isAddEmployee && !((ManagerActivity) getActivity()).isEmployeeEdit) {
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "shift");
                    }
                    return true;
                }
                return false;
            }
        });

        if (isPaused){
            isPaused = false;
            if (((ManagerActivity) getActivity()).isAddEmployee) {
                ((ManagerActivity) getActivity()).isAddEmployee = false;
                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_EMPLOYEE_FRAGMENT, "");

            }
            if (((ManagerActivity) getActivity()).isEmployeeEdit) {
                ((ManagerActivity) getActivity()).isEmployeeEdit = false;
                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYE_SPEC_FRAGMENT,
                        String.valueOf(((ManagerActivity) getActivity()).employeId));
            }
            if (!((ManagerActivity) getActivity()).isAddEmployee && !((ManagerActivity) getActivity()).isEmployeeEdit) {
                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "shift");
            }
        }
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        try {

            ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).setLastTabSelect();
            if (ManagerControler.isEdit) {
                    /*SaveLocalData local = new SaveLocalData(getActivity().getApplicationContext());
                    local.setBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString(), false);
                    local.setStringValue(PrefKeyName.DRAFT_SHIFT.toString(), "");*/
                ((ManagerActivity) getActivity()).isEmployeeEdit = false;
                ((ManagerActivity) getActivity()).isAddEmployee = false;
                ManagerControler.isEdit = false;
                resetData();
                isPaused = true;
                /*if (((ManagerActivity) getActivity()).isAddEmployee) {
                    ((ManagerActivity) getActivity()).isAddEmployee = false;
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_EMPLOYEE_FRAGMENT, "");

                }
                if (((ManagerActivity) getActivity()).isEmployeeEdit) {
                    ((ManagerActivity) getActivity()).isEmployeeEdit = false;
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYE_SPEC_FRAGMENT,
                            String.valueOf(((ManagerActivity) getActivity()).employeId));
                }
                if (!((ManagerActivity) getActivity()).isAddEmployee && !((ManagerActivity) getActivity()).isEmployeeEdit) {
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "shift");
                }*/

            } else {
                if (((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).getShiftTile() != null &&
                        !((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).getShiftTile().isEmpty()) {
                    ManagerControler.shiftTitle = ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).getShiftTile();
                    ManagerControler.hasHolidayOverLoad = ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).isOverloadAtHoliday();
                }
                if (ManagerControler.checkNeedDraft() && !isFinishForm) {
                    ManagerControler.saveShiftLocal();
                }/* else {
                    SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
                    local.setStringValue(PrefKeyName.DRAFT_SHIFT.toString(), "");
                    local.setBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString(), false);
                }*/
            }
            ManagerControler.isEdit = false;
            if (pagerAdapt != null && pagerAdapt.getRegisteredFragment(2) != null) {
                ((ManageAddShift) pagerAdapt.getRegisteredFragment(2)).reSetShftTitle();
            }
            pagerAdapt = new ShiftAddPagerAdapter(getActivity().getSupportFragmentManager(), 3);
            pager = null;
            isPaused = true;

            /*if (((ManagerActivity) getActivity()).isAddEmployee) {
                ((ManagerActivity) getActivity()).isAddEmployee = false;
                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_EMPLOYEE_FRAGMENT, "");

            }
            if (((ManagerActivity) getActivity()).isEmployeeEdit) {
                ((ManagerActivity) getActivity()).isEmployeeEdit = false;
                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYE_SPEC_FRAGMENT,
                        String.valueOf(((ManagerActivity) getActivity()).employeId));
            }
            if (!((ManagerActivity) getActivity()).isAddEmployee && !((ManagerActivity) getActivity()).isEmployeeEdit) {
                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "shift");
            }*/
        } catch (Exception ex) {
            ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "shift");
            ex.printStackTrace();
        }
        super.onPause();

    }

    private void resetData() {
        if (isAdded()) {
            ManagerControler.daysOfWeekList = new ArrayList<>();
            ManagerControler.internalData = new ArrayList<>();
            ManagerControler.officialRxceptionData = new ArrayList<>();
            ManagerControler.internalEditList = new ArrayList<>();
            ManagerControler.globalOfficialList = new ArrayList<>();
            ManagerControler.hasHoliday = true;
            ManagerControler.isEdit = false;
            ManagerControler.isDraft = false;
            ManagerControler.shiftTitle = "";
            ManagerControler.hasHolidayOverLoad = false;
            for (int i = 0; i < 7; i++) {
                ManagerControler.daysOfWeekList.add(new DayOfWeekModel());
            }
        }
    }
}
