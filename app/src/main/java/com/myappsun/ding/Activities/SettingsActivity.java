package com.myappsun.ding.Activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.material.navigation.NavigationView;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.MainActivity;
import com.myappsun.ding.Model.SendImageProfile;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.ImageBase64;
import com.myappsun.ding.Utils.PathUtil;
import com.myappsun.ding.Utils.SaveLocalData;
import com.nostra13.universalimageloader.core.ImageLoader;
import com.nostra13.universalimageloader.core.assist.FailReason;
import com.nostra13.universalimageloader.core.listener.ImageLoadingListener;
import com.robertlevonyan.components.picker.ItemModel;
import com.robertlevonyan.components.picker.ItemType;
import com.robertlevonyan.components.picker.MimeType;
import com.robertlevonyan.components.picker.PickerDialog;
import com.robertlevonyan.components.picker.ShapeType;

import java.io.File;
import java.net.URISyntaxException;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

/**
 * Created by APPSUN101 on 2017-03-13.
 */

public class SettingsActivity extends AppCompatActivity {

    private SwitchCompat canAttandance;
    private CatLoadingView mView;
    private SwitchCompat fcmSwitch, telegramSwitch;

    private AppCompatButton changeStausBtn;
    private TextView currentModeTxt;
    private SwitchCompat dailyNotifSwitch;
    private SwitchCompat getReminder;
    private Dialog imgdialog;
    private String imageByteString;
    private CircularImageView imageProfileView;

