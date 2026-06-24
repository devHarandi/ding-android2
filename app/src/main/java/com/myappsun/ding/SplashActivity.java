package com.myappsun.ding;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import android.text.Html;
import android.text.Spannable;
import android.text.method.LinkMovementMethod;
import android.text.style.URLSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeActivity;
import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.TokenStatus;
import com.myappsun.ding.Model.AuthInfoModel;
import com.myappsun.ding.Model.DeviceInfo;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.Utils.URLSpanNoUnderline;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Created by APPSUN101 on 2017-02-21.
 */

public class SplashActivity extends AppCompatActivity {
    private static final int REQUEST_MULTIPLE_PERMISSION = 117;
    Context mContext;
    private boolean isTos = false;
    private Dialog mesDialog,dialog;
    private String netErrorMethod;
    private AppCompatButton tryAgain;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.splash_activity);
        mContext = getApplicationContext();
        Log.d("ContextStatus", "SplashActivity");
        String isTosRequired = getIntent().getStringExtra("toserror");
        if (isTosRequired != null && !isTosRequired.isEmpty()) {
            isTos = true;
            showDialog();
        }
        tryAgain = findViewById(R.id.try_again_button);
        tryAgain.setVisibility(View.GONE);
        tryAgain.setOnClickListener(v -> {
            if (netErrorMethod.equals("getResultFragment")){
                getResultFragment();
            }else{
                checkDeviceInfo();
            }
        });
        if (Build.VERSION.SDK_INT >= 23) {

            List<String> permissions = new ArrayList<>();

            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_NETWORK_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.ACCESS_NETWORK_STATE);
            }
            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_WIFI_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.ACCESS_WIFI_STATE);
            }
            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.CHANGE_WIFI_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.CHANGE_WIFI_STATE);
            }
            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.CHANGE_WIFI_MULTICAST_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.CHANGE_WIFI_MULTICAST_STATE);
            }

            if (permissions.size() > 0) {
                ActivityCompat.requestPermissions(this, permissions.toArray(new String[0]), REQUEST_MULTIPLE_PERMISSION);
            } else {
                if (!isTos) {
                    waiteThenGo();
                }

            }
        } else {
            if (!isTos) {
                waiteThenGo();
            }
        }
    }

    private void showDialog() {

        dialog = new Dialog(SplashActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.employe_message_dialog);

        AppCompatButton okBtn = dialog.findViewById(R.id.ok_btn);
        okBtn.setText(getResources().getString(R.string.accept_btn));
        okBtn.setOnClickListener(v -> {
            sendToServer();
            dialog.dismiss();
        });
        TextView messageTxt = dialog.findViewById(R.id.message_txt);
        String webText = "به منظورقبول <a href='www.ding.ir'> قوانین و شرایط استفاده</a> از سامانه دینگ دکمه زیر را بفشارید";
        Spannable spannedText = Spannable.Factory.getInstance().newSpannable(
                Html.fromHtml(webText));
        Spannable processedText = removeUnderlines(spannedText);
        messageTxt.setText(processedText);
        messageTxt.setMovementMethod(LinkMovementMethod.getInstance());

        ViewGroup view = (ViewGroup) Objects.requireNonNull(dialog.getWindow()).getDecorView();
        AppHelper.changeFont(view);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }

    public Spannable removeUnderlines(Spannable p_Text) {
        URLSpan[] spans = p_Text.getSpans(0, p_Text.length(), URLSpan.class);
        for (URLSpan span : spans) {
            int start = p_Text.getSpanStart(span);
            int end = p_Text.getSpanEnd(span);
            p_Text.removeSpan(span);
            span = new URLSpanNoUnderline(span.getURL(), getApplicationContext());
            p_Text.setSpan(span, start, end, 0);
        }
        return p_Text;
    }

    private void sendToServer() {
        try {
            RegisterControler.sendAcceptTos((error, message) -> {
                if (error) {
                    Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    isTos = false;
                    waiteThenGo();
                }
            });
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NotNull String[] permissions, @NotNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_MULTIPLE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                waiteThenGo();
            } else {
                Toast.makeText(this, getResources().getString(R.string.set_permission_msg), Toast.LENGTH_LONG).show();
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivity(intent);
            }
        }
    }

    private void waiteThenGo() {
        Log.d("ContextStatus", "RunWaiteThenGo");
        SaveLocalData data = new SaveLocalData(SplashActivity.this);
        if (data.getBooleanValue(PrefKeyName.LOGIN_STATE.toString())) {
            checkDeviceInfo();
        } else {
            Log.d("ContextStatus", "CallGoToAppFromSplashWaitThenGo");
            gotToApp();
        }

    }

    private void checkDeviceInfo() {
        SaveLocalData local = new SaveLocalData(SplashActivity.this);
        String deviceInfoSt = local.getStringValue(PrefKeyName.DEVICE_INFO.toString());

        if (deviceInfoSt == null || deviceInfoSt.isEmpty() || deviceInfoSt.equalsIgnoreCase("null")) {
            Log.d("ContextStatus", "CallGoToAppFromSplash");
            gotToApp();
        } else {
            DeviceInfo modelInfo = new GsonHelper<DeviceInfo>().ConvertStringToModel(deviceInfoSt, DeviceInfo.class);
            String imsi = DingApplication.getInstance().getIMEICode();
            String imei = DingApplication.getInstance().getIMEICode();
            String brand = Build.BRAND;
            String model = Build.MODEL;
            String os_version = Build.VERSION.SDK;
            String client_version = DingApplication.getInstance().getClientVersion();

            if (!imei.equals(modelInfo.getImei()) || !brand.equals(modelInfo.getBrand()) ||
                    !model.equals(modelInfo.getModel()) || !os_version.equals(modelInfo.getOs_version()) ||
                    !client_version.equals(modelInfo.getClient_version())) {
                RegisterControler.sendDeviceInfo((error, message) -> {
                    if (error) {
                        if (message != null && !message.isEmpty()) {
                            if (message.contains("logout")) {
                                AppHelper.clearData();
                                Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                intent.putExtra("EXIT", true);
                                startActivity(intent);
                            } else if (message.contains("resetnodes")) {
                                Intent mainIntent = new Intent(getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(mainIntent);
                            } else if (message.contains("toserror")) {
                                Toast.makeText(SplashActivity.this, message, Toast.LENGTH_SHORT).show();
                                isTos = true;
                                showDialog();
                            }else{
                                netErrorMethod = "checkDeviceInfo";
                                tryAgain.setVisibility(View.VISIBLE);
                            }
                        } else {
                            netErrorMethod = "checkDeviceInfo";
                            tryAgain.setVisibility(View.VISIBLE);
                        }

                    } else {
                        Log.d("ContextStatus", "CallGoToAppFromSplashWithoutError");
                        gotToApp();
                    }
                });
            } else {
                Log.d("ContextStatus", "CallGoToAppFromSplashNoNeedCheck");
                gotToApp();
            }
        }
    }

    private void gotToApp() {
        Log.d("ContextStatus", "RunGoToApp");
        TokenStatus tokenStatus = AppHelper.checkTokenExpiry(this);
        if (!tokenStatus.equals(TokenStatus.NOT_LOGIN)) {
            getResultFragment();
        } else {
            Log.d("ContextStatus", "CallMainActivityFromSplash1");
            Intent mainActivityIntent = new Intent(mContext, MainActivity.class);
            mainActivityIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(mainActivityIntent);
            finish();
        }
    }

    private void getResultFragment() {
        Log.d("ContextStatus", "RunGetResultFragment");
        RegisterControler.getUserInfo((error, message) -> {
            try {
                if (!error) {
                    SaveLocalData localData = new SaveLocalData(SplashActivity.this);
                    localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                    AppHelper.saveRemonderModel();
                    checkVersion();
                } else {
                    if (message != null && !message.isEmpty()) {
                        if (message.contains("toserror")) {
                            Toast.makeText(SplashActivity.this, message, Toast.LENGTH_SHORT).show();
                            isTos = true;
                            showDialog();
                        } else if (message.contains("logout")) {
                            AppHelper.clearData();
                            Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            intent.putExtra("EXIT", true);
                            startActivity(intent);
                        } else if (message.contains("neterror") || message.contains(DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg))) {
                            //AppHelper.isNet = true;
                            //AppHelper.showRefreshNet();
                            if (!DingApplication.getInstance().isManager()) {
                                Log.d("ContextStatus", "CallGoToNextFromSplashNoNet1");
                                goToNext();
                            } else {
                                //AppHelper.isNet = true;
                                //AppHelper.showRefreshNet();
                                netErrorMethod = "getResultFragment";
                                tryAgain.setVisibility(View.VISIBLE);
                            }

                        } else if (message.contains("timeouterror")) {
                            if (!DingApplication.getInstance().isManager()) {
                                Log.d("ContextStatus", "CallGoToNextFromSplashNoNet2");
                                goToNext();
                            } else {
                                //AppHelper.isNet = true;
                                //AppHelper.showRefreshNet();
                                netErrorMethod = "getResultFragment";
                                tryAgain.setVisibility(View.VISIBLE);
                            }
                        } else if (message.contains("servererror")) {
                            if (!DingApplication.getInstance().isManager()) {
                                Log.d("ContextStatus", "CallGoToNextFromSplashNoNet3");
                                goToNext();
                            } else {
                                //AppHelper.isNet = true;
                                //AppHelper.showRefreshNet();
                                netErrorMethod = "getResultFragment";
                                tryAgain.setVisibility(View.VISIBLE);
                            }
                        } else {
                            Toast.makeText(SplashActivity.this, message, Toast.LENGTH_SHORT).show();
                            if (!DingApplication.getInstance().isManager()) {
                                Log.d("ContextStatus", "CallGoToNextFromSplashNoNet4");
                                goToNext();
                            } else {
                                //AppHelper.isNet = true;
                                //AppHelper.showRefreshNet();
                                netErrorMethod = "getResultFragment";
                                tryAgain.setVisibility(View.VISIBLE);
                            }
                        }
                    }else{
                        //AppHelper.showRefreshNet();
                        netErrorMethod = "getResultFragment";
                        tryAgain.setVisibility(View.VISIBLE);
                    }

                }
        } catch(Exception ex) {
            ex.printStackTrace();
        }
    });
}

    private void checkVersion() {
        if (!AppHelper.checkReqiredVersion()) {
            showMessageDialog(getResources().getString(R.string.version_update_msg), false);
            return;
        }
        if (!AppHelper.checkLatestVersion()) {
            showMessageDialog(getResources().getString(R.string.version_update_notforce_msg), true);
            return;
        }
        Log.d("ContextStatus", "CallGoNextFromCheckVersion");
        goToNext();
    }

    private void showMessageDialog(String message, final boolean canGo) {

        mesDialog = new Dialog(SplashActivity.this);
        mesDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        mesDialog.setContentView(R.layout.update_version_dialog);

        AppCompatButton okBtn = mesDialog.findViewById(R.id.ok_btn);
        AppCompatButton updateBtn = mesDialog.findViewById(R.id.update_btn);
        if (!canGo) {
            okBtn.setVisibility(View.GONE);
        }
        okBtn.setOnClickListener(v -> {
            if (canGo) {
                goToNext();
            }
            mesDialog.dismiss();
        });
        updateBtn.setOnClickListener(v -> {
            final String appPackageName = getPackageName(); // getPackageName() from Context or Activity object
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
            } catch (android.content.ActivityNotFoundException anfe) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://play.google.com/store/apps/details?id=" + appPackageName)));
            }
            finish();
        });
        TextView messageTxt = mesDialog.findViewById(R.id.message_txt);
        messageTxt.setText(message);

        ViewGroup view = (ViewGroup) Objects.requireNonNull(mesDialog.getWindow()).getDecorView();
        AppHelper.changeFont(view);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(mesDialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        mesDialog.show();
        mesDialog.getWindow().setAttributes(lp);
    }

    private void goToNext() {
        //String refreshedToken = FirebaseInstanceId.getInstance().getToken();
        Log.d("ContextStatus", "RunGoNext");
        SaveLocalData localData = new SaveLocalData(this);
        if (!localData.getBooleanValue(PrefKeyName.FCM_IS_REGISTERED.toString()) &&
                !localData.getStringValue(PrefKeyName.FCM_TOKEN_VALUE.toString()).isEmpty()) {
            sendRegistrationToServer(localData.getStringValue(PrefKeyName.FCM_TOKEN_VALUE.toString()));
        }
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel model = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));

        if (model.isCan_add_node() && model.getNodes().size() == 0) {
            Log.d("ContextStatus", "CallMainActivityFromSplash2");
            Intent mainActivityIntent = new Intent(mContext, MainActivity.class);
            mainActivityIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(mainActivityIntent);
            finish();
        } else if (model.isCan_add_node() && model.getNodes().size() > 0) {

            if (localData.getIntegerValue(PrefKeyName.USER_NODE.toString()) >= 0) {
                localData.setStringValue(PrefKeyName.User_TYPE.toString(), "owner");
                Log.d("ContextStatus", "CallManagerActivityFromSplash");
                Intent dashboardIntent = new Intent(getApplicationContext(), ManagerActivity.class);
                dashboardIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(dashboardIntent);
                finish();
            } else {
                for (int i = 0; i < model.getNodes().size(); i++) {
                    if (model.getNodes().get(i).getType().equals(Constants.NODE_TYPE_OWNER)) {
                        localData.setIntegerValue(PrefKeyName.USER_NODE.toString(), model.getNodes().get(i).getId());
                        localData.setStringValue(PrefKeyName.User_TYPE.toString(), "owner");
                        AppHelper.saveRemonderModel();
                        Log.d("ContextStatus", "CallManagerActivityFromSplash");
                        Intent dashboardIntent = new Intent(getApplicationContext(), ManagerActivity.class);
                        dashboardIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(dashboardIntent);
                        finish();
                    }
                }
            }


        } else if (!model.isCan_add_node() && model.getNodes().size() > 0) {
            for (int i = 0; i < model.getNodes().size(); i++) {
                if (model.getNodes().get(i).getType().equals(Constants.NODE_TYPE_INVITED)) {
                    localData.setStringValue(PrefKeyName.User_TYPE.toString(), "employee");
                    Log.d("ContextStatus", "CallEmployeeActivityFromSplash");
                    Intent employeeIntent = new Intent(SplashActivity.this, EmployeeActivity.class);
                    employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(employeeIntent);
                    finish();
                    return;
                }
            }
            for (int i = 0; i < model.getNodes().size(); i++) {
                if (model.getNodes().get(i).getType().equals(Constants.NODE_TYPE_ACCEPTED)) {
                    localData.setStringValue(PrefKeyName.User_TYPE.toString(), "employee");
                    Log.d("ContextStatus", "CallEmployeeActivityFromSplash");
                    Intent employeeIntent = new Intent(SplashActivity.this, EmployeeActivity.class);
                    employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(employeeIntent);
                    finish();
                    return;
                }
            }
            localData.setStringValue(PrefKeyName.User_TYPE.toString(), "employee");
            localData.setIntegerValue(PrefKeyName.USER_NODE.toString(), model.getNodes().get(0).getId());
            AppHelper.saveRemonderModel();
            if (model.getNodes().get(0).getType().equals(Constants.NODE_TYPE_ACTIVATED)) {
                localData.setStringValue(PrefKeyName.User_TYPE.toString(), "employee");
                Log.d("ContextStatus", "CallEmployeeManageActivityFromSplash");
                Intent employeeIntent = new Intent(getApplicationContext(), EmployeeManageActivity.class);
                employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(employeeIntent);
                finish();
            } else {
                Log.d("ContextStatus", "CallEmployeeActivityFromSplash");
                Intent employeeIntent = new Intent(SplashActivity.this, EmployeeActivity.class);
                employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(employeeIntent);
                finish();
            }

        }
    }

    private void sendRegistrationToServer(String refreshedToken) {
        final SaveLocalData local = new SaveLocalData(getApplicationContext());
        boolean isEnabled = true;
        if (DingApplication.getInstance().isManager())
            isEnabled = AppHelper.hasPushNotification();
        else
            local.setBooleanValue(PrefKeyName.FCM_IS_ENABLED.toString(), true);

        RegisterControler.sendPushToken(isEnabled, refreshedToken, (error, message) -> {
            try {
                if (!error) {
                    local.setBooleanValue(PrefKeyName.FCM_IS_REGISTERED.toString(), true);
                    Log.d("FIREBASE-REGISTER", "CONFIRM");
                } else {
                    if (message.contains("toserror")) {
                        isTos = true;
                        showDialog();
                    } else {
                        local.setBooleanValue(PrefKeyName.FCM_IS_REGISTERED.toString(), false);
                        Log.d("FIREBASE-REGISTER", message);
                    }

                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        });

    }

    @Override
    protected void onPause() {
        if (mesDialog != null && mesDialog.isShowing()) {
            mesDialog.dismiss();
        }
        if (dialog != null && dialog.isShowing()){
            dialog.dismiss();
        }
        super.onPause();
    }
}
