package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.Toolbar;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.AttendanceReqModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;

/**
 * Created by APPSUN101 on 7/25/2017.
 */

public class RequestAttendanceViewFragment extends Fragment {

    private CatLoadingView mView;
    private AttendanceReqModel reqModel;



    public static final RequestAttendanceViewFragment newInstance(String data) {
        RequestAttendanceViewFragment f = new RequestAttendanceViewFragment();
        Bundle bdl = new Bundle(1);
        bdl.putString("modelst", data);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String idSt = getArguments().get("modelst").toString();
        reqModel = (new GsonHelper<AttendanceReqModel>()).ConvertStringToModel(idSt,AttendanceReqModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.request_attendance_view, container, false);
        mView = new CatLoadingView();
        Log.d("ContextStatus","RequestAttendanceViewFragment");
        TextView employeeNameTxt = (TextView)v.findViewById(R.id.state_txt);
        TextView submitDateTxt = (TextView)v.findViewById(R.id.categgory_txt);
        TextView requestDateTxt = (TextView)v.findViewById(R.id.job_txt);
        TextView typeTxt = (TextView)v.findViewById(R.id.typeatt_txt);
        TextView timeTxt = (TextView)v.findViewById(R.id.timeatt_txt);
        TextView statusTxt = (TextView)v.findViewById(R.id.type_txt);
        TextView employeeDescTxt = (TextView)v.findViewById(R.id.unitname_txt);
        TextView ownerDescTxt = (TextView)v.findViewById(R.id.ownerdesc_txt);

        submitDateTxt.setText(AppHelper.convertGDateToPDate(reqModel.getSubmitted_datetime().split(" ")[0], false));
        requestDateTxt.setText(AppHelper.convertGDateToPDate(reqModel.getRequested_datetime().split(" ")[0], false));
        String timeSecondString = reqModel.getRequested_datetime().split(" ")[1];
        String timeString = timeSecondString.split(":")[0] + ":" + timeSecondString.split(":")[1];

        String actionType = "";
        if (reqModel.getAction().equals("in")){
            actionType = "ورود";
        }else{
            actionType = "خروج";
        }
        String exTimeSt = "";
        if (reqModel.getType().equals("mission")){
            exTimeSt = getActivity().getResources().getString(R.string.mission_attendance_title2);
        }else if (reqModel.getType().equals("leave")){
            exTimeSt = getActivity().getResources().getString(R.string.leave_attendance_title);
        }else{
            exTimeSt = "";
        }
        typeTxt.setText(actionType + " " + exTimeSt);
        employeeNameTxt.setText(reqModel.getEmployee_first_name() + " " + reqModel.getEmployee_last_name());
        timeTxt.setText(timeString);
        employeeDescTxt.setText(reqModel.getEmployee_description());
        ownerDescTxt.setText(reqModel.getOwner_description());
        if(reqModel.is_finished()){
            statusTxt.setText(getActivity().getResources().getString(R.string.request_attendance_status_finish));
        }else{
            statusTxt.setText(getActivity().getResources().getString(R.string.request_attendance_status_open));
        }
        employeeDescTxt.setMovementMethod(new ScrollingMovementMethod());
        ownerDescTxt.setMovementMethod(new ScrollingMovementMethod());

        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.request_attendance_text) +
                System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());


        AppHelper.changeFont(v);
        AppHelper.changeNumericFont(((TextView) toolbar.findViewById(R.id.toolbar_title)));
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

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    if (getActivity() != null){
                        if (DingApplication.getInstance().isManager()) {
                            ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                        }else{
                            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                        }

                    }else{
                        if (DingApplication.getInstance().isManager()) {
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ManagerActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        } else {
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
