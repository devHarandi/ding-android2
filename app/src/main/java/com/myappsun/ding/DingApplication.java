package com.myappsun.ding;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.ImageLoader;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.Volley;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Model.AuthInfoModel;
import com.myappsun.ding.Model.BasicInfoModel;
import com.myappsun.ding.Model.MachineModel;
import com.myappsun.ding.Model.UserNode;
import com.myappsun.ding.Utils.CustomImageDownaloder;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.LruBitmapCache;
import com.myappsun.ding.Utils.SaveLocalData;
import com.nostra13.universalimageloader.core.DisplayImageOptions;
import com.nostra13.universalimageloader.core.ImageLoaderConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class DingApplication extends Application {
    public static final String TAG = DingApplication.class.getSimpleName();
    private RequestQueue mRequestQueue;
    private ImageLoader mImageLoader;
    //https://api.dingcenter.com/
    //http://192.168.5.16/
    private static DingApplication mInstance;
    private static String[] baseUrl = new String[]{"http://192.168.10.11:8000/"};
    private static String[] pingUrl = new String[]{"http://192.168.10.11:8000/"};
    private static String buyUrl = "http://dingontime.com/#sell";
    private static String checkUrl = "http://192.168.10.11:8000/";
    private static String checkUrl2 = "http://192.168.10.11:8000/";
    private static String appsunUrl = "https://dingontime.com";
    private String iMeiCode = "";
    private String iMsiCode = "";
    //http://192.168.10.11:8000/
    //http://192.168.55.20:9000/
    private BasicInfoModel basicInfo = null;
    private DisplayImageOptions uilOptions;
    private com.nostra13.universalimageloader.core.ImageLoader uImageLoader;
//https://api2.dingcenter.com/
    public BasicInfoModel getBasicInfo() {
        return basicInfo;
    }


    public void setBasicInfo(BasicInfoModel basicInfo) {
        this.basicInfo = basicInfo;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;
        if(!BuildConfig.DEBUG) {

            logUser();
        }
    }

    private void logUser() {

    }

    public com.nostra13.universalimageloader.core.ImageLoader getImageLoder(String token) {
        Map<String, String> params = new HashMap<>();
        params.put("Content-Type", "application/json");
        params.put("authorization", "Bearer " + token);
        uilOptions = new DisplayImageOptions.Builder()
                .showImageForEmptyUri(R.drawable.ic_not_found)
                .showImageOnFail(R.drawable.ic_not_found)
                .cacheInMemory(false)
                .cacheOnDisk(false)
                .considerExifParams(true)
                .bitmapConfig(Bitmap.Config.RGB_565)
                .extraForDownloader(params)
                .build();
        uImageLoader = com.nostra13.universalimageloader.core.ImageLoader.getInstance();

        ImageLoaderConfiguration config = new ImageLoaderConfiguration.Builder(this)
                .imageDownloader(new CustomImageDownaloder(this, params))
                .defaultDisplayImageOptions(uilOptions)
                .build();
        uImageLoader.init(config);
        return uImageLoader;
    }

    public void cleareImageLoderInstance() {
        if (uImageLoader != null) {
            uImageLoader.destroy();
            uImageLoader = null;
        }

    }

    public void cleareImageLoadeCache() {
        try {
            uImageLoader.clearDiskCache();
            uImageLoader.clearMemoryCache();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    public DisplayImageOptions getUImageOption() {
        return uilOptions;
    }

    public com.nostra13.universalimageloader.core.ImageLoader getUniversalImageLoader() {
        return uImageLoader;
    }

    public static synchronized DingApplication getInstance() {
        return mInstance;
    }

    public RequestQueue getRequestQueue() {
        if (mRequestQueue == null) {
            mRequestQueue = Volley.newRequestQueue(getApplicationContext());
        }

        return mRequestQueue;
    }

    public void cancelVolleyRequest() {
        mRequestQueue.cancelAll(request -> true);
    }

    public ImageLoader getImageLoader() {
        getRequestQueue();
        if (mImageLoader == null) {
            mImageLoader = new ImageLoader(this.mRequestQueue,
                    new LruBitmapCache());
            mImageLoader = new ImageLoader(this.getRequestQueue(), new LruBitmapCache()) {
                @Override
                protected Request<Bitmap> makeImageRequest(String requestUrl, int maxWidth, int maxHeight, ImageView.ScaleType scaleType, final String cacheKey) {
                    return new ImageRequest(requestUrl, response -> onGetImageSuccess(cacheKey, response), maxWidth, maxHeight,
                            scaleType, Bitmap.Config.RGB_565, error -> onGetImageError(cacheKey, error)) {
                        @Override
                        public Map<String, String> getHeaders() {
                            Map<String, String> params = new HashMap<>();
                            params.put("Content-Type", "application/json");
                            params.put("authorization", "Bearer " + DingApplication.getInstance().getToken());

                            return params;
                        }
                    };
                }
            };
        }
        return this.mImageLoader;
    }

    public <T> void addToRequestQueue(Request<T> req, String tag) {
        req.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 2,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        req.setTag(TextUtils.isEmpty(tag) ? TAG : tag);
        getRequestQueue().add(req);
    }

    public String getBaseUrl(int index) {
        return baseUrl[index];
    }

    public String getBaseDingUrl() {
        return "http://myding.ir/";
    }

    public String getTelegramDingUrl() {
        return "https://t.me/dingontime";
    }

    public String getTelegramBotUrl() {
        return "https://www.instagram.com/myding.ir";
    }

    public String getTosUrl() {
        return "http://myding.ir/tos";
    }


    public int getBaseUrlLength() {
        if (baseUrl != null)
            return baseUrl.length;
        else
            return 0;
    }

    public String getAppsunUrl() {
        return appsunUrl;
    }

    public String getBuyUrl() {
        return buyUrl;
    }

    public static String getCheckUrl() {
        return checkUrl;
    }

    public static String getCheckUrl2() {
        return checkUrl2;
    }

    public <T> void addToRequestQueue(Request<T> req) {
        req.setRetryPolicy(new DefaultRetryPolicy(
                50000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        req.setTag(TAG);
        getRequestQueue().add(req);
    }

    public void cancelPendingRequests(Object tag) {
        if (mRequestQueue != null) {
            mRequestQueue.cancelAll(tag);
        }
    }


    public Typeface getCustomFont() {
        AssetManager am = getApplicationContext().getAssets();

        return Typeface.createFromAsset(am,
                String.format(Locale.US, "fonts/%s", "IRANSansMobile.ttf"));
    }

    public Typeface getCustomFontFarsiDigit() {
        AssetManager am = getApplicationContext().getAssets();

        return Typeface.createFromAsset(am,
                String.format(Locale.US, "fonts/%s", "IRANSansMobile(FaNum).ttf"));
    }

    public Typeface getBoldCustomFont() {
        AssetManager am = getApplicationContext().getAssets();

        return Typeface.createFromAsset(am,
                String.format(Locale.US, "fonts/%s", "IRANSansMobile_Bold.ttf"));
    }

    @SuppressLint("MissingPermission")
    public String getIMSICode() {
       /* if (iMsiCode.isEmpty()) {
            try {
                TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
                iMsiCode = telephonyManager.getSubscriberId();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        if (iMsiCode == null) {
            iMsiCode = "";
        }*/
        if (iMsiCode.isEmpty()) {
            iMsiCode = getIMEICode();
        }
        return iMsiCode;

    }

    public String getIMEICode() {
        if (iMeiCode == null || iMeiCode.isEmpty()) {
            iMeiCode = getUniqueCode();
        }
        return iMeiCode;
    }

    @SuppressLint("NewApi")
    private String getUniqueCode() {
        try {
            /*TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
            @SuppressLint("MissingPermission") String a = telephonyManager.getDeviceId();*/
            String b = Settings.Secure.getString(getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID);

            String CPU_ABI = "";
            if (Build.VERSION.SDK_INT >= 21) {
                CPU_ABI = Build.SUPPORTED_ABIS[0];
            } else {
                CPU_ABI = Build.CPU_ABI;
            }
            String m_szDevIDShort = "35" + (Build.BOARD.length() % 10) + (Build.BRAND.length() % 10) + (CPU_ABI.length() % 10) + (Build.DEVICE.length() % 10) + (Build.MANUFACTURER.length() % 10) + (Build.MODEL.length() % 10) + (Build.PRODUCT.length() % 10);
            String serial = Build.class.getField("SERIAL").get(null).toString();
            String c = new UUID(m_szDevIDShort.hashCode(), serial.hashCode()).toString();

            /*if (a != null && a.length() > 0 && a.replace("0", "").length() > 0)
                return a;
            else*/
           if (b != null && b.length() > 0 && !b.equals("9774d56d682e549c"))
                return b;
            else if (c != null && c.length() > 0)
                return c;
            else
                return "";
        } catch (Exception ex) {
            return "";
        }

    }

    public String getToken() {
        SaveLocalData localData = new SaveLocalData(getApplicationContext());
        return localData.getStringValue(PrefKeyName.TOKEN_STRING.toString());
    }

    public int getNodId() {
        SaveLocalData localData = new SaveLocalData(getApplicationContext());

        if (localData.getBooleanValue(PrefKeyName.LOGIN_STATE.toString())) {
            int id = localData.getIntegerValue(PrefKeyName.USER_NODE.toString());
            if (id == -1) {
                id = getNodeFromModel();
            }
            return id;
        } else {
            Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("EXIT", true);
            startActivity(intent);
            return -1;
        }
    }

    public int getNodeFromModel() {
        try {
            SaveLocalData localData = new SaveLocalData(getApplicationContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
            for (int i = 0; i < authmodel.getNodes().size(); i++) {
                if (authmodel.getNodes().get(i).getType().equals(Constants.NODE_TYPE_OWNER)) {
                    localData.setIntegerValue(PrefKeyName.USER_NODE.toString(), authmodel.getNodes().get(i).getId());
                    return authmodel.getNodes().get(i).getId();
                }
            }
            localData.setIntegerValue(PrefKeyName.USER_NODE.toString(), authmodel.getNodes().get(0).getId());
            return authmodel.getNodes().get(0).getId();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return -1;
    }
    public boolean nodeHasAttendance(){
        try {
            SaveLocalData localData = new SaveLocalData(getApplicationContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));

            for (int i = 0; i < authmodel.getNodes().size(); i++) {
                if (authmodel.getNodes().get(i).getId() == getNodId()) {
                    return authmodel.getNodes().get(i).isCan_attendance();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    public UserNode getCurrentNode(){
        try {
            SaveLocalData localData = new SaveLocalData(getApplicationContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));

            for (int i = 0; i < authmodel.getNodes().size(); i++) {
                if (authmodel.getNodes().get(i).getId() == getNodId()) {
                    return authmodel.getNodes().get(i);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
    public boolean nodeHasMarker(){
        try {
            SaveLocalData localData = new SaveLocalData(getApplicationContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));

            for (int i = 0; i < authmodel.getNodes().size(); i++) {
                if (authmodel.getNodes().get(i).getId() == getNodId()) {
                    return authmodel.getNodes().get(i).getCan_location_attendance();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    public boolean nodeHasSelfie(){
        try {
            SaveLocalData localData = new SaveLocalData(getApplicationContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));

            for (int i = 0; i < authmodel.getNodes().size(); i++) {
                if (authmodel.getNodes().get(i).getId() == getNodId()) {
                    return authmodel.getNodes().get(i).getIs_selfie_required();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    public List<MachineModel> getMachines(){
        List<MachineModel> machines = new ArrayList<>();
        try {
            SaveLocalData localData = new SaveLocalData(getApplicationContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));

            for (int i = 0; i < authmodel.getNodes().size(); i++) {
                if (authmodel.getNodes().get(i).getId() == getNodId()) {
                    machines = authmodel.getNodes().get(i).getMachines();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return machines;
    }
    public String getNodTitle() {
        String nodeName = getResources().getString(R.string.unit_name_title);
        try {
            SaveLocalData localData = new SaveLocalData(getApplicationContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));

            for (int i = 0; i < authmodel.getNodes().size(); i++) {
                if (authmodel.getNodes().get(i).getId() == getNodId()) {
                    nodeName = authmodel.getNodes().get(i).getTitle();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return nodeName;
    }

    public boolean isManager() {
        SaveLocalData localData = new SaveLocalData(getApplicationContext());
        String infoModel = localData.getStringValue(PrefKeyName.User_TYPE.toString());
        return infoModel.equals("owner");
    }

    public String getEmployeeName() {
        SaveLocalData localData = new SaveLocalData(getApplicationContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel authmodel = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));
        return authmodel.getNodes().get(0).getFirst_name() + " " + authmodel.getNodes().get(0).getLast_name();
    }


    public Context getContext() {
        return getApplicationContext();
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        Toast.makeText(mInstance, "Terminate", Toast.LENGTH_SHORT).show();
    }

    public String getClientVersion() {
        String result = "";
        try {
            PackageInfo pInfo = getContext().getPackageManager().getPackageInfo(getPackageName(), 0);
            result = pInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();

        }
        return result;
    }
    public String getClientBuildVersion() {
        String result = "";
        try {
            PackageInfo pInfo = getContext().getPackageManager().getPackageInfo(getPackageName(), 0);
            result = String.valueOf(pInfo.versionCode);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();

        }
        return result;
    }

}
