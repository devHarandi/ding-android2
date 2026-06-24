package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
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
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.LiveDetaileModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.View.LiveShiftAdapter;
import com.myappsun.ding.View.LiveTimeAdapter;
import com.myappsun.ding.View.MyGridLayoutManager;

/**
 * Created by APPSUN101 on 2017-03-16.
 */

public class ManageLiveDetaileFragment extends Fragment {
    String dataString;
    private CatLoadingView mView;
    private TextView employeeName;
    private RecyclerView shiftList, timeList;
    private LiveDetaileModel model;
    private TextView emptySubShift, emptyEmployee;

    public static final ManageLiveDetaileFragment newInstance(String data) {
        ManageLiveDetaileFragment f = new ManageLiveDetaileFragment();
        Bundle bdl = new Bundle(1);
        bdl.putString("modelst", data);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dataString = getArguments().get("modelst").toString();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.employee_live_detailes, container, false);
        AppHelper.changeFont(v);
        mView = new CatLoadingView();
        Log.d("ContextStatus","ManageLiveDetaileFragment");
        employeeName = (TextView) v.findViewById(R.id.eploye_name_txt);
        shiftList = (RecyclerView) v.findViewById(R.id.thisday_list);
        timeList = (RecyclerView) v.findViewById(R.id.attendande_list);
        emptySubShift = (TextView) v.findViewById(R.id.empty_subshift);
        emptyEmployee = (TextView) v.findViewById(R.id.empty_employee);
        emptySubShift.setVisibility(View.GONE);
        emptyEmployee.setVisibility(View.GONE);


        if (AppHelper.isModeSimple()) {
            v.findViewById(R.id.shif_tname_txt).setVisibility(View.GONE);
            shiftList.setVisibility(View.GONE);
            emptySubShift.setVisibility(View.GONE);
            ConstraintLayout rootlayout = (ConstraintLayout) v.findViewById(R.id.root);
            ConstraintSet set = new ConstraintSet();
            set.clone(rootlayout);
            set.connect(R.id.time_tname_txt, ConstraintSet.TOP, R.id.eploye_name_txt, ConstraintSet.BOTTOM);
            set.applyTo(rootlayout);
        }/*else{
            v.findViewById(R.id.shif_tname_txt).setVisibility(View.VISIBLE);
            shiftList.setVisibility(View.VISIBLE);
            set.connect(R.id.time_tname_txt,ConstraintSet.TOP,R.id.guideline1,ConstraintSet.TOP);
            set.applyTo(rootlayout);
        }*/
        String token = DingApplication.getInstance().getToken();
        int nodeid = DingApplication.getInstance().getNodId();
        long employeeId = Long.parseLong(dataString);
        if (!mView.isAdded())
            mView.show(getActivity().getSupportFragmentManager(), "");
        if (isAdded()) {
            ManagerControler.getLiveDetaile(token, nodeid, employeeId, new GetRegisterControlerListener() {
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
                            model = (new GsonHelper<LiveDetaileModel>()).ConvertStringToModel(message, LiveDetaileModel.class);
                            employeeName.setText(model.getFirst_name() + " " + model.getLast_name());
                            showList();
                        }
                    } catch (Exception ex) {

                    }

                }
            });
        }
        return v;
    }

    private void showList() {
        if (isAdded()) {
            if (!AppHelper.isModeSimple()) {
                if (model.getSub_shifts() != null && model.getSub_shifts().size() > 0) {

                    shiftList.setVisibility(View.VISIBLE);
                    emptySubShift.setVisibility(View.GONE);
                    LiveShiftAdapter adapt = new LiveShiftAdapter(model.getSub_shifts(), getActivity().getApplicationContext());
                    shiftList.setAdapter(adapt);
                    MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
                    llm.setOrientation(LinearLayoutManager.VERTICAL);
                    shiftList.setLayoutManager(llm);

                } else {
                    shiftList = null;
                    emptySubShift.setVisibility(View.VISIBLE);
                    //shiftList.setVisibility(View.GONE);
                }
            }


            if (model.getAttendances() != null && model.getAttendances().size() > 0) {
                timeList.setVisibility(View.VISIBLE);
                emptyEmployee.setVisibility(View.GONE);
                LiveTimeAdapter timeadapt = new LiveTimeAdapter(model.getAttendances(), getActivity().getApplicationContext());
                timeList.setAdapter(timeadapt);
                MyGridLayoutManager llm2 = new MyGridLayoutManager(getActivity().getApplicationContext());
                llm2.setOrientation(LinearLayoutManager.VERTICAL);
                timeList.setLayoutManager(llm2);
            } else {
                timeList = null;
                emptyEmployee.setVisibility(View.VISIBLE);
                //timeList.setVisibility(View.GONE);
            }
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

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    if (getActivity() != null) {
                        if (DingApplication.getInstance().isManager()) {
                            ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
                        } else {
                            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
                        }

                    } else {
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
}
