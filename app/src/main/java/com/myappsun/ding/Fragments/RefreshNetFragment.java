package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GetNetChecker;
import com.myappsun.ding.Utils.NetChecker;

/**
 * Created by APPSUN101 on 2017-03-25.
 */

public class RefreshNetFragment extends Fragment implements  GetNetChecker {
    CatLoadingView mView;
    String messageError = "";
    NetChecker checker;
    TextView txt,txt2;

    public static final RefreshNetFragment newInstance(String message)
    {
        RefreshNetFragment f = new RefreshNetFragment();
        Bundle bdl = new Bundle(1);
        bdl.putString("message", message);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments().get("message") != null && !getArguments().get("message").toString().isEmpty()){
            messageError = getArguments().get("message").toString();
        }

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.refresh_net, container, false);
        mView = new CatLoadingView();
        Log.d("ContextStatus","RefreshNetFragment");
        /*checkNet();*/
        ImageButton rootLayout = (ImageButton)v.findViewById(R.id.progress);
        rootLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkNet();
            }
        });
        txt = (TextView)v.findViewById(R.id.error_message);
        txt2 = (TextView)v.findViewById(R.id.below_txt);
        AppHelper.changeFont(v);
        return v;
    }

    private void checkNet() {
        if (!mView.isAdded())
        mView.show(getActivity().getSupportFragmentManager(), "");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            checker = new NetChecker();
            checker.deligate = this;
            //checker.mContext = getActivity().getApplicationContext();
            checker.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
        } else {

            checker = new NetChecker();
            checker.deligate = this;
            //checker.mContext = getActivity().getApplicationContext();
            checker.execute();
        }
    }

    @Override
    public void resultNetStatus(boolean netState, String message) {
        try{
            if (mView != null && !mView.isAdded() && mView.isVisible())
                mView.dismiss();
        }catch (Exception ex){
            ex.printStackTrace();
        }

        if (netState && message.isEmpty()){
            txt.setText("");
            txt2.setVisibility(View.VISIBLE);
            AppHelper.isNet = false;
            Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(mainIntent);
        }else{
            txt2.setVisibility(View.INVISIBLE);
            txt.setText(message);
        }
    }

}
