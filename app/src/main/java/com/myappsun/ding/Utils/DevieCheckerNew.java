package com.myappsun.ding.Utils;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Handler;
import androidx.annotation.RequiresApi;
import android.util.Log;

import com.minew.beacon.BeaconValueIndex;
import com.minew.beacon.MinewBeacon;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Model.AntennasModel;
import com.myappsun.ding.Model.DeviceModel;
import com.myappsun.ding.Model.MachineModel;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Ding Device Checker for Devices witn Android SDK >= 21
 * (Wifi and Becon)
 */
@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
@SuppressWarnings("unchecked")
public class DevieCheckerNew extends AsyncTask<Void, Void, Boolean> {

    private Context mContext;
    public DeviceCheckerNewListener deligate = null;
    //private DeviceModel deviceModel;

    private BluetoothAdapter mBluetoothAdapter;
    private int REQUEST_ENABLE_BT = 1;
    private Handler mHandler;
    private static final long SCAN_PERIOD = 10000;
    private BluetoothLeScanner mLEScanner;
    private ScanSettings settings;
    private List<ScanFilter> filters;
    private BluetoothGatt mGatt;
    private Activity mActivity;

    private ArrayList<MinewBeacon> mInRangeMinewBeacons = new ArrayList();
    private ArrayList<MinewBeacon> mNewMinewBeaconList = new ArrayList();
    public static List<MinewBeacon> scannedBeacons = new ArrayList<>();
    public static List<MinewBeacon> inRangeBeacons = new ArrayList<>();

    private boolean findBeacon = false;

    private boolean isWifiConnect;
    String sendError = "DeviceCheckerNewClass:", wName = "", bName = "";
    List<MachineModel> machines;
    MachineModel findMachine;

    public DevieCheckerNew(Activity activity, Context ctx) {
        mActivity = activity;
        mContext = ctx;
        machines = DingApplication.getInstance().getMachines();
        /*deviceModel.setDeviceName("AppSun_11395");
        deviceModel.setUuid("74278bda-b644-4520-8f0c-720eaf059935");
        deviceModel.setMajor("1359");
        deviceModel.setMinor("5959");*/
        mHandler = new Handler();

        final BluetoothManager bluetoothManager;
        bluetoothManager = (BluetoothManager) mContext.getSystemService(Context.BLUETOOTH_SERVICE);
        mBluetoothAdapter = bluetoothManager.getAdapter();

    }

