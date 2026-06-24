package com.myappsun.ding.Utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;

import com.myappsun.ding.DingApplication;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

/**
 * Created by APPSUN101 on 2017-03-07.
 */

public class InternetChecker extends AsyncTask<Void, Void, Boolean> {
    public GetInternetStatus deligate = null;
    public Context mContext;
    private int counter = 0;
    @Override
    protected Boolean doInBackground(Void... params) {

        if (checkNetWork()) {

            boolean state;
            do{
                state = checkUrl();
            }while (counter < 5 && !state);
            return state;
        }else{
            return false;
        }
    }
    private boolean checkUrl(){
        counter = counter + 1;
        try {
            if (DingApplication.getInstance().getBaseUrl(0).contains("https")){
                HttpsURLConnection urlc = (HttpsURLConnection) (new URL(DingApplication.getInstance().getBaseUrl(0)).openConnection());
                urlc.setRequestProperty("User-Agent", "Test");
                urlc.setRequestProperty("Connection", "close");
                urlc.setConnectTimeout(5000);
                urlc.setReadTimeout(5000);
                urlc.connect();
                return (urlc.getResponseCode() == 200);
            }else{
                HttpURLConnection urlc = (HttpURLConnection) (new URL(DingApplication.getInstance().getBaseUrl(0)).openConnection());
                urlc.setRequestProperty("User-Agent", "Test");
                urlc.setRequestProperty("Connection", "close");
                urlc.setConnectTimeout(5000);
                urlc.setReadTimeout(5000);
                urlc.connect();
                return (urlc.getResponseCode() == 200);
            }


        } catch (IOException e) {
            e.printStackTrace();
            return false;

        }
    }
    @Override
    protected void onPostExecute(Boolean result) {
        deligate.resultNetStatus(result);
        super.onPostExecute(result);
    }
    private boolean checkNetWork() {
        ConnectivityManager cm = (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return (netInfo != null && netInfo.isConnectedOrConnecting());
    }

}
