package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class BuyDingFragment  extends Fragment {
    private CatLoadingView mView;
    private AppCompatActivity mActivity;

    public static final BuyDingFragment newInstance()
    {
        BuyDingFragment f = new BuyDingFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.buy_ding_fragment, container, false);
        mActivity = (AppCompatActivity)getActivity();

        AppHelper.changeFont(v);
        mView = new CatLoadingView();
        AppCompatButton ticketBtn = (AppCompatButton)v.findViewById(R.id.insert_ticket);
        ticketBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!mView.isAdded())
                     mView.show(mActivity.getSupportFragmentManager(), "");
                if (isAdded()){
                    RegisterControler.sendSupportMessge((error, message) -> {
                        try{
                            mView.dismiss();
                            if (error){
                                if (message.contains("toserror")){
                                    Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                    mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                                    mainIntent.putExtra("toserror","true");
                                    startActivity(mainIntent);
                                }else if (message.contains("logout")) {
                                    AppHelper.clearData();
                                    Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    intent.putExtra("EXIT", true);
                                    startActivity(intent);
                                }else if (message.contains("resetnodes")) {
                                    Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                    mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(mainIntent);
                                }else{
                                    Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                }
                            }else{
                                Toast.makeText(mActivity.getApplicationContext(), getResources().getString(R.string.buy_request_send_msg), Toast.LENGTH_SHORT).show();
                            }
                        }catch (Exception ex){
                            ex.printStackTrace();
                        }

                    });
                }

            }
        });

        AppCompatButton websiteBtn = (AppCompatButton)v.findViewById(R.id.connect_website);
        websiteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(DingApplication.getInstance().getBuyUrl()));
                startActivity(browserIntent);
            }
        });

        ImageView callPhone = (ImageView) v.findViewById(R.id.call_phone);
        callPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.setData(Uri.parse("tel:" + "02172089000"));
                /*if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getActivity().getApplicationContext(), "شما اجازه استفاده از این قابلیت را برای برنامه قبول نکرده اید.", Toast.LENGTH_SHORT).show();
                }*/
                mActivity.startActivity(intent);
            }
        });
        return v;

    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        super.onPause();
    }

}
