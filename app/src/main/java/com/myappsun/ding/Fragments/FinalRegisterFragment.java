package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ConnectDingActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.RegisterDeviceFragmentsEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.SaveLocalData;

/**
 * Created by APPSUN101 on 2017-02-07.
 */

public class FinalRegisterFragment extends Fragment {
    String unitName;
    CatLoadingView mView;

    public static final FinalRegisterFragment newInstance(String name) {
        FinalRegisterFragment f = new FinalRegisterFragment();

        Bundle bdl = new Bundle();
        bdl.putString("unitname", name);
        f.setArguments(bdl);
        return f;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        unitName = getArguments().get("unitname").toString();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.final_register_fragment, container, false);
        AppHelper.changeFont(v);
        mView = new CatLoadingView();

        TextView titleTxt = (TextView)v.findViewById(R.id.title_two);
        String finalMsg = String.format(getActivity().getResources().getString(R.string.add_ding_final),unitName);
        titleTxt.setText(finalMsg);
        AppCompatButton okBtn = (AppCompatButton)v.findViewById(R.id.continue_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ConnectDingActivity)getActivity()).changeFragment(RegisterDeviceFragmentsEnum.RESULT_REGISTER,"");
            }
        });
        return v;
    }

    private void getResultFragment() {
        if (!mView.isAdded())
        mView.show(getActivity().getSupportFragmentManager(), "");
        SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
        RegisterControler.getUserInfo( new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try{
                    if (!error) {
                        SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                        localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                        AppHelper.saveRemonderModel();
                        ((ConnectDingActivity)getActivity()).changeFragment(RegisterDeviceFragmentsEnum.RESULT_REGISTER,"");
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
