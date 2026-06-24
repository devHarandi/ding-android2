package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.tabs.TabLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;

import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.View.WeekDayPagerAdapter;

/**
 * Created by APPSUN101 on 2017-02-22.
 */

public class ManageAddShift extends Fragment {
    private EditText shftTitle;
    private int lastTabSelect = 0;
    private WeekDayPagerAdapter adapter;
    boolean overloadAtHoliday = false;
    AppCompatCheckBox overloadHolidayCheck;
    public static final ManageAddShift newInstance() {
        ManageAddShift f = new ManageAddShift();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        setRetainInstance(true);
        final View v = inflater.inflate(R.layout.manage_add_shift, container, false);

        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.declare_shift_title2) +
                 System.getProperty("line.separator")  + DingApplication.getInstance().getNodTitle());

        TabLayout mTabLayout = (TabLayout) v.findViewById(R.id.days_tablayout);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.fri_day_title)), 0, false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.tus_day_title)), 1, false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.wed_day_title)), 2, false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.thu_day_title)), 3, false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.mon_day_title)), 4, false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.sun_day_title)), 5, false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.sat_day_title)), 6, true);

        final ViewPager pager = (ViewPager) v.findViewById(R.id.weekdays_viewpager);
        pager.setOffscreenPageLimit(8);

        shftTitle = (EditText) v.findViewById(R.id.shiftname_edttxt);
        if (ManagerControler.isEdit || ManagerControler.isDraft){
            shftTitle.setText(ManagerControler.shiftTitle);
        }

        adapter = new WeekDayPagerAdapter(getActivity().getSupportFragmentManager(), 7);

        pager.setAdapter(adapter);
        pager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(mTabLayout));
        mTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                lastTabSelect = tab.getPosition();
                pager.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                try{
                    int pos = tab.getPosition();
                    int dayPos = ((ShiftSubSettingFragment) adapter.getRegisteredFragment(pos)).getNumber();
                    ManagerControler.daysOfWeekList.set(dayPos,
                            ((ShiftSubSettingFragment) adapter.getRegisteredFragment(pos)).getDayOfWeekData());
                }catch (Exception ex){
                    ex.printStackTrace();
                }

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        overloadHolidayCheck = v.findViewById(R.id.holiday_overload_check);
        overloadHolidayCheck.setChecked(ManagerControler.hasHolidayOverLoad);
        overloadHolidayCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                overloadAtHoliday = isChecked;
                ManagerControler.hasHolidayOverLoad = isChecked;
            }
        });
        pager.setCurrentItem(6);
        AppHelper.changeFont(v);


        return v;
    }

    public boolean isOverloadAtHoliday() {
        return overloadAtHoliday;
    }

    public void setOverloadAtHoliday(boolean overloadAtHoliday) {
        this.overloadAtHoliday = overloadAtHoliday;
        overloadHolidayCheck.setChecked(overloadAtHoliday);
    }

    public String getShiftTile() {
        return shftTitle.getText().toString();
    }

    public void reSetShftTitle(){
        shftTitle.setText("");
    }
    public void setShftTitle(String tt){
        shftTitle.setText(tt);
    }
    public void setLastTabSelect() {
        for(int i = 0; i < 7;i++){
            try{
                int dayPos = ((ShiftSubSettingFragment) adapter.getRegisteredFragment(i)).getNumber();
                ManagerControler.daysOfWeekList.set(dayPos,
                        ((ShiftSubSettingFragment) adapter.getRegisteredFragment(i)).getDayOfWeekData());
            }catch(Exception e){
                e.getMessage();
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

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK){
                    if (getActivity() == null){
                        Intent managerIntent = new Intent(DingApplication.getInstance().getContext(),ManagerActivity.class);
                        DingApplication.getInstance().getContext().startActivity(managerIntent);
                    }else{
                        getActivity().onBackPressed();
                    }
                    return true;
                }
                return false;
            }
        });
    }
}
