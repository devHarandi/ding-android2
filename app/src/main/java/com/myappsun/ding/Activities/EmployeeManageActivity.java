package com.myappsun.ding.Activities;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.navigation.NavigationView;
import androidx.fragment.app.FragmentTransaction;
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
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Fragments.EmloyeeManageInsert;
import com.myappsun.ding.Fragments.EmployeeSendProgress;
import com.myappsun.ding.Fragments.EmployeeShiftListFragment;
import com.myappsun.ding.Fragments.ManageListFragment;
import com.myappsun.ding.Fragments.ManageLiveDetaileFragment;
import com.myappsun.ding.Fragments.RequestAttendanceAddFragment;
import com.myappsun.ding.Fragments.RequestAttendanceViewFragment;
import com.myappsun.ding.Fragments.RequestLeaveEditFragment;
import com.myappsun.ding.Fragments.RequestMainFragment;
import com.myappsun.ding.Fragments.RequetAddLeaveFragment;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;

/**
 * Created by APPSUN101 on 2017-02-26.
 */

public class EmployeeManageActivity  extends AppCompatActivity {
    private ImageButton refreshBtn;
    @SuppressLint("RestrictedApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));
        setContentView(R.layout.employee_manage_activity);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        refreshBtn = (ImageButton) toolbar.findViewById(R.id.refresh_btn);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDefaultDisplayHomeAsUpEnabled(false);

        final DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);

