package com.myappsun.ding.Utils;

import android.content.Context;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.util.Log;

import com.minew.beacon.BeaconValueIndex;
import com.minew.beacon.BluetoothState;
import com.minew.beacon.MinewBeacon;
import com.minew.beacon.MinewBeaconManager;
import com.minew.beacon.MinewBeaconManagerListener;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Model.AntennasModel;
import com.myappsun.ding.Model.DeviceModel;
import com.myappsun.ding.Model.MachineModel;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Created by APPSUN101 on 2017-04-05.
 */

public class DeviceChecker extends AsyncTask<Void, Void, Boolean> {
    private Context mContext;
    public DeviceCheckerNewListener deligate = null;
    private MinewBeaconManager mMinewBeaconManager;
    private boolean isWifiConnect;
    MachineModel findModel;
    private int scanCount = 0;
    String sendError = "DeviceCheckerClass:", wName = "", bName = "";
    List<MachineModel> machines;
    DeviceModel beaconModel;
    AntennasModel antennasModel;
    public DeviceChecker(Context ctx) {
        mContext = ctx;
        machines = DingApplication.getInstance().getMachines();
        /*deviceModel.setDeviceName("AppSun_11395");
        deviceModel.setUuid("74278bda-b644-4520-8f0c-720eaf059935");
        deviceModel.setMajor("1359");
        deviceModel.setMinor("5959");*/
        initManager();
    }

