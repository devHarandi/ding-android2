package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.textfield.TextInputLayout;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.LeaveModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import java.util.Calendar;

/**
 * Created by APPSUN101 on 2017-03-11.
 */

public class RequestLeaveEditFragment extends Fragment {
    private String idSt;
    private TextView nameTxt, leaveTypeTxr, sendDateTxt, leaveDateTxt, statusTxt, emloyeeDescTxt;
    private CatLoadingView mView;
    private AppCompatEditText ownerDescTxt;
    private LeaveModel showModel;
    private AppCompatEditText ownerDesc;
    private AppCompatButton okBtn, rejectBtn;

    public static final RequestLeaveEditFragment newInstance(String data) {
        RequestLeaveEditFragment f = new RequestLeaveEditFragment();
        Bundle bdl = new Bundle(1);
        bdl.putString("modelst", data);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        idSt = getArguments().get("modelst").toString();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.request_leave_edit, container, false);
        AppHelper.changeFont(v);
        Log.d("ContextStatus","RequestLeaveEditFragment");
        mView = new CatLoadingView();
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.unit_name_title));

        ownerDesc = (AppCompatEditText) v.findViewById(R.id.desc_edttxt);

        nameTxt = (TextView) v.findViewById(R.id.state_txt);
        leaveTypeTxr = (TextView) v.findViewById(R.id.city_txt);
        sendDateTxt = (TextView) v.findViewById(R.id.categgory_txt);
        leaveDateTxt = (TextView) v.findViewById(R.id.job_txt);
        statusTxt = (TextView) v.findViewById(R.id.type_txt);
        emloyeeDescTxt = (TextView) v.findViewById(R.id.unitname_txt);
        emloyeeDescTxt.setMovementMethod(new ScrollingMovementMethod());

        ownerDescTxt = (AppCompatEditText) v.findViewById(R.id.desc_edttxt);
        TextInputLayout unitnameLayout = (TextInputLayout)v.findViewById(R.id.name_layout);
        unitnameLayout.setTypeface(DingApplication.getInstance().getCustomFont());
        okBtn = (AppCompatButton) v.findViewById(R.id.ok_btn);
        rejectBtn = (AppCompatButton) v.findViewById(R.id.reject_btn);

        if (DingApplication.getInstance().isManager()) {
            ownerDesc.setVisibility(View.VISIBLE);
            okBtn.setVisibility(View.VISIBLE);
            rejectBtn.setVisibility(View.VISIBLE);
        } else {
            ownerDesc.setVisibility(View.VISIBLE);
            ownerDesc.setEnabled(false);
            okBtn.setVisibility(View.INVISIBLE);
            rejectBtn.setVisibility(View.INVISIBLE);
        }
        //
        TextView typeTitle = (TextView)v.findViewById(R.id.city_title);
        TextView titleTitle = (TextView)v.findViewById(R.id.job_title);

        if (AppHelper.getRequestType().equals("leave")){
            leaveTypeTxr.setVisibility(View.VISIBLE);
            typeTitle.setVisibility(View.VISIBLE);
            titleTitle.setText(getActivity().getResources().getString(R.string.leave_req_date_title));

        }else{
            typeTitle.setVisibility(View.GONE);
            leaveTypeTxr.setVisibility(View.GONE);
            titleTitle.setText(getActivity().getResources().getString(R.string.mission_date_title2));
        }
        getLeaveData();
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendDataToServer("approved");
            }
        });

        rejectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendDataToServer("rejected");
            }
        });

        if (AppHelper.getRequestType().equals("leave")){
            ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.leave_check_title) + System.getProperty("line.separator") +
                    DingApplication.getInstance().getNodTitle());
        }else{
            ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.mission_check_title) + System.getProperty("line.separator") +
                    DingApplication.getInstance().getNodTitle());
        }
        return v;
    }

    private void getLeaveData() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();

            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            ManagerControler.getLeave(token, nodid, "leave", Long.parseLong(idSt), new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {
                            showModel = (new GsonHelper<LeaveModel>()).ConvertStringToModel(message, LeaveModel.class);
                            if (DingApplication.getInstance().isManager()) {
                                nameTxt.setText(" " + showModel.getName() + " " + showModel.getLastName());
                            } else {
                                nameTxt.setText(" " + DingApplication.getInstance().getEmployeeName());
                            }

                            leaveTypeTxr.setText(showModel.getType());

                            String date = showModel.getSendDate().split(" ")[0];
                            String time = showModel.getSendDate().split(" ")[1];

                            sendDateTxt.setText(AppHelper.convertGDateToPDate(date, true) + "  -  " + time);
                            leaveDateTxt.setText(AppHelper.convertGDateToPDate(showModel.getDate(), true));
                            if (showModel.getStatus().equals("requested")) {
                                statusTxt.setText(getActivity().getResources().getString(R.string.request_state_insert_title));
                            } else if (showModel.getStatus().equals("approved")) {
                                statusTxt.setText(getActivity().getResources().getString(R.string.request_state_accepted_title));
                            } else {
                                statusTxt.setText(getActivity().getResources().getString(R.string.request_state_rejected_title));
                            }
                            emloyeeDescTxt.setText(showModel.getEmployeeDescript());
                            ownerDesc.setText(showModel.getOwnerDescript());
                            if (DingApplication.getInstance().isManager()) {
                                if (showModel.getStatus().equals("requested")) {
                                    ownerDesc.setVisibility(View.VISIBLE);
                                    okBtn.setVisibility(View.VISIBLE);
                                    rejectBtn.setVisibility(View.VISIBLE);
                                } else {
                                    ownerDesc.setVisibility(View.VISIBLE);
                                    ownerDesc.setEnabled(false);
                                    okBtn.setVisibility(View.INVISIBLE);
                                    rejectBtn.setVisibility(View.INVISIBLE);
                                }
                            }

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


                }
            });
        }
    }

    private void sendDataToServer(String status) {
if (isAdded()) {
    String token = DingApplication.getInstance().getToken();
    int nodid = DingApplication.getInstance().getNodId();
    if (!mView.isAdded())
        mView.show(getActivity().getSupportFragmentManager(), "");

    ManagerControler.putManagerLeave(token, nodid, showModel.getId(), status, ownerDesc.getText().toString(),
            "leave", new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.save_changes_msg5), Toast.LENGTH_SHORT).show();
                            ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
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

                }
            });
}

    }
    private void getUserInfo(){
        if (isAdded()) {
            final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
            String lastUpdate = localData.getStringValue(PrefKeyName.LAST_UPDATE_USERINFO.toString());

            RegisterControler.getUserInfo(new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    if (!error) {
                        localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                        AppHelper.saveRemonderModel();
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
                }
            });
        }
    }
    @Override
    public void onResume() {
        super.onResume();
        final SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
        String lastUpdate = localData.getStringValue(PrefKeyName.LAST_UPDATE_USERINFO.toString());
        String token = DingApplication.getInstance().getToken();
        if (lastUpdate == null || lastUpdate.isEmpty()){
            getUserInfo();
        }else{
            long lastmili = Long.parseLong(lastUpdate);
            Calendar cal = Calendar.getInstance();
            long nowmili = cal.getTimeInMillis();
            long def = nowmili - nowmili;
            if (def/1000 >= 7200){
                getUserInfo();
            }
        }
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    if (getActivity() != null){
                        if (DingApplication.getInstance().isManager()) {
                            ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                        }else{
                            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                        }
                    }else{
                        if (DingApplication.getInstance().isManager()){
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ManagerActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        }else{
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), EmployeeManageActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        }
                    }


                    return true;
                }
                return false;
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
