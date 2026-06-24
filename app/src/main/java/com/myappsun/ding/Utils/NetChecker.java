package com.myappsun.ding.Utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.R;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Created by APPSUN101 on 2017-03-07.
 */

public class NetChecker extends AsyncTask<Void, Void, Boolean> {
    public GetNetChecker deligate = null;
    private String errorMsg = "";

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++//
    @Override
    protected Boolean doInBackground(Void... params) {

        if (checkNetWork()) {

            boolean state = false;

            /*try {
                HttpURLConnection urlc = (HttpURLConnection) (new URL(DingApplication.getCheckUrl2()).openConnection());
                urlc.setRequestProperty("User-Agent", "Test");
                urlc.setRequestProperty("Connection", "close");
                urlc.setConnectTimeout(1500);
                urlc.setReadTimeout(1500);
                urlc.connect();
                state = (urlc.getResponseCode() == 200);
                if (!state) {
                    errorMsg = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                }
            } catch (IOException e) {
                state = false;
                errorMsg = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
                e.printStackTrace();
            }
            if (state) {*/
                try {
                    HttpURLConnection urlc = (HttpURLConnection) (new URL(DingApplication.getInstance().getBaseUrl(0)).openConnection());
                    urlc.setRequestProperty("User-Agent", "Test");
                    urlc.setRequestProperty("Connection", "close");
                    urlc.setConnectTimeout(1500);
                    urlc.setReadTimeout(1500);
                    urlc.connect();
                    state = (urlc.getResponseCode() == 200);
                    if (!state) {
                        errorMsg = DingApplication.getInstance().getContext().getResources().getString(R.string.server_error_message);
                    }
                } catch (IOException e) {
                    state = false;
                    errorMsg = DingApplication.getInstance().getContext().getResources().getString(R.string.server_error_message);
                    e.printStackTrace();
                }
//            }

            return state;
        } else {
            errorMsg = DingApplication.getInstance().getContext().getResources().getString(R.string.check_net_msg);
            return false;
        }
    }

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++//
    @Override
    protected void onPostExecute(Boolean result) {
        deligate.resultNetStatus(result, errorMsg);
        super.onPostExecute(result);
    }

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++//
    private boolean checkNetWork() {
        ConnectivityManager cm = (ConnectivityManager) DingApplication.getInstance().getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return (netInfo != null && netInfo.isConnectedOrConnecting());
    }
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++//

}
