package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Enums.EmplyeeFragmentsEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.AuthInfoModel;
import com.myappsun.ding.Model.UserNode;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

/**
 * Created by APPSUN101 on 2017-02-08.
 */

public class EmployeeWaitFragment extends Fragment {
    CatLoadingView mView;
    private boolean sendReq = false;

    public static final EmployeeWaitFragment newInstance() {
        EmployeeWaitFragment f = new EmployeeWaitFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.employee_wait_fragment, container, false);
        AppHelper.changeFont(v);
        mView = new CatLoadingView();
        Log.d("ContextStatus","EmployeeWaitFragment");
        AppCompatButton reCheckBtn = (AppCompatButton) v.findViewById(R.id.continue_btn);
        reCheckBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                SaveLocalData data = new SaveLocalData(getActivity().getApplicationContext());
                final String token = data.getStringValue(PrefKeyName.TOKEN_STRING.toString());
                if (!mView.isAdded())
                    mView.show(getActivity().getSupportFragmentManager(), "");
                if (!sendReq && isAdded()) {
                    sendReq = true;
                    RegisterControler.getUserInfo(new GetRegisterControlerListener() {
                        @Override
                        public void onRegisterResultListener(boolean error, String message) {
                            try {
                                mView.dismiss();
                                if (!error) {
                                    SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                                    localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                                    AppHelper.saveRemonderModel();
                                    CheckResult();
                                } else {
                                    if (message.contains("toserror")) {
                                        Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                        mainIntent.putExtra("toserror", "true");
                                        startActivity(mainIntent);
                                    } else if (message.contains("logout")) {
                                        AppHelper.clearData();
                                        Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                        intent.putExtra("EXIT", true);
                                        startActivity(intent);
                                    } else if (message.contains("resetnodes")) {
                                        Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(mainIntent);
                                    } else {
                                        Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                    }
                                }
                            } catch (Exception ex) {

                            }
                            sendReq = false;
                        }
                    });
                }

            }
        });
        return v;

    }

    private void CheckResult() {
        if (isAdded()) {
            SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
            String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
            AuthInfoModel model = new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class);

            if (!model.isCan_add_node() && model.getNodes().size() > 0) {
                String modelString = new GsonHelper<UserNode>().convertModelToString(model.getNodes().get(0));
                ((EmployeeActivity) getActivity()).changeFragment(EmplyeeFragmentsEnum.ACCEPT_FRAGMENT, modelString);
            }
        }
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        super.onPause();
    }
}
