package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.EmployeeAddModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;

/**
 * Created by APPSUN101 on 2017-02-22.
 */

public class ManageAddEmployeeConfirm extends Fragment {
    String modelString;
    private CatLoadingView mView;
    private EmployeeAddModel employeemodel;
    private TextView nameTxt,lastNameTxt,mobileTxt,genderTxt,shiftTxt,needTxt,reportTxt,selfieTxt;

    public static final ManageAddEmployeeConfirm newInstance(String data) {
        ManageAddEmployeeConfirm f = new ManageAddEmployeeConfirm();
        Bundle bdl = new Bundle(1);
        bdl.putString("modelst", data);
        f.setArguments(bdl);
        return f;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        modelString = getArguments().get("modelst").toString();
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.manage_add_employee_confirm, container, false);
        Log.d("ContextStatus","ManageAddEmployeeConfirm");
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.add_employee_title2) + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());

        AppHelper.changeFont(v);
        mView = new CatLoadingView();

        employeemodel = (new GsonHelper<EmployeeAddModel>()).ConvertStringToModel(modelString,EmployeeAddModel.class);
        nameTxt = (TextView) v.findViewById(R.id.city_txt);
        lastNameTxt = (TextView) v.findViewById(R.id.categgory_txt);
        mobileTxt = (TextView) v.findViewById(R.id.state_txt);
        genderTxt = (TextView) v.findViewById(R.id.job_txt);
        shiftTxt = (TextView) v.findViewById(R.id.type_txt);
        selfieTxt = v.findViewById(R.id.selfie_txt);

        needTxt = (TextView) v.findViewById(R.id.unitname_txt);
        reportTxt = (TextView) v.findViewById(R.id.view_report_txt);
        if (AppHelper.isModeSimple()){
            shiftTxt.setVisibility(View.GONE);
            v.findViewById(R.id.unitname_title).setVisibility(View.GONE);
            needTxt.setVisibility(View.GONE);
            v.findViewById(R.id.view_report_title).setVisibility(View.GONE);
            reportTxt.setVisibility(View.GONE);
            v.findViewById(R.id.type_title).setVisibility(View.GONE);
        }else{
            shiftTxt.setVisibility(View.VISIBLE);
            v.findViewById(R.id.unitname_title).setVisibility(View.VISIBLE);
            needTxt.setVisibility(View.VISIBLE);
            v.findViewById(R.id.view_report_title).setVisibility(View.VISIBLE);
            reportTxt.setVisibility(View.VISIBLE);
            v.findViewById(R.id.type_title).setVisibility(View.VISIBLE);
        }
        nameTxt.setText(employeemodel.getFirst_name());
        lastNameTxt.setText(employeemodel.getLast_name());
        mobileTxt.setText(employeemodel.getCellphone());
        genderTxt.setText(employeemodel.getGender().equals("male") ? getActivity().getResources().getString(R.string.male_title) : getActivity().getResources().getString(R.string.female_title));
        needTxt.setText(employeemodel.is_physical_required() ? getActivity().getResources().getString(R.string.has_shift_title) : getActivity().getResources().getString(R.string.donthas_shift_title));
        reportTxt.setText(employeemodel.isCan_view_node_report() ? getActivity().getResources().getString(R.string.has_shift_title) : getActivity().getResources().getString(R.string.donthas_shift_title));
        selfieTxt.setText(employeemodel.isIs_selfie_required() ? getActivity().getResources().getString(R.string.has_shift_title) : getActivity().getResources().getString(R.string.donthas_shift_title));
        if (employeemodel.getShift_id() > 0){
            shiftTxt.setText(employeemodel.getShiftTitle());
        }else{
            shiftTxt.setText(getActivity().getResources().getString(R.string.donthas_shift_title2));
        }

        AppCompatButton correctBtn = (AppCompatButton)v.findViewById(R.id.correct_btn);
        correctBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_EMPLOYEE_FRAGMENT,modelString);
            }
        });
        AppCompatButton okBtn = (AppCompatButton)v.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String token = DingApplication.getInstance().getToken();
                int nodid = DingApplication.getInstance().getNodId();
                if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
                if (isAdded()) {
                    ManagerControler.addEmployee(token, nodid, employeemodel, new GetRegisterControlerListener() {
                        @Override
                        public void onRegisterResultListener(boolean error, String message) {
                            try {
                                mView.dismiss();
                                if (error) {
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
                                } else {
                                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.success_add_employee_msg), Toast.LENGTH_SHORT).show();
                                    String g = employeemodel.getGender().equals("male") ? getActivity().getResources().getString(R.string.male_title3) : getActivity().getResources().getString(R.string.female_title3);
                                    String name = employeemodel.getFirst_name() + " " + employeemodel.getLast_name();
                                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_FINAL_ADDEMPLOYEE_FRAGMENT, g + "," + name);
                                }
                            } catch (Exception ex) {

                            }

                        }
                    });
                }
            }
        });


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
                    if (getActivity() != null){
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_EMPLOYEE_FRAGMENT,modelString);
                    }else{
                        Intent managerIntent = new Intent(DingApplication.getInstance().getContext(),ManagerActivity.class);
                        DingApplication.getInstance().getContext().startActivity(managerIntent);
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
