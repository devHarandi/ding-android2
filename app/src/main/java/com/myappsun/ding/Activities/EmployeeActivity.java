package com.myappsun.ding.Activities;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.EmplyeeFragmentsEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Fragments.EmployeeAcceptFragment;
import com.myappsun.ding.Fragments.EmployeeQRFragment;
import com.myappsun.ding.Fragments.EmployeeWaitFragment;
import com.myappsun.ding.Fragments.FinalEmployeeFragment;
import com.myappsun.ding.Model.AuthInfoModel;
import com.myappsun.ding.Model.UserNode;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

/**
 * Created by APPSUN101 on 2017-02-08.
 */

public class EmployeeActivity extends AppCompatActivity {
    private static final int REQUEST_CAMRA_PERMISSION = 671;
    private Toolbar toolbar;
    private boolean mReturningWithResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.employee_activity);

        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        Log.d("ContextStatus","EmployActivity");
        SaveLocalData localData = new SaveLocalData(this);
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel model = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        if (!model.isCan_add_node() && model.getNodes().size() > 0) {
            String nodeSt = (new GsonHelper<UserNode>()).convertModelToString(model.getNodes().get(0));
            if (model.getNodes().get(0).getType().equals(Constants.NODE_TYPE_INVITED)) {
                changeFragment(EmplyeeFragmentsEnum.ACCEPT_FRAGMENT, nodeSt);
            } else if (model.getNodes().get(0).getType().equals(Constants.NODE_TYPE_ACCEPTED)) {
                changeFragment(EmplyeeFragmentsEnum.QRCODE_FRAGMENT, nodeSt);
            } else if (model.getNodes().get(0).getType().equals(Constants.NODE_TYPE_ACTIVATED)) {
                localData.setStringValue(PrefKeyName.User_TYPE.toString(), "employee");
                changeFragment(EmplyeeFragmentsEnum.AFTER_REGISTER, nodeSt);
            }

        } else {
            changeFragment(EmplyeeFragmentsEnum.WAIT_FRAGMENT, null);
        }

    }

    private void checkCameraPermission(String name) {
        TextView titleView = (TextView) toolbar.findViewById(R.id.toolbar_title);
        titleView.setText(R.string.qrcode_scan);
        if (Build.VERSION.SDK_INT >= 23) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                AppHelper.isCameraPermission = false;
                AppHelper.tempDate = name;
                showCameraDialog();

            } else {
                AppHelper.isCameraPermission = true;
                EmployeeActivity.this.getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        EmployeeQRFragment.newInstance(name), "EMPLOYEE_QRCODE_FRAGMENT").commit();
            }
        } else {
            AppHelper.isCameraPermission = true;
            EmployeeActivity.this.getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                    EmployeeQRFragment.newInstance(name), "EMPLOYEE_QRCODE_FRAGMENT").commit();
        }
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        if (mReturningWithResult) {
            changeFragment(EmplyeeFragmentsEnum.QRCODE_FRAGMENT, AppHelper.tempDate);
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
                    //changeFragment(EmplyeeFragmentsEnum.QRCODE_FRAGMENT,AppHelper.tempDate);
                    //getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, EmployeeQRFragment.newInstance(AppHelper.tempDate),"EMPLOYEE_QRCODE_FRAGMENT").commit();
                } else {
                    AppHelper.isCameraPermission = false;
                    Toast.makeText(getApplicationContext(), getResources().getString(R.string.set_permission_msg), Toast.LENGTH_LONG).show();
                    Intent intent = new Intent();
                    intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                }
            }
            default:
                break;

        }
    }

    public void changeFragment(EmplyeeFragmentsEnum level, String name) {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        TextView titleView = (TextView) toolbar.findViewById(R.id.toolbar_title);
        AppHelper.changeFont(toolbar);
        switch (level) {
            case WAIT_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        EmployeeWaitFragment.newInstance(), "EMPLOYEE_WAIT_FRAGMENT").commit();
                titleView.setText(getResources().getString(R.string.employee_waitpage_title));
                break;
            case ACCEPT_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        EmployeeAcceptFragment.newInstance(name), "EMPLOYEE_ACCEPT_FRAGMENT").commit();

                break;
            case QRCODE_FRAGMENT:
                checkCameraPermission(name);
                break;
            case FINAL_LEVEL_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        FinalEmployeeFragment.newInstance(name), "FINALEMPLOYEE_FRAGMENT").commit();
                titleView.setText(getResources().getString(R.string.welcome_msg));
                break;
            case AFTER_REGISTER:
                Intent employeeIntent = new Intent(getApplicationContext(), EmployeeManageActivity.class);
                employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(employeeIntent);
                finish();
                break;
        }
    }

    @Override
    public void onBackPressed() {
        if (this.isTaskRoot()) {
            showMessageDialog();
        } else {
            super.onBackPressed();
        }
    }

    private void showMessageDialog() {

        final Dialog dialog = new Dialog(EmployeeActivity.this);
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

    public void getCameraPermission() {
        ActivityCompat.requestPermissions(EmployeeActivity.this, new String[]{Manifest.permission.CAMERA},
                REQUEST_CAMRA_PERMISSION);
    }

    private void showCameraDialog() {

        final Dialog dialog = new Dialog(EmployeeActivity.this);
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
