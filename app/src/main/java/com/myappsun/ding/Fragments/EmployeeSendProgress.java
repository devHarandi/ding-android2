package com.myappsun.ding.Fragments;

import static android.os.Build.VERSION.SDK_INT;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.location.LocationManager;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.github.florent37.camerafragment.CameraFragment;
import com.github.florent37.camerafragment.CameraFragmentApi;
import com.github.florent37.camerafragment.configuration.Configuration;
import com.github.florent37.camerafragment.listeners.CameraFragmentResultListener;
import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Controlers.EmployeeControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.camera.NewCameraFragment;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Model.AuthInfoModel;
import com.myappsun.ding.Model.EmployeeAtendanceModel;
import com.myappsun.ding.Model.MachineModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Services.AttendanceResult;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.DeviceChecker;
import com.myappsun.ding.Utils.DeviceCheckerNewListener;
import com.myappsun.ding.Utils.DevieCheckerNew;
import com.myappsun.ding.Utils.DingChecker;
import com.myappsun.ding.Utils.GetInternetStatus;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.ImageBase64;
import com.myappsun.ding.Utils.InternetChecker;
import com.myappsun.ding.Utils.SaveLocalData;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Created by APPSUN101 on 2017-02-26.
 */

public class EmployeeSendProgress extends Fragment implements GetInternetStatus, DeviceCheckerNewListener {

    private String modelString;
    private EmployeeAtendanceModel model;
    private ProgressBar netProgress, insertProgress, connectProgress;
    private ImageView netCkeck, insertCkeck, connectCkeck;
    private ImageView netError, insertError, connectError;
    private String actionType;
    private String serverDateTime = "";
    private final static int SUCCESS_RESULT = 0, NET_ERROR_RESULT = 1, SERVER_ERROR_RESULT = 2,
            MULTIPLE_REQUEST = 3, DING_ERROR_REQUEST = 4, OTHER_ERROR_REQUEST = 5;
    ;
    private String dingErrorMessage = "";
    private int counter = 0;

    private static final int DING_TYPE = 0, MARKER_TYPE = 1;
    int currntType = DING_TYPE;
    private String baseUrl = DingApplication.getInstance().getBaseUrl(0);
    private int baseUrlCount = DingApplication.getInstance().getBaseUrlLength();
    private int currentCount = 0;
    private boolean finalState = false;
    private InternetChecker checker;
    private DingChecker dingChecker;
    DeviceChecker devieChecker;
    DevieCheckerNew newDeviceChecker;
    final static int REQUEST_ENABLE_BT = 378, REQUEST_ENABLE_GPS = 339;
    private static final int REQUEST_MULTIPLE_PERMISSION_CAMERA = 381, REQUEST_MULTIPLE_PERMISSION_LOCATION = 383;
    private int retryCount = 0;
    CatLoadingView mView;
    String randomeCode = "";
    private boolean hasBLE = false;
    private boolean isFinish = false;
    Dialog messageDialog, gpsdialog, imgdialog;

    private boolean checkNew = false;
    private int checkCount = 0;
    MachineModel findMachie;
    Context appContext;
    View rootView;
    byte[] imageByte;
    String imageByteString;

    public static final EmployeeSendProgress newInstance(String params) {

        Bundle args = new Bundle();
        String[] paramsList = params.split("#");
        args.putString("type", paramsList[0]);
        args.putString("data", paramsList[1]);
        EmployeeSendProgress f = new EmployeeSendProgress();
        f.setArguments(args);
        return f;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.employe_send_progress, container, false);
        Log.d("ContextStatus", "EmployeeSendProgress");
        rootView = v;
        randomeCode = createRandom();
        appContext = DingApplication.getInstance().getContext();
        String attendanceType = getArguments().getString("type");
        String attendanceDatae = getArguments().getString("data");
        model = (new GsonHelper<EmployeeAtendanceModel>()).ConvertStringToModel(attendanceDatae, EmployeeAtendanceModel.class);
        freeMemory();
        if (attendanceType.equals("beacon")) {
            model.setMachine_type("beacon");
            currntType = DING_TYPE;
            v.findViewById(R.id.ding_connect_layout).setVisibility(View.VISIBLE);
            v.findViewById(R.id.guideline1).setVisibility(View.VISIBLE);
           /* dataBinding.dingConnectLayout.setVisibility(View.VISIBLE);
            dataBinding.guideline1.setVisibility(View.VISIBLE);*/
            actionType = model.getAction();
            if (DingApplication.getInstance().nodeHasSelfie()) {
                v.findViewById(R.id.camera_view).setVisibility(View.VISIBLE);
                v.findViewById(R.id.takeimage_layout).setVisibility(View.VISIBLE);
                v.findViewById(R.id.take_picture_btn).setVisibility(View.VISIBLE);
                checkSelfie();
            } else {
                v.findViewById(R.id.camera_view).setVisibility(View.GONE);
                v.findViewById(R.id.takeimage_layout).setVisibility(View.GONE);
                v.findViewById(R.id.take_picture_btn).setVisibility(View.GONE);
                if (chekLocationPersmission() && checkBluetoothPermision())
                    checkMachine();
            }
            //checkMachine();

        } else {
            currntType = MARKER_TYPE;
            model.setMachine_type("location");
            v.findViewById(R.id.ding_connect_layout).setVisibility(View.GONE);
            v.findViewById(R.id.guideline1).setVisibility(View.GONE);
            actionType = model.getAction();
            if (DingApplication.getInstance().nodeHasSelfie()) {
                v.findViewById(R.id.camera_view).setVisibility(View.VISIBLE);
                v.findViewById(R.id.takeimage_layout).setVisibility(View.VISIBLE);
                v.findViewById(R.id.take_picture_btn).setVisibility(View.VISIBLE);
                checkSelfie();
            } else {
                v.findViewById(R.id.camera_view).setVisibility(View.GONE);
                v.findViewById(R.id.takeimage_layout).setVisibility(View.GONE);
                v.findViewById(R.id.take_picture_btn).setVisibility(View.GONE);
                checkNet();
            }

        }
        connectProgress = (ProgressBar) v.findViewById(R.id.ding_check_progress);
        connectCkeck = (ImageView) v.findViewById(R.id.check_image_connect);
        connectError = (ImageView) v.findViewById(R.id.error_image_connect);
        netProgress = (ProgressBar) v.findViewById(R.id.net_check_progress);
        netCkeck = (ImageView) v.findViewById(R.id.check_image_net);
        netError = (ImageView) v.findViewById(R.id.error_image_net);

