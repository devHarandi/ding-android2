package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ConnectDingActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Controlers.RegisterDingDeviceControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.RegisterDeviceFragmentsEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.InfoModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

/**
 * Created by APPSUN101 on 2017-02-07.
 */

public class ConfirmInfoFragment extends Fragment {
    private String modelInfo = "";
    private CatLoadingView mView;
    private InfoModel getModel;

    public static final ConfirmInfoFragment newInstance(String model) {
        ConfirmInfoFragment frag = new ConfirmInfoFragment();

        Bundle bdle = new Bundle(1);
        bdle.putString("GETMODELINFO", model);
        frag.setArguments(bdle);
        return frag;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        modelInfo = getArguments().get("GETMODELINFO").toString();
        String k = "";
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.confirm_info_fragment, container, false);
        AppHelper.changeFont(v);
        mView = new CatLoadingView();
        getModel = (new GsonHelper<InfoModel>()).ConvertStringToModel(modelInfo,InfoModel.class);
        ((TextView)v.findViewById(R.id.categgory_txt)).setText(getModel.getCategory());
        ((TextView)v.findViewById(R.id.job_txt)).setText(getModel.getJob());
        ((TextView)v.findViewById(R.id.type_txt)).setText(getModel.getType());

        if (getModel.getType().isEmpty() || getModel.getType() == null){
            v.findViewById(R.id.type_txt).setVisibility(View.GONE);
            v.findViewById(R.id.type_title).setVisibility(View.GONE);
        }else{
            v.findViewById(R.id.type_txt).setVisibility(View.VISIBLE);
            v.findViewById(R.id.type_title).setVisibility(View.VISIBLE);
        }
        ((TextView)v.findViewById(R.id.unitname_txt)).setText(getModel.getUnitName());

        ((TextView)v.findViewById(R.id.yourname_txt)).setText(getModel.getYourName());
        ((TextView)v.findViewById(R.id.yourlastname_txt)).setText(getModel.getYourLastName());
        ((TextView)v.findViewById(R.id.gender_txt)).setText(getModel.getGender());
        if (DingApplication.getInstance().getNodId() > 0){
            v.findViewById(R.id.yourname_txt).setVisibility(View.GONE);
            v.findViewById(R.id.yourlastname_txt).setVisibility(View.GONE);
            v.findViewById(R.id.gender_txt).setVisibility(View.GONE);
            v.findViewById(R.id.yourname_title).setVisibility(View.GONE);
            v.findViewById(R.id.yourlastname_title).setVisibility(View.GONE);
            v.findViewById(R.id.gender_title).setVisibility(View.GONE);
        }else{
            v.findViewById(R.id.yourname_title).setVisibility(View.VISIBLE);
            v.findViewById(R.id.yourlastname_title).setVisibility(View.VISIBLE);
            v.findViewById(R.id.gender_title).setVisibility(View.VISIBLE);
            v.findViewById(R.id.yourname_txt).setVisibility(View.VISIBLE);
            v.findViewById(R.id.yourlastname_txt).setVisibility(View.VISIBLE);
            v.findViewById(R.id.gender_txt).setVisibility(View.VISIBLE);
        }
        ((TextView)v.findViewById(R.id.state_txt)).setText(getModel.getState());
        ((TextView)v.findViewById(R.id.city_txt)).setText(getModel.getCity());

        AppCompatButton correctBtn = (AppCompatButton)v.findViewById(R.id.correct_btn);
        correctBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String modelJson = (new GsonHelper<InfoModel>()).convertModelToString(getModel);
                ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.INSERT_INFO,modelJson);
            }
        });
        AppCompatButton okBtn = (AppCompatButton)v.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendDataToServer();
            }
        });
        Toolbar toolbar = (Toolbar)getActivity().findViewById(R.id.toolbar);
        /*((ImageView)toolbar.findViewById(R.id.back_btn)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String modelJson = (new GsonHelper<InfoModel>()).convertModelToString(getModel);
                ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.INSERT_INFO,modelJson);
            }
        });*/
        return v;
    }

    private void sendDataToServer(){
        SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
        String token = localData.getStringValue(PrefKeyName.TOKEN_STRING.toString());
        String[] qrData = localData.getStringValue(PrefKeyName.DEVICE_QR_INFO.toString()).split(",");
        if (isAdded()) {
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            RegisterDingDeviceControler.addNode(getModel, token, qrData[1], qrData[0], new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {

                    try {
                        if (!error) {
                            getUserInfo(getModel.getUnitName());
                        } else {
                            mView.dismiss();
                            if (message.contains("toserror")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mainIntent.putExtra("toserror", "true");
                                startActivity(mainIntent);
                            }
                            if (message.contains("neterror")) {
                                showMessageDialog();
                                return;
                            } else if (message.contains("timeouterror")) {
                                showMessageDialog();
                                return;
                            } else if (message.contains("servererror")) {
                                showMessageDialog();
                                return;
                            } else {
                                Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                            }
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK){
                    String modelJson = (new GsonHelper<InfoModel>()).convertModelToString(getModel);
                    ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.INSERT_INFO,modelJson);
                    return true;
                }
                return false;
            }
        });
    }

    private void getUserInfo(final String unitName){
        if (isAdded()) {
            final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
            RegisterControler.getUserInfo(new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {

                    try {
                        mView.dismiss();
                        if (!error) {
                            localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                            AppHelper.saveRemonderModel();
                            //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.add_success_msg), Toast.LENGTH_SHORT).show();
                            ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.FINAL_LEVEL, unitName);
                        } else {
                            if (message.contains("toserror")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mainIntent.putExtra("toserror", "true");
                                startActivity(mainIntent);
                            } else if (message.contains("resetnodes")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(mainIntent);
                            } else {
                                Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                            }
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });
        }
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        super.onPause();
    }

    private void showMessageDialog() {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.refresh_net_dialog);
            dialog.setCancelable(false);

            AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sendDataToServer();
                    dialog.dismiss();
                }
            });


            ViewGroup view = (ViewGroup) dialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(dialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.show();
            dialog.getWindow().setAttributes(lp);
        }
    }
}
