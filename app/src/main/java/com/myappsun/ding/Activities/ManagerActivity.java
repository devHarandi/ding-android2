package com.myappsun.ding.Activities;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.navigation.NavigationView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Fragments.HolidayFragment;
import com.myappsun.ding.Fragments.ManageAddEmployeeConfirm;
import com.myappsun.ding.Fragments.ManageAddEmployeeFinal;
import com.myappsun.ding.Fragments.ManageAddEmployeeFragment;
import com.myappsun.ding.Fragments.ManageEmployeeListFragment;
import com.myappsun.ding.Fragments.ManageEmpoyeeSpecProp;
import com.myappsun.ding.Fragments.ManageListFragment;
import com.myappsun.ding.Fragments.ManageLiveDetaileFragment;
import com.myappsun.ding.Fragments.ManageShiftListFragment;
import com.myappsun.ding.Fragments.RequestAttTimeEditFragment;
import com.myappsun.ding.Fragments.RequestAttendanceEditFragment;
import com.myappsun.ding.Fragments.RequestAttendanceViewFragment;
import com.myappsun.ding.Fragments.RequestLeaveEditFragment;
import com.myappsun.ding.Fragments.RequestMainFragment;
import com.myappsun.ding.Fragments.RequetAddLeaveFragment;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;

import java.util.HashMap;

/**
 * Created by APPSUN101 on 2017-02-08.
 */

public class ManagerActivity extends AppCompatActivity {

    public static boolean isAddEmployee = false;
    public static boolean isEmployeeEdit = false;
    public static long employeId = 0;

