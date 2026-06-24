package com.myappsun.ding;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.myappsun.ding.Activities.EmployeeActivity;
import com.myappsun.ding.Activities.FirstMenuActivity;
import com.myappsun.ding.Activities.PageViewActivity;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.RegisteFragmentsEnum;
import com.myappsun.ding.Enums.TokenStatus;
import com.myappsun.ding.Fragments.GetConfirmCodeFragment;
import com.myappsun.ding.Fragments.GetMobileFragment;
import com.myappsun.ding.Fragments.RefreshNetFragment;
import com.myappsun.ding.Fragments.SplashFragment;
import com.myappsun.ding.Fragments.WelcomeFragment;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.AuthInfoModel;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import java.util.Objects;

public class MainActivity extends AppCompatActivity {
    CatLoadingView mView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar =  findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(false);
        mView = new CatLoadingView();
        Log.d("ContextStatus","MainActivity");
        //main activity check shift


        if (AppHelper.isNet) {
            changeFragment(RegisteFragmentsEnum.REFRESH_NET, "");
        } else {

            String isWelcome = getIntent().getStringExtra("isWelcome");
            if (isWelcome != null && !isWelcome.isEmpty()) {
                changeFragment(RegisteFragmentsEnum.WELCOME_FRAGMENT, "");
            } else {
                TokenStatus tokenStatus = AppHelper.checkTokenExpiry(this);
                if (tokenStatus == TokenStatus.NOT_LOGIN) {
                    changeFragment(RegisteFragmentsEnum.FIRST_PAGER, "");
                } else {
                    //getResultFragment();
                    SaveLocalData localData = new SaveLocalData(MainActivity.this);
                    String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
                    AuthInfoModel model = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
                    if (model.isCan_add_node() && model.getNodes().size() == 0) {
                        changeFragment(RegisteFragmentsEnum.PAGER_ACTIVITY, "");
                    }
                }
            }
        }

    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    /*private void getResultFragment() {
        if (!mView.isAdded())
            mView.show(getSupportFragmentManager(), "");
        RegisterControler.getUserInfo(new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try {
                    if (!error) {
                        SaveLocalData localData = new SaveLocalData(MainActivity.this);
                        localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                        AppHelper.saveRemonderModel();
                        checkVersion();
                    } else {
                        if (message.contains("toserror")) {
                            Intent mainIntent = new Intent(MainActivity.this, SplashActivity.class);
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
                            if (DingApplication.getInstance().isManager()) {
                                if (message.contains("neterror") || message.contains(DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg))) {
                                    AppHelper.isNet = true;
                                    AppHelper.showRefreshNet();
                                    return;
                                } else if (message.contains("timeouterror")) {
                                    AppHelper.isNet = true;
                                    AppHelper.showRefreshNet();
                                    return;
                                } else if (message.contains("servererror")) {
                                    AppHelper.isNet = true;
                                    AppHelper.showRefreshNet();
                                    return;
                                } else {
                                    mView.dismiss();
                                    if (message != null && !message.isEmpty())
                                        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            } else if (!DingApplication.getInstance().isManager()) {
                                if (message.contains("neterror")) {
                                    Toast.makeText(MainActivity.this, getResources().getString(R.string.check_net_msg), Toast.LENGTH_SHORT).show();
                                    changeFragment(RegisteFragmentsEnum.REFRESH_NET, "");
                                    return;
                                } else if (message.contains("timeouterror")) {
                                    Toast.makeText(MainActivity.this, getResources().getString(R.string.check_net_msg), Toast.LENGTH_SHORT).show();
                                    changeFragment(RegisteFragmentsEnum.REFRESH_NET, "");
                                    return;
                                } else if (message.contains("servererror")) {
                                    Toast.makeText(MainActivity.this, getResources().getString(R.string.server_error_msg), Toast.LENGTH_SHORT).show();
                                    changeFragment(RegisteFragmentsEnum.REFRESH_NET, "");
                                    return;
                                } else {
                                    if (message != null && !message.isEmpty())
                                        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                                    changeFragment(RegisteFragmentsEnum.REFRESH_NET, "");
                                }
                            }

                        }
                        if (mView != null && mView.isVisible())
                            mView.dismiss();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }


            }
        });
    }*/

