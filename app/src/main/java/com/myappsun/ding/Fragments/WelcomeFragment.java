package com.myappsun.ding.Fragments;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.myappsun.ding.Enums.RegisteFragmentsEnum;
import com.myappsun.ding.MainActivity;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class WelcomeFragment extends Fragment {

    public static final WelcomeFragment newInstance()
    {
        WelcomeFragment f = new WelcomeFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.welcome_fragment, container, false);
        AppHelper.changeFont(v);
        Log.d("ContextStatus","WelcomeFragment");
        ((MainActivity)getActivity()).changeFragment(RegisteFragmentsEnum.GETMOBILE_FRAGMENT,"");
        return v;

    }



}
