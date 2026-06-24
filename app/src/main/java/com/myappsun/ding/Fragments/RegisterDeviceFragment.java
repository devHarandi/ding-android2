package com.myappsun.ding.Fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import com.myappsun.ding.Activities.ConnectDingActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterDingDeviceControler;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.RegisterDeviceFragmentsEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import com.myappsun.ding.Library.formattedittext.MaskedEditText;

/**
 * Created by APPSUN101 on 2017-02-05.
 */

public class RegisterDeviceFragment extends Fragment {

    private boolean isScrollTuch = false;
    private String qrCodeSt = "";
    CatLoadingView mView;

    public static final RegisterDeviceFragment newInstance(String qrCode) {
        RegisterDeviceFragment f = new RegisterDeviceFragment();
        Bundle bdl = new Bundle();
        bdl.putString("qr", qrCode);
        f.setArguments(bdl);
        return f;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        qrCodeSt = getArguments().get("qr").toString();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.register_device_fragment, container, false);
        AppHelper.changeFont(v);
        setupUI(v);
        mView = new CatLoadingView();

        final MaskedEditText passTxt = (MaskedEditText) v.findViewById(R.id.device_pass_txt);
        InputMethodManager imgr = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        imgr.showSoftInput(passTxt, InputMethodManager.SHOW_FORCED);
        //imgr.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);

        passTxt.requestFocus();


        AppCompatButton continueBtn = (AppCompatButton) v.findViewById(R.id.next_step_btn);
        continueBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (devicePassChecker(passTxt) && isAdded()) {
                    final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                    String token = localData.getStringValue(PrefKeyName.TOKEN_STRING.toString());
                    if (!mView.isAdded())
                    mView.show(getActivity().getSupportFragmentManager(), "");
                    String var = passTxt.getText().toString().replace(" ","");
                    var = var.replace("_","");
                    var = var.replace("-","");
                    var = AppHelper.farsiDigitToFarsi(var);
                    RegisterDingDeviceControler.getChckedQrCode(qrCodeSt, var, token, new GetRegisterControlerListener() {
                        @Override
                        public void onRegisterResultListener(boolean error, String message) {
                            try{
                                mView.dismiss();
                                //((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.INSERT_INFO, "");
                                if (!error){
                                    String pss = passTxt.getText().toString().replace(" ","").replace("_","");
                                    localData.setStringValue(PrefKeyName.DEVICE_QR_INFO.toString(),pss + "," + qrCodeSt);
                                    ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.INSERT_INFO, "");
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
                                        /*String pss = passTxt.getText().toString().replace(" ","").replace("_","");
                                        localData.setStringValue(PrefKeyName.DEVICE_QR_INFO.toString(),pss + "," + qrCodeSt);
                                        ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.INSERT_INFO, "");*/
                                    }
                                }
                            }catch (Exception ex){

                            }

                        }
                    });
                }
            }
        });
        Toolbar toolbar = (Toolbar)getActivity().findViewById(R.id.toolbar);
        return v;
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
                    ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.SCAN_QRCODE, "");
                    return true;
                }
                return false;
            }
        });
    }
    //region +++++++++++++++++++++ConfirmCode Checker+++++++++++++++++++++
    private boolean devicePassChecker(MaskedEditText confirm) {
        String number = confirm.getText().toString();
        number = number.replace(" ","");
        number = number.replace("_","");
        number = number.replace("-","");
        number = AppHelper.farsiDigitToFarsi(number);
        if (number.isEmpty()) {
            confirm.setError(getActivity().getResources().getString(R.string.confirmcode_insert_msg));
            return false;
        } else if (number.length() != 6) {
            confirm.setError(getActivity().getResources().getString(R.string.confirmcode_sixno_msg));
            return false;
        } else {
            if (number.contains("-")){
                confirm.setError(getActivity().getResources().getString(R.string.confirmcode_sixno_msg));
                return false;
            }else{
                return true;
            }
        }
    }
    //endregion

    public void setupUI(View view) {

        // Set up touch listener for non-text box views to hide keyboard.
        if (!(view instanceof EditText)) {
            view.setOnTouchListener(new View.OnTouchListener() {
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_DOWN){
                        isScrollTuch = false;
                    }
                    if (event.getAction() == MotionEvent.ACTION_MOVE){
                        isScrollTuch = true;
                    }
                    if (event.getAction() == MotionEvent.ACTION_UP){
                        if (!isScrollTuch){
                            AppHelper.hideSoftKeyboard(getActivity());
                        }
                    }
                    return false;
                }
            });
        }

        //If a layout container, iterate over children and seed recursion.
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                View innerView = ((ViewGroup) view).getChildAt(i);
                setupUI(innerView);
            }
        }
    }
    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        super.onPause();
    }
}