   /* private void checkVersion() {
        if (!AppHelper.checkReqiredVersion()) {
            showMessageDialog(getResources().getString(R.string.version_update_msg), false);
            return;
        }
        if (!AppHelper.checkLatestVersion()) {
            showMessageDialog(getResources().getString(R.string.version_update_notforce_msg), true);
            return;
        }
        goToNext();
    }*/

    /*private void showMessageDialog(String message, final boolean canGo) {

        mesDialog = new Dialog(MainActivity.this);
        mesDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        mesDialog.setContentView(R.layout.update_version_dialog);

        AppCompatButton okBtn =  mesDialog.findViewById(R.id.ok_btn);
        AppCompatButton updateBtn =  mesDialog.findViewById(R.id.update_btn);
        if (!canGo) {
            okBtn.setVisibility(View.GONE);
        }
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (canGo) {
                    goToNext();
                }
                mesDialog.dismiss();
            }
        });
        updateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String appPackageName = getPackageName(); // getPackageName() from Context or Activity object
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
                } catch (android.content.ActivityNotFoundException anfe) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://play.google.com/store/apps/details?id=" + appPackageName)));
                }
                finish();
            }
        });
        TextView messageTxt =  mesDialog.findViewById(R.id.message_txt);
        messageTxt.setText(message);

        ViewGroup view = (ViewGroup) Objects.requireNonNull(mesDialog.getWindow()).getDecorView();
        AppHelper.changeFont(view);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(mesDialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        mesDialog.show();
        mesDialog.getWindow().setAttributes(lp);
    }*/

    public void changeFragment(RegisteFragmentsEnum level, String item) {

        Toolbar toolbar =  findViewById(R.id.toolbar);
        ImageView logoImage =  toolbar.findViewById(R.id.logo);
        TextView titleView =  toolbar.findViewById(R.id.toolbar_title);
        AppHelper.changeFont(toolbar);
        switch (level) {
            case FIRST_PAGER:
                Intent firstPagerIntent = new Intent(MainActivity.this, PageViewActivity.class);
                firstPagerIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(firstPagerIntent);
                finish();
                break;
            case WELCOME_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        WelcomeFragment.newInstance(), "WELCOME_FRAGMENT").commit();
                logoImage.setVisibility(View.VISIBLE);
                titleView.setVisibility(View.GONE);
                break;
            case GETMOBILE_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        GetMobileFragment.newInstance(), "GEMOBILE_FRAGMENT").commit();
                logoImage.setVisibility(View.GONE);
                titleView.setVisibility(View.VISIBLE);
                titleView.setText(getResources().getString(R.string.enter_mobile_page_title));
                break;
            case GETCONFIRM_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        GetConfirmCodeFragment.newInstance(item), "GETCONFIRM_FRAGMENT").commit();
                logoImage.setVisibility(View.GONE);
                titleView.setVisibility(View.VISIBLE);
                break;
            case PAGER_ACTIVITY:
                Intent pagerIntent = new Intent(MainActivity.this, FirstMenuActivity.class);
                pagerIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(pagerIntent);
                finish();
                break;
            case SPLASH_FRAGMENT:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                        SplashFragment.newInstance(), "SPLASH_FRAGMENT").commit();
                break;
            case REFRESH_NET:
                if (!DingApplication.getInstance().isManager()) {
                    Log.d("ContextStatus", "CallEmployeeActivityFromMain");
                    Intent employeeIntent = new Intent(MainActivity.this, EmployeeActivity.class);
                    employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(employeeIntent);
                } else {
                    if (mView != null && mView.isVisible())
                        mView.dismiss();
                    getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                            RefreshNetFragment.newInstance(item), "REFRESH_FRAGMENT").commit();
                }

                break;

        }
    }


    @Override
    public void onBackPressed() {
        showMessageDialog();
    }

    private void showMessageDialog() {

        final Dialog dialog = new Dialog(MainActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.exit_dialog);

        AppCompatButton okBtn =  dialog.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(v -> {
            finish();
            dialog.dismiss();
        });
        AppCompatButton cancelBtn =  dialog.findViewById(R.id.cancel_btn);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        ViewGroup view = (ViewGroup) Objects.requireNonNull(dialog.getWindow()).getDecorView();
        AppHelper.changeFont(view);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
}
