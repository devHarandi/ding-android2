package com.myappsun.ding.Fragments;

import static android.os.Build.VERSION.SDK_INT;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationManager;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.AnimationSet;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.EmployeeControler;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.SwitchMultiButton;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Library.slidetounlock.ISlideChangeListener;
import com.myappsun.ding.Library.slidetounlock.SlideLayout;
import com.myappsun.ding.Library.slidetounlock.renderers.ScaleRenderer;
import com.myappsun.ding.Library.slidetounlock.sliders.Direction;
import com.myappsun.ding.Library.slidetounlock.sliders.HorizontalSlider;
import com.myappsun.ding.Model.AttendanceLiveModel;
import com.myappsun.ding.Model.EmployeeAtendanceModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;
import com.romainpiel.shimmer.Shimmer;
import com.romainpiel.shimmer.ShimmerTextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import me.toptas.fancyshowcase.FancyShowCaseView;
import me.toptas.fancyshowcase.FocusShape;
import me.toptas.fancyshowcase.OnViewInflateListener;
import android.app.NotificationChannel;

/**
 * Created by APPSUN101 on 2017-02-26.
 */

public class EmloyeeManageInsert extends Fragment {

    private String type = "normal";
    private String action = "";
    private TextView timeTxt, dateTxt, tempTxt, cityTxt, lastActionTxt;
    private AttendanceLiveModel infoModel;
    private Thread t;
    private Activity mActivity;

    private Calendar orgCal;
    private Shimmer shimmer1, shimmer2;
    private FancyShowCaseView fancyShowCaseView1, fancyShowCaseView2, fancyShowCaseView3, fancyShowCaseView4;

    private RelativeLayout infoLayout;
    private SlideLayout sliderExit, slider;
    private ImageView wheterImg, smallWhetherImg;
    private ShimmerTextView slidenteretxt, slidetxtExit;

    private String radioButtonSelect = "normal";
    private AppCompatButton moreBtn;
    private ImageView enterAnimate, exitAnimate;

    private boolean getInfoState = false;

    private Context appContext;
    private final static int GPS_ATTENDANCE = 1, DING_ATTENDANCE = 2;
    private int selectetdType = DING_ATTENDANCE;
    private Location mLastKnownLocation;
    private static final int REQUEST_MULTIPLE_PERMISSION_LOCATION = 117, REQUEST_ENABLE_GPS = 917;
    private SwitchMultiButton switchMultiButton;
    private Dialog alertdialog;
    private CatLoadingView mView;
    private View rootView;
    private Thread thread;
    private String lastAction;
    private ImageView refreshIcon;
    public static final EmloyeeManageInsert newInstance() {
        EmloyeeManageInsert f = new EmloyeeManageInsert();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.employe_insert_state, container, false);
        rootView = v;
        mActivity = getActivity();
        appContext = DingApplication.getInstance().getContext();
        refreshIcon = v.findViewById(R.id.refresh_icon);
        refreshIcon.setVisibility(View.GONE);
        moreBtn = (AppCompatButton) v.findViewById(R.id.more_option_btn);
        if (AppHelper.isModeSimple()) {
            moreBtn.setVisibility(View.GONE);
        } else {
            moreBtn.setVisibility(View.VISIBLE);
        }
        mView = new CatLoadingView();
        /*SaveLocalData data = new SaveLocalData(DingApplication.getInstance().getContext());
        data.setIntegerValue(PrefKeyName.WIFI_ERROR_COUNTER.toString(), -1);
        data.setBooleanValue(PrefKeyName.WIFI_CHECK.toString(), true);*/
        Log.d("ContextStatus","EmloyeeManageInsert");
        slider = (SlideLayout) v.findViewById(R.id.enter_btn);
        slider.setRenderer(new ScaleRenderer());
        slider.setSlider(new HorizontalSlider());
        slider.setChildId(R.id.slide_child);
        slider.setThreshold(0.9f);
        //final TextView slidetxt = (TextView)v.findViewById(R.id.txt_text);
        sliderExit = (SlideLayout) v.findViewById(R.id.exit_btn);
        enterAnimate = (ImageView) v.findViewById(R.id.animated_enter);
        exitAnimate = (ImageView) v.findViewById(R.id.animate_exit);
        slidetxtExit = (ShimmerTextView) v.findViewById(R.id.exit_text);
        slidenteretxt = (ShimmerTextView) v.findViewById(R.id.enter_text);

        shimmer1 = new Shimmer();
        shimmer1.start(slidenteretxt);

        slidenteretxt.setText(getActivity().getResources().getString(R.string.enter_title));
        switchMultiButton = v.findViewById(R.id.type_switch);