    @SuppressLint("RestrictedApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));

        setContentView(R.layout.settings_main_layout);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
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

        canAttandance = (SwitchCompat) findViewById(R.id.can_attandance_switch);
        canAttandance.setChecked(AppHelper.canAttendance());
        if (AppHelper.canAttendance()) {
            canAttandance.setEnabled(false);
            int[][] states = new int[][]{
                    new int[]{-android.R.attr.state_enabled}
            };
            int[] colors = new int[]{
                    Color.parseColor("#557FC241"),
            };
            int[] colors2 = new int[]{
                    Color.parseColor("#7FC241"),
            };
            canAttandance.setTrackTintList(new ColorStateList(states, colors));
            canAttandance.setThumbTintList(new ColorStateList(states, colors2));
        }
        canAttandance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    canAttandance.setEnabled(false);
                    int[][] states = new int[][]{
                            new int[]{-android.R.attr.state_enabled}
                    };
                    int[] colors = new int[]{
                            Color.parseColor("#557FC241"),
                    };
                    int[] colors2 = new int[]{
                            Color.parseColor("#7FC241"),
                    };
                    canAttandance.setTrackTintList(new ColorStateList(states, colors));
                    canAttandance.setThumbTintList(new ColorStateList(states, colors2));

                    sendCanAttandance();

                }
            }
        });
        final SaveLocalData local = new SaveLocalData(getApplicationContext());
        getReminder = (SwitchCompat) findViewById(R.id.reminder_switch);

        getReminder.setChecked(AppHelper.hasReminder());
        getReminder.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                sendReminderStatus(isChecked);
            }
        });

        dailyNotifSwitch = (SwitchCompat) findViewById(R.id.dailynotif_switch);
        boolean temp = AppHelper.hasDailyNotification();
        dailyNotifSwitch.setChecked(temp);
        dailyNotifSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                sendDailyNotifStatus(isChecked);
            }
        });

        AppCompatButton fiveLayout = (AppCompatButton) findViewById(R.id.layout_five_btn);
        fiveLayout.setVisibility(View.GONE);
        fiveLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_DRAWER.toString(), true);
                local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST.toString(), true);
                local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_INSERT.toString(), true);
                local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_MANAGER.toString(), true);
                local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_REPORT.toString(), true);
                local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_REQUEST.toString(), true);
                local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST.toString(), true);
                local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION.toString(), true);
                local.setBooleanValue(PrefKeyName.VIEW_TOUR_GUID_SHIFT.toString(), true);
                Toast.makeText(getApplicationContext(), getResources().getString(R.string.save_changes_msg), Toast.LENGTH_SHORT).show();
            }
        });
        TextView versionStinf = (TextView) findViewById(R.id.version_title);
        versionStinf.setText(getResources().getString(R.string.setting_version_string) + " " + DingApplication.getInstance().getClientVersion() +
                " (Build No.:" + DingApplication.getInstance().getClientBuildVersion() + ")");
        fcmSwitch = (SwitchCompat) findViewById(R.id.can_fcm_switch);
        fcmSwitch.setChecked(AppHelper.hasPushNotification());
        fcmSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    local.setBooleanValue(PrefKeyName.FCM_IS_ENABLED.toString(), true);
                } else {
                    local.setBooleanValue(PrefKeyName.FCM_IS_ENABLED.toString(), false);
                }
                changeSatatus();
            }
        });
        changeStausBtn = (AppCompatButton) findViewById(R.id.app_mode_btn);
        currentModeTxt = (TextView) findViewById(R.id.current_mode_txt);
        if (AppHelper.isModeSimple()) {
            changeStausBtn.setText(getResources().getString(R.string.setting_changestatus_advance_title));
            currentModeTxt.setText(getResources().getString(R.string.setting_status_simple_title));
        } else {
            changeStausBtn.setText(getResources().getString(R.string.setting_changestatus_simple_title));
            currentModeTxt.setText(getResources().getString(R.string.setting_status_advance_title));
        }
        changeStausBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent changeIntent = new Intent(SettingsActivity.this, ChangeModeActivity.class);
                startActivity(changeIntent);
            }
        });

        telegramSwitch = (SwitchCompat) findViewById(R.id.telegram_status_switch);
        telegramSwitch.setChecked(AppHelper.getTelegramStatus());
        telegramSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setTelegramStatus(isChecked);
            }
        });
        /*toggle.syncState();*/
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        if (DingApplication.getInstance().isManager()) {
            AppHelper.setManagerDrawer(navigationView, SettingsActivity.this, drawer, false, true);
        } else {
            AppHelper.setEmployeeDrawer(navigationView, SettingsActivity.this, drawer, false, true);
        }

        RelativeLayout oneLayout = (RelativeLayout) findViewById(R.id.layout_one);
        RelativeLayout twoLayout = (RelativeLayout) findViewById(R.id.layout_two);
        RelativeLayout threeLayout = (RelativeLayout) findViewById(R.id.layout_three);
        RelativeLayout profileLayout = (RelativeLayout) findViewById(R.id.layout_profile);
        RelativeLayout modeLayout = (RelativeLayout) findViewById(R.id.layout_five);
        RelativeLayout reminderLayout = (RelativeLayout) findViewById(R.id.layout_reminder);
        RelativeLayout dailyNotifLayout = (RelativeLayout) findViewById(R.id.layout_dailynotif);
        if (DingApplication.getInstance().isManager()) {
            oneLayout.setVisibility(View.VISIBLE);
            twoLayout.setVisibility(View.VISIBLE);
            threeLayout.setVisibility(View.VISIBLE);
            modeLayout.setVisibility(View.VISIBLE);
            if (AppHelper.canAttendance()) {
                reminderLayout.setVisibility(View.VISIBLE);
            } else {
                reminderLayout.setVisibility(View.GONE);
            }

            dailyNotifLayout.setVisibility(View.GONE);
        } else {
            oneLayout.setVisibility(View.GONE);
            twoLayout.setVisibility(View.GONE);
            threeLayout.setVisibility(View.GONE);
            modeLayout.setVisibility(View.GONE);
            reminderLayout.setVisibility(View.VISIBLE);
            dailyNotifLayout.setVisibility(View.VISIBLE);
        }
        imageProfileView = (CircularImageView) findViewById(R.id.employee_image);
        if (AppHelper.getUserPhoto() != null && !AppHelper.getUserPhoto().isEmpty() &&
                !AppHelper.getUserPhoto().equals("null")) {
            String token = DingApplication.getInstance().getToken();
            ImageLoader loader = DingApplication.getInstance().getImageLoder(token);
            /*String url = DingApplication.getInstance().getBaseUrl(0) + String.format(Constants.URL_GET_IMAGE, AppHelper.getTelegramPhotoKey());*/
            String url = AppHelper.getUserPhoto();
            loader.displayImage(url, imageProfileView, new ImageLoadingListener() {
                @Override
                public void onLoadingStarted(String imageUri, View view) {

                }

                @Override
                public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
                    imageProfileView.setImageResource(R.drawable.user1);
                }

                @Override
                public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {

                }

                @Override
                public void onLoadingCancelled(String imageUri, View view) {
                    imageProfileView.setImageResource(R.drawable.user1);
                }
            });
        } else {
            imageProfileView.setImageResource(R.drawable.user1);
        }


        TextView nameTxt = (TextView) findViewById(R.id.employee_name);
        nameTxt.setText(getResources().getString(R.string.setting_page_namelastname_title) + " " + DingApplication.getInstance().getEmployeeName());
        TextView cellTxt = (TextView) findViewById(R.id.employee_cellphone);
        cellTxt.setText(getResources().getString(R.string.contact_number_title) + " " + AppHelper.getCellPhone());


        ImageView logoutBtn = (ImageView) navigationView.findViewById(R.id.logout_btn);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutMessageDialog();

            }
        });

        TextView remineDaysTxt = (TextView) findViewById(R.id.remine_day_txt);

        remineDaysTxt.setText(getResources().getString(R.string.setting_expiredate_title) +
                " : " + String.valueOf(AppHelper.getNodeExpiryDays()));

        imageProfileView.setOnClickListener(v -> {
            showImageWorkDialog();
        });

        TextView editImage = findViewById(R.id.image_edit_btn);
        editImage.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT < 19)
                showImageWorkDialog();
            else
                showImageDialogNew();
        });
        AppHelper.changeFont(toolbar);
        final ViewGroup viewGroup = (ViewGroup) this.findViewById(android.R.id.content);
        AppHelper.changeFont(viewGroup);
        dailyNotifSwitch.setVisibility(View.GONE);
        dailyNotifLayout.setVisibility(View.GONE);



        Button deleteAccountButton = findViewById(R.id.button_delete_account);
        deleteAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an AlertDialog Builder
                AlertDialog.Builder builder = new AlertDialog.Builder(SettingsActivity.this);

                // Set the message and the title
                builder.setMessage(R.string.delete_account_confirmation)
                        .setTitle(R.string.delete_account_title);

                // Set the positive button (Yes)
                builder.setPositiveButton(R.string.yes_title, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {

                        String token = DingApplication.getInstance().getToken();

                        ManagerControler.removeUser(token, new GetRegisterControlerListener() {
                            @Override
                            public void onRegisterResultListener(boolean error, String message) {
                                try
                                {
                                    if (!error)
                                    {
                                        Toast.makeText(SettingsActivity.this, getResources().getString(R.string.proccess_success_msg), Toast.LENGTH_SHORT).show();
                                        RegisterControler.sendLogOut( new GetRegisterControlerListener() {
                                            @Override
                                            public void onRegisterResultListener(boolean error, String message) {
                                                try{
                                                    if (error){
                                                        if (message.contains("toserror"))
                                                        {
                                                            Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                                                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                                                            mainIntent.putExtra("toserror","true");
                                                            startActivity(mainIntent);
                                                        }
                                                        else if (message.contains("logout"))
                                                        {
                                                            AppHelper.clearData();
                                                            Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                                                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                                            intent.putExtra("EXIT", true);
                                                            startActivity(intent);
                                                        }
                                                        else
                                                        {
                                                            Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
                                                        }
                                                    }
                                                    else
                                                    {
                                                        AppHelper.clearData();
                                                        Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                                                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                                        intent.putExtra("EXIT", true);
                                                        startActivity(intent);
                                                    }
                                                }
                                                catch (Exception ex)
                                                {
                                                    ex.printStackTrace();
                                                }

                                            }
                                        });
                                    }
                                    else
                                    {
                                        Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                }
                                catch (Exception ex)
                                {
                                    ex.printStackTrace();
                                }

                            }
                        });

                    }
                });

                // Set the negative button (No)
                builder.setNegativeButton(R.string.no_title, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // User clicked No button
                        // Dismiss the dialog
                        dialog.dismiss();
                    }
                });

                // Create and show the AlertDialog
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });

    }

    private void sendDailyNotifStatus(final boolean state) {

        if (!mView.isAdded())
            mView.show(getSupportFragmentManager(), "");
        RegisterControler.sendDailyNotifStatus(state, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try {
                    mView.dismiss();
                    if (!error) {
                        Toast.makeText(SettingsActivity.this, getResources().getString(R.string.save_changes_msg), Toast.LENGTH_SHORT).show();
                        AppHelper.changeDailyNotifLocal(state);
                    } else {
                        if (message.contains("toserror")) {
                            Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else {
                            Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
                            dailyNotifSwitch.setChecked(AppHelper.hasDailyNotification());
                        }

                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        });
    }

    private void sendReminderStatus(final boolean state) {
        int nodid = DingApplication.getInstance().getNodId();
        if (!mView.isAdded())
            mView.show(getSupportFragmentManager(), "");
        RegisterControler.sendReminderNotifStatus(nodid, state, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try {
                    mView.dismiss();
                    if (!error) {
                        Toast.makeText(SettingsActivity.this, getResources().getString(R.string.save_changes_msg), Toast.LENGTH_SHORT).show();
                        AppHelper.changeReminderLocal(state);
                        Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(mainIntent);
                    } else {
                        if (message.contains("toserror")) {
                            Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else {
                            Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
                            getReminder.setChecked(AppHelper.hasReminder());
                        }

                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        });
    }

    private void showLogoutMessageDialog() {

        final Dialog dialog = new Dialog(SettingsActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.exit_dialog);

        AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                RegisterControler.sendLogOut(new GetRegisterControlerListener() {
                    @Override
                    public void onRegisterResultListener(boolean error, String message) {
                        try {
                            if (error) {
                                if (message.contains("toserror")) {
                                    Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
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
                                    Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
                                }

                            } else {
                                AppHelper.clearData();
                                Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                intent.putExtra("EXIT", true);
                                startActivity(intent);
                            }
                        } catch (Exception ex) {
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

    private void setTelegramStatus(final boolean status) {
        SaveLocalData data = new SaveLocalData(getApplicationContext());

        if (!mView.isAdded())
            mView.show(getSupportFragmentManager(), "");
        RegisterControler.sendTelegramStatus(status, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try {
                    mView.dismiss();
                    if (!error) {
                        Toast.makeText(SettingsActivity.this, getResources().getString(R.string.save_changes_msg), Toast.LENGTH_SHORT).show();
                        AppHelper.changeTelegramStatusLocaly(status);
                        Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(mainIntent);
                    } else {
                        if (message.contains("toserror")) {
                            Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else {
                            Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
                            fcmSwitch.setChecked(!status);
                        }

                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        });
    }


    private void changeSatatus() {
        final SaveLocalData local = new SaveLocalData(getApplicationContext());
        final boolean isEnabled = local.getBooleanValue(PrefKeyName.FCM_IS_ENABLED.toString());
        String fcmtoken = local.getStringValue(PrefKeyName.FCM_TOKEN_VALUE.toString());
        //Toast.makeText(this, fcmtoken, Toast.LENGTH_SHORT).show();
        //fcmSwitch
        RegisterControler.sendPushToken(isEnabled, fcmtoken, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try {
                    if (!error) {
                        Toast.makeText(SettingsActivity.this, getResources().getString(R.string.success_settings_change_msg), Toast.LENGTH_SHORT).show();
                        Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(mainIntent);
                    } else {
                        if (message.contains("toserror")) {
                            Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else {
                            if (isEnabled) {
                                local.setBooleanValue(PrefKeyName.FCM_IS_ENABLED.toString(), false);
                            } else {
                                local.setBooleanValue(PrefKeyName.FCM_IS_ENABLED.toString(), true);
                            }
                            Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(mainIntent);
                        }

                        Log.d("FIREBASE-REGISTER", message);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
    }

    private void sendCanAttandance() {
        String token = DingApplication.getInstance().getToken();
        int nodid = DingApplication.getInstance().getNodId();
        if (!mView.isAdded())
            mView.show(getSupportFragmentManager(), "");
        ManagerControler.putOwnerAsEmployee(token, nodid, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try {
                    if (error) {
                        if (message.contains("toserror")) {
                            Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else {
                            mView.dismiss();
                            canAttandance.setEnabled(true);
                            Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        getBaseicInfo();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        });
    }

    private void getBaseicInfo() {

        RegisterControler.getUserInfo(new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String result) {
                try {
                    mView.dismiss();
                    if (error) {
                        if (result.contains("toserror")) {
                            Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else {
                            canAttandance.setEnabled(false);
                            Toast.makeText(SettingsActivity.this, result, Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        SaveLocalData localData = new SaveLocalData(SettingsActivity.this);
                        localData.setStringValue(PrefKeyName.USER_INFO.toString(), result);
                        canAttandance.setEnabled(false);
                        Toast.makeText(SettingsActivity.this, getResources().getString(R.string.success_addemplyee_change_msg), Toast.LENGTH_SHORT).show();
                        AppHelper.saveRemonderModel();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        });
    }

    @Override
    public void onBackPressed() {
        //if (isTaskRoot()) {
        if (DingApplication.getInstance().isManager()) {
            Intent managerIntent = new Intent(SettingsActivity.this, ManagerActivity.class);
            managerIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(managerIntent);
        } else {
            Intent employeeIntent = new Intent(getApplicationContext(), EmployeeManageActivity.class);
            employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(employeeIntent);
        }

        /*} else {
            super.onBackPressed();
        }*/
    }

    @Override
    protected void onResume() {
        super.onResume();
        final SaveLocalData localData = new SaveLocalData(getApplicationContext());
        String lastUpdate = localData.getStringValue(PrefKeyName.LAST_UPDATE_USERINFO.toString());
        String token = DingApplication.getInstance().getToken();
        if (lastUpdate == null || lastUpdate.isEmpty()) {
            getUserInfo();
        } else {
            long lastmili = Long.parseLong(lastUpdate);
            Calendar cal = Calendar.getInstance();
            long nowmili = cal.getTimeInMillis();
            long def = nowmili - nowmili;
            if (def / 1000 >= 7200) {
                getUserInfo();
            }
        }
    }

    private void getUserInfo() {
        final SaveLocalData localData = new SaveLocalData(getApplicationContext());
        String lastUpdate = localData.getStringValue(PrefKeyName.LAST_UPDATE_USERINFO.toString());

        RegisterControler.getUserInfo(new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                if (!error) {
                    localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                    AppHelper.saveRemonderModel();
                } else {
                    if (message.contains("toserror")) {
                        Intent mainIntent = new Intent(getApplicationContext(), SplashActivity.class);
                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        mainIntent.putExtra("toserror", "true");
                        startActivity(mainIntent);
                    } else if (message.contains("logout")) {
                        AppHelper.clearData();
                        Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent.putExtra("EXIT", true);
                        startActivity(intent);
                    } else if (message.contains("resetnodes")) {
                        Intent mainIntent = new Intent(getApplicationContext(), SplashActivity.class);
                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(mainIntent);
                    } else {
                        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void showImageDialogNew(){
        ImagePicker.Companion.with(this)
                .crop()
                .compress(1024)
                .maxResultSize(400, 400)
                .start(1034);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1034) {
            if (resultCode == Activity.RESULT_OK) {

                if (data != null) {
                /*File file = ImagePicker.Companion.getFile(data);
                pickImageCallBack.getImagePath(file, data.getData());*/

                    try {
                        String path = null;
                        path = PathUtil.getPath(SettingsActivity.this, data.getData());
                        Bitmap bmp = getImageFromPath(path);
                        if (bmp != null) {
                            imageProfileView.setImageBitmap(bmp);
                            sendImageToServer();
                        }
                    } catch (URISyntaxException e) {
                        e.printStackTrace();
                    }

                } else {
                    Toast.makeText(SettingsActivity.this, "عکس انتخاب نشده است", Toast.LENGTH_LONG).show();
                }

            } else if (resultCode == ImagePicker.RESULT_ERROR) {
                Toast.makeText(SettingsActivity.this, "عکس انتخاب نشده است", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(SettingsActivity.this, "عکس انتخاب نشده است", Toast.LENGTH_LONG).show();
            }
        }
    }
    private void showImageWorkDialog() {
        imgdialog = new Dialog(this);
        imgdialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        imgdialog.setContentView(R.layout.dialog_image_select);

        AppCompatButton changeDialog = imgdialog.findViewById(R.id.change_btn);
        changeDialog.setOnClickListener(view -> {
            showImageDialog();
            imgdialog.dismiss();
        });
        /*AppCompatButton removeDialog = imgdialog.findViewById(R.id.remove_btn);
        removeDialog.setOnClickListener(view -> {
            sendRemoveImage();
        });*/
        AppCompatButton cancelDialog = imgdialog.findViewById(R.id.cancel_btn);
        cancelDialog.setOnClickListener(view -> {
            imgdialog.dismiss();
        });
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(imgdialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        imgdialog.show();
        imgdialog.getWindow().setAttributes(lp);
    }

    private void showImageDialog() {
        ItemModel cameraItem = new ItemModel(ItemType.Camera.INSTANCE,
                getString(R.string.take_picture_title),
                R.drawable.ic_img_camera,
                false,
                ShapeType.TYPE_SQUARE,
                0);
        ItemModel galleryItem = new ItemModel(new ItemType.ImageGallery(MimeType.Image.All.INSTANCE),
                getString(R.string.select_picture_title),
                R.drawable.ic_img_gallery,
                false,
                ShapeType.TYPE_SQUARE,
                0);

        Set<ItemModel> itemsList = new HashSet<>();
        itemsList.add(cameraItem);
        itemsList.add(galleryItem);

        PickerDialog.Builder builder = new PickerDialog.Builder(this)
                .setTitle(R.string.image_picker_title)
                .setTitleTextSize(12)
                .setTitleTextColor(R.color.dark_text_color)
                .setListType(PickerDialog.ListType.TYPE_LIST, 0)
                .setItems(itemsList);
        PickerDialog pickerDialog = builder.create();
        pickerDialog.show();

        pickerDialog.setPickerCloseListener((type, uri) -> {
            if (type == ItemType.Camera.INSTANCE || type instanceof ItemType.ImageGallery) {
                if (uri != null) {
                    try {
                        String path = PathUtil.getPath(SettingsActivity.this, uri.get(0));
                        Bitmap bmp = getImageFromPath(path);
                        if (bmp != null) {
                            imageProfileView.setImageBitmap(bmp);
                            sendImageToServer();
                        }
                    } catch (URISyntaxException e) {
                        e.printStackTrace();
                    }

                }
            }
        });
    }

    private Bitmap getImageFromPath(String path) {
        File imgFile = new File(path);

        Bitmap resized = null;
        if (imgFile.exists()) {
            Bitmap myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
            resized = AppHelper.getResizedBitmap(myBitmap, 300);
            imageByteString = ImageBase64.encodeTobase64(resized);
            return resized;
        }
        return null;
    }

    private void sendImageToServer() {
        String token = DingApplication.getInstance().getToken();
        int nodid = DingApplication.getInstance().getNodId();
        SendImageProfile model = new SendImageProfile(imageByteString, nodid);
        if (!mView.isAdded())
            mView.show(getSupportFragmentManager(), "");
        RegisterControler.sendProfileImage(model, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                mView.dismiss();
                try {
                    if (error) {

                        if (message.contains("toserror")) {
                            Intent mainIntent = new Intent(SettingsActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else {
                            Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        Toast.makeText(SettingsActivity.this, getString(R.string.success_settings_change_msg), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        });
    }

    @Override
    public void onPause() {
        super.onPause();
        if (imgdialog != null)
            imgdialog.dismiss();
    }
}