    public static HashMap<String, String> tempData = new HashMap<>();
    private ImageButton refreshBtn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));
        setContentView(R.layout.manage_activity);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        refreshBtn = (ImageButton) toolbar.findViewById(R.id.refresh_btn);
        /*View view = getLayoutInflater().inflate(R.layout.custom_toolbar, null);
        toolbar.addView(view);*/
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDefaultDisplayHomeAsUpEnabled(false);

        final DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        /*ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);

        drawer.setDrawerListener(toggle);*/
        Log.d("ContextStatus","ManagerActivity");
        drawer.closeDrawer(Gravity.RIGHT);
        ImageButton toggleDrawer = (ImageButton) toolbar.findViewById(R.id.toggle_drawer);
        toggleDrawer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawer.openDrawer(Gravity.RIGHT);
            }
        });



        /*toggle.syncState();*/
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        //navigationView.setNavigationItemSelectedListener(this);
        AppHelper.setManagerDrawer(navigationView, ManagerActivity.this, drawer, false, false);
        ImageView logoutBtn = (ImageView) navigationView.findViewById(R.id.logout_btn);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutMessageDialog();
            }
        });

        AppHelper.changeFont(toolbar);

        if (!DingApplication.getInstance().isManager()) {
            Intent employeeManageIntent = new Intent(this, EmployeeManageActivity.class);
            employeeManageIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(employeeManageIntent);
            finish();
        }
        String firstFrag = getIntent().getStringExtra("firstfragment");
        if (firstFrag != null && firstFrag.equals("MANAGE_EMPLOYEE_LIST_FRAGMENT")) {
            changeFragment(ManageFragmentEnum.MANAGE_EMPLOYEE_LIST_FRAGMENT, "");
        } else if (firstFrag != null && firstFrag.equals("MANAGE_REQUEST_MAIN_FRAGMENT")) {
            changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
        }else if(firstFrag != null && firstFrag.equals("MANAGE_SHIFT_FRAGMENT")){
            changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "");
        } else {
            changeFragment(ManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
        }
    }


    public void changeFragment(ManageFragmentEnum level, String data) {
        switch (level) {
            case MANAGE_LIST_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ManageListFragment.newInstance(), "MANAGE_LIST_FRAGMENT").commit();
                break;
            case MANAGE_EMPLOYEE_LIST_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ManageEmployeeListFragment.newInstance(), "MANAGE_EMPLOYEE_LIST_FRAGMENT").commit();
                /*getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ManagerEmployeeFragment.newInstance(data), "MANAGE_EMPLOYEE_FRAGMENT").commit();*/
                break;
            case MANAGE_SHIFT_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ManageShiftListFragment.newInstance(), "MANAGE_SHIFT_LIST_FRAGMENT").commit();
                break;
            case MANAGE_ADD_EMPLOYEE_FRAGMENT:
                isAddEmployee = false;
                refreshBtn.setVisibility(View.GONE);
                if (data.isEmpty()) {
                    getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                            ManageAddEmployeeFragment.newInstance(""), "MANAGE_ADDEMPLOYEE_FRAGMENT").commit();
                } else {
                    getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                            ManageAddEmployeeFragment.newInstance(data), "MANAGE_ADDEMPLOYEE_FRAGMENT").commit();
                }

                break;
            case MANAGE_CONFIRM_ADDEMPLOYEE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ManageAddEmployeeConfirm.newInstance(data), "MANAGE_CONFIRMADDEMPLOYEE_FRAGMENT").commit();
                break;
            case MANAGE_FINAL_ADDEMPLOYEE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ManageAddEmployeeFinal.newInstance(data), "MANAGE_OCNFIRMADDEMPLOYEE_FRAGMENT").commit();
                break;
            case MANAGE_EMPLOYE_SPEC_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ManageEmpoyeeSpecProp.newInstance(data), "MANAGE_EMPLOYESPEC_FRAGMENT").commit();
                break;
            case MANAGE_ADD_SHIFT_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        HolidayFragment.newInstance(), "MANAGE_SHIFT_FRAGMENT").commit();
                break;
            case MANAGE_HOLLIDAY_SHIFT_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        HolidayFragment.newInstance(), "MANAGE_HOLIDAYSHIFT_FRAGMENT").commit();
                break;
            case MANAGE_REQUEST_MAIN_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RequestMainFragment.newInstance(), "MANAGE_REQUESTMAIN_FRAGMENT").commit();
                break;
            case MANAGE_REQUEST_EDITLEAVE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RequestLeaveEditFragment.newInstance(data), "MANAGE_REQUESTEDITLEAVE_FRAGMENT").commit();
                break;
            case MANAGE_REQUEST_EDITATTENDANCE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RequestAttendanceEditFragment.newInstance(data), "MANAGE_REQUESTEDITATTENDANCE_FRAGMENT").commit();
                break;
            case MANAGE_REQUEST_TIMEEDITATTENDANCE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);

                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RequestAttTimeEditFragment.newInstance(data), "REQUEST_TIMEEDITATTENDANCE_FRAGMENT").commit();
                break;
            case MANAGE_REQUEST_VIEWATTENDANCE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);

                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RequestAttendanceViewFragment.newInstance(data), "REQUEST_VIEWATTENDANCE_FRAGMENT").commit();
                break;
            case MANAGE_REQUEST_ADDLEAVE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RequetAddLeaveFragment.newInstance(), "MANAGE_REQUESTADDLEAVE_FRAGMENT").commit();
                break;
            case MANAGE_LIVE_DETAILES_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);//ManageLiveDetaileFragment
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ManageLiveDetaileFragment.newInstance(data), "MANAGE_LIVEDETAILES_FRAGMENT").commit();
                break;
        }
    }

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_SHIFT_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_SHIFT_FRAGMENT").isVisible()) {
            if (isAddEmployee) {
                isAddEmployee = false;
                changeFragment(ManageFragmentEnum.MANAGE_ADD_EMPLOYEE_FRAGMENT, "");
                return;
            }
            if (isEmployeeEdit) {
                isEmployeeEdit = false;
                changeFragment(ManageFragmentEnum.MANAGE_EMPLOYE_SPEC_FRAGMENT,
                        String.valueOf(employeId));
                return;
            }
            if (!isAddEmployee && !isEmployeeEdit) {
                changeFragment(ManageFragmentEnum.MANAGE_SHIFT_FRAGMENT, "");
            }
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTADDLEAVE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTADDLEAVE_FRAGMENT").isVisible()) {
            changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTEDITATTENDANCE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTEDITATTENDANCE_FRAGMENT").isVisible()) {
            changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("REQUESTVIEWATTENDANCE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("REQUESTVIEWATTENDANCE_FRAGMENT").isVisible()) {
            changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTEDITLEAVE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTEDITLEAVE_FRAGMENT").isVisible()) {
            changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_EMPLOYEE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_EMPLOYEE_FRAGMENT").isVisible()) {
            changeFragment(ManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_ADDEMPLOYEE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_ADDEMPLOYEE_FRAGMENT").isVisible()) {
            changeFragment(ManageFragmentEnum.MANAGE_EMPLOYEE_LIST_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_SHIFT_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_SHIFT_FRAGMENT").isVisible()) {
            changeFragment(ManageFragmentEnum.MANAGE_EMPLOYEE_LIST_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_EMPLOYEE_LIST_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_EMPLOYEE_LIST_FRAGMENT").isVisible()) {
            changeFragment(ManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
            return;
        }
        if (this.isTaskRoot()) {
            showMessageDialog();
        } else {
            super.onBackPressed();
        }
    }
    private void showLogoutMessageDialog() {

        final Dialog dialog = new Dialog(ManagerActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.exit_dialog);

        AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                RegisterControler.sendLogOut( new GetRegisterControlerListener() {
                    @Override
                    public void onRegisterResultListener(boolean error, String message) {
                        try{
                            if (error) {
                                if (message.contains("toserror")) {
                                    Intent mainIntent = new Intent(ManagerActivity.this, SplashActivity.class);
                                    mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                    mainIntent.putExtra("toserror", "true");
                                    startActivity(mainIntent);
                                }else if (message.contains("logout")){
                                    AppHelper.clearData();
                                    Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    intent.putExtra("EXIT", true);
                                    startActivity(intent);
                                } else {
                                    Toast.makeText(ManagerActivity.this, message, Toast.LENGTH_SHORT).show();
                                }

                            } else {
                                AppHelper.clearData();
                                Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                intent.putExtra("EXIT", true);
                                startActivity(intent);
                            }
                        }catch (Exception ex){
                            ex.printStackTrace();
                        }

                    }
                });
                dialog.dismiss();
            }
        });
        AppCompatButton cancelBtn = (AppCompatButton) dialog.findViewById(R.id.cancel_btn);
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                return;

            }
        });

        TextView msgTxt = (TextView)dialog.findViewById(R.id.message_txt);
        msgTxt.setText(getResources().getString(R.string.logout_confirm_msg));
        ViewGroup view = (ViewGroup) dialog.getWindow().getDecorView();
        AppHelper.changeFont(view);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void showMessageDialog() {

        final Dialog dialog = new Dialog(ManagerActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.exit_dialog);

        AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                dialog.dismiss();
            }
        });
        AppCompatButton cancelBtn = (AppCompatButton) dialog.findViewById(R.id.cancel_btn);
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                return;

            }
        });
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
