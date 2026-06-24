package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.SaveLocalData;

/**
 * Created by APPSUN101 on 2017-04-08.
 */

public class SetTelegramPictureFragment extends Fragment {
    CatLoadingView mView;

    public static final SetTelegramPictureFragment newInstance() {
        SetTelegramPictureFragment f = new SetTelegramPictureFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.telegram_photo_check, container, false);
        AppHelper.changeFont(v);
        mView = new CatLoadingView();

        AppCompatButton yesBtn = (AppCompatButton) v.findViewById(R.id.yes_btn);
        yesBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendTelegramStatus(true);
            }
        });

        return v;

    }

    private void sendTelegramStatus(boolean isEnabled){
        SaveLocalData data = new SaveLocalData(getActivity().getApplicationContext());
        if (!mView.isAdded())
        mView.show(getActivity().getSupportFragmentManager(), "");
        RegisterControler.sendTelegramStatus(isEnabled, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try{
                    mView.dismiss();
                    if (!error){
                        Intent splashIntent = new Intent(DingApplication.getInstance().getContext(), SplashActivity.class);
                        splashIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(splashIntent);
                        getActivity().finish();
                    }else{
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
                            getActivity().finish();
                        }

                    }
                }catch (Exception ex){

                }

            }
        });
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        super.onPause();
    }
}