    @Override
    protected Boolean doInBackground(Void... params) {

        checkBluetooth();
        initListener();
        try {
            mMinewBeaconManager.startScan();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }


    private void checkBluetooth() {
        BluetoothState bluetoothState = mMinewBeaconManager.checkBluetoothState();
        switch (bluetoothState) {
            case BluetoothStateNotSupported:
                sendError = sendError + ",BluetoothStateNotSupported";
                deligate.getDeviceCheckResult("blenotsupport", true, "blenotsupport", sendError + ",WifiName:" +
                        wName + ",BLENames:" + bName, findModel);
                break;
            case BluetoothStatePowerOff:
                sendError = sendError + ",BluetoothStatePowerOff";
                deligate.getDeviceCheckResult("bleoff", true, "bleoff", sendError + ",WifiName:" +
                        wName + ",BLENames:" + bName, findModel);
                break;
            case BluetoothStatePowerOn:
                break;
        }
    }

    private void initManager() {
        mMinewBeaconManager = MinewBeaconManager.getInstance(mContext);

    }

    private void initListener() {


        mMinewBeaconManager.setDeviceManagerDelegateListener(new MinewBeaconManagerListener() {

            @Override
            public void onAppearBeacons(List<MinewBeacon> minewBeacons) {

            }

            @Override
            public void onDisappearBeacons(List<MinewBeacon> minewBeacons) {

            }

            @Override
            public void onRangeBeacons(List<MinewBeacon> minewBeacons) {
                /*Collections.sort(minewBeacons, comp);
                mAdapter.setData(minewBeacons);*/

                for (int i = 0; i < minewBeacons.size(); i++) {
                    findModel = checkBeaconDevice(minewBeacons.get(i));
                    if (findModel != null){
//                        checkWiFi();
                        deligate.getDeviceCheckResult("", false, "", sendError + ",WifiBSSIDName:" +
                                wName + ",BLENames:" + bName,findModel);
                    }
                }

                scanCount = scanCount + 1;
                if (scanCount > 5) {
                    if (mMinewBeaconManager != null) {
                        mMinewBeaconManager.stopScan();
                        mMinewBeaconManager.setDeviceManagerDelegateListener(null);
                        mMinewBeaconManager = null;
                    }
                    sendError = sendError + ",Beacon Not find";
                    deligate.getDeviceCheckResult("notinrange", true, "notinrangebeacon", sendError + ",WifiName:" +
                            wName + ",BLENames:" + bName,findModel);
                }
                if (mMinewBeaconManager != null) {

                    Calendar cal = Calendar.getInstance(Locale.US);
                    long startTime = cal.getTimeInMillis();
                    long dif = 0;
                    while (dif < 100) {
                        Calendar cal2 = Calendar.getInstance(Locale.US);
                        long endTime = cal2.getTimeInMillis();
                        dif = endTime - startTime;
                    }
                    mMinewBeaconManager.stopScan();
                    checkBluetooth();
                    initListener();
                    mMinewBeaconManager.startScan();
                }

            }

            @Override
            public void onUpdateState(BluetoothState state) {
                switch (state) {
                    case BluetoothStatePowerOn:
                        break;
                    case BluetoothStatePowerOff:
                        break;
                }
            }
        });
    }

    private MachineModel checkBeaconDevice(MinewBeacon minewBeacons) {
        if (machines != null && machines.size() > 0) {
            for (int i = 0; i < machines.size(); i++) {
                if (machines.get(i).getDevice_id() != null && machines.get(i).getUuid() != null) {
                    DeviceModel bModel = new DeviceModel(machines.get(i).getDevice_id(),
                            machines.get(i).getMajor(),machines.get(i).getMinor(),machines.get(i).getUuid());
                    if (check(bModel, minewBeacons)) {
                        return machines.get(i);
                    }
                }
            }
        }
        return null;
    }

    private boolean check(DeviceModel beacon, MinewBeacon minewBeacons) {
        if (beacon.getName() != null && !beacon.getName().isEmpty()) {
            try {
                Log.d("Becon Name", minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue());
                bName = bName + "," + minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue();
                if (minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue().toUpperCase().contains("N/A")) {
                    beacon.setName((minewBeacons).getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue());
                }
                if (minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_UUID) == null) {
                    Log.d("Becon Name", "UUOD IS NULL");
                }
                if (minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Major) == null) {
                    Log.d("Becon Name", "MAJOR IS NULL");
                }
                if (minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Minor) == null) {
                    Log.d("Becon Name", "MINOR IS NULL");
                }
                if (minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue().equals(beacon.getName()) &&
                        minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_UUID).getStringValue().equalsIgnoreCase(beacon.getUuid())
                        && minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Major).getStringValue().equals(beacon.getMajor())
                        && minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Minor).getStringValue().equals(beacon.getMinor())
                ) {
                    mMinewBeaconManager.stopScan();
                    mMinewBeaconManager.setDeviceManagerDelegateListener(null);
                    mMinewBeaconManager = null;
                    return true;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else {
            try {
                Log.d("Becon Name", minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Name).getStringValue());
                bName = bName + "," + minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_UUID).getStringValue();
                if (minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_UUID).getStringValue().equalsIgnoreCase(beacon.getUuid())
                        && minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Major).getStringValue().equals(beacon.getMajor())
                        && minewBeacons.getBeaconValue(BeaconValueIndex.MinewBeaconValueIndex_Minor).getStringValue().equals(beacon.getMinor())) {
                    mMinewBeaconManager.stopScan();
                    mMinewBeaconManager.setDeviceManagerDelegateListener(null);
                    mMinewBeaconManager = null;
                    return true;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return false;
    }

    private void checkWiFi() {
        //SaveLocalData data = new SaveLocalData(DingApplication.getInstance().getContext());
        //if (data.getFCMBooleanValue(PrefKeyName.WIFI_CHECK.toString())) {
        if (wifiChecked()) {
            String networkBSSID = findModel.getBssid();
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


                List<ScanResult> lsi = wifiMa.getScanResults();
                for (android.net.wifi.ScanResult j : lsi) {
                    wName = wName + "," + j.BSSID;
                    if (j.BSSID.equals(networkBSSID)) {

                        if (!isWifiConnect) {
                            WifiManager myWifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
                            myWifiManager.setWifiEnabled(false);
                        }
                        deligate.getDeviceCheckResult("", false, "", sendError + ",WifiBSSIDName:" +
                                wName + ",BLENames:" + bName,findModel);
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
                Log.d("WIFICOUNTER", String.valueOf(counter));
                if (counter >= 12) {
                    data.setBooleanValue(PrefKeyName.WIFI_CHECK.toString(), false);
                }*/
        }

        deligate.getDeviceCheckResult("notinrange", true, "notinrangewifi", sendError + ",WifiName:" +
                wName + ",BLENames:" + bName,findModel);
        /*}else {
            deligate.getCheckResult("", false, "", sendError + ",WifiBSSIDName:" +
                    wName + ",BLENames:" + bName);
        }*/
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
}
