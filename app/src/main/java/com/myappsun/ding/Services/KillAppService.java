package com.myappsun.ding.Services;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import androidx.annotation.Nullable;
import android.util.Log;

/**
 * Created by APPSUN101 on 2017-04-04.
 */

public class KillAppService extends Service {
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("ClearFromRecentService", "Service Started");
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("ClearFromRecentService", "Service Destroyed");
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Log.e("ClearFromRecentService", "END");
        /*SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        String infoModel = localData.getStringValue(PrefKeyName.User_TYPE.toString());
        try {
            if (localData.getBooleanValue(PrefKeyName.LOGIN_STATE.toString()) &&
                    (infoModel.equals("owner") || infoModel.equals("employee"))) {
                WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                List<WifiConfiguration> list = wifiManager.getConfiguredNetworks();
                String networkSSID = AppHelper.getNodeAntenna().getSsid();
                if (list != null && list.size() > 0) {
                    for (WifiConfiguration i : list) {
                        if (i.SSID != null && i.SSID.equals("\"" + networkSSID + "\"")) {
                            wifiManager.disableNetwork(i.networkId);
                            wifiManager.removeNetwork(i.networkId);
                            wifiManager.saveConfiguration();
                            //wifiManager.reconnect();
                            break;
                        }
                    }
                }

            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }*/
        stopSelf();
    }
}
