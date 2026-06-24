package com.myappsun.ding.Activities;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.navigation.NavigationView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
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
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.ReportFragmentEnum;
import com.myappsun.ding.Fragments.ReportAllFragment;
import com.myappsun.ding.Fragments.ReportDayFragment;
import com.myappsun.ding.Fragments.ReportEditFragment;
import com.myappsun.ding.Fragments.ReportMainFragment;
import com.myappsun.ding.Fragments.ReportSummaryFragment;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;

import java.util.Date;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportActivity extends AppCompatActivity{
    private String[] tempData = new String[4];
    private ImageButton refreshBtn;
    public Date savedFromDate, savedToDate;
    public String savedYearMonth,fromDateString,toDateString;
    public long employeeId = 0;
    public String reportTypeSelect = Constants.REPORT_MONTHLY;
    @SuppressLint("RestrictedApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));

        setContentView(R.layout.report_main_activity);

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

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        if (DingApplication.getInstance().isManager()){
            AppHelper.setManagerDrawer(navigationView,ReportActivity.this,drawer,true,false);
        }else{
            AppHelper.setEmployeeDrawer(navigationView,ReportActivity.this,drawer,true,false);
        }
        ImageView logoutBtn = (ImageView) navigationView.findViewById(R.id.logout_btn);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutMessageDialog();

            }
        });
        AppHelper.changeFont(toolbar);
        changeFragment(ReportFragmentEnum.REPORT_MAIN_FRAGMENT,"",false,false);
    }


    private void showLogoutMessageDialog() {

        final Dialog dialog = new Dialog(ReportActivity.this);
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
                                    Intent mainIntent = new Intent(ReportActivity.this, SplashActivity.class);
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
                                    Toast.makeText(ReportActivity.this, message, Toast.LENGTH_SHORT).show();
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

    public void changeFragment(ReportFragmentEnum level, String data,boolean isManager,boolean isMonthly){


        switch (level){
            case REPORT_MAIN_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ReportMainFragment.newInstance(), "REPORT_MAIN_FRAGMENT").commit();
                break;
            case REPORT_SUMMARY_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                if (data == null || data.isEmpty()){
                    data = tempData[0];
                }else{
                    tempData[0] = data;
                }
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ReportSummaryFragment.newInstance(data), "REPORT_SUMMARY_FRAGMENT").commit();
                break;
            case REPORT_ALL_FRAGMENT:
                if (data == null || data.isEmpty()){
                    data = tempData[1];
                }else{
                    tempData[1] = data;
                }
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ReportAllFragment.newInstance(data), "REPORT_ALL_FRAGMENT").commit();
                break;
            case REPORT_DAY_FRAGMENT:
                if (data == null || data.isEmpty()){
                    data = tempData[2];
                }else{
                    tempData[2] = data;
                }
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ReportDayFragment.newInstance(data), "REPORT_DAY_FRAGMENT").commit();
                break;
            case REPORT_EDIT_FRAGMENT:
                refreshBtn.setVisibility(View.GONE);
                if (data == null || data.isEmpty()){
                    data = tempData[3];
                }else{
                    tempData[3] = data;
                }
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ReportEditFragment.newInstance(data), "REPORT_EDIT_FRAGMENT").commit();
                break;

        }

    }

    @Override
    public void onBackPressed() {
        if (this.isTaskRoot()){
            showMessageDialog();
        }else{
            super.onBackPressed();
        }
    }

    private void showMessageDialog() {

        final Dialog dialog = new Dialog(ReportActivity.this);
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
