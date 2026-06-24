package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.tabs.TabLayout;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

/**
 * Created by APPSUN101 on 2017-02-21.
 */

public class ManagerEmployeeFragment extends Fragment {

    private boolean isShift = false;

    public static final ManagerEmployeeFragment newInstance(String data)
    {
        ManagerEmployeeFragment f = new ManagerEmployeeFragment();
        Bundle bdl = new Bundle(1);
        bdl.putString("isshift", data);
        f.setArguments(bdl);
        return f;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments().get("isshift") != null && !getArguments().get("isshift").toString().isEmpty()){
            isShift = true;
        }

    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.manager_employee_fragment, container, false);


        final TabLayout mTabLayout = (TabLayout) v.findViewById(R.id.tablayout);
        final TabLayout.Tab shiftTab = mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.shift_title));
        final TabLayout.Tab employeeTab = mTabLayout.newTab().setText(getActivity().getResources().getString(R.string.employee_title_tab_title));
        mTabLayout.addTab(shiftTab,0,false);
        mTabLayout.addTab(employeeTab,1,true);
        mTabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
        mTabLayout.setTabMode(TabLayout.MODE_FIXED);
        mTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0){
                    getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.tab_master_container,
                            ManageShiftListFragment.newInstance(), "MANAGE_SHIFT_LIST_FRAGMENT").commit();
                }else if (tab.getPosition() == 1){
                    getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.tab_master_container,
                            ManageEmployeeListFragment.newInstance(), "MANAGE_EMPLOYEE_LIST_FRAGMENT").commit();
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
        ((ImageButton)toolbar.findViewById(R.id.refresh_btn)).setVisibility(View.GONE);
        ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(DingApplication.getInstance().getNodTitle());
        if (!isShift){
            getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.tab_master_container,
                    ManageEmployeeListFragment.newInstance(), "MANAGE_EMPLOYEE_LIST_FRAGMENT").commit();
        }else{
            TabLayout.Tab tab = mTabLayout.getTabAt(0);
            tab.select();
            getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.tab_master_container,
                    ManageShiftListFragment.newInstance(), "MANAGE_SHIFT_LIST_FRAGMENT").commit();
        }

        return v;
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
                        if (DingApplication.getInstance().isManager()){
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ManagerActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        }else{
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), EmployeeManageActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        }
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
