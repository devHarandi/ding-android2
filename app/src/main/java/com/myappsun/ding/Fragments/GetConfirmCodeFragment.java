package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeActivity;
import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.RegisteFragmentsEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.MainActivity;
import com.myappsun.ding.Model.AuthInfoModel;
import com.myappsun.ding.Model.AuthModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Services.RestAPIListener;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import com.myappsun.ding.Library.formattedittext.MaskedEditText;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class GetConfirmCodeFragment extends Fragment {
    private String phoneNumber = "";
    private CountDownTimer counterTimer;
    private boolean isScrollTuch = false;
    private CatLoadingView mView;
    private TextView callRegisterCode, reSendCode;

    public static final GetConfirmCodeFragment newInstance(String number) {
        GetConfirmCodeFragment f = new GetConfirmCodeFragment();

        Bundle bdl = new Bundle(1);
        bdl.putString("NUMBER", number);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        phoneNumber = getArguments().get("NUMBER").toString();
        Log.d("ContextStatus","GetConfirmCodeFragment");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.get_confirm_fragment, container, false);
        AppHelper.changeFont(v);
        setupUI(v);
        mView = new CatLoadingView();

        SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());

        switch (phoneNumber) {
            case "00989666664422":
                ((MaskedEditText) v.findViewById(R.id.confirm_txt)).setText("9327");
                v.findViewById(R.id.confirm_txt).setEnabled(false);
                v.findViewById(R.id.ok_btn).setEnabled(false);
                forCheckAndroidPlay("9327");
                break;
            case "00989666664423":
                ((MaskedEditText) v.findViewById(R.id.confirm_txt)).setText("9058");
                v.findViewById(R.id.confirm_txt).setEnabled(false);
                v.findViewById(R.id.ok_btn).setEnabled(false);
                forCheckAndroidPlay("9058");
                break;
            case "00989666664424":
                ((MaskedEditText) v.findViewById(R.id.confirm_txt)).setText("1598");
                v.findViewById(R.id.confirm_txt).setEnabled(false);
                v.findViewById(R.id.ok_btn).setEnabled(false);
                forCheckAndroidPlay("1598");
                break;
            default:
                ((MaskedEditText) v.findViewById(R.id.confirm_txt)).setText("");
                v.findViewById(R.id.confirm_txt).setEnabled(true);
                v.findViewById(R.id.ok_btn).setEnabled(true);
                break;
        }

        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        TextView titleView = (TextView) toolbar.findViewById(R.id.toolbar_title);
        titleView.setText(getActivity().getResources().getString(R.string.getconfirm_title1));

        TextView titleTwo = (TextView) v.findViewById(R.id.title_two);
        String messageTxt = String.format(getActivity().getResources().getString(R.string.getconfirm_title2), phoneNumber);
        titleTwo.setText(messageTxt);
        //titleTwo.setText("لطفا کد ارسال شده به شماره "+ phoneNumber +" راوارد نمایید");

        TextView wrongNumbe = (TextView) v.findViewById(R.id.title_three);
        wrongNumbe.setText(Html.fromHtml(getActivity().getResources().getString(R.string.wrong_number)));
        wrongNumbe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counterTimer.cancel();
                ((MainActivity) getActivity()).changeFragment(RegisteFragmentsEnum.GETMOBILE_FRAGMENT, "");
            }
        });
        final TextView counterTxt = (TextView) v.findViewById(R.id.counter_txt);
        reSendCode = (TextView) v.findViewById(R.id.title_four);
        reSendCode.setText(Html.fromHtml(getActivity().getResources().getString(R.string.resend_sms)));
        reSendCode.setTextColor(ContextCompat.getColor(getActivity().getApplicationContext(), R.color.text_linkdisable_color));

        reSendCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (counterTxt.getText().toString().equals("00:00")) {
                    ((TextView) v).setText(Html.fromHtml(getActivity().getResources().getString(R.string.resend_sms)));
                    ((TextView) v).setTextColor(ContextCompat.getColor(getActivity().getApplicationContext(), R.color.text_linkdisable_color));
                    callRegisterCode.setText(Html.fromHtml(getActivity().getResources().getString(R.string.call_register_title)));
                    callRegisterCode.setTextColor(ContextCompat.getColor(getActivity().getApplicationContext(), R.color.text_linkdisable_color));
                    countDown(counterTxt, ((TextView) v));
                    if (isAdded()) {
                        if (!mView.isAdded())
                            mView.show(getActivity().getSupportFragmentManager(), "");
                        RegisterControler.sendMobileInfo(phoneNumber, new RestAPIListener() {
                            @Override
                            public void Error(String message, Object data) {
                                try {
                                    mView.dismiss();
                                    Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                } catch (Exception ex) {

                                }
                            }

                            @Override
                            public void Success(String message, Object data) {
                                try {
                                    mView.dismiss();
                                    SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                                    localData.setStringValue(PrefKeyName.PRIVATE_NUMBER.toString(), (String) data);
                                    localData.setStringValue(PrefKeyName.MOBILE_NUMBER.toString(), phoneNumber);
                                } catch (Exception ex) {

                                }
                            }
                        });
                    }
                }
            }
        });
        callRegisterCode = (TextView) v.findViewById(R.id.title_callregister);
        callRegisterCode.setText(Html.fromHtml(getActivity().getResources().getString(R.string.call_register_title)));
        callRegisterCode.setTextColor(ContextCompat.getColor(getActivity().getApplicationContext(), R.color.text_linkdisable_color));

        callRegisterCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (counterTxt.getText().toString().equals("00:00")) {
                    ((TextView) v).setText(Html.fromHtml(getActivity().getResources().getString(R.string.call_register_title)));
                    ((TextView) v).setTextColor(ContextCompat.getColor(getActivity().getApplicationContext(), R.color.text_linkdisable_color));
                    reSendCode.setText(Html.fromHtml(getActivity().getResources().getString(R.string.resend_sms)));
                    reSendCode.setTextColor(ContextCompat.getColor(getActivity().getApplicationContext(), R.color.text_linkdisable_color));
                    countDown(counterTxt, ((TextView) v));
                    if (isAdded()) {
                        if (!mView.isAdded())
                            mView.show(getActivity().getSupportFragmentManager(), "");
                        RegisterControler.sendCallMobileInfo(phoneNumber, new RestAPIListener() {
                            @Override
                            public void Error(String message, Object data) {
                                try {
                                    mView.dismiss();
                                    Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();

                                } catch (Exception ex) {

                                }
                            }

                            @Override
                            public void Success(String message, Object data) {
                                try {
                                    mView.dismiss();
                                    SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                                    localData.setStringValue(PrefKeyName.PRIVATE_NUMBER.toString(), message);
                                    localData.setStringValue(PrefKeyName.MOBILE_NUMBER.toString(), phoneNumber);
                                } catch (Exception ex) {

                                }
                            }


                        });
                    }
                }
            }
        });

        countDown(counterTxt, reSendCode);


        final MaskedEditText confirmTxt = (MaskedEditText) v.findViewById(R.id.confirm_txt);

        InputMethodManager imgr = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        imgr.showSoftInput(confirmTxt, InputMethodManager.SHOW_FORCED);
        //imgr.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);


        AppCompatButton continueBtn = (AppCompatButton) v.findViewById(R.id.ok_btn);
        continueBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (confirmCodeChecker(confirmTxt) && isAdded()) {

                    final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                    String privateCode = localData.getStringValue(PrefKeyName.PRIVATE_NUMBER.toString());
                    if (!mView.isAdded())
                        mView.show(getActivity().getSupportFragmentManager(), "");
                    String var = confirmTxt.getText().toString().replace(" ", "");
                    var = var.replace("_", "");
                    var = AppHelper.farsiDigitToFarsi(var);
                    RegisterControler.sendConfirmCode(var, privateCode, new GetRegisterControlerListener() {
                        @Override
                        public void onRegisterResultListener(boolean error, String message) {
                            try {
                                if (!error) {
                                    counterTimer.cancel();
                                    AuthModel model = (new GsonHelper<AuthModel>()).ConvertStringToModel(message, AuthModel.class);
                                    localData.setStringValue(PrefKeyName.TOKEN_STRING.toString(), model.getToken());
                                    localData.setStringValue(PrefKeyName.UPDATE_KEY.toString(), model.getUpdate_key());
                                    localData.setStringValue(PrefKeyName.EXPIRE_DATE.toString(), model.getExpiry());
                                    localData.setBooleanValue(PrefKeyName.LOGIN_STATE.toString(), true);
                                    getUserInfo(model.getToken());

                                } else {
                                    mView.dismiss();
                                    Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }

                        }
                    });
                }
            }
        });
        confirmTxt.requestFocus();
        confirmTxt.setSelection(0);
        return v;
    }

    private void forCheckAndroidPlay(String confirmTxt){
        if (isAdded()) {

            final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
            String privateCode = localData.getStringValue(PrefKeyName.PRIVATE_NUMBER.toString());
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            String var = confirmTxt.replace(" ", "");
            var = var.replace("_", "");
            var = AppHelper.farsiDigitToFarsi(var);
            RegisterControler.sendConfirmCode(var, privateCode, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        if (!error) {
                            counterTimer.cancel();
                            AuthModel model = (new GsonHelper<AuthModel>()).ConvertStringToModel(message, AuthModel.class);
                            localData.setStringValue(PrefKeyName.TOKEN_STRING.toString(), model.getToken());
                            localData.setStringValue(PrefKeyName.UPDATE_KEY.toString(), model.getUpdate_key());
                            localData.setStringValue(PrefKeyName.EXPIRE_DATE.toString(), model.getExpiry());
                            localData.setBooleanValue(PrefKeyName.LOGIN_STATE.toString(), true);
                            getUserInfo(model.getToken());

                        } else {
                            mView.dismiss();
                            Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }

    private void getUserInfo(String token) {
        if (isAdded()) {
            RegisterControler.getUserInfo(new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String result) {
                    try {
                        mView.dismiss();
                        if (error) {
                            if (result.contains("toserror")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mainIntent.putExtra("toserror", "true");
                                startActivity(mainIntent);
                            } else if (result.contains("resetnodes")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(mainIntent);
                            } else {
                                Toast.makeText(getActivity().getApplicationContext(), result, Toast.LENGTH_SHORT).show();
                                getActivity().finish();
                            }

                        } else {
                            SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                            localData.setStringValue(PrefKeyName.USER_INFO.toString(), result);
                            AppHelper.saveRemonderModel();
                            checkVersion();
                        }
                    } catch (Exception ex) {

                    }

                }
            });
        }
    }

    private void checkVersion() {
        if (!AppHelper.checkReqiredVersion()) {
            showMessageDialog(getActivity().getResources().getString(R.string.version_update_msg), false);
            return;
        }
        if (!AppHelper.checkLatestVersion()) {
            showMessageDialog(getActivity().getResources().getString(R.string.version_update_notforce_msg), true);
            return;
        }
        Intent splashIntent = new Intent(DingApplication.getInstance().getContext(), SplashActivity.class);
        splashIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(splashIntent);
        getActivity().finish();
        //((MainActivity)getActivity()).changeFragment(RegisteFragmentsEnum.TELEGRAM_STATUS,"");

    }

    private void showMessageDialog(String message, final boolean canGo) {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.update_version_dialog);

            AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
            AppCompatButton updateBtn = (AppCompatButton) dialog.findViewById(R.id.update_btn);
            if (!canGo) {
                okBtn.setVisibility(View.GONE);
            }
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (canGo) {
                        goToNext();
                    }
                    dialog.dismiss();
                }
            });
            updateBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String appPackageName = getActivity().getPackageName(); // getPackageName() from Context or Activity object
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
                    } catch (android.content.ActivityNotFoundException anfe) {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://play.google.com/store/apps/details?id=" + appPackageName)));
                    }
                    dialog.dismiss();
                    getActivity().finish();
                }
            });
            TextView messageTxt = (TextView) dialog.findViewById(R.id.message_txt);
            messageTxt.setText(message);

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

    private void goToNext() {
        SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel model = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel, AuthInfoModel.class));


        if (model.isCan_add_node() && model.getNodes().size() == 0) {
            ((MainActivity) getActivity()).changeFragment(RegisteFragmentsEnum.PAGER_ACTIVITY, "");
        } else if (model.isCan_add_node() && model.getNodes().size() > 0) {

            for (int i = 0; i < model.getNodes().size(); i++) {
                if (model.getNodes().get(i).getType().equals(Constants.NODE_TYPE_OWNER)) {
                    localData.setIntegerValue(PrefKeyName.USER_NODE.toString(), model.getNodes().get(i).getId());
                    localData.setStringValue(PrefKeyName.User_TYPE.toString(), "owner");
                    Intent dashboardIntent = new Intent(getActivity().getApplicationContext(), ManagerActivity.class);
                    dashboardIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(dashboardIntent);
                    return;
                }
            }

        } else if (!model.isCan_add_node() && model.getNodes().size() > 0) {
            for (int i = 0; i < model.getNodes().size(); i++) {
                if (model.getNodes().get(i).getType().equals(Constants.NODE_TYPE_INVITED)) {
                    localData.setStringValue(PrefKeyName.User_TYPE.toString(), "employee");
                    Intent employeeIntent = new Intent(getActivity().getApplicationContext(), EmployeeActivity.class);
                    employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(employeeIntent);
                    return;
                }
            }
            for (int i = 0; i < model.getNodes().size(); i++) {
                if (model.getNodes().get(i).getType().equals(Constants.NODE_TYPE_ACCEPTED)) {
                    localData.setStringValue(PrefKeyName.User_TYPE.toString(), "employee");
                    Intent employeeIntent = new Intent(getActivity().getApplicationContext(), EmployeeActivity.class);
                    employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(employeeIntent);
                    return;
                }
            }
            for (int i = 0; i < model.getNodes().size(); i++) {
                if (model.getNodes().get(i).getType().equals(Constants.NODE_TYPE_ACTIVATED)) {
                    localData.setStringValue(PrefKeyName.User_TYPE.toString(), "employee");
                    Intent employeeIntent = new Intent(getActivity().getApplicationContext(), EmployeeManageActivity.class);
                    employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(employeeIntent);
                    return;
                }
            }
        }
    }

    //region +++++++++++++++++++++COUNT DOWN TIMER+++++++++++++++++++++
    private void countDown(final TextView counter, final TextView link) {
        counterTimer = new CountDownTimer(120000, 1000) {

            public void onTick(long millisUntilFinished) {
                long min = millisUntilFinished / 60000;
                long second = (millisUntilFinished % 60000) / 1000;
                String minSt = String.valueOf(min);
                if (minSt.length() == 1) {
                    minSt = "0" + minSt;
                }
                String secondSt = String.valueOf(second);
                if (secondSt.length() == 1) {
                    secondSt = "0" + secondSt;
                }
                counter.setText(minSt + ":" + secondSt);
            }

            public void onFinish() {
                counter.setText("00:00");
                reSendCode.setText(Html.fromHtml(getActivity().getResources().getString(R.string.resend_sms)));
                reSendCode.setTextColor(ContextCompat.getColor(getActivity().getApplicationContext(), R.color.text_link_color));
                callRegisterCode.setText(Html.fromHtml(getActivity().getResources().getString(R.string.call_register_title)));
                callRegisterCode.setTextColor(ContextCompat.getColor(getActivity().getApplicationContext(), R.color.text_link_color));
            }

        }.start();
    }

    //endregion
    //region +++++++++++++++++++++ConfirmCode Checker+++++++++++++++++++++
    private boolean confirmCodeChecker(MaskedEditText confirm) {
        String number = confirm.getText().toString();
        number = AppHelper.farsiDigitToFarsi(number);
        number = number.replace(" ", "");
        number = number.replace("_", "");
        if (number.isEmpty()) {
            confirm.setError(getActivity().getResources().getString(R.string.confirmcode_insert_msg));
            return false;
        } else if (number.length() != 4) {
            confirm.setError(getActivity().getResources().getString(R.string.confirmcode_no_msg));
            return false;
        } else {
            if (number.contains("-")) {
                confirm.setError(getActivity().getResources().getString(R.string.confirmcode_no_msg));
                return false;
            } else {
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
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        isScrollTuch = false;
                    }
                    if (event.getAction() == MotionEvent.ACTION_MOVE) {
                        isScrollTuch = true;
                    }
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        if (!isScrollTuch) {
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
    public void onDestroy() {
        super.onDestroy();
        counterTimer.cancel();
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        super.onPause();
    }
}