        drawer.closeDrawer(Gravity.RIGHT);
        ImageButton toggleDrawer = (ImageButton) toolbar.findViewById(R.id.toggle_drawer);
        toggleDrawer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawer.openDrawer(Gravity.RIGHT);
            }
        });
        Log.d("ContextStatus","EmployeeManageActivity");
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        if (!DingApplication.getInstance().isManager()){
            AppHelper.setEmployeeDrawer(navigationView,EmployeeManageActivity.this,drawer,false,false);
        }else{
            AppHelper.setManagerDrawer(navigationView,EmployeeManageActivity.this,drawer,false,true);
        }


        ImageView logoutBtn = (ImageView) navigationView.findViewById(R.id.logout_btn);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutMessageDialog();

            }
        });


        AppHelper.changeFont(toolbar);
        String firstFrag = getIntent().getStringExtra("firstfragment");
        if (firstFrag == null){
            changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
            return;
        }else{
            if (!DingApplication.getInstance().isManager()){
                if (firstFrag.equals("MANAGE_REQUESTMAIN_FRAGMENT")) {
                    changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                }else if (firstFrag.equals("MANAGE_REQUESTMAIN_FRAGMENT")){
                    changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT,"");
                }else if (firstFrag.equals("EMPLOYEE_SHIFT_LIST_FRAGMENT")) {
                    changeFragment(EmployeeManageFragmentEnum.EMPLOYEE_SHIFT_LIST_FRAGMENT, "");
                }else if (firstFrag.equals("SHOW_TODAY_LIST")) {
                    changeFragment(EmployeeManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
                }else{
                    changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                }
            }else{
                if (AppHelper.canAttendance()) {
                    AppHelper.setManagerDrawer(navigationView, EmployeeManageActivity.this, drawer, false, true);
                    changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                }
            }
        }
    }

    private void showLogoutMessageDialog() {

        final Dialog dialog = new Dialog(EmployeeManageActivity.this);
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
                            if (error){
                                if (message.contains("toserror")){
                                    Intent mainIntent = new Intent(EmployeeManageActivity.this, SplashActivity.class);
                                    mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                                    mainIntent.putExtra("toserror","true");
                                    startActivity(mainIntent);
                                }else if (message.contains("logout")){
                                    AppHelper.clearData();
                                    Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    intent.putExtra("EXIT", true);
                                    startActivity(intent);
                                }else{
                                    Toast.makeText(EmployeeManageActivity.this, message, Toast.LENGTH_SHORT).show();
                                }

                            }else{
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
    /*@Override
    protected void onSaveInstanceState(Bundle outState) {
        //No call for super(). Bug on API Level > 11.
        super.onSaveInstanceState(outState);
    }*/
    public void changeFragment(EmployeeManageFragmentEnum level, String data){
        switch (level){
            case EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT:
                View view = this.getCurrentFocus();
                if (view != null) {
                    InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                }
                FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
                ft.setCustomAnimations(R.anim.enter,R.anim.exit);
                ft.replace(R.id.fragment_container,
                        EmloyeeManageInsert.newInstance(), "EMPLOYEEMANAGE_INSERT_FRAGMENT").commit();
                break;
            case EMPLOYEE_MANAGE_SENDPROGRESS:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        EmployeeSendProgress.newInstance(data), "EMPLOYEEMANAGE_SEND_FRAGMENT").commit();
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
            case MANAGE_REQUEST_ADDLEAVE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RequetAddLeaveFragment.newInstance(), "MANAGE_REQUESTADDLEAVE_FRAGMENT").commit();
                break;
            case MANAGE_REQUEST_ADDATTENDANCE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RequestAttendanceAddFragment.newInstance(), "MANAGE_REQUESTADDATTENDANCE_FRAGMENT").commit();
                break;
            case MANAGE_REQUEST_VIEWATTENDANCE_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RequestAttendanceViewFragment.newInstance(data), "MANAGE_REQUESTVIEWATTENDANCE_FRAGMENT").commit();
                break;
            case MANAGE_LIST_FRAGMENT:
                if ( AppHelper.canViewAllReport()){
                    refreshBtn.setVisibility(View.VISIBLE);
                    getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                            ManageListFragment.newInstance(), "MANAGE_LIST_FRAGMENT").commit();
                }else{
                    Toast.makeText(this, getResources().getString(R.string.access_block_msg), Toast.LENGTH_SHORT).show();
                }

                break;
            case MANAGE_LIVE_DETAILES_FRAGMENT:
                if ( AppHelper.canViewAllReport()){
                    refreshBtn.setVisibility(View.GONE);//ManageLiveDetaileFragment
                    getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                            ManageLiveDetaileFragment.newInstance(data), "MANAGE_LIVEDETAILES_FRAGMENT").commit();
                }else{
                    Toast.makeText(this, getResources().getString(R.string.access_block_msg), Toast.LENGTH_SHORT).show();
                }
                break;
            case EMPLOYEE_SHIFT_LIST_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        EmployeeShiftListFragment.newInstance(), "EMPLOYEE_GET_SHIFT_FRAGMENT").commit();
                break;
        }

    }

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTVIEWATTENDANCE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTVIEWATTENDANCE_FRAGMENT").isVisible()) {
            changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("EMPLOYEEMANAGE_SEND_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("EMPLOYEEMANAGE_SEND_FRAGMENT").isVisible()) {
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTADDLEAVE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTADDLEAVE_FRAGMENT").isVisible()) {
            changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTADDATTENDANCE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTADDATTENDANCE_FRAGMENT").isVisible()) {
            changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTEDITLEAVE_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTEDITLEAVE_FRAGMENT").isVisible()) {
            changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTMAIN_FRAGMENT") != null &&
                getSupportFragmentManager().findFragmentByTag("MANAGE_REQUESTMAIN_FRAGMENT").isVisible()) {
            changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
            return;
        }
        if (this.isTaskRoot()){
            showMessageDialog();
        }else{
            if (!DingApplication.getInstance().isManager()){
                super.onBackPressed();
            }else{
                Intent managerIntent = new Intent(DingApplication.getInstance().getContext(),ManagerActivity.class);
                managerIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                DingApplication.getInstance().getContext().startActivity(managerIntent);
            }

        }
    }

    private void showMessageDialog() {

        final Dialog dialog = new Dialog(EmployeeManageActivity.this);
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