        insertProgress = (ProgressBar) v.findViewById(R.id.success_check_progress);
        insertCkeck = (ImageView) v.findViewById(R.id.check_image_insert);
        insertError = (ImageView) v.findViewById(R.id.error_image_insert);

        String actionName = getActivity().getResources().getString(R.string.exit_title);
        if (model.getAction().equalsIgnoreCase("in")) {
            actionName = getActivity().getResources().getString(R.string.enter_title);
        }
        String typeName = "";
        if (actionType.equalsIgnoreCase("leave")) {
            typeName = getActivity().getResources().getString(R.string.leave_attendance_title2);
        } else if (actionType.equalsIgnoreCase("mission")) {
            typeName = getActivity().getResources().getString(R.string.mission_attendance_title);
        }
        actionType = actionName + " " + typeName;
        TextView titlePage = (TextView) v.findViewById(R.id.title_two);
        titlePage.setText(getActivity().getResources().getString(R.string.register_button) + " " + actionType);
        /*String actionName = getActivity().getResources().getString(R.string.exit_title);
        if (action.equalsIgnoreCase("in")) {
            actionName = getActivity().getResources().getString(R.string.enter_title);
        }
        String typeName = "";
        if (type.equalsIgnoreCase("leave")) {
            typeName = getActivity().getResources().getString(R.string.leave_attendance_title2);
        } else if (type.equalsIgnoreCase("mission")) {
            typeName = getActivity().getResources().getString(R.string.mission_attendance_title);
        }
        actionType = actionName + " " + typeName;
        mView = new CatLoadingView();
        TextView titlePage = (TextView) v.findViewById(R.id.title_two);
        titlePage.setText(getActivity().getResources().getString(R.string.register_button) + " " + actionType);
        freeMemory();*/
        /*SaveLocalData data = new SaveLocalData(DingApplication.getInstance().getContext());
        data.setIntegerValue(PrefKeyName.WIFI_ERROR_COUNTER.toString(), counter);
        data.setBooleanValue(PrefKeyName.WIFI_CHECK.toString(), true);*/