        if (DingApplication.getInstance().nodeHasMarker() && DingApplication.getInstance().nodeHasAttendance()) {
            v.findViewById(R.id.type_switch).setVisibility(View.VISIBLE);
        } else if (DingApplication.getInstance().nodeHasAttendance() && !DingApplication.getInstance().nodeHasMarker()) {
            v.findViewById(R.id.type_switch).setVisibility(View.GONE);
            v.findViewById(R.id.map_container).setVisibility(View.GONE);
            v.findViewById(R.id.small_info_layout).setVisibility(View.GONE);
            v.findViewById(R.id.sate_layout).setVisibility(View.VISIBLE);
            v.findViewById(R.id.info_layout).setVisibility(View.VISIBLE);
            selectetdType = DING_ATTENDANCE;
        } else if (!DingApplication.getInstance().nodeHasAttendance() && DingApplication.getInstance().nodeHasMarker()) {
            v.findViewById(R.id.type_switch).setVisibility(View.GONE);
            v.findViewById(R.id.map_container).setVisibility(View.VISIBLE);
            v.findViewById(R.id.small_info_layout).setVisibility(View.VISIBLE);
            v.findViewById(R.id.sate_layout).setVisibility(View.GONE);
            if (checkThePermission()) {
                checkGPS();
            }
        }
        switchMultiButton.setOnSwitchListener((position, tabText) -> {
            if (position == 0) {
                selectetdType = DING_ATTENDANCE;
                slidetxtExit.setText(getString(R.string.exit_title));
                slidenteretxt.setText(getString(R.string.enter_title));
                v.findViewById(R.id.map_container).setVisibility(View.GONE);
                v.findViewById(R.id.small_info_layout).setVisibility(View.GONE);
                v.findViewById(R.id.sate_layout).setVisibility(View.VISIBLE);
                rootView.findViewById(R.id.info_layout).setVisibility(View.VISIBLE);
            } else {
                if (checkThePermission()) {
                    checkGPS();
                } else {
                    switchMultiButton.setSelectedTab(0);
                }
            }
        });
       /* if (!DingApplication.getInstance().isManager()) {
            SaveLocalData save = new SaveLocalData(getActivity().getApplicationContext());
            int appCount = save.getIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString());
            if (appCount == -1) {
                save.setIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString(), 1);
            }*//* else {
                save.setIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString(), appCount + 1);
            }
            if (appCount == 1) {
                AppHelper.showTelegramDialog(getActivity());
            }*//*
            if (appCount == 3) {
                save.setIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString(), appCount + 1);
                AppHelper.showTelegramDialog(getActivity());
            }
        }*/

