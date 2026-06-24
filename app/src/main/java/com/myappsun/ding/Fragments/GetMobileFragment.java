package com.myappsun.ding.Fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.Html;
import android.text.Spannable;
import android.text.method.LinkMovementMethod;
import android.text.style.URLSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.fragment.app.Fragment;

import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.RegisteFragmentsEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Library.formattedittext.MaskedEditText;
import com.myappsun.ding.MainActivity;
import com.myappsun.ding.R;
import com.myappsun.ding.Services.RestAPIListener;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.Utils.URLSpanNoUnderline;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class GetMobileFragment extends Fragment {
    private String mobileNumber;
    private boolean isScrollTuch = false;
    //private TextWatcher tt;
    CatLoadingView mView;
    private boolean tosCheckState = false;
    private MaskedEditText mobileTxt;
    public static final GetMobileFragment newInstance()
    {
        GetMobileFragment f = new GetMobileFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.get_mobile_fragment, container, false);
        AppHelper.changeFont(v);
        Log.d("ContextStatus","GetMobileFragment");
        setupUI(v);
        mobileTxt = (MaskedEditText) v.findViewById(R.id.mobile_txt);

        mView = new CatLoadingView();

        InputMethodManager imgr = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        imgr.showSoftInput(mobileTxt, InputMethodManager.SHOW_FORCED);

        mobileTxt.requestFocus();
        mobileTxt.setSelection(0);

        TextView htmlView = (TextView) v.findViewById(R.id.tos_txt);
        String webText = " <a href='http://myding.ir/tos'> قوانین و شرایط استفاده</a> از سامانه دینگ را بصورت کامل مطالعه نموده ام";
        //htmlView.setText(Html.fromHtml("به منظور <a href='test'>قبول شرایط و ضوابط استفاده</a> از سامانه دینگ دکمه زیر را بفشارید"));
        Spannable spannedText = Spannable.Factory.getInstance().newSpannable(
                Html.fromHtml(webText));
        Spannable processedText = removeUnderlines(spannedText);
        htmlView.setText(processedText);
        htmlView.setMovementMethod(LinkMovementMethod.getInstance());

        final AppCompatButton continueBtn = (AppCompatButton)v.findViewById(R.id.send_btn);
        AppCompatCheckBox tosCheck = (AppCompatCheckBox)v.findViewById(R.id.tos_check);
        continueBtn.setEnabled(true);
        tosCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
                    setTosCheckState(true);
                }else{
                    setTosCheckState(false);
                }
            }
        });

        continueBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (isTosCheckState()){
                    if (mobileNumberChecker(mobileTxt)){
                        mobileNumber = mobileTxt.getText().toString();
                        mobileNumber = mobileNumber.replace("(","");
                        mobileNumber = mobileNumber.replace(")","");
                        mobileNumber = mobileNumber.replace(" ","");
                        mobileNumber = mobileNumber.replace("-","");
                        mobileNumber = mobileNumber.replace("_","");
                        mobileNumber = mobileNumber.replaceAll("[^\\d]", "");
                        mobileNumber = AppHelper.farsiDigitToFarsi(mobileNumber);
                        if (!mobileNumber.startsWith("0")){
                            mobileNumber = "0098" + mobileNumber;
                        }
                        if (!mView.isAdded())
                            mView.show(getActivity().getSupportFragmentManager(), "");
                        RegisterControler.sendMobileInfo(mobileNumber, new RestAPIListener() {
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
                                    localData.setStringValue(PrefKeyName.PRIVATE_NUMBER.toString(), (String)data);
                                    localData.setStringValue(PrefKeyName.MOBILE_NUMBER.toString(), mobileNumber);
                                    ((MainActivity) getActivity()).changeFragment(RegisteFragmentsEnum.GETCONFIRM_FRAGMENT, mobileNumber);
                                } catch (Exception ex) {

                                }
                            }
                            /*@Override
                            public void onRegisterResultListener(boolean error, String privateCode) {
                                try {
                                    mView.dismiss();
                                    if (!error) {
                                        SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                                        localData.setStringValue(PrefKeyName.PRIVATE_NUMBER.toString(), privateCode);
                                        localData.setStringValue(PrefKeyName.MOBILE_NUMBER.toString(), mobileNumber);
                                        ((MainActivity) getActivity()).changeFragment(RegisteFragmentsEnum.GETCONFIRM_FRAGMENT, mobileNumber);
                                    } else {
                                        Toast.makeText(getActivity().getApplicationContext(), privateCode, Toast.LENGTH_SHORT).show();
                                    }
                                } catch (Exception ex) {

                                }

                            }*/
                        });
                    }
                }else{
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_tos_msg), Toast.LENGTH_SHORT).show();
                }

            }
        });

        return v;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mobileTxt.setSelection(0);
    }

    //region +++++++++++++++++++++Mobile Checker+++++++++++++++++++++
    private boolean mobileNumberChecker(MaskedEditText mobileNo){
        String number = AppHelper.farsiDigitToFarsi(mobileNo.getText().toString()) ;
        number = number.replace("(","");
        number = number.replace(")","");
        number = number.replace(" ","");
        number = number.replace("-","");
        number = number.replace("_","");
        number = number.replaceAll("[^\\d]", "");

        if (number.isEmpty()){
            mobileNo.setError(getActivity().getResources().getString(R.string.mobile_insert_msg));
            return false;
        }else if (number.length() != 10){
            mobileNo.setError(getActivity().getResources().getString(R.string.mobile_no_msg));
            return false;
        }else{
            if (number.startsWith("0")){
                mobileNo.setError(getActivity().getResources().getString(R.string.mobile_zero_msg));
                return false;
            }else if (!number.startsWith("9")){
                mobileNo.setError(getActivity().getResources().getString(R.string.add_mobile_ninedigit_error));
                return false;
            }else{
                mobileNo.setError(null);
                return true;
            }
        }
    }
    //endregion

    public Spannable  removeUnderlines(Spannable p_Text) {
        URLSpan[] spans = p_Text.getSpans(0, p_Text.length(), URLSpan.class);
        for (URLSpan span : spans) {
            int start = p_Text.getSpanStart(span);
            int end = p_Text.getSpanEnd(span);
            p_Text.removeSpan(span);
            span = new URLSpanNoUnderline(span.getURL(),getActivity().getApplicationContext());
            p_Text.setSpan(span, start, end, 0);
        }
        return p_Text;
    }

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

    private boolean isTosCheckState() {
        return tosCheckState;
    }

    private void setTosCheckState(boolean tosCheckState) {
        this.tosCheckState = tosCheckState;
    }
}
