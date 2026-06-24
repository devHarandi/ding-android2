package com.myappsun.ding.Fragments;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.myappsun.ding.R;

/**
 * Created by APPSUN101 on 2017-02-21.
 */

public class SplashFragment  extends Fragment {

    public static final SplashFragment newInstance()
    {
        SplashFragment f = new SplashFragment();
        return f;
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.splash_fragment, container, false);
        Log.d("ContextStatus","SplashFragment");
        return v;
    }
}
