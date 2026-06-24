package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.EmployeListModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.ItemClickSupport;
import com.myappsun.ding.View.ManageEmployeeAdapter;
import com.myappsun.ding.View.MyGridLayoutManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import me.toptas.fancyshowcase.FancyShowCaseView;
import me.toptas.fancyshowcase.OnViewInflateListener;

/**
 * Created by APPSUN101 on 2017-02-21.
 */

public class ManageEmployeeListFragment extends Fragment {
    private CatLoadingView mView;
    private RecyclerView employeeList;
    private List<EmployeListModel> dataList;
    private TextView emptyText;
    private FancyShowCaseView fancyShowCaseView0, fancyShowCaseView3;
    private View myView;
    private ImageButton refreshBtn;
    private boolean refreshState = false;
    public static final ManageEmployeeListFragment newInstance() {
        ManageEmployeeListFragment f = new ManageEmployeeListFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.manage_employee_list_fragment, container, false);
        mView = new CatLoadingView();
        emptyText = (TextView)v.findViewById(R.id.empty_list);
        emptyText.setText(getActivity().getResources().getString(R.string.empty_employee_msg));
        AppHelper.changeFont(v);


        employeeList = (RecyclerView)v.findViewById(R.id.employee_list);

        getData();

        final FloatingActionButton fab = (FloatingActionButton)v.findViewById(R.id.employee_fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ManagerActivity)getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_EMPLOYEE_FRAGMENT,"");
            }
        });

        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        refreshBtn = (ImageButton) toolbar.findViewById(R.id.refresh_btn);
        refreshBtn.setVisibility(View.VISIBLE);
        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!refreshState){
                    refreshState = true;
                    getData();
                }

            }
        });

        TextView toolbarTitle = (TextView) toolbar.findViewById(R.id.toolbar_title);
        toolbarTitle.setText(getActivity().getResources().getString(R.string.employee_title_tab_title) +
                System.getProperty("line.separator") + DingApplication.getInstance().getNodTitle());

        myView = v;
        return v;
    }

    private void showGuid(){
        if (isAdded()) {
            try {
                if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST)) {
                    fancyShowCaseView0 = new FancyShowCaseView.Builder(getActivity())
                            .focusOn(refreshBtn)
                            .focusCircleRadiusFactor(1.5)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.refresh_employee_add_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            fancyShowCaseView0.removeView();
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                        }
                                    });
                                    ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                                }
                            })
                            .closeOnTouch(false)
                            .build();

                    fancyShowCaseView3 = new FancyShowCaseView.Builder(getActivity())
                            .focusOn(myView.findViewById(R.id.employee_fab))
                            .fitSystemWindows(true)
                            .focusCircleRadiusFactor(1.5)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.employee_add_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                                    params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                                    view.findViewById(R.id.btn_action_1).setLayoutParams(params);
                                    view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            fancyShowCaseView3.removeView();
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                        }
                                    });
                                    ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());

                                }
                            })
                            .closeOnTouch(false)
                            .build();

                    if (fancyShowCaseView0 != null) {
                        fancyShowCaseView0.show();
                    }

                    fancyShowCaseView0.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (fancyShowCaseView0 != null && fancyShowCaseView0.isShown()) {
                                fancyShowCaseView0.removeView();
                            }
                            if (fancyShowCaseView3 != null) {
                                fancyShowCaseView3.show();
                            }
                        }
                    });


                    fancyShowCaseView3.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
                                fancyShowCaseView3.removeView();
                            }

                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                        }
                    });
                }
            } catch (Exception ex) {

            }
        }
    }

    private void getData(){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();

            Fragment frag = getActivity().getSupportFragmentManager().findFragmentByTag("MVIEW_SHOW");
            if (frag != null) {
                getActivity().getSupportFragmentManager().beginTransaction().remove(frag).commit();
            }

            if (!mView.isVisible() && !mView.isAdded()) {
                mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
            } else {
                mView.dismiss();
                if (!mView.isAdded())
                    mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
            }

            ManagerControler.getEmployeeList(token, nodid, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    showGuid();
                    try {
                        mView.dismiss();
                        refreshState = false;
                        if (!error) {
                            try {
                                JSONArray employeeArray = new JSONObject(message).getJSONArray("items");
                                if (employeeArray.length() > 0) {
                                    emptyText.setVisibility(View.GONE);
                                    showList(employeeArray);
                                } else {
                                    emptyText.setText(getActivity().getResources().getString(R.string.empty_employee_msg));
                                    emptyText.setVisibility(View.VISIBLE);
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                                emptyText.setText(getActivity().getResources().getString(R.string.check_net_msg));
                                emptyText.setVisibility(View.VISIBLE);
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
                                emptyText.setText(getActivity().getResources().getString(R.string.check_net_msg));
                                emptyText.setVisibility(View.VISIBLE);
                                Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                            }

                        }
                    } catch (Exception ex) {

                    }


                }
            });
        }
    }

    private void showList(JSONArray array) throws JSONException {
        if (isAdded()) {
            dataList = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                EmployeListModel model = (new GsonHelper<EmployeListModel>()).ConvertStringToModel(array.getJSONObject(i).toString(),
                        EmployeListModel.class);
                dataList.add(model);
            }
            ManageEmployeeAdapter adapter = new ManageEmployeeAdapter(dataList, getActivity().getApplicationContext());
            employeeList.setAdapter(adapter);
            MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
            llm.setOrientation(LinearLayoutManager.VERTICAL);
            employeeList.setLayoutManager(llm);
            ItemClickSupport.addTo(employeeList).setOnItemClickListener(new ItemClickSupport.OnItemClickListener() {
                @Override
                public void onItemClicked(RecyclerView recyclerView, int position, View v) {
                    long empId = dataList.get(position).getId();
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYE_SPEC_FRAGMENT, String.valueOf(empId));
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

    @Override
    public void onPause() {
        if (fancyShowCaseView0 != null && fancyShowCaseView0.isShown()){
            fancyShowCaseView0.removeView();
        }
        if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()){
            fancyShowCaseView3.removeView();
        }

        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        super.onPause();
    }
}
