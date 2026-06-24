package com.myappsun.ding.Activities;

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
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.uncopt.android.widget.text.justify.JustifiedTextView;

/**
 * Created by APPSUN101 on 2017-05-21.
 */

public class ChangeModeActivity extends AppCompatActivity {
    private CatLoadingView mView;
    private boolean modeError = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));

        setContentView(R.layout.change_mode_main_layout);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        TextView toolbarTitle = (TextView)toolbar.findViewById(R.id.toolbar_title);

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

        mView = new CatLoadingView();

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        //navigationView.setNavigationItemSelectedListener(this);
        if (DingApplication.getInstance().isManager()) {
            AppHelper.setManagerDrawer(navigationView, ChangeModeActivity.this, drawer, false, true);
        } else {
            AppHelper.setEmployeeDrawer(navigationView, ChangeModeActivity.this, drawer, false, true);
        }

        ImageView logoutBtn = (ImageView) navigationView.findViewById(R.id.logout_btn);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutMessageDialog();
            }
        });

        AppCompatButton okBtn = (AppCompatButton) findViewById(R.id.support_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showConfirmDialog();
            }
        });

        JustifiedTextView descTxt = (JustifiedTextView)findViewById(R.id.eploye_name_txt);
        ImageView titleImage = (ImageView)findViewById(R.id.header_image);
        if (AppHelper.isModeSimple()){
            descTxt.setText(getResources().getString(R.string.setting_changestatus_page_advancetxt));
            titleImage.setImageResource(R.drawable.simple_advanced);
            okBtn.setText(getResources().getString(R.string.setting_changestatus_advance_title));
            toolbarTitle.setText(getResources().getString(R.string.setting_changestatus_page_title));
        }else{
            descTxt.setText(getResources().getString(R.string.setting_changestatus_page_simpletxt));
            titleImage.setImageResource(R.drawable.advance_simple);
            okBtn.setText(getResources().getString(R.string.setting_changestatus_simple_title));
            toolbarTitle.setText(getResources().getString(R.string.setting_changestatus_page_title2));
        }


        AppHelper.changeFont(toolbar);

        final ViewGroup viewGroup = (ViewGroup) this.findViewById(android.R.id.content);
        AppHelper.changeFont(viewGroup);
    }

    private void changeMode(String mode) {

        int nodid = DingApplication.getInstance().getNodId();
        if (!mView.isAdded())
        mView.show(getSupportFragmentManager(), "");
        RegisterControler.sendAppMode( String.valueOf(nodid), mode, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try{
                    mView.dismiss();
                    if (!error) {
                        Toast.makeText(ChangeModeActivity.this, getResources().getString(R.string.success_settings_change_msg), Toast.LENGTH_SHORT).show();
                        Intent splash = new Intent(ChangeModeActivity.this, SplashActivity.class);
                        splash.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(splash);
                    } else {
                        if (message.contains("toserror")) {
                            Intent mainIntent = new Intent(ChangeModeActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else {
                            Toast.makeText(ChangeModeActivity.this, message, Toast.LENGTH_SHORT).show();
                            modeError = true;
                            //advanceSwitch.setChecked(!advanceLast);
                        }
                    }
                }catch (Exception ex){
                    ex.printStackTrace();
                }

            }
        });
    }

    private void showConfirmDialog() {
        final Dialog dialog = new Dialog(ChangeModeActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.exit_dialog);

        AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
        okBtn.setText(getResources().getString(R.string.setting_changestatus_page_dialog_yes));
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (AppHelper.isModeSimple()){
                    changeMode(Constants.MODE_ADVANCE);
                }else{
                    changeMode(Constants.MODE_SIMPLE);
                }
                dialog.dismiss();
            }
        });

        AppCompatButton cancelBtn = (AppCompatButton) dialog.findViewById(R.id.cancel_btn);
        cancelBtn.setText(getResources().getString(R.string.setting_changestatus_page_dialog_no));
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                return;

            }
        });

        TextView msgTxt = (TextView) dialog.findViewById(R.id.message_txt);
        String changeMode = "پیشرفته";
        if (!AppHelper.isModeSimple()){
            changeMode = "ساده";
        }
        String ti = String.format(getResources().getString(R.string.setting_changestatus_page_dialog_msg),changeMode);
        msgTxt.setText(ti);

        ViewGroup view = (ViewGroup) dialog.getWindow().getDecorView();
        AppHelper.changeFont(view);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }

    private void showLogoutMessageDialog() {

        final Dialog dialog = new Dialog(ChangeModeActivity.this);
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
                                    Intent mainIntent = new Intent(ChangeModeActivity.this, SplashActivity.class);
                                    mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                    mainIntent.putExtra("toserror", "true");
                                    startActivity(mainIntent);
                                } else if (message.contains("logout")) {
                                    AppHelper.clearData();
                                    Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    intent.putExtra("EXIT", true);
                                    startActivity(intent);
                                } else {
                                    Toast.makeText(ChangeModeActivity.this, message, Toast.LENGTH_SHORT).show();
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

        TextView msgTxt = (TextView) dialog.findViewById(R.id.message_txt);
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
}