        slider.addSlideChangeListener(new ISlideChangeListener() {
            @Override
            public void onSlideStart(SlideLayout slider) {
                ;
            }

            @Override
            public void onSlideChanged(SlideLayout slider, float percentage) {
                slidenteretxt.setAlpha(1 - percentage);
            }

            @Override
            public void onSlideFinished(SlideLayout slider, boolean done) {
                if (done) {
                    shimmer1.cancel();
                    slider.reset();
                    if (type.isEmpty()) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.set_enter_type_msg), Toast.LENGTH_SHORT).show();
                        return;
                    } else {
                        if (checkThePermission())
                            goToSend("in");
                    }
                    /*if (type.isEmpty()) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.set_enter_type_msg), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    action = "in";
                    String formattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(Calendar.getInstance(Locale.US).getTime());

                    EmployeeAtendanceModel model = new EmployeeAtendanceModel(formattedDate, action, type,"", 1L,"","","","");
                    String modelSt = (new GsonHelper<EmployeeAtendanceModel>()).convertModelToString(model);
                    if (t != null && !t.isInterrupted()) {
                        t.interrupt();
                    }

                    ((EmployeeManageActivity) mActivity).changeFragment(EmployeeManageFragmentEnum.EMPLOYEE_MANAGE_SENDPROGRESS, modelSt);*/
                }
            }
        });

        slider.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int w = v.getWidth();
                AnimationSet set = new AnimationSet(true);
                TranslateAnimation animation = new TranslateAnimation(0, w, 0, 0);

                AlphaAnimation alphaAnimation = new AlphaAnimation(1, 0);

                set.addAnimation(animation);
                set.addAnimation(alphaAnimation);
                set.setDuration(1200);
                set.setFillAfter(true);
                enterAnimate.startAnimation(set);
                Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.attendanceMain_gif_click_entrance), Toast.LENGTH_SHORT).show();

            }
        });


        sliderExit.setRenderer(new ScaleRenderer());
        sliderExit.setSlider(new HorizontalSlider(Direction.INVERSE));
        sliderExit.setChildId(R.id.slide_child_exit);

        sliderExit.setThreshold(0.9f);


        shimmer2 = new Shimmer();
        shimmer2.setDirection(Shimmer.ANIMATION_DIRECTION_RTL);
        shimmer2.start(slidetxtExit);

        slidetxtExit.setText(getActivity().getResources().getString(R.string.exit_title));


        sliderExit.addSlideChangeListener(new ISlideChangeListener() {
            @Override
            public void onSlideStart(SlideLayout slider) {
                ;
            }

            @Override
            public void onSlideChanged(SlideLayout slider, float percentage) {
                slidetxtExit.setAlpha(1 - percentage);
            }

            @Override
            public void onSlideFinished(SlideLayout slider, boolean done) {
                if (done) {
                    shimmer2.cancel();
                    slider.reset();
                    if (type.isEmpty()) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.set_exit_type_msg), Toast.LENGTH_SHORT).show();
                        return;
                    } else {
                        if (checkThePermission())
                            goToSend("out");
                    }
                    /*if (type.isEmpty()) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.set_exit_type_msg), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    action = "out";
                    String formattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(Calendar.getInstance(Locale.US).getTime());

                    EmployeeAtendanceModel model = new EmployeeAtendanceModel(formattedDate, action, type, "", 1L,"","","","");
                    String modelSt = (new GsonHelper<EmployeeAtendanceModel>()).convertModelToString(model);
                    if (t != null && t.isAlive())
                        t.interrupt();
                    ((EmployeeManageActivity) mActivity).changeFragment(EmployeeManageFragmentEnum.EMPLOYEE_MANAGE_SENDPROGRESS, modelSt);*/
                }
            }
        });

        sliderExit.setOnClickListener(v1 -> {
            int w = v1.getWidth();
            AnimationSet set = new AnimationSet(true);
            TranslateAnimation animation = new TranslateAnimation(0, -w, 0, 0);

            AlphaAnimation alphaAnimation = new AlphaAnimation(1, 0);

            set.addAnimation(animation);
            set.addAnimation(alphaAnimation);
            set.setDuration(1200);
            set.setFillAfter(true);
            exitAnimate.startAnimation(set);
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.attendanceMain_gif_click_exitance), Toast.LENGTH_SHORT).show();
        });

        if (AppHelper.isModeSimple()) {
            moreBtn.setVisibility(View.GONE);
        } else {
            moreBtn.setVisibility(View.VISIBLE);
        }

        moreBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTypeDialog();
            }
        });
        /*final ToggleButton normalToggele = (ToggleButton) v.findViewById(R.id.normal_toggle);
        final ToggleButton vacationToggele = (ToggleButton) v.findViewById(R.id.vacation_toggle);
        final ToggleButton missionToggele = (ToggleButton) v.findViewById(R.id.mission_toggle);
        normalToggele.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    vacationToggele.setChecked(false);
                    missionToggele.setChecked(false);
                    type = "normal";
                } else {
                    type = "";
                }
            }
        });
        vacationToggele.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    normalToggele.setChecked(false);
                    missionToggele.setChecked(false);
                    type = "leave";
                } else {
                    type = "";
                }
            }
        });
        missionToggele.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    vacationToggele.setChecked(false);
                    normalToggele.setChecked(false);
                    type = "mission";
                } else {
                    type = "";
                }
            }
        });*/

        timeTxt = (TextView) v.findViewById(R.id.curent_time_txt);

        dateTxt = (TextView) v.findViewById(R.id.current_date_txt);
        tempTxt = (TextView) v.findViewById(R.id.current_temp_txt);
        cityTxt = (TextView) v.findViewById(R.id.current_city_txt);
        lastActionTxt = (TextView) v.findViewById(R.id.last_action_txt);
        wheterImg = (ImageView) v.findViewById(R.id.weather_icon);
        smallWhetherImg = v.findViewById(R.id.weather_icon2);

        LinearLayout sateLayout = (LinearLayout) v.findViewById(R.id.sate_layout);
        sateLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refreshIcon.setVisibility(View.GONE);
                getInfo();
            }
        });
        //normalToggele.setChecked(true);
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.attendance_insert_page_title) + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());
        ImageView refBtn = (ImageView) toolbar.findViewById(R.id.refresh_btn);
        refBtn.setVisibility(View.GONE);


        AppHelper.changeFont(v);
        infoLayout = (RelativeLayout) v.findViewById(R.id.info_layout);


        return v;
    }

    private void goToSend(String action) {
        if ((lastAction == null || lastAction.isEmpty()) && action.equalsIgnoreCase("out")) {
            showActionMessageDialog(false, action);
        } else if ((lastAction != null && !lastAction.isEmpty()) && lastAction.equalsIgnoreCase(action)) {
            showActionMessageDialog(true, action);
        } else {
            sendToNext(action);
        }

    }

    private void sendToNext(String action) {
        String formattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Calendar.getInstance(Locale.US).getTime());
        if (selectetdType == DING_ATTENDANCE) {
            if (checkBluetoothPermision()) {
                EmployeeAtendanceModel model = new EmployeeAtendanceModel(
                        formattedDate,
                        action,
                        type,
                        "",
                        0L,
                        "",
                        "beacon",
                        "",
                        "");
                if (thread != null && !thread.isInterrupted()) {
                    thread.interrupt();
                }

                String modelSt = "beacon" + "#" + (new GsonHelper<EmployeeAtendanceModel>()).convertModelToString(model);
                ((EmployeeManageActivity) mActivity).changeFragment(EmployeeManageFragmentEnum.EMPLOYEE_MANAGE_SENDPROGRESS, modelSt);
            }
        } else {
            if (checkGpsOn()) {
                if (mLastKnownLocation != null) {
                    EmployeeAtendanceModel model = new EmployeeAtendanceModel(
                            formattedDate,
                            action,
                            type,
                            "",
                            0L,
                            "",
                            "location",
                            String.valueOf(mLastKnownLocation.getLatitude()),
                            String.valueOf(mLastKnownLocation.getLongitude()));
                    if (thread != null && !thread.isInterrupted()) {
                        thread.interrupt();
                    }
                    String modelSt = "location" + "#" + (new GsonHelper<EmployeeAtendanceModel>()).convertModelToString(model);
                    ((EmployeeManageActivity) mActivity).changeFragment(EmployeeManageFragmentEnum.EMPLOYEE_MANAGE_SENDPROGRESS, modelSt);
                } else {
                    if (checkThePermission()) {
                        Toast.makeText(appContext, appContext.getResources().getString(R.string.turnon_gps_msg), Toast.LENGTH_SHORT).show();
                    }
                }
            }else{
                checkGPS();
            }
        }
    }

    @SuppressLint("MissingPermission")
    private void setSwitchToGPS() {
        if (!mView.isAdded())
            mView.show(getActivity().getSupportFragmentManager(), "");
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);

        mapFragment.getMapAsync(googleMap -> {
            googleMap.getUiSettings().setCompassEnabled(true);
            googleMap.getUiSettings().setMyLocationButtonEnabled(true);

            googleMap.setMyLocationEnabled(true);

            googleMap.setOnMyLocationChangeListener(location -> {
                if (mLastKnownLocation != null) {
                    if (mLastKnownLocation != location) {
                        mLastKnownLocation = location;
                    }
                } else {
                    mLastKnownLocation = location;
                }
                double latitude = mLastKnownLocation.getLatitude();
                double longitude = mLastKnownLocation.getLongitude();
                LatLng myLoc = new LatLng(latitude, longitude);
                googleMap.clear();
                googleMap.addMarker(new MarkerOptions().position(myLoc).title("My Location"));
                googleMap.moveCamera(CameraUpdateFactory.newLatLng(myLoc));
                googleMap.moveCamera(CameraUpdateFactory.zoomTo(16));
                mView.dismiss();

            });

        });
        rootView.findViewById(R.id.map_container).setVisibility(View.VISIBLE);
        rootView.findViewById(R.id.small_info_layout).setVisibility(View.VISIBLE);
        rootView.findViewById(R.id.sate_layout).setVisibility(View.GONE);
        rootView.findViewById(R.id.info_layout).setVisibility(View.GONE);
        selectetdType = GPS_ATTENDANCE;
        slidetxtExit.setText(getString(R.string.exit_title));
        slidenteretxt.setText(getString(R.string.enter_title));
    }


    private void checkGPS() {
        final LocationManager manager = (LocationManager) appContext.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
        if (AppHelper.canToggleGPS(appContext)) {
            AppHelper.turnGPSOn(mActivity);
            setSwitchToGPS();
            Toast.makeText(appContext, appContext.getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
        } else {
            if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                buildAlertMessageNoGps();
            } else {
                setSwitchToGPS();
            }

        }
    }

    private void buildAlertMessageNoGps() {
        alertdialog = new Dialog(getActivity());
        alertdialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        alertdialog.setContentView(R.layout.exit_dialog);
        alertdialog.setCancelable(false);

        TextView messageTxt = alertdialog.findViewById(R.id.message_txt);
        messageTxt.setText(appContext.getResources().getString(R.string.turnon_gps_msg));

        AppCompatButton okBtn = alertdialog.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(v -> {
            Toast.makeText(appContext, getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
            startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), REQUEST_ENABLE_GPS);
            switchBack();
            alertdialog.dismiss();
        });

        AppCompatButton cancelBtn = alertdialog.findViewById(R.id.cancel_btn);
        cancelBtn.setOnClickListener(v -> {
            Toast.makeText(appContext, getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
            switchBack();
            alertdialog.dismiss();

        });


        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(alertdialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        alertdialog.show();
        alertdialog.getWindow().setAttributes(lp);

    }

    private void switchBack() {
        if (DingApplication.getInstance().nodeHasAttendance() && DingApplication.getInstance().nodeHasMarker()) {
            rootView.findViewById(R.id.map_container).setVisibility(View.GONE);
            rootView.findViewById(R.id.small_info_layout).setVisibility(View.GONE);
            rootView.findViewById(R.id.sate_layout).setVisibility(View.VISIBLE);
            rootView.findViewById(R.id.info_layout).setVisibility(View.VISIBLE);
            selectetdType = DING_ATTENDANCE;
            switchMultiButton.setSelectedTab(0);
        } else {
            if (checkThePermission()) {
                checkGPS();
            }
        }
    }

    private boolean checkThePermission() {
        if (SDK_INT >= 23) {
            List<String> permissions = new ArrayList<>();
            if (ActivityCompat.checkSelfPermission(mActivity, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION);
            }
            if (ActivityCompat.checkSelfPermission(mActivity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
            }
            if (permissions.size() > 0) {
                showLocationDialog(permissions,"برای استفاده از این قسمت نیاز به دسترسی به اطلاعات GPS میباشد.");
                return false;
            } else {
                return true;
            }
        }
        return true;
    }

    private boolean checkBluetoothPermision() {
        if (SDK_INT > 31) {
            List<String> permissions = new ArrayList<>();
            if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.BLUETOOTH_CONNECT);
            }
            if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.BLUETOOTH_SCAN);
            }

            if (permissions.size() > 0) {
                showLocationDialog(permissions, "برای دسترسی به این بخش باید اجازه دسترسی به بلوتوث دستگاه خود را بدهید. ");
                return false;
            } else {
                return true;
            }
        }else{
            return true;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case REQUEST_MULTIPLE_PERMISSION_LOCATION: {
                if (grantResults.length > 2 && grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                    checkGPS();
                } else {
                    Toast.makeText(appContext, getString(R.string.set_permission_msg), Toast.LENGTH_SHORT).show();
                    switchBack();
                    Intent intent = new Intent();
                    intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", appContext.getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                }
            }
        }
    }

    private void showTypeDialog() {
        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.attendance_type_dialog);

        RadioGroup group = (RadioGroup) dialog.findViewById(R.id.radio_group);

        if (type.equals("normal")) {
            group.check(R.id.option_normal);
        } else if (type.equals("leave")) {
            group.check(R.id.option_leave);
        } else if (type.equals("mission")) {
            group.check(R.id.option_mission);
        }
        group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, @IdRes int checkedId) {
                switch (checkedId) {
                    case R.id.option_normal:
                        radioButtonSelect = "normal";
                        break;
                    case R.id.option_leave:
                        radioButtonSelect = "leave";
                        break;
                    case R.id.option_mission:
                        radioButtonSelect = "mission";
                        break;
                }
            }
        });


        AppCompatButton cancelBtn = (AppCompatButton) dialog.findViewById(R.id.cancel_btn);
        AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (radioButtonSelect.equals("normal")) {
                    slidenteretxt.setText(getActivity().getResources().getString(R.string.enter_title));
                    slidetxtExit.setText(getActivity().getResources().getString(R.string.exit_title));
                    slidenteretxt.refreshDrawableState();
                    slidetxtExit.refreshDrawableState();
                    type = "normal";
                } else if (radioButtonSelect.equals("leave")) {
                    slidenteretxt.setText(getActivity().getResources().getString(R.string.enter_title) + " " +
                            getActivity().getResources().getString(R.string.attendance_with_leave));
                    slidetxtExit.setText(getActivity().getResources().getString(R.string.exit_title) + " " +
                            getActivity().getResources().getString(R.string.attendance_with_leave));
                    slidenteretxt.refreshDrawableState();
                    slidetxtExit.refreshDrawableState();
                    type = "leave";
                } else if (radioButtonSelect.equals("mission")) {
                    slidenteretxt.setText(getActivity().getResources().getString(R.string.enter_title) + " " +
                            getActivity().getResources().getString(R.string.attendance_with_mission));
                    slidetxtExit.setText(getActivity().getResources().getString(R.string.exit_title) + " " +
                            getActivity().getResources().getString(R.string.attendance_with_mission));
                    slidenteretxt.refreshDrawableState();
                    slidetxtExit.refreshDrawableState();
                    type = "mission";

                }
                slidenteretxt.refreshDrawableState();
                slidetxtExit.refreshDrawableState();
                shimmer1.cancel();
                shimmer2.cancel();

                shimmer1 = new Shimmer();
                shimmer1.start(slidenteretxt);

                shimmer2 = new Shimmer();
                shimmer2.setDirection(Shimmer.ANIMATION_DIRECTION_RTL);
                shimmer2.start(slidetxtExit);

                shimmer1.cancel();
                shimmer2.cancel();

                shimmer1 = new Shimmer();
                shimmer1.start(slidenteretxt);

                shimmer2 = new Shimmer();
                shimmer2.setDirection(Shimmer.ANIMATION_DIRECTION_RTL);
                shimmer2.start(slidetxtExit);

                dialog.dismiss();

            }
        });
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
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

    private void showGuid() {
        try {
            DrawerLayout drawer = (DrawerLayout) getActivity().findViewById(R.id.drawer_layout);

            if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT) && !drawer.isDrawerOpen(Gravity.RIGHT)) {

                fancyShowCaseView1 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(infoLayout)
                        .focusShape(FocusShape.ROUNDED_RECTANGLE)
                        .roundRectRadius(50)
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.info_attendance_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        fancyShowCaseView1.removeView();
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                    }
                                });
                                ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                            }
                        })
                        .closeOnTouch(false)
                        .build();

                fancyShowCaseView2 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(slider)
                        .focusShape(FocusShape.ROUNDED_RECTANGLE)
                        .roundRectRadius(50)
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.enter_attendance_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                                params.setMargins(5, 100, 0, 0);
                                ((TextView) view.findViewById(R.id.guid_desc)).setLayoutParams(params);
                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        fancyShowCaseView2.removeView();
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                    }
                                });
                                ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                            }
                        })
                        .closeOnTouch(false)
                        .build();
                fancyShowCaseView3 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(sliderExit)
                        .focusShape(FocusShape.ROUNDED_RECTANGLE)
                        .roundRectRadius(50)
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.exit_attendance_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                                params.setMargins(5, 100, 0, 0);
                                ((TextView) view.findViewById(R.id.guid_desc)).setLayoutParams(params);
                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        fancyShowCaseView3.removeView();
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                    }
                                });
                                ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                            }
                        })
                        .closeOnTouch(false)
                        .build();
                fancyShowCaseView4 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(moreBtn)
                        .focusShape(FocusShape.ROUNDED_RECTANGLE)
                        .roundRectRadius(50)
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.type_attendance_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());


                                view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        fancyShowCaseView4.removeView();
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                    }
                                });
                                ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                            }
                        })
                        .closeOnTouch(false)
                        .build();

                if (fancyShowCaseView1 != null) {
                    fancyShowCaseView1.show();
                }


                fancyShowCaseView1.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()) {
                            fancyShowCaseView1.removeView();
                        }
                        if (fancyShowCaseView2 != null) {
                            fancyShowCaseView2.show();
                        }

                    }
                });
                fancyShowCaseView2.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView2 != null && fancyShowCaseView2.isShown()) {
                            fancyShowCaseView2.removeView();
                        }
                        if (fancyShowCaseView3 != null) {
                            fancyShowCaseView3.show();
                        }
                    }
                });
                fancyShowCaseView3.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
                            fancyShowCaseView3.removeView();
                        }


                        if (moreBtn.isShown()) {
                            if (fancyShowCaseView4 != null) {
                                fancyShowCaseView4.show();
                            }
                        } else
                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                    }
                });
                fancyShowCaseView4.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView4 != null && fancyShowCaseView4.isShown()) {
                            fancyShowCaseView4.removeView();
                        }

                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                    }
                });
            }
        } catch (Exception ex) {

        }

    }

    private void startTimerThread() {
        if (thread != null && thread.isAlive()) {
            thread.interrupt();
        }
        thread = new Thread() {

            @Override
            public void run() {
                try {
                    while (!isInterrupted()) {
                        Thread.sleep(60000);
                        mActivity.runOnUiThread(() -> {
                            if (orgCal != null) {
                                orgCal.add(Calendar.SECOND, 60);
                                String h = String.valueOf(orgCal.get(Calendar.HOUR_OF_DAY));
                                if (h.length() == 1) {
                                    h = "0" + h;
                                }

                                String m = String.valueOf(orgCal.get(Calendar.MINUTE));
                                if (m.length() == 1) {
                                    m = "0" + m;
                                }
                                timeTxt.setText(h + ":" + m);
                            }
                        });
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };
        thread.start();
    }

    private void getInfo() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();


            
            //send notif
            

            // Configure the notification channel.
//            notificationChannel.setDescription("Ding Reminder");
//            notificationChannel.enableLights(true);
//            notificationChannel.setLightColor(Color.RED);
//            notificationChannel.setVibrationPattern(new long[]{0, 1000, 500, 1000});
//            notificationChannel.enableVibration(true);
//            notificationChannel.setSound(alarmSound,audioAttributes);
//
//            assert notificationManager != null;
//            notificationManager.createNotificationChannel(notificationChannel);
//
            //end send notif

            EmployeeControler.getAttendanceInfo(token, nodeid, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    showGuid();
                    getInfoState = false;
                    try {
                        if (!error) {
                            showInfo(message);
                            refreshIcon.setVisibility(View.GONE);
                        } else {
                            moreBtn.setVisibility(View.GONE);
                            refreshIcon.setVisibility(View.VISIBLE);
                            wheterImg.setImageBitmap(null);
                            if (message.contains("toserror")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mainIntent.putExtra("toserror", "true");
                                startActivity(mainIntent);
                            } else if (message.contains("logout")) {
                                AppHelper.clearData();
                                Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                intent.putExtra("EXIT", true);
                                startActivity(intent);
                            } else if (message.contains("resetnodes")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(mainIntent);
                            } else {
                                timeTxt.setText(getActivity().getResources().getString(R.string.check_net_msg));
                                timeTxt.setTextSize(10);
                                dateTxt.setVisibility(View.GONE);
                                tempTxt.setVisibility(View.GONE);
                                cityTxt.setVisibility(View.GONE);
                            }

                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }

    private void showInfo(String message) {
        if (isAdded()) {
            infoModel = (new GsonHelper<AttendanceLiveModel>()).ConvertStringToModel(message, AttendanceLiveModel.class);
            orgCal = Calendar.getInstance(Locale.US);
            orgCal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(infoModel.getTime().split(":")[0]));
            orgCal.set(Calendar.MINUTE, Integer.parseInt(infoModel.getTime().split(":")[1]));
            orgCal.set(Calendar.SECOND, Integer.parseInt(infoModel.getTime().split(":")[2]));
            //TODO
            timeTxt.setText(infoModel.getTime().split(":")[0] + ":" + infoModel.getTime().split(":")[1]);
            ((TextView) rootView.findViewById(R.id.curent_time_txt2)).setText(infoModel.getTime().split(":")[0] + ":" + infoModel.getTime().split(":")[1]);

            String[] dates = infoModel.getDate().split("-");
            Calendar cal = Calendar.getInstance(Locale.US);
            cal.set(Calendar.YEAR, Integer.parseInt(dates[0]));
            cal.set(Calendar.MONTH, Integer.parseInt(dates[1]) - 1);
            cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(dates[2]));
            cal.set(Calendar.HOUR_OF_DAY, 7);
            cal.set(Calendar.MINUTE, 30);
            cal.set(Calendar.SECOND, 30);
            long milis = cal.getTimeInMillis();
            try {
                PersianCalendar persianCalendar = new PersianCalendar(milis);
                String dateString = "";
                dateString = persianCalendar.getPersianWeekDayName() + ",";
                dateString = dateString + String.valueOf(persianCalendar.getPersianDay()) + " ";
                dateString = dateString + persianCalendar.getPersianMonthName();
                dateTxt.setText(dateString);
                ((TextView) rootView.findViewById(R.id.current_date_txt2)).setText(dateString);
                tempTxt.setText(infoModel.getTemperature() + "°C");
                ((TextView) rootView.findViewById(R.id.current_temp_txt2)).setText(infoModel.getTemperature() + "°C");
                cityTxt.setText(infoModel.getCity());
                ((TextView) rootView.findViewById(R.id.current_city_txt2)).setText(infoModel.getCity());

                if (infoModel.getWeather() != null) {
                    if (infoModel.getWeather().equalsIgnoreCase(Constants.SUNNY_WEATHER)) {
                        wheterImg.setImageResource(Constants.SUNNY_ICON);
                        smallWhetherImg.setImageResource(Constants.SUNNY_ICON);
                    } else if (infoModel.getWeather().equalsIgnoreCase(Constants.RAINY_WEATHER)) {
                        wheterImg.setImageResource(Constants.RAINY_ICON);
                        smallWhetherImg.setImageResource(Constants.RAINY_ICON);
                    } else if (infoModel.getWeather().equalsIgnoreCase(Constants.SCATTERED_RAINY_WEATHER)) {
                        wheterImg.setImageResource(Constants.SCATTERED_RAINY_ICON);
                        smallWhetherImg.setImageResource(Constants.SCATTERED_RAINY_ICON);
                    } else if (infoModel.getWeather().equalsIgnoreCase(Constants.CLOUDY_WEATHER) ||
                            infoModel.getWeather().equalsIgnoreCase(Constants.MOSTLY_CLOUDY_WEATHER) ||
                            infoModel.getWeather().equalsIgnoreCase(Constants.PARTLY_CLOUDY_WEATHER)) {
                        wheterImg.setImageResource(Constants.CLOUDY_ICON);
                        smallWhetherImg.setImageResource(Constants.CLOUDY_ICON);
                    } else if (infoModel.getWeather().equalsIgnoreCase(Constants.WINDY_WEATHER)) {
                        wheterImg.setImageResource(Constants.WINDY_ICON);
                        smallWhetherImg.setImageResource(Constants.WINDY_ICON);
                    } else if (infoModel.getWeather().equalsIgnoreCase(Constants.SNOWY_WEATHER)) {
                        wheterImg.setImageResource(Constants.SNOWY_ICON);
                        smallWhetherImg.setImageResource(Constants.SNOWY_ICON);
                    } else if (infoModel.getWeather().equalsIgnoreCase(Constants.STORMY_WEATHER)) {
                        wheterImg.setImageResource(Constants.STORMY_ICON);
                        smallWhetherImg.setImageResource(Constants.STORMY_ICON);
                    } else if (infoModel.getWeather().equalsIgnoreCase(Constants.FOGGY_WEATHER)) {
                        wheterImg.setImageResource(Constants.FOGGY_ICON);
                        smallWhetherImg.setImageResource(Constants.FOGGY_ICON);
                    } else if (infoModel.getWeather().equalsIgnoreCase(Constants.CLELAR_WEATHER)) {
                        wheterImg.setImageResource(Constants.CLELAR_ICON);
                        smallWhetherImg.setImageResource(Constants.CLELAR_ICON);
                    }
                }

                String lastAc = "";
                if (infoModel.getLast_action() != null) {
                    if (infoModel.getLast_action().equals("out")) {
                        lastAc = DingApplication.getInstance().getContext().getResources().getString(R.string.exit_title_btn);
                        lastAction = "out";
                    } else {
                        lastAc = DingApplication.getInstance().getContext().getResources().getString(R.string.enter_title_btn);
                        lastAction = "in";
                    }
                    if (infoModel.getLast_action_type().equals("mission")) {

                        lastAc = lastAc + " " + DingApplication.getInstance().getContext().getResources().getString(R.string.mission_attendance_title);
                    } else if (infoModel.getLast_action_type().equals("leave")) {
                        lastAc = lastAc + " " + DingApplication.getInstance().getContext().getResources().getString(R.string.leave_attendance_title);
                    }
                    lastAc = lastAc + " " + " " + getActivity().getResources().getString(R.string.attendancemain_last_action_label) + " " + infoModel.getLast_action_time();
                    lastActionTxt.setText(lastAc);
                } else {
                    lastActionTxt.setText("");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }

            timeTxt.setTextSize(40);
            dateTxt.setVisibility(View.VISIBLE);
            tempTxt.setVisibility(View.VISIBLE);
            cityTxt.setVisibility(View.VISIBLE);
            startTimerThread();
            if (infoModel.isHas_shift()) {
                if (!AppHelper.isModeSimple()) {
                    moreBtn.setVisibility(View.VISIBLE);
                } else {
                    moreBtn.setVisibility(View.GONE);
                }
            } else {
                moreBtn.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        mLastKnownLocation = null;
        switchMultiButton.clearSelection();
        switchMultiButton.setSelectedTab(0);
        try {
            if (t != null && t.isAlive()) {
                t.interrupt();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()) {
            fancyShowCaseView1.removeView();
        }
        if (fancyShowCaseView2 != null && fancyShowCaseView2.isShown()) {
            fancyShowCaseView2.removeView();
        }
        if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
            fancyShowCaseView3.removeView();
        }
        if (fancyShowCaseView4 != null && fancyShowCaseView4.isShown()) {
            fancyShowCaseView4.removeView();
        }
        try {
            if (thread != null && thread.isAlive()) {
                thread.interrupt();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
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

        moreBtn = (AppCompatButton) getActivity().findViewById(R.id.more_option_btn);
        moreBtn.setVisibility(View.GONE);
        if (!getInfoState) {
            getInfoState = true;
            getInfo();
        }

        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    if (getActivity() == null) {
                        if (DingApplication.getInstance().isManager()) {
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ManagerActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        } else {
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), EmployeeManageActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        }
                    } else {
                        getActivity().onBackPressed();
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void getUserInfo() {
        if (isAdded()) {
            final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
            String lastUpdate = localData.getStringValue(PrefKeyName.LAST_UPDATE_USERINFO.toString());

            RegisterControler.getUserInfo(new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    if (!error) {
                        localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                        AppHelper.saveRemonderModel();
                    } else {
                        if (message.contains("toserror")) {
                            Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror", "true");
                            startActivity(mainIntent);
                        } else if (message.contains("logout")) {
                            AppHelper.clearData();
                            Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            intent.putExtra("EXIT", true);
                            startActivity(intent);
                        } else if (message.contains("resetnodes")) {
                            Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(mainIntent);
                        } else {
                            Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
        }
    }

    private void showActionMessageDialog(boolean hasLast, final String currentAction) {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.exit_dialog);

            AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
            okBtn.setText(getActivity().getResources().getString(R.string.yes_add_shift_dialog_message));
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sendToNext(currentAction);
                    dialog.dismiss();
                }
            });
            AppCompatButton cancelBtn = (AppCompatButton) dialog.findViewById(R.id.cancel_btn);
            cancelBtn.setText(getActivity().getResources().getString(R.string.no_add_shift_dialog_message));
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    return;

                }
            });

            TextView messageTxt = (TextView) dialog.findViewById(R.id.message_txt);
            if (hasLast) {
                String stringAction = "";
                if (lastAction.equalsIgnoreCase("in")) {
                    stringAction = DingApplication.getInstance().getContext().getResources().getString(R.string.enter_title_btn);
                } else {
                    stringAction = DingApplication.getInstance().getContext().getResources().getString(R.string.exit_title_btn);
                }
                messageTxt.setText(String.format(getActivity().getResources().getString(R.string.last_action_message), stringAction, stringAction));
            } else {
                messageTxt.setText(getActivity().getResources().getString(R.string.last_action_empty_message));
            }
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

    private void showLocationDialog(List<String> permissions,String message) {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.exit_dialog);
            TextView messageDialog = dialog.findViewById(R.id.message_txt);
            messageDialog.setText(message);
            AppCompatButton okBtn = dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(v -> {
                ActivityCompat.requestPermissions(mActivity, permissions.toArray(new String[permissions.size()]), REQUEST_MULTIPLE_PERMISSION_LOCATION);
                dialog.dismiss();
            });
            AppCompatButton cancelBtn = dialog.findViewById(R.id.cancel_btn);
            cancelBtn.setOnClickListener(v -> {
                dialog.dismiss();
                return;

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

    private boolean checkGpsOn(){
        final LocationManager manager = (LocationManager) getContext().getSystemService( Context.LOCATION_SERVICE );

        return manager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }
}