        /*PackageManager pm = getActivity().getApplicationContext().getPackageManager();
        hasBLE = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE);

        if (Build.VERSION.SDK_INT < 18 || !hasBLE) {
            checkNew = true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
                dingChecker = new DingChecker(getActivity());
                dingChecker.deligate = this;
                dingChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            } else {
                dingChecker = new DingChecker(getActivity());
                dingChecker.deligate = this;
                dingChecker.execute();
            }
        } else {

            BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (!mBluetoothAdapter.isEnabled()) {
                Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            } else {
                if (Build.VERSION.SDK_INT > 22) {
                    final LocationManager manager = (LocationManager) getActivity().getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
                    if (canToggleGPS()) {
                        turnGPSOn();
                    } else {
                        if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                            buildAlertMessageNoGps();
                        } else {
                            checkNew = true;
                            newDeviceChecker = new DevieCheckerNew(getActivity(),getActivity());
                            newDeviceChecker.deligate = this;
                            newDeviceChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                        }

                    }
                } else {
                    if (Build.VERSION.SDK_INT < 21) {
                        checkNew = false;
                        DeviceChecker deviceChecker = new DeviceChecker(getActivity());
                        deviceChecker.deligate = this;
                        deviceChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                    } else {
                        checkNew = true;
                        newDeviceChecker = new DevieCheckerNew(getActivity(),getActivity());
                        newDeviceChecker.deligate = this;
                        newDeviceChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                    }
                }


            }

        }*/


        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.attendance_insert_page_title2) + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());
        AppHelper.changeFont(v);

        return v;
    }

    private void checkSelfie() {
        if (SDK_INT >= 23) {
            if (checkCameraPermission()) {
                if (SDK_INT >= 28) {
                    getSelfie2();
                } else {
                    getSelfie();
                }
            } else {
                getSelfie();
            }
        }
    }

    //@RequiresApi(api = Build.VERSION_CODES.N)
    private void getSelfie2() {
        rootView.findViewById(R.id.take_picture_btn).setVisibility(View.GONE);
        File path = requireContext().getCacheDir();

        final String imagePath = path.getPath();

        NewCameraFragment newCameraFragment = NewCameraFragment.newInstance(imagePath);
        newCameraFragment.setListener((bytes, hasError, filePath) -> {
            if (!hasError) {
                imageByte = bytes;
                try {
                    ExifInterface exif = new ExifInterface(filePath);
                    int rotation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);

                    showImageDialog(filePath, rotation);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                Toast.makeText(appContext, filePath, Toast.LENGTH_SHORT).show();
            }
        });
        getChildFragmentManager().beginTransaction()
                .replace(R.id.camera_view, newCameraFragment, "CAMERA_FRAGMENT")
                .setCustomAnimations(R.anim.enter, R.anim.exit)
                .commitAllowingStateLoss();


    }

    private NewCameraFragment getNewCameraFragment() {
        return (NewCameraFragment) getChildFragmentManager().findFragmentByTag("CAMERA_FRAGMENT");
    }

    private void getSelfie() {

        File path = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/DingPlusImg");
        if (!path.exists()) {
            path.mkdirs();
        }
        final String imagePath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/DingPlusImg";
        @SuppressLint("MissingPermission")
        CameraFragment cameraFragment = CameraFragment.newInstance(new Configuration.Builder()
                .setCamera(Configuration.CAMERA_FACE_FRONT)
                .setMediaQuality(Configuration.MEDIA_QUALITY_MEDIUM)
                .setMediaAction(Configuration.MEDIA_ACTION_PHOTO)
                .setMinimumVideoDuration(2000)
                .build());

        getChildFragmentManager().beginTransaction()
                .replace(R.id.camera_view, cameraFragment, "CAMERA_FRAGMENT")
                .commitAllowingStateLoss();
        rootView.findViewById(R.id.take_picture_btn).setOnClickListener(view -> {
            CameraFragmentApi camera = getCameraFragment();
            if (camera != null) {
                camera.takePhotoOrCaptureVideo(new CameraFragmentResultListener() {

                    @Override
                    public void onVideoRecorded(String filePath) {

                    }

                    @Override
                    public void onPhotoTaken(byte[] bytes, String filePath) {
                        //called when the photo is taken and saved
                        imageByte = bytes;
                        try {
                            ExifInterface exif = new ExifInterface(filePath);
                            int rotation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);

                            showImageDialog(filePath, rotation);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }

                        rootView.findViewById(R.id.take_picture_btn).setVisibility(View.GONE);
                    }
                }, imagePath, "dingimg");
            }
        });
    }


    private boolean chekLocationPersmission() {
        List<String> permissions = new ArrayList<>();
        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }

        if (permissions.size() > 0) {
            showLocationDialog(permissions, "برای استفاده از این قسمت نیاز به  اطلاعات GPS و روشن بودن بلوتوث میباشد. ");
            return false;
        } else {
            return true;
        }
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
    private boolean checkCameraPermission() {

        List<String> permissions = new ArrayList<>();
        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.CAMERA);
            Toast.makeText(appContext, appContext.getString(R.string.camera_persmission_message), Toast.LENGTH_SHORT).show();
        }
        if (SDK_INT < 33) {
            if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                Toast.makeText(appContext, appContext.getString(R.string.storage_persmission_message), Toast.LENGTH_SHORT).show();
            }
            if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
                Toast.makeText(appContext, appContext.getString(R.string.storage_persmission_message), Toast.LENGTH_SHORT).show();
            }
        }
        if (SDK_INT > 32) {
            if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_MEDIA_IMAGES);
                Toast.makeText(appContext, "برای دسترسی به این بخش باید اجازه خواندن اطلاعات تصویر از روی حافظه دستگاه را بدهید.", Toast.LENGTH_SHORT).show();
            }
        }
        if (permissions.size() > 0) {
            showCameraDialog(permissions, "برای استفاده از این قسمت نیاز به دسترسی به دوربین و حافظه داخلی دستگاه (برای ذخیره و خواندن تصاویر برنامه) میباشد. ");
            return false;
        } else {
            return true;
        }
    }



    private CameraFragmentApi getCameraFragment() {
        return (CameraFragmentApi) getChildFragmentManager().findFragmentByTag("CAMERA_FRAGMENT");
    }

    private void removeFragment() {
        try {
            CameraFragmentApi frag = (CameraFragmentApi) getChildFragmentManager().findFragmentByTag("CAMERA_FRAGMENT");
            if (frag != null) {
                getChildFragmentManager().beginTransaction().remove(getChildFragmentManager().findFragmentByTag("CAMERA_FRAGMENT"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void checkMachine() {
        PackageManager pm = appContext.getApplicationContext().getPackageManager();
        hasBLE = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE);

        if (SDK_INT < 18 || !hasBLE) {
            runDingChecker();
        } else {
            BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (!mBluetoothAdapter.isEnabled()) {
                if (SDK_INT > 30){
                    showBluetoothDialog();
                }else{
                    Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                    startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
                }

            } else {
                if (SDK_INT > 22) {
                    final LocationManager manager = (LocationManager) appContext.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
                    if (canToggleGPS()) {
                        turnGPSOn();
                    } else {
                        if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                            buildAlertMessageNoGps();
                        } else {
                            runDeviceCheckerNew();
                        }
                    }
                } else {
                    if (SDK_INT < 21) {
                        runDeviceChecker();
                    } else {
                        runDeviceCheckerNew();
                    }
                }
            }
        }
    }

    private void runDingChecker() {
        checkNew = false;
        dingChecker = new DingChecker(appContext);
        dingChecker.deligate = this;
        dingChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private void runDeviceChecker() {
        checkNew = false;
        devieChecker = new DeviceChecker(appContext);
        devieChecker.deligate = this;
        devieChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void runDeviceCheckerNew() {
        checkNew = true;
        newDeviceChecker = new DevieCheckerNew(getActivity(), appContext);
        newDeviceChecker.deligate = this;
        newDeviceChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private void showImageDialog2(byte[] bytes, int rotation) {
        rootView.findViewById(R.id.camera_view).setVisibility(View.GONE);
        imgdialog = new Dialog(getActivity());
        imgdialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        imgdialog.setContentView(R.layout.dialog_selfie_image);


        ImageView imageView = imgdialog.findViewById(R.id.image_selfie);
        Bitmap bitmap = getImageFromByte(bytes, rotation);
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        }
        imgdialog.findViewById(R.id.time_clos_btn).setOnClickListener(view -> {
            imgdialog.dismiss();
            Toast.makeText(appContext, appContext.getString(R.string.selfie_error), Toast.LENGTH_SHORT).show();
            rootView.findViewById(R.id.takeimage_progress).setVisibility(View.INVISIBLE);
            rootView.findViewById(R.id.check_takeimage).setVisibility(View.INVISIBLE);
            rootView.findViewById(R.id.error_takeimage).setVisibility(View.VISIBLE);
            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
        });
        imgdialog.findViewById(R.id.time_check_btn).setOnClickListener(view -> {
            imgdialog.dismiss();
            rootView.findViewById(R.id.takeimage_progress).setVisibility(View.INVISIBLE);
            rootView.findViewById(R.id.check_takeimage).setVisibility(View.VISIBLE);
            rootView.findViewById(R.id.error_takeimage).setVisibility(View.INVISIBLE);
            if (currntType == DING_TYPE) {
                checkMachine();
            } else if (currntType == MARKER_TYPE) {
                checkNet();
            }
        });
        imgdialog.findViewById(R.id.again_btn).setOnClickListener(view -> {
            checkSelfie();
            imgdialog.dismiss();
        });
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(imgdialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        imgdialog.show();
        imgdialog.getWindow().setAttributes(lp);
    }


    private void showImageDialog(String path, int rotation) {
        rootView.findViewById(R.id.camera_view).setVisibility(View.GONE);
        imgdialog = new Dialog(getActivity());
        imgdialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        imgdialog.setContentView(R.layout.dialog_selfie_image);


        ImageView imageView = imgdialog.findViewById(R.id.image_selfie);
        Bitmap bmp = getImageFromPath(path, rotation);
        if (bmp != null) {
            imageView.setImageBitmap(bmp);
        }
        imgdialog.findViewById(R.id.time_clos_btn).setOnClickListener(view -> {
            imgdialog.dismiss();
            Toast.makeText(appContext, appContext.getString(R.string.selfie_error), Toast.LENGTH_SHORT).show();
            rootView.findViewById(R.id.takeimage_progress).setVisibility(View.INVISIBLE);
            rootView.findViewById(R.id.check_takeimage).setVisibility(View.INVISIBLE);
            rootView.findViewById(R.id.error_takeimage).setVisibility(View.VISIBLE);
            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
        });
        imgdialog.findViewById(R.id.time_check_btn).setOnClickListener(view -> {
            imgdialog.dismiss();
            rootView.findViewById(R.id.takeimage_progress).setVisibility(View.INVISIBLE);
            rootView.findViewById(R.id.check_takeimage).setVisibility(View.VISIBLE);
            rootView.findViewById(R.id.error_takeimage).setVisibility(View.INVISIBLE);
            if (currntType == DING_TYPE) {
                checkMachine();
            } else if (currntType == MARKER_TYPE) {
                checkNet();
            }
        });
        imgdialog.findViewById(R.id.again_btn).setOnClickListener(view -> {
            checkSelfie();
            imgdialog.dismiss();
        });
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(imgdialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        imgdialog.show();
        imgdialog.getWindow().setAttributes(lp);
    }

    private Bitmap getImageFromByte(byte[] streams, int rotation) {
        Bitmap resized = null;
        if (streams != null) {
            Bitmap myBitmap = BitmapFactory.decodeByteArray(streams, 0, streams.length);
            Matrix matrix = new Matrix();
            if (rotation != 0f) {
                matrix.preRotate(exifToDegrees(rotation));
                Bitmap adjustedBitmap = Bitmap.createBitmap(myBitmap,
                        0,
                        0,
                        myBitmap.getWidth(),
                        myBitmap.getHeight(),
                        matrix, true);
                resized = AppHelper.getResizedBitmap(adjustedBitmap, 300);
            } else {
                resized = AppHelper.getResizedBitmap(myBitmap, 300);
            }

            imageByteString = ImageBase64.encodeTobase64(resized);
            model.setSelfie(imageByteString);
            //Log.d("IMAGE64", imageByteString);
            return resized;
        }
        return null;
    }

    private Bitmap getImageFromPath(String path, int rotation) {
        File imgFile = new File(path);

        Bitmap resized = null;
        if (imgFile.exists()) {
            Bitmap myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
            Matrix matrix = new Matrix();
            if (rotation != 0f) {
                matrix.preRotate(exifToDegrees(rotation));
                Bitmap adjustedBitmap = Bitmap.createBitmap(myBitmap,
                        0,
                        0,
                        myBitmap.getWidth(),
                        myBitmap.getHeight(),
                        matrix, true);
                resized = AppHelper.getResizedBitmap(adjustedBitmap, 300);
            } else {
                resized = AppHelper.getResizedBitmap(myBitmap, 300);
            }

            imageByteString = ImageBase64.encodeTobase64(resized);
            model.setSelfie(imageByteString);
            //Log.d("IMAGE64", imageByteString);
            return resized;
        }
        return null;
    }

    private int exifToDegrees(int exifOrientation) {
        if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_90) {
            return 90;
        } else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_180) {
            return 180;
        } else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_270) {
            return 270;
        }
        return 0;
    }

    private String createRandom() {
        SecureRandom random = new SecureRandom();
        return new BigInteger(130, random).toString(32);
    }

    private void turnGPSOn() {
        String provider = Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.LOCATION_PROVIDERS_ALLOWED);

        if (!provider.contains("gps")) { //if gps is disabled
            final Intent poke = new Intent();
            poke.setClassName("com.android.settings", "com.android.settings.widget.SettingsAppWidgetProvider");
            poke.addCategory(Intent.CATEGORY_ALTERNATIVE);
            poke.setData(Uri.parse("3"));
            getActivity().sendBroadcast(poke);
        }

        if (SDK_INT < 21) {
            checkNew = false;
            DeviceChecker deviceChecker = new DeviceChecker(appContext);
            deviceChecker.deligate = this;
            deviceChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);

        } else {
            checkNew = true;
            newDeviceChecker = new DevieCheckerNew(getActivity(), getActivity());
            newDeviceChecker.deligate = this;
            newDeviceChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
        }
    }

    private boolean canToggleGPS() {
        PackageManager pacman = getActivity().getPackageManager();
        PackageInfo pacInfo = null;

        try {
            pacInfo = pacman.getPackageInfo("com.android.settings", PackageManager.GET_RECEIVERS);
        } catch (PackageManager.NameNotFoundException e) {
            return false; //package not found
        }

        if (pacInfo != null) {
            for (ActivityInfo actInfo : pacInfo.receivers) {
                //test if recevier is exported. if so, we can toggle GPS.
                if (actInfo.name.equals("com.android.settings.widget.SettingsAppWidgetProvider") && actInfo.exported) {
                    return true;
                }
            }
        }

        return false;
    }

    private void buildAlertMessageNoGps() {
        /*final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setMessage(getActivity().getResources().getString(R.string.turnon_gps_msg))
                .setCancelable(false)
                .setPositiveButton(getActivity().getResources().getString(R.string.yes_title), (dialog, id) -> {
                    Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
                    ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                    startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), REQUEST_ENABLE_GPS);
                })
                .setNegativeButton(getActivity().getResources().getString(R.string.no_title), (dialog, id) -> {
                    dialog.cancel();
                    Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
                    ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                });
        final AlertDialog alert = builder.create();
        alert.setCancelable(false);
        alert.show();*/
        gpsdialog = new Dialog(getActivity());
        gpsdialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        gpsdialog.setContentView(R.layout.exit_dialog);
        gpsdialog.setCancelable(false);

        TextView messageTxt = gpsdialog.findViewById(R.id.message_txt);
        messageTxt.setText(appContext.getResources().getString(R.string.turnon_gps_msg));

        AppCompatButton okBtn = gpsdialog.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(v -> {
            Toast.makeText(appContext, appContext.getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
            startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), REQUEST_ENABLE_GPS);
            gpsdialog.dismiss();
        });

        AppCompatButton cancelBtn = gpsdialog.findViewById(R.id.cancel_btn);
        cancelBtn.setOnClickListener(v -> {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
            gpsdialog.dismiss();

        });


        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(gpsdialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        gpsdialog.show();
        gpsdialog.getWindow().setAttributes(lp);
    }

    private void checkNet() {
        checker = new InternetChecker();
        checker.deligate = this;
        checker.mContext = getActivity().getApplicationContext();
        checker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ENABLE_BT) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
        } else if (requestCode == REQUEST_ENABLE_GPS) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
        } else if (requestCode == 2296) {
            if (SDK_INT >= Build.VERSION_CODES.R) {
                if (Environment.isExternalStorageManager()) {
                    checkSelfie();
                } else {
                    Toast.makeText(appContext, "دسترسی به حافظه برای ذخیره عکس داده نشده است", Toast.LENGTH_SHORT).show();
                }
            }
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case REQUEST_MULTIPLE_PERMISSION_CAMERA:
                if (grantResults.length > 2 && grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                    checkSelfie();
                } else {
                    Toast.makeText(appContext, getString(R.string.set_permission_msg), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent();
                    intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", appContext.getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                }
                break;
            case REQUEST_MULTIPLE_PERMISSION_LOCATION:
                if (grantResults.length > 2 && grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                    checkMachine();
                } else {
                    Toast.makeText(appContext, "برای درج حضور و غیاب نیاز به استفاده از اطلاعات GPS میباشد. لطفا اجازه دسترسی آنرا تایید نمایید.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent();
                    intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", appContext.getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                }
                break;
        }
    }

    @Override
    public void onPause() {

        if (imgdialog != null)
            imgdialog.dismiss();
        if (messageDialog != null)
            messageDialog.dismiss();
        if (gpsdialog != null)
            gpsdialog.dismiss();

        if (dingChecker != null && dingChecker.getStatus() == AsyncTask.Status.RUNNING) {
            dingChecker.cancel(true);
        }
        if (checker != null && checker.getStatus() == AsyncTask.Status.RUNNING) {
            checker.cancel(true);
        }
        if (devieChecker != null && devieChecker.getStatus() == AsyncTask.Status.RUNNING) {
            devieChecker.cancel(true);
        }
        if (newDeviceChecker != null && newDeviceChecker.getStatus() == AsyncTask.Status.RUNNING) {
            checker.cancel(true);
        }
        if (!finalState)
            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");

        /*if (messageDialog != null && messageDialog.isShowing()) {
            messageDialog.dismiss();
        }
        if (dingChecker != null && dingChecker.getStatus() == AsyncTask.Status.RUNNING) {
            dingChecker.cancel(true);
            if (!isFinish) {
                Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
            }
            if (!finalState)
                ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
            return;
        }
        if (checker != null && !checker.isCancelled()) {
            checker.cancel(true);
            if (!isFinish) {
                Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
            }
            if (!finalState)
                ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
            return;
        }*/
        super.onPause();
    }

    @Override
    public void onDestroy() {
        if (messageDialog != null) {
            messageDialog.dismiss();
        }
        removeFragment();
        super.onDestroy();
    }

    /*@Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dingChecker != null && !dingChecker.isCancelled()) {
            dingChecker.cancel(true);
        }
        if (checker != null && !checker.isCancelled()) {
            checker.cancel(true);
        }

    }*/

    @Override
    public void onResume() {
        /*super.onResume();
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    return false;
                }
                return false;
            }
        });*/
        super.onResume();
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener((v, keyCode, event) -> {

            if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                if (getChildFragmentManager().findFragmentByTag("CAMERA_FRAGMENT") != null) {
                    getChildFragmentManager().beginTransaction().remove(getChildFragmentManager().findFragmentByTag("CAMERA_FRAGMENT"))
                            .commitAllowingStateLoss();
                    Toast.makeText(appContext, appContext.getString(R.string.selfie_error), Toast.LENGTH_SHORT).show();
                    ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                }
                return false;
            }
            return false;
        });
    }

    /*@Override
    public void getCheckResult(String message, boolean isError, String status,String sendError) {
        if (newDeviceChecker != null) {
            newDeviceChecker = null;
        }
        if (!isError) {
            connectProgress.setVisibility(View.INVISIBLE);
            connectCkeck.setVisibility(View.VISIBLE);
            checkNet();
        } else {
            try{
                if (!checkNew) {
                    if (checkCount < 5) {
                        checkCount = checkCount + 1;
                        checkNew = false;
                        DeviceChecker deviceChecker = new DeviceChecker();
                        deviceChecker.deligate = this;
                        deviceChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                    } else {
                        finalCheck(message);
                    }
                } else {
                    if (Build.VERSION.SDK_INT >= 21) {
                        if (checkCount < 5) {
                            checkCount = checkCount + 1;
                            newDeviceChecker = new DevieCheckerNew(getActivity());
                            newDeviceChecker.deligate = this;
                            newDeviceChecker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                        }else{
                            finalCheck(message);
                        }
                    }else{
                        finalCheck(message);
                    }
                }
                sendErrorToServer(sendError);
            }catch (Exception ex){
                Log.d("DEVICECHECKER",ex.getMessage());
            }
        }
    }*/

    /*private void sendErrorToServer(String msg){
        String token = DingApplication.getInstance().getToken();
        int nodid = DingApplication.getInstance().getNodId();
        EmployeeControler.sendAttendanceError(token, nodid, msg, new GetRegisterControlerListener() {

            @Override
            public void onRegisterResultListener(boolean error, String message) {

            }
        });

    }*/
    private void finalCheck(String msg) {
        connectProgress.setVisibility(View.INVISIBLE);
        connectError.setVisibility(View.VISIBLE);
        dingErrorMessage = msg;
        showMessageDialog(DING_ERROR_REQUEST, "");
    }

    @Override
    public void resultNetStatus(boolean netState) {
        if (netState) {
            netProgress.setVisibility(View.INVISIBLE);
            netCkeck.setVisibility(View.VISIBLE);
            netError.setVisibility(View.INVISIBLE);

            sendDataToServer();
        } else {
            netProgress.setVisibility(View.INVISIBLE);
            netCkeck.setVisibility(View.INVISIBLE);
            netError.setVisibility(View.VISIBLE);
            insertProgress.setVisibility(View.INVISIBLE);
            insertCkeck.setVisibility(View.INVISIBLE);
            insertError.setVisibility(View.VISIBLE);
            if (DingApplication.getInstance().nodeHasSelfie() ||
                    model.getMachine_type().equalsIgnoreCase("location")) {
                Toast.makeText(appContext, appContext.getString(R.string.try_again_msg), Toast.LENGTH_SHORT).show();
                if (isAdded())
                    ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
            } else {
                showMessageDialog(NET_ERROR_RESULT, "");
            }

        }
    }

    private void sendDataToServer() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();
            model.setCode(randomeCode);


            retryCount = retryCount + 1;
            if (retryCount > 1 && !model.getMachine_type().equalsIgnoreCase("location"))
                Toast.makeText(getActivity(), String.valueOf(retryCount) + " " + getActivity().getResources().getString(R.string.attendance_retry_toast), Toast.LENGTH_SHORT).show();
            EmployeeControler.sendAttendance(token, nodid, baseUrl, model, new AttendanceResult() {

                @Override
                public void getAttendanceResult(boolean error, String message, int code) {
                    try {

                        if (error) {
                            Log.d("DINGERROR", message + " +++ " + String.valueOf(code));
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
                            } else if (message.contains("دقیقه") || code == 429) {
                                //Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                showMessageDialog(MULTIPLE_REQUEST, message);
                            } else if (!message.contains("دقیقه") && code != 429) {
                                if (retryCount < 3 && (!message.contains("دقیقه") && code != 429)) {
                                    sendDataToServer();
                                } else {
                                    retryCount = 0;
                                    currentCount = currentCount + 1;
                                    if (currentCount < baseUrlCount && !message.contains("دقیقه") && code != 429) {
                                        baseUrl = DingApplication.getInstance().getBaseUrl(currentCount);
                                        sendDataToServer();
                                    } else {
                                        insertProgress.setVisibility(View.INVISIBLE);
                                        insertCkeck.setVisibility(View.INVISIBLE);
                                        insertError.setVisibility(View.VISIBLE);
                                        if (message.contains("دقیقه") || code == 429) {
                                            showMessageDialog(MULTIPLE_REQUEST, message);
                                        } else {
                                            showMessageDialog(SERVER_ERROR_RESULT, message);
                                        }
                                    }
                                }

                            }

                        } else {
                            insertProgress.setVisibility(View.INVISIBLE);
                            insertCkeck.setVisibility(View.VISIBLE);
                            insertError.setVisibility(View.INVISIBLE);
                            try {
                                JSONObject obj = new JSONObject(message);
                                serverDateTime = obj.getString("datetime");
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            showMessageDialog(SUCCESS_RESULT, "");
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }

            });

        }
    }

    private void showMessageDialog(final int result, String message) {
        if (messageDialog != null && messageDialog.isShowing()) {
            return;
        }
        if (result != SUCCESS_RESULT && result != MULTIPLE_REQUEST &&
                result != DING_ERROR_REQUEST && result != OTHER_ERROR_REQUEST &&
                (DingApplication.getInstance().nodeHasSelfie() ||
                        model.getMachine_type().equalsIgnoreCase("location"))) {
            Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show();
            if (isAdded())
                ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
            return;
        }
        if (isAdded()) {
            try {
                isFinish = true;
                finalState = false;
                messageDialog = new Dialog(getActivity());
                messageDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                messageDialog.setContentView(R.layout.send_sms_dialog);
                messageDialog.setCancelable(false);
                final AppCompatButton cancelBtn = (AppCompatButton) messageDialog.findViewById(R.id.cancel_btn);
                cancelBtn.setOnClickListener(v -> {
                    finalState = true;
                    ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                    messageDialog.dismiss();
                });

                final AppCompatButton okBtn = (AppCompatButton) messageDialog.findViewById(R.id.ok_btn);
                okBtn.setOnClickListener(v -> {
                    finalState = true;
                    if (result != SUCCESS_RESULT && result != MULTIPLE_REQUEST &&
                            result != DING_ERROR_REQUEST && result != OTHER_ERROR_REQUEST) {
                        String pi = String.valueOf(DingApplication.getInstance().getNodId());
                        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
                        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
                        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
                        String ad = "";
                        for (int i = 0; i < authmodel.getNodes().size(); i++) {
                            if (authmodel.getNodes().get(i).getId() == DingApplication.getInstance().getNodId()) {
                                ad = authmodel.getNodes().get(i).getInternal_code();
                            }
                        }
                        String np = authmodel.getSms_center();
                        String sj = "0";
                        String ps = "0";
                        try {
                            if (model.getType().equals("leave")) {
                                sj = "1";
                            } else if (model.getType().equals("mission")) {
                                sj = "2";
                            }
                            if (model.getAction().equals("in")) {
                                ps = "1";
                            }
                        } catch (Exception ex) {
                            Log.d("sendprogresserror", ex.getMessage());
                        }


                        Calendar cal = Calendar.getInstance(Locale.US);
                        try {
                            SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
                            String lastAttendanceDate = cal.get(Calendar.YEAR) + "-" + (cal.get(Calendar.MONTH) + 1) + "-" +
                                    cal.get(Calendar.DAY_OF_MONTH) + " " + cal.get(Calendar.HOUR_OF_DAY) + "-" + cal.get(Calendar.MINUTE);
                            lastAttendanceDate = lastAttendanceDate + "!" + model.getAction();
                            if (model.getAction().equalsIgnoreCase("in")) {
                                local.setStringValue(PrefKeyName.LAST_ATTENDANCE_IN.toString(), lastAttendanceDate);
                            } else {
                                local.setStringValue(PrefKeyName.LAST_ATTENDANCE_OUT.toString(), lastAttendanceDate);
                            }
                        } catch (Exception ex) {
                            Log.d("SENDDATEERROR", ex.getMessage());
                        }
                        String dts = String.valueOf(cal.getTimeInMillis() / 1000);
                        /*
                        curretnDateTimeInMili = dts;
                        attendanceAction= ps
                        attendanceType = sj
                        nodeId = pi
                        internalCode = ad*/
                        if (DingApplication.getInstance().nodeHasSelfie()) {
                            Toast.makeText(appContext, appContext.getString(R.string.try_again_msg), Toast.LENGTH_SHORT).show();
                            finalState = true;
                            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                        } else {
                            String imei = DingApplication.getInstance().getIMEICode();
                            String msg = stringFromJNI(dts, Integer.valueOf(ps), Integer.valueOf(sj), Integer.valueOf(pi), imei, ad);
                            sendSMS(np, msg);
                        }

                    } else {
                        finalState = true;
                        ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                    }
                    messageDialog.cancel();
                    messageDialog.dismiss();
                });
                TextView messageTxt = (TextView) messageDialog.findViewById(R.id.message_txt);
                switch (result) {
                    case SUCCESS_RESULT:
                        cancelBtn.setVisibility(View.GONE);
                        okBtn.setText(getActivity().getResources().getString(R.string.okaddempoloyee_btn));
                        String mes = "";
                        String res = getResources().getString(R.string.success_result);
                        mes = String.format(res, "", "", "", actionType);
                        try {
                            String date = serverDateTime.split(" ")[0];
                            int gYear = Integer.parseInt(date.split("-")[0]);
                            int gMonth = Integer.parseInt(date.split("-")[1]);
                            int gDay = Integer.parseInt(date.split("-")[2]);

                            Calendar gcal = Calendar.getInstance(Locale.US);
                            gcal.set(Calendar.YEAR, gYear);
                            gcal.set(Calendar.MONTH, gMonth - 1);
                            gcal.set(Calendar.DAY_OF_MONTH, gDay);

                            String hour = serverDateTime.split(" ")[1].split(":")[0];
                            String min = serverDateTime.split(" ")[1].split(":")[1];


                            SaveLocalData local = new SaveLocalData(getActivity().getApplicationContext());
                            String lastAttendanceDate = gYear + "-" + gMonth + "-" +
                                    gDay + " " + hour + "-" + min;
                            lastAttendanceDate = lastAttendanceDate + "!" + model.getAction();
                            if (model.getAction().equalsIgnoreCase("in")) {
                                local.setStringValue(PrefKeyName.LAST_ATTENDANCE_IN.toString(), lastAttendanceDate);
                            } else {
                                local.setStringValue(PrefKeyName.LAST_ATTENDANCE_OUT.toString(), lastAttendanceDate);
                            }
                            gcal.set(Calendar.HOUR_OF_DAY, 7);
                            gcal.set(Calendar.MINUTE, 30);
                            gcal.set(Calendar.SECOND, 30);
                            PersianCalendar persianCal = new PersianCalendar(gcal.getTimeInMillis());
                            String dayName = persianCal.getPersianWeekDayName();
                            String shortDate = AppHelper.englishDigitToFarsi(persianCal.getPersianShortDate());
                            String hourMin = AppHelper.englishDigitToFarsi(hour + ":" + min);
                            mes = String.format(res, dayName, shortDate, hourMin, actionType);

                        } catch (Exception ex) {

                        }
                        messageTxt.setText(mes);
                        break;
                    case NET_ERROR_RESULT:
                        cancelBtn.setVisibility(View.VISIBLE);
                        String resnet = getResources().getString(R.string.net_error_result);
                        String mesnet = String.format(resnet, actionType);
                        messageTxt.setText(mesnet);
                        break;
                    case SERVER_ERROR_RESULT:
                        if (!message.contains("محدوده مجاز")) {
                            cancelBtn.setVisibility(View.VISIBLE);
                            String resserver = getResources().getString(R.string.server_error_result);
                            String messerver = String.format(resserver, actionType);
                            messageTxt.setText(messerver);
                        } else {
                            Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show();
                            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                        }
                        break;
                    case MULTIPLE_REQUEST:
                        cancelBtn.setVisibility(View.GONE);
                        okBtn.setText(getActivity().getResources().getString(R.string.okaddempoloyee_btn));
                        messageTxt.setText(message);
                        break;
                    case DING_ERROR_REQUEST:
                        cancelBtn.setVisibility(View.GONE);
                        okBtn.setText(getActivity().getResources().getString(R.string.okaddempoloyee_btn));
                        if (!dingErrorMessage.isEmpty())
                            if (dingErrorMessage.equalsIgnoreCase("notinrange")) {
                                messageTxt.setText(getActivity().getResources().getString(R.string.notrange_onconnect_ding_msg));
                            } else {
                                messageTxt.setText(dingErrorMessage);
                            }
                        else
                            messageTxt.setText(getActivity().getResources().getString(R.string.error_onconnect_ding_msg));
                        break;
                    default:
                        break;
                }


                ViewGroup view = (ViewGroup) messageDialog.getWindow().getDecorView();
                AppHelper.changeFont(view);

                WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
                lp.copyFrom(messageDialog.getWindow().getAttributes());
                lp.width = WindowManager.LayoutParams.MATCH_PARENT;
                lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
                messageDialog.show();
                messageDialog.getWindow().setAttributes(lp);
            } catch (Exception ex) {
                Log.d("SENDPROGRESSDIALOG", ex.getMessage());
            }
        }
    }

    static {
        System.loadLibrary("ding-lib");
    }

    public native String stringFromJNI(String timestamp, int action, int type,
                                       int nodeId, String deviceId, String internalCode);

    private void sendSMS(String phoneNumber, String message) {
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("smsto:" + phoneNumber)); // تنظیم شماره
            intent.putExtra("sms_body", message); // تنظیم متن پیام
            startActivity(intent);


//            if (ContextCompat.checkSelfPermission((EmployeeManageActivity) getActivity(), Manifest.permission.SEND_SMS)
//                    != PackageManager.PERMISSION_GRANTED) {
//                ActivityCompat.requestPermissions((EmployeeManageActivity) getActivity(), new String[]{Manifest.permission.SEND_SMS}, 1);
//            } else {
//                // پیامک را ارسال کنید
//                SmsManager smsManager = SmsManager.getDefault();
//                smsManager.sendTextMessage(phoneNumber, null, message, null, null);
//            }

//            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.sms_send_attendance), Toast.LENGTH_SHORT).show();


            finalState = true;
            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
        } catch (Exception ex) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.sms_app_notavalable), Toast.LENGTH_SHORT).show();
        }

    }

    public void freeMemory() {
        System.runFinalization();
        Runtime.getRuntime().gc();
        System.gc();
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public void getDeviceCheckNewResult(String message, boolean isError, String status, String
            sendError, MachineModel machie) {
        if (newDeviceChecker != null) {
            newDeviceChecker = null;
        }
        if (!isError) {
            connectProgress.setVisibility(View.INVISIBLE);
            connectCkeck.setVisibility(View.VISIBLE);
            findMachie = machie;
            model.setMachineId(findMachie.getId());
            checkNet();
        } else {
            if (checkCount < 5) {
                checkCount = checkCount + 1;
                runDeviceCheckerNew();
            } else {
                finalCheck(message);
            }
        }
    }

    @Override
    public void getDeviceCheckResult(String message, boolean isError, String status, String
            sendError, MachineModel machie) {
        if (devieChecker != null) {
            devieChecker = null;
        }
        if (!isError) {
            connectProgress.setVisibility(View.INVISIBLE);
            connectCkeck.setVisibility(View.VISIBLE);
            findMachie = machie;
            model.setMachineId(findMachie.getId());
            checkNet();
        } else {
            if (checkCount < 5) {
                checkCount = checkCount + 1;
                checkNew = false;
                runDeviceChecker();
            } else {
                finalCheck(message);
            }
        }
    }

    @Override
    public void getDingCheckResult(String message, boolean isError, String status, String
            sendError, MachineModel machie) {
        if (dingChecker != null) {
            dingChecker = null;
        }
        if (!isError) {

            connectProgress.setVisibility(View.INVISIBLE);
            connectCkeck.setVisibility(View.VISIBLE);
            findMachie = machie;
            model.setMachineId(findMachie.getId());
            checkNet();
        } else {
            finalCheck(message);
        }
    }

    private void showLocationDialog(List<String> permissions, String message) {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.exit_dialog);
            TextView messageDialog = dialog.findViewById(R.id.message_txt);
            messageDialog.setText(message);

            AppCompatButton okBtn = dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(v -> {
                ActivityCompat.requestPermissions(getActivity(), permissions.toArray(new String[permissions.size()]), REQUEST_MULTIPLE_PERMISSION_LOCATION);
                Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
                ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                dialog.dismiss();
            });
            AppCompatButton cancelBtn = dialog.findViewById(R.id.cancel_btn);
            cancelBtn.setOnClickListener(v -> {
                Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
                ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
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

    private void showCameraDialog(List<String> permissions, String message) {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.exit_dialog);
            TextView messageDialog = dialog.findViewById(R.id.message_txt);
            messageDialog.setText(message);

            AppCompatButton okBtn = dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(v -> {
                ActivityCompat.requestPermissions(getActivity(), permissions.toArray(new String[permissions.size()]), REQUEST_MULTIPLE_PERMISSION_CAMERA);
                Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
                ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                dialog.dismiss();
            });
            AppCompatButton cancelBtn = dialog.findViewById(R.id.cancel_btn);
            cancelBtn.setOnClickListener(v -> {
                Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
                ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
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

    private void showBluetoothDialog() {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.employe_message_dialog);
            TextView messageDialog = dialog.findViewById(R.id.message_txt);
            messageDialog.setText("ّبرای دسترسی به دستگاه باید بلوتوث دستگاه روشن باشد. بعد از روشن کردن دوباره سعی کنید.");

            AppCompatButton okBtn = dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(v -> {
                Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
                ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                dialog.dismiss();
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
}
