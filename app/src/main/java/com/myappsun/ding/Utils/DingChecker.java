package com.myappsun.ding.Utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.util.Log;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Model.MachineModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Ding Device Checker for Devices with Android SDK < 18
 * Just Wifi Checked
 */
public class DingChecker extends AsyncTask<Void, Void, Boolean> {

    private String current = "";
    private String networkSSID = "";
    private String networkBSSID = "";
    private String networkPass = "";
    private WifiManager wifiManagerG;
    private Context mContext;
    public DeviceCheckerNewListener deligate = null;
    private boolean isError = false;
    private String errorMessage = "";
    private boolean isWifiConnect = false;
    private boolean endJob = false;
    private int checkSignalCount = 0;

    private String sendMessage = "DingCheckerClass:";
    private String wName = "";
    int SCAN_TIME = 1;
    List<MachineModel> machines;
    MachineModel findMachin;
    public DingChecker(Context ctx) {
        mContext = ctx;
        wifiManagerG = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        machines = DingApplication.getInstance().getMachines();


    }

    @Override
    protected void onCancelled() {
        isError = true;
        findMachin = null;
        errorMessage = "ناتمام ماندن عملیات";
        sendMessage = " Canceled By User Or Device";
        removeAndReconnect();
        super.onCancelled();
    }


    @Override
    protected Boolean doInBackground(Void... params) {
        //try{
        if (wifiChecked()) {
            for (int i = 0; i < machines.size(); i++) {
                networkSSID = machines.get(i).getSsid();
                networkPass = machines.get(i).getPassword();
                networkBSSID = machines.get(i).getBssid();
                findMachin = machines.get(i);
                WifiManager wifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
                Log.v("برنامه", "wifi is on");

                String ssid = null;
                ConnectivityManager connManager = (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkInfo networkInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                Log.v("برنامه", "get current network start");
                if (networkInfo.isConnected()) {

                    final WifiInfo connectionInfo = wifiManager.getConnectionInfo();
                    if (connectionInfo != null && !connectionInfo.getSSID().isEmpty()) {
                        current = connectionInfo.getSSID();
                    }
                }
                Log.v("برنامه", "get current network end");
                if (!networkPass.isEmpty() || !networkSSID.isEmpty()) {
                /*Log.v("برنامه", networkPass);
                Log.v("برنامه", networkSSID);*/
                    if (networkPass.length() >= 12 && networkBSSID.length() >= 17) {
                        if (wifiConnectReconnect()) {
                            if (checkSignal()) {
                                isError = false;
                                errorMessage = "";
                                removeAndReconnect();
                            } else {
                                conectToNewNetWork();
                            }
                        } else {
                            isError = true;
                            findMachin = null;
                            errorMessage = "Not in range";
                            sendMessage = " Can not Find Wifi SSID";
                            removeAndReconnect();
                        }
                    } else {
                        findMachin = null;
                        isError = true;
                        errorMessage = "Not in range";
                        sendMessage = " Can not Find Wifi SSID";
                        endJob = true;
                    }

                } else {
                    findMachin = null;
                    isError = true;
                    errorMessage = "خطا در پارامترهای ارسالی";
                    sendMessage = " Error in get parameters from server";
                    endJob = true;
                }
            }
        }
        while (!endJob) {

        }
        return true;
    }

    @Override
    protected void onPostExecute(Boolean aBoolean) {
        super.onPostExecute(aBoolean);
        //mContext.unregisterReceiver(mReceiver);
        deligate.getDingCheckResult(errorMessage, isError, "",sendMessage + ",WifiName:" + wName,findMachin);
    }

    private void conectToNewNetWork() {
        Log.v("برنامه", "connect ntwork start");
        if (networkPass.length() >= 12 && networkBSSID.length() >= 17) {
            SCAN_TIME = 5;
            WifiConfiguration conf = new WifiConfiguration();
            conf.SSID = "\"" + networkSSID + "\"";
            conf.BSSID = networkBSSID;
            //conf.BSSID = "49:a7:ef:24:06:2a";
            conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
            //conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
            //conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.NONE);
            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP104);
            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
            conf.preSharedKey = "\"" + networkPass + "\"";

            conf.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
            conf.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
            conf.priority = 59;
            conf.status = WifiConfiguration.Status.DISABLED;

            conf.hiddenSSID = true;

            wifiManagerG.addNetwork(conf);

            wifiManagerG.saveConfiguration();
            if (wifiConnectReconnect()){
                if (checkSignal()){
                    isError = false;
                    errorMessage = "";
                    removeAndReconnect();
                }else{
                    isError = true;
                    findMachin = null;
                    errorMessage = "Not in range";
                    sendMessage = " Can not Find Wifi SSID";
                    removeAndReconnect();
                }
            }else{
                isError = true;
                findMachin = null;
                errorMessage = "Not in range";
                sendMessage = " Can not Find Wifi SSID";
                endJob = true;
            }
        } else {
            isError = true;
            findMachin = null;
            errorMessage = "Not in range";
            sendMessage = " Can not Find Wifi SSID";
            endJob = true;
        }
    }

