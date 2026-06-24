package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.BuyDingActivity;
import com.myappsun.ding.Activities.ConnectDingActivity;
import com.myappsun.ding.Activities.EmployeeActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.SaveLocalData;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class ChooseMenuFragment extends Fragment {
    public static final String EXTRA_MESSAGE = "EXTRA_MESSAGE";
    private String title;
    public static final ChooseMenuFragment newInstance(String message)
    {
        ChooseMenuFragment f = new ChooseMenuFragment();
        Bundle bdl = new Bundle(1);
        bdl.putString(EXTRA_MESSAGE, message);
        f.setArguments(bdl);
        return f;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        title = getArguments().get("EXTRA_MESSAGE").toString();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.page_two_slider_fragment, container, false);
        AppHelper.changeFont(v);
        Log.d("ContextStatus","ChooseMenuFragment");
        AppCompatButton buyDingBtn = (AppCompatButton) v.findViewById(R.id.buy_ding_btn);
        buyDingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent buyIntent = new Intent(getActivity().getApplicationContext(), BuyDingActivity.class);
                startActivity(buyIntent);
            }
        });
        AppCompatButton connectDingBtn = (AppCompatButton) v.findViewById(R.id.have_ding_btn);
        connectDingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent buyIntent = new Intent(getActivity().getApplicationContext(), ConnectDingActivity.class);
                startActivity(buyIntent);
            }
        });
        AppCompatButton employeeBtn = (AppCompatButton) v.findViewById(R.id.emplyee_btn);
        employeeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent emplyeeIntent = new Intent(getActivity().getApplicationContext(), EmployeeActivity.class);
                startActivity(emplyeeIntent);
            }
        });
        SaveLocalData save = new SaveLocalData(getActivity().getApplicationContext());
        //save.setIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString(), -1);

        TextView wrongNumbe = (TextView)v.findViewById(R.id.changesim_btn);
        wrongNumbe.setText(Html.fromHtml(getActivity().getResources().getString(R.string.change_number_title)));
        wrongNumbe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMessageDialog();
            }
        });
        /*AppCompatButton changePhoneBtn = (AppCompatButton) v.findViewById(R.id.changesim_btn);
        changePhoneBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMessageDialog();
            }
        });*/
        return v;

    }

    private void changePhoneAction(){
        if (isAdded()) {
            RegisterControler.sendLogOut(new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        if (error) {
                            if (message.contains("toserror")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mainIntent.putExtra("toserror", "true");
                                startActivity(mainIntent);
                            } else {
                                Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                            }

                        } else {
                            AppHelper.clearData();
                            Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            intent.putExtra("EXIT", true);
                            startActivity(intent);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }
    private void showMessageDialog() {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.exit_dialog);

            TextView txtMessage = (TextView) dialog.findViewById(R.id.message_txt);
            txtMessage.setText(getActivity().getResources().getString(R.string.change_phone_msg));
            AppCompatButton okBtn =  dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(v -> {
                changePhoneAction();
                dialog.dismiss();
            });
            AppCompatButton cancelBtn = dialog.findViewById(R.id.cancel_btn);
            cancelBtn.setOnClickListener(v -> {
                dialog.dismiss();
                return;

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
