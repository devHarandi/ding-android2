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

import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

/**
 * Created by APPSUN101 on 2017-02-22.
 */

public class ManageAddEmployeeFinal extends Fragment {

    private String nameSt;

    public static final ManageAddEmployeeFinal newInstance(String data) {
        ManageAddEmployeeFinal f = new ManageAddEmployeeFinal();
        Bundle bdl = new Bundle(1);
        bdl.putString("modelst", data);
        f.setArguments(bdl);
        return f;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        nameSt = getArguments().get("modelst").toString();
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.manage_addemployee_final, container, false);
        Log.d("ContextStatus","ManageAddEmployeeFinal");
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.add_employee_title3) + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());
        String name = nameSt.split(",")[1];
        String gender = nameSt.split(",")[0];

        TextView txt = (TextView)v.findViewById(R.id.title_one);
        if (gender.contains("آقا")){
            txt.setText(gender + "ی" + " " + name + " " + getActivity().getResources().getString(R.string.add_employee_msg));
        }
        txt.setText(gender + " " + name + " " + getActivity().getResources().getString(R.string.add_employee_msg));

        AppCompatButton okBtn = (AppCompatButton)v.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ManagerActivity)getActivity()).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYEE_LIST_FRAGMENT,"");
            }
        });
        AppHelper.changeFont(v);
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

                    if (getActivity() == null){
                        Intent managerIntent = new Intent(DingApplication.getInstance().getContext(),ManagerActivity.class);
                        DingApplication.getInstance().getContext().startActivity(managerIntent);
                    }else{
                        getActivity().onBackPressed();
                    }
                    return true;
                }
                return false;
            }
        });
    }


}
