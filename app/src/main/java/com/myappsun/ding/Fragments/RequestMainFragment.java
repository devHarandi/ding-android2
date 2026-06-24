package com.myappsun.ding.Fragments;

import android.os.Bundle;
import com.google.android.material.tabs.TabLayout;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

/**
 * Created by APPSUN101 on 2017-03-11.
 */

public class RequestMainFragment extends Fragment {
    private TabLayout mTabLayout;

    public static final RequestMainFragment newInstance()
    {
        RequestMainFragment f = new RequestMainFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.request_main_fragment, container, false);
        Log.d("ContextStatus","RequestMainFragment");

        mTabLayout = (TabLayout) v.findViewById(R.id.tablayout);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.request_attendance_text)),0,false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.mission_attendance_title)),1,false);
        mTabLayout.addTab(mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.leave_attendance_title)),2,true);

        mTabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
        mTabLayout.setTabMode(TabLayout.MODE_FIXED);
        mTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 1){
                    AppHelper.setRequestType("mission");
                    getChildFragmentManager().beginTransaction().replace(R.id.tab_container,
                            RequestLeaveListFragment.newInstance(), "MANAGE_MISSION_LIST_FRAGMENT").commit();
                }else if (tab.getPosition() == 2){
                    AppHelper.setRequestType("leave");
                    getChildFragmentManager().beginTransaction().replace(R.id.tab_container,
                            RequestLeaveListFragment.newInstance(), "MANAGE_REQUEST_LIST_FRAGMENT").commit();
                }else if (tab.getPosition() == 0){
                    AppHelper.setRequestType("attendance");
                    getChildFragmentManager().beginTransaction().replace(R.id.tab_container,
                            RequestAttendanceListFragment.newInstance(), "MANAGE_ATTENDANCE_REQUEST_LIST_FRAGMENT").commit();
                }

            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
        AppHelper.changeFont(v);

        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);

        try{
            ((ImageButton)toolbar.findViewById(R.id.refresh_btn)).setVisibility(View.GONE);
        }catch (Exception e){
           e.printStackTrace();
        }

        ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.request_title_page_title)
                + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());
        
        if (AppHelper.getRequestType().equals("leave")){

            getChildFragmentManager().beginTransaction().replace(R.id.tab_container,
                    RequestLeaveListFragment.newInstance(), "MANAGE_REQUEST_LIST_FRAGMENT").commit();
        }else if (AppHelper.getRequestType().equals("mission")){
            TabLayout.Tab tab = mTabLayout.getTabAt(1);
            tab.select();
        }else if (AppHelper.getRequestType().equals("attendance")){
            TabLayout.Tab tab = mTabLayout.getTabAt(0);
            tab.select();
        }

        return v;
    }



}
