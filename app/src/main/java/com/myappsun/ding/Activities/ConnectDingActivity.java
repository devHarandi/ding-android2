package com.myappsun.ding.Activities;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.myappsun.ding.Enums.RegisterDeviceFragmentsEnum;
import com.myappsun.ding.Fragments.ConfirmInfoFragment;
import com.myappsun.ding.Fragments.ConnectDingFragment;
import com.myappsun.ding.Fragments.FinalRegisterFragment;
import com.myappsun.ding.Fragments.GetInfoFragment;
import com.myappsun.ding.Fragments.RegisterDeviceFragment;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class ConnectDingActivity extends AppCompatActivity {
    private static final int REQUEST_CAMRA_PERMISSION = 671;
    private boolean mReturningWithResult = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));
        //getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        setContentView(R.layout.connect_ding_activity);

        Toolbar toolbar = (Toolbar)findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        //getSupportActionBar().hide();
        changeFragment(RegisterDeviceFragmentsEnum.SCAN_QRCODE,null);
    }
    private void checkCameraPermission(){
        if (Build.VERSION.SDK_INT >= 23) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                AppHelper.isCameraPermission = false;
                showCameraDialog();
            } else {
                AppHelper.isCameraPermission = true;
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        ConnectDingFragment.newInstance(),"CONNECTDING_FRAGMENT").commit();
            }
        } else {
            AppHelper.isCameraPermission = true;
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                    ConnectDingFragment.newInstance(),"CONNECTDING_FRAGMENT").commit();
        }
    }
    public void changeFragment(@NonNull RegisterDeviceFragmentsEnum level, @Nullable String model){
        Toolbar toolbar = (Toolbar)findViewById(R.id.toolbar);
        TextView titleView = (TextView)toolbar.findViewById(R.id.toolbar_title);
        AppHelper.changeFont(toolbar);

        switch (level){
            case SCAN_QRCODE:
                checkCameraPermission();
                titleView.setText(getResources().getString(R.string.connect_ding_page_title));
                break;
            case INSERT_PASSWORD:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        RegisterDeviceFragment.newInstance(model),"REGISTER_FRAGMENT").commit();
                titleView.setText(getResources().getString(R.string.connect_ding_page_title));
                break;
            case INSERT_INFO:
                    getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                            GetInfoFragment.newInstance(model),"INSERTINFO_FRAGMENT").commit();
                    titleView.setText(getResources().getString(R.string.get_unit_info_page_title));
                break;
            case CONFIRM_INFO:
                if (model != null){
                    //String modelJson = (new GsonHelper<InfoModel>()).convertModelToString(model);
                    getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                            ConfirmInfoFragment.newInstance(model),"CONFIRMINFO_FRAGMENT").commit();
                }
                titleView.setText(getResources().getString(R.string.confirm_unit_info_page_title));
                break;
            case FINAL_LEVEL:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        FinalRegisterFragment.newInstance(model),"FINALREGISTER_FRAGMENT").commit();
                titleView.setText(getResources().getString(R.string.register_ding_page_title));
                break;
            case RESULT_REGISTER:
                Intent dashboardIntent = new Intent(getApplicationContext(),SplashActivity.class);
                dashboardIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(dashboardIntent);
                break;
        }
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        if (mReturningWithResult){
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                    ConnectDingFragment.newInstance(),"CONNECTDING_FRAGMENT").commit();
        }
        mReturningWithResult = false;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case REQUEST_CAMRA_PERMISSION: {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    AppHelper.isCameraPermission = true;
                    mReturningWithResult = true;

                } else {
                    AppHelper.isCameraPermission = false;
                    Toast.makeText(getApplicationContext(), getResources().getString(R.string.set_permission_msg),Toast.LENGTH_LONG).show();
                    Intent intent = new Intent();
                    intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                }
            }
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

        final Dialog dialog = new Dialog(ConnectDingActivity.this);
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
    public void getCameraPermission(){
        ActivityCompat.requestPermissions(ConnectDingActivity.this, new String[]{Manifest.permission.CAMERA},
                REQUEST_CAMRA_PERMISSION);
    }
    private void showCameraDialog() {

        final Dialog dialog = new Dialog(ConnectDingActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.exit_dialog);
        TextView messageDialog = dialog.findViewById(R.id.message_txt);
        messageDialog.setText("برای اسکن بارکد نیاز به دسترسی به دوربین دستگاه است.");
        AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getCameraPermission();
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