    private boolean checkWifiConnect(){
        WifiManager wifiMa = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        wifiManagerG.startScan();
        List<ScanResult> scanResults = wifiManagerG.getScanResults();
        if (scanResults != null && scanResults.size() > 0){
            return true;
        }
        return false;
    }
    private boolean checkSignal() {
        checkSignalCount = checkSignalCount + 1;
        boolean result = false;
        //return true;
        Log.v("برنامه", "َشروع اسکن");
        WifiManager wifiMa = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        wifiManagerG.startScan();
        List<ScanResult> scanResults = new ArrayList<>();
        try{
            scanResults = wifiManagerG.getScanResults();
            for (ScanResult i : scanResults) {
                try {
                    if (i.SSID != null &&
                            (i.SSID.equals("\"" + networkSSID + "\"") || i.SSID.equals(networkSSID)) &&
                            i.BSSID.equals(networkBSSID)) {
                        Log.d("findconfig","پیداشد");
                        result = true;
                    }
                    if ((i.SSID == null || i.SSID.isEmpty()) && i.BSSID.equals(networkBSSID)){
                        Log.d("findconfig","پیداشد");
                        result = true;
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        }catch (Exception ex){
            ex.printStackTrace();
        }


        if (checkSignalCount < SCAN_TIME && !result){
            Calendar cal = Calendar.getInstance(Locale.US);
            long startTime = cal.getTimeInMillis();
            long dif = 0;
            while (dif < 20000) {
                Calendar cal2 = Calendar.getInstance(Locale.US);
                long endTime = cal2.getTimeInMillis();
                dif = endTime - startTime;
            }
            result = checkSignal();
        }
        Log.v("برنامه", "لغواسکن برای پایینتر از 17");
        return result;
    }

    private boolean wifiChecked() {
        WifiManager myWifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        isWifiConnect = myWifiManager.isWifiEnabled();
        if (!isWifiConnect) {
            myWifiManager.setWifiEnabled(true);
        }else{
            return true;
        }

        while (!myWifiManager.isWifiEnabled()) {
        }
        Calendar cal = Calendar.getInstance(Locale.US);
        long st = cal.getTimeInMillis();
        long dif = 0;
        while (dif < 10000) {
            Calendar cal2 = Calendar.getInstance(Locale.US);
            long en = cal2.getTimeInMillis();
            dif = en - st;
        }
        return true;
    }

    private boolean wifiConnectReconnect(){
        WifiManager myWifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        Log.d("connectrecon","خاموش روشن");
        if (myWifiManager.isWifiEnabled()) {
            myWifiManager.setWifiEnabled(false);
            while (myWifiManager.isWifiEnabled()) {
            }
            myWifiManager.setWifiEnabled(true);
            while (!myWifiManager.isWifiEnabled()) {
            }
        }else{
            return false;
        }

        while (!checkWifiConnect()){

        }
        return true;
    }

    private void removeAndReconnect() {
        endJob = true;
    }
}