    @Override
    protected Boolean doInBackground(Void... params) {
        try {
            if (Build.VERSION.SDK_INT >= 21) {
                try {
                    mLEScanner = mBluetoothAdapter.getBluetoothLeScanner();
                } catch (Exception ex) {
                    sendError = sendError + ",Somthing wrong with BluetoothLeScanner";
                    Log.d("blutootherror", ex.getMessage());
                }

                settings = new ScanSettings.Builder()
                        .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                        .build();
                filters = new ArrayList<ScanFilter>();
            }
            scanLeDevice(true);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }


    private void scanLeDevice(final boolean enable) {
        if (enable) {
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (Build.VERSION.SDK_INT < 21) {
                            mBluetoothAdapter.stopLeScan(mLeScanCallback);
                        } else {
                            mLEScanner.stopScan(mScanCallback);
                        }
                        if (mBluetoothAdapter != null && mBluetoothAdapter.isEnabled()) {
                            scanLeDevice(false);
                        }
                        if (mGatt != null) {
                            mGatt.close();
                            mGatt = null;
                        }
                        if (!findBeacon) {
                            sendError = sendError + ",Device OS < 21 and not has LEScan";
                            deligate.getDeviceCheckNewResult("notinrange", true, "notinrangebeacon", sendError + ",WifiName:" +
                                    wName + ",BLENames:" + bName,findMachine);
                        }
                    } catch (Exception ex) {
                        sendError = sendError + ",Device OS < 21 and not has LEScan";
                        deligate.getDeviceCheckNewResult("notinrange", true, "notinrangebeacon", sendError + ",WifiName:" +
                                wName + ",BLENames:" + bName,findMachine);
                    }

                }
            }, SCAN_PERIOD);
            try {
                if (Build.VERSION.SDK_INT < 21) {
                    mBluetoothAdapter.startLeScan(mLeScanCallback);
                } else {
                    mLEScanner.startScan(filters, settings, mScanCallback);
                }
            } catch (Exception ex) {
                if (ex.getMessage() != null)
                    sendError = sendError + "," + ex.getMessage();
                else
                    sendError = sendError + ",UnknownErrpr";
                deligate.getDeviceCheckNewResult("notinrange", true, "notinrangebeacon", sendError + ",WifiName:" +
                        wName + ",BLENames:" + bName,findMachine);
            }

        } else {
            try {
                if (Build.VERSION.SDK_INT < 21) {
                    mBluetoothAdapter.stopLeScan(mLeScanCallback);
                } else {
                    mLEScanner.stopScan(mScanCallback);
                }
            } catch (Exception ex) {
                if (ex.getMessage() != null)
                    sendError = sendError + "," + ex.getMessage();
                else
                    sendError = sendError + ",UnknownErrpr";
                deligate.getDeviceCheckNewResult("notinrange", true, "notinrangebeacon", sendError + ",WifiName:" +
                        wName + ",BLENames:" + bName,findMachine);
            }

        }
    }


    private ScanCallback mScanCallback = new ScanCallback() {

        @Override
        public void onScanResult(int callbackType, ScanResult result) {

            //Log.i("callbackType", String.valueOf(callbackType));
            //Log.i("result", result.toString());

            /*try {

                JSONObject var3 = ConvertByteToJson.ConvertByteToJson(result.getScanRecord().getBytes());
                String var4 = var3.getString("serviceData");
                addDevice(result.getDevice(), result.getRssi(), result.getScanRecord().getBytes());
            } catch (Exception ex) {
                ex.printStackTrace();
            }*/
            addDevice(result.getDevice(), result.getRssi(), result.getScanRecord().getBytes());
            //BluetoothDevice btDevice = result.getDevice();
            //connectToDevice(btDevice);
        }

        private void addDevice(BluetoothDevice var1, int var2, byte[] var3) {
            boolean var4 = false;
            Iterator var5 = mInRangeMinewBeacons.iterator();

            com.minew.beacon.a var7;
            String var11;
            String var12;
            String var13;
            String var14;
            byte[] var19;
            while (var5.hasNext()) {
                MinewBeacon var6 = (MinewBeacon) var5.next();
                var7 = (com.minew.beacon.a) var6;
                String var8 = var7.d();
                String var9 = var7.c();
                JSONObject var10 = ConvertByteToJson.ConvertByteToJson(var3);
                var11 = null;
                var12 = "0";
                var13 = "0";

                try {
                    var14 = var10.getString("manufacturerData");
                    if (var14 != null && var14.length() == 50) {
                        var12 = Integer.parseInt(var14.substring(40, 44), 16) + "";
                        var13 = Integer.parseInt(var14.substring(44, 48), 16) + "";
                    }
                } catch (JSONException var27) {
                    var27.printStackTrace();
                }
                if (var8 != null && var9 != null) {
                    if (var8.equals(var12) && var9.equals(var13) && var7.b().equals(var1.getAddress())) {
                        try {
                            var7.a((float) var2);
                            var14 = var1.getName();
                            if (var14 == null || "".equals(var14)) {
                                var14 = "N/A";
                            }

                            var7.e(var14);
                            String var15 = var10.getString("manufacturerData");
                            if (var15 != null && var15.length() == 50) {
                                var7.b(this.formatUUID(var15.substring(8, 40)));
                                var7.c(Integer.parseInt(var15.substring(40, 44), 16) + "");
                                var7.d(Integer.parseInt(var15.substring(44, 48), 16) + "");
                            }

                            var7.a(true);
                            long var16 = System.currentTimeMillis();
                            var7.a(var16);
                            if (var11 != null && !"".equals(var11)) {
                                var7.a(this.getBattery(var11));
                            }

                            String var18;
                            if (var11 != null && !"".equals(var11) && var11.startsWith("E1FF") && var11.length() == 34) {
                                var18 = var11.substring(26, 30);
                                var19 = ConvertByteToJson.a(var18);
                                byte[] var20 = new byte[]{var19[0], var19[1], (byte) 0, (byte) 0};
                                int var21 = ConvertByteToJson.a(var20, 0);
                                String var22 = var11.substring(30, 34);
                                byte[] var23 = ConvertByteToJson.a(var22);
                                byte[] var24 = new byte[]{var23[0], var23[1], (byte) 0, (byte) 0};
                                int var25 = ConvertByteToJson.a(var24, 0);
                                var7.b((float) var21 / 10.0F);
                                var7.c((float) var25 / 10.0F);
                                var7.a(Integer.parseInt(var11.substring(14, 16), 16));
                            }

                            if (var11 != null && !"".equals(var11) && (var11.startsWith("A5FD") || var11.startsWith("81AB")) && var11.length() >= 18) {
                                var18 = var11.substring(14);
                            }
                        } catch (Exception var29) {
                            var29.printStackTrace();
                        }

                        var4 = true;
                        break;
                    }
                }

            }

            if (!var4) {
                new JSONObject();
                JSONObject var30 = ConvertByteToJson.ConvertByteToJson(var3);
                var7 = new com.minew.beacon.a();
                var7.a((float) var2);
                long var31 = System.currentTimeMillis();
                var7.a(var31);
                var7.a(var1.getAddress());
                String var32 = var1.getName();
                if (var32 == null || "".equals(var32)) {
                    var32 = "N/A";
                }

                var7.e(var32);
                var7.a(true);

                try {
                    var11 = var30.getString("manufacturerData");
                    if (var11 != null && var11.length() == 50) {
                        var7.b(this.formatUUID(var11.substring(8, 40)));
                        var7.c(Integer.parseInt(var11.substring(40, 44), 16) + "");
                        var7.d(Integer.parseInt(var11.substring(44, 48), 16) + "");
                    }

                    var12 = var30.getString("serviceData");
                    if (var12 != null && !"".equals(var12)) {
                        var7.a(this.getBattery(var12));
                    }

                    if (var12 != null && !"".equals(var12) && var12.startsWith("E1FF")) {
                        //Log.e("tag", var12);
                        if (var12.length() == 34) {
                            var13 = var12.substring(26, 30);
                            byte[] var34 = ConvertByteToJson.a(var13);
                            byte[] var35 = new byte[]{var34[0], var34[1], (byte) 0, (byte) 0};
                            int var36 = ConvertByteToJson.a(var35, 0);
                            String var17 = var12.substring(30, 34);
                            byte[] var37 = ConvertByteToJson.a(var17);
                            var19 = new byte[]{var37[0], var37[1], (byte) 0, (byte) 0};
                            int var38 = ConvertByteToJson.a(var19, 0);
                            var7.b((float) var36 / 10.0F);
                            var7.c((float) var38 / 10.0F);
                            var7.a(Integer.parseInt(var12.substring(14, 16), 16));
                        }
                    }

                    if (var12 != null && !"".equals(var12) && (var12.startsWith("A5FD") || var12.startsWith("81AB")) && var12.length() >= 18) {
                        var13 = var12.substring(14);
                    }

                    int var33 = 0;

                    try {
                        var14 = var30.getString("txPowerLevel");
                        var33 = Integer.parseInt(var14, 16);
                    } catch (NumberFormatException var26) {
                        var26.printStackTrace();
                    }

                    var7.b(var33);
                } catch (JSONException ex) {
                    ex.printStackTrace();
                }

                mInRangeMinewBeacons.add(var7);
                mNewMinewBeaconList.add(var7);
                scannedBeacons.add(var7);
                findMachine = checkBeaconDevice(var7);
                if (findMachine != null){
//                    checkWiFi();
                    deligate.getDeviceCheckNewResult("", false, "", sendError + ",WifiBSSIDName:" +
                            wName + ",BLENames:" + bName,findMachine);
                }
            }

        }


        private String formatUUID(String var1) {
            return var1.length() < 32 ? var1 : var1.substring(0, 8) + '-' + var1.substring(8, 12) + '-' + var1.substring(12, 16) + '-' + var1.substring(16, 20) + '-' + var1.substring(20, 32);
        }

        private int getBattery(String var1) {
            return var1.length() >= 6 ? Integer.parseInt(var1.substring(4, 6), 16) : 0;
        }

        @Override
        public void onBatchScanResults(List<ScanResult> results) {
            for (ScanResult sr : results) {
                //Log.i("ScanResult - Results", sr.toString());
            }
        }

        @Override
        public void onScanFailed(int errorCode) {
            sendError = sendError + ",Scan Failed " + errorCode;
            //Log.e("Scan Failed", "Error Code: " + errorCode);
        }
    };
    private MachineModel checkBeaconDevice(com.minew.beacon.a var7){
        if (machines != null && machines.size() > 0){
            for (int i = 0; i<machines.size();i++){
                if (machines.get(i).getDevice_id() != null && machines.get(i).getUuid() != null){
                    DeviceModel bModel = new DeviceModel(machines.get(i).getDevice_id(),
                            machines.get(i).getMajor(),machines.get(i).getMinor(),machines.get(i).getUuid());
                    if (check(bModel,var7)){
                        return machines.get(i);
                    }
                }
            }
        }
        return null;
    }

    private boolean check(DeviceModel beacon,com.minew.beacon.a var7){
        try {
            String namevar = var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue();
            if (beacon.getName() != null && !beacon.getName().isEmpty() &&
                    namevar != null && !namevar.isEmpty() && !namevar.equalsIgnoreCase("N/A")) {

                if (var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_UUID).getStringValue().equalsIgnoreCase(beacon.getUuid())
                        && var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Major).getStringValue().equals(beacon.getMajor())
                        && var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Minor).getStringValue().equals(beacon.getMinor())
                        && var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue().equals(beacon.getName())) {
                                 /*
                                && var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue().equals(deviceModel.getName())
                                */
                    findBeacon = true;
                    if (Build.VERSION.SDK_INT < 21) {
                        mBluetoothAdapter.stopLeScan(mLeScanCallback);
                    } else {
                        mLEScanner.stopScan(mScanCallback);
                    }
                    if (mBluetoothAdapter != null && mBluetoothAdapter.isEnabled()) {
                        scanLeDevice(false);
                    }
                    if (mGatt != null) {
                        mGatt.close();
                        mGatt = null;
                    }
                    return true;
                }
                bName = bName + var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue();
            } else {
                if (var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_UUID).getStringValue().equalsIgnoreCase(beacon.getUuid())
                        && var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Major).getStringValue().equals(beacon.getMajor())
                        && var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Minor).getStringValue().equals(beacon.getMinor())) {

                    findBeacon = true;
                    if (Build.VERSION.SDK_INT < 21) {
                        mBluetoothAdapter.stopLeScan(mLeScanCallback);
                    } else {
                        mLEScanner.stopScan(mScanCallback);
                    }
                    if (mBluetoothAdapter != null && mBluetoothAdapter.isEnabled()) {
                        scanLeDevice(false);
                    }
                    if (mGatt != null) {
                        mGatt.close();
                        mGatt = null;
                    }
                    return true;
                }
                bName = bName + var7.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_UUID).getStringValue();
            }

        } catch (Exception e) {
            if (e.getMessage() != null) {
                sendError = sendError + e.getMessage();
            } else {
                sendError = sendError + "UnknownError";
            }
            e.printStackTrace();
        }
        return false;
    }
    private void checkWiFi() {
        /*SaveLocalData data = new SaveLocalData(DingApplication.getInstance().getContext());
        if (data.getFCMBooleanValue(PrefKeyName.WIFI_CHECK.toString())) {*/
        AntennasModel model = new AntennasModel(findMachine.getPassword(),findMachine.getBssid(),findMachine.getSsid());
        if (wifiChecked()) {
            String networkBSSID = "";
            networkBSSID = model.getBssid();
            WifiManager wifiMa = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
            wifiMa.startScan();


            for (int c = 0; c < 10; c++) {
                Calendar cal = Calendar.getInstance(Locale.US);
                long startTime = cal.getTimeInMillis();
                long dif = 0;
                wifiMa.startScan();
                while (dif < 500) {
                    Calendar cal2 = Calendar.getInstance(Locale.US);
                    long endTime = cal2.getTimeInMillis();
                    dif = endTime - startTime;
                }


                List<android.net.wifi.ScanResult> lsi = wifiMa.getScanResults();
                for (android.net.wifi.ScanResult j : lsi) {
                    wName = wName + "," + j.BSSID;
                    if (j.BSSID.equals(networkBSSID)) {

                        if (!isWifiConnect) {
                            WifiManager myWifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
                            myWifiManager.setWifiEnabled(false);
                        }
                        deligate.getDeviceCheckNewResult("", false, "", sendError + ",WifiBSSIDName:" +
                                wName + ",BLENames:" + bName,findMachine);
                        return;
                    }

                }

            }
            sendError = sendError + ",Can not find Wifi";

                /*int counter = data.getIntegerValue(PrefKeyName.WIFI_ERROR_COUNTER.toString());
                if (counter == -1) {
                    counter = 1;
                } else {
                    counter = counter + 1;
                }
                data.setIntegerValue(PrefKeyName.WIFI_ERROR_COUNTER.toString(), counter);
                //Log.d("WIFICOUNTER",String.valueOf(counter));
                if (counter >= 12) {
                    data.setBooleanValue(PrefKeyName.WIFI_CHECK.toString(), false);
                }*/
            deligate.getDeviceCheckNewResult("notinrange", true, "notinrangewifi", sendError + ",WifiName:" +
                    wName + ",BLENames:" + bName,findMachine);
            /*}else{
                deligate.getCheckResult("notinrange", true, "notinrangewifi", sendError + ",WifiName:" +
                        wName + ",BLENames:" + bName);
            }*/

        } else {
            deligate.getDeviceCheckNewResult("", false, "", sendError + ",WifiBSSIDName:" +
                    wName + ",BLENames:" + bName,findMachine);
        }

    }

    private boolean wifiChecked() {
        WifiManager myWifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        isWifiConnect = myWifiManager.isWifiEnabled();
        if (!isWifiConnect) {
            myWifiManager.setWifiEnabled(true);
        }

        while (!myWifiManager.isWifiEnabled()) {
        }
        Calendar cal = Calendar.getInstance(Locale.US);
        long st = cal.getTimeInMillis();
        long dif = 0;
        while (dif < 2000) {
            Calendar cal2 = Calendar.getInstance(Locale.US);
            long en = cal2.getTimeInMillis();
            dif = en - st;
        }
        return true;
    }

    private BluetoothAdapter.LeScanCallback mLeScanCallback =
            new BluetoothAdapter.LeScanCallback() {
                @Override
                public void onLeScan(final BluetoothDevice device, int rssi,
                                     byte[] scanRecord) {
                    mActivity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            //Log.i("onLeScan", device.toString());
                            //connectToDevice(device);
                        }
                    });
                }
            };

    public void connectToDevice(BluetoothDevice device) {
        if (mGatt == null) {
            mGatt = device.connectGatt(mContext, false, gattCallback);
            scanLeDevice(false);// will stop after first device detection
        }
    }

    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            //Log.i("onConnectionStateChange", "Status: " + status);
            switch (newState) {
                case BluetoothProfile.STATE_CONNECTED:
                    //Log.i("gattCallback", "STATE_CONNECTED");
                    gatt.discoverServices();
                    break;
                case BluetoothProfile.STATE_DISCONNECTED:
                    //Log.e("gattCallback", "STATE_DISCONNECTED");
                    break;
                default:
                    //Log.e("gattCallback", "STATE_OTHER");
            }

        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            List<BluetoothGattService> services = gatt.getServices();
            //Log.i("onServicesDiscovered", services.toString());
            gatt.readCharacteristic(services.get(1).getCharacteristics().get
                    (0));
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt gatt,
                                         BluetoothGattCharacteristic
                                                 characteristic, int status) {
            //Log.i("onCharacteristicRead", characteristic.toString());
            gatt.disconnect();
        }
    };
}
