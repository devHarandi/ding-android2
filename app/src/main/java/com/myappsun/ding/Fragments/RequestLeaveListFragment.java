package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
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
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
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
import com.myappsun.ding.Utils.ItemClickSupport;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.View.LeaveListAdapter;
import com.myappsun.ding.View.MyGridLayoutManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import me.toptas.fancyshowcase.FancyShowCaseView;
import me.toptas.fancyshowcase.OnViewInflateListener;

/**
 * Created by APPSUN101 on 2017-03-11.
 */

public class RequestLeaveListFragment extends Fragment {

    private RecyclerView leaveList;
    private CatLoadingView mView;
    private TextView emptyText;
    private int page = 0;
    LinearLayoutManager llm;
    LeaveListAdapter adapter;
    List<LeaveModel> dataList;
    private boolean loading = false;
    private boolean hasMore = true;
    private FancyShowCaseView fancyShowCaseView0,fancyShowCaseView1, fancyShowCaseView2,fancyShowCaseView3;

    private int last_page = 0,per_page = 0,total = 0;

    private View myView;
    public static final RequestLeaveListFragment newInstance() {
        RequestLeaveListFragment f = new RequestLeaveListFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.request_leavelist_fragment, container, false);
        mView = new CatLoadingView();
        AppHelper.changeFont(v);

        emptyText = (TextView) v.findViewById(R.id.empty_list);

        if (AppHelper.getRequestType().equals("leave")) {
            emptyText.setText(getActivity().getResources().getString(R.string.empty_leave_msg));
        } else {
            emptyText.setText(getActivity().getResources().getString(R.string.empty_mission_msg));
        }


        leaveList = (RecyclerView) v.findViewById(R.id.leave_list);
        llm = new MyGridLayoutManager(DingApplication.getInstance().getContext());
        llm.setOrientation(LinearLayoutManager.VERTICAL);
        getData();

        FloatingActionButton fab = (FloatingActionButton) v.findViewById(R.id.leave_fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (DingApplication.getInstance().isManager()) {
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_ADDLEAVE_FRAGMENT, "");
                } else {
                    ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_ADDLEAVE_FRAGMENT, "");
                }

            }
        });
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ImageButton refreshBtn = (ImageButton) toolbar.findViewById(R.id.refresh_btn);
        refreshBtn.setVisibility(View.VISIBLE);
        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hasMore = true;
                page = 0;
                getData();
            }
        });
        myView = v;
        return v;
    }
    private void showGuidMision(){
        if (isAdded()) {
            if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION)) {
                fancyShowCaseView3 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(myView.findViewById(R.id.leave_fab))
                        .fitSystemWindows(true)
                        .focusCircleRadiusFactor(1.5)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.request_coach_mission_add));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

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
                                RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                                params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                                view.findViewById(R.id.btn_action_1).setLayoutParams(params);
                            }
                        })
                        .closeOnTouch(false)
                        .build();

                if (fancyShowCaseView3 != null) {
                    fancyShowCaseView3.show();
                }

                fancyShowCaseView3.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
                            fancyShowCaseView3.removeView();
                        }


                        AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                    }
                });
            }
        }
    }
    private void showGuid(){
        if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST) && isAdded()){
            fancyShowCaseView3 = new FancyShowCaseView.Builder(getActivity())
                    .focusOn(myView.findViewById(R.id.leave_fab))
                    .focusCircleRadiusFactor(1.5)
                    .fitSystemWindows(true)
                    .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                        @Override
                        public void onViewInflated(View view) {
                            ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.request_coach_leave_add));
                            ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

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
                            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                            params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                            view.findViewById(R.id.btn_action_1).setLayoutParams(params);
                        }
                    })
                    .closeOnTouch(false)
                    .build();
            fancyShowCaseView0 = new FancyShowCaseView.Builder(getActivity())
                    .focusOn((((LinearLayout)((LinearLayout)((TabLayout)getActivity().findViewById(R.id.tablayout)).getChildAt(0)).getChildAt(0)).getChildAt(1)))
                    .focusCircleRadiusFactor(1.5)
                    .fitSystemWindows(true)
                    .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                        @Override
                        public void onViewInflated(View view) {
                            ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.attendance_rewquest_guid_help));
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
            fancyShowCaseView1 = new FancyShowCaseView.Builder(getActivity())
                    .focusOn((((LinearLayout)((LinearLayout)((TabLayout)getActivity().findViewById(R.id.tablayout)).getChildAt(0)).getChildAt(1)).getChildAt(1)))
                    .focusCircleRadiusFactor(1.5)
                    .fitSystemWindows(true)
                    .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                        @Override
                        public void onViewInflated(View view) {
                            ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.mission_title_guid));
                            ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                            view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    fancyShowCaseView1.removeView();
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

            fancyShowCaseView2 = new FancyShowCaseView.Builder(getActivity())
                    .focusOn((((LinearLayout)((LinearLayout)((TabLayout)getActivity().findViewById(R.id.tablayout)).getChildAt(0)).getChildAt(2)).getChildAt(1)))
                    .focusCircleRadiusFactor(1.5)
                    .fitSystemWindows(true)
                    .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                        @Override
                        public void onViewInflated(View view) {
                            ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.leave_title_guid));
                            ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                            view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    fancyShowCaseView2.removeView();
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


            if (fancyShowCaseView0 != null){
                fancyShowCaseView0.show();
            }

            fancyShowCaseView0.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (fancyShowCaseView0 != null && fancyShowCaseView0.isShown()){
                        fancyShowCaseView0.removeView();
                    }
                    if (fancyShowCaseView1 != null){
                        fancyShowCaseView1.show();
                    }
                }
            });

            fancyShowCaseView1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()){
                        fancyShowCaseView1.removeView();
                    }
                    if (fancyShowCaseView2 != null){
                        fancyShowCaseView2.show();
                    }


                }
            });

            fancyShowCaseView2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (fancyShowCaseView2 != null && fancyShowCaseView2.isShown()){
                        fancyShowCaseView2.removeView();
                    }
                    if (fancyShowCaseView3 != null){
                        fancyShowCaseView3.show();
                    }


                }
            });
            fancyShowCaseView3.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()){
                        fancyShowCaseView3.removeView();
                    }

                    AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                }
            });
        }
    }

    private void getData() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();

            Fragment frag = getActivity().getSupportFragmentManager().findFragmentByTag("MVIEW_SHOW");
            if (frag != null) {
                getActivity().getSupportFragmentManager().beginTransaction().remove(frag).commit();
            }
            page = page + 1;
            if (page == 1) {
                if (!mView.isVisible() && !mView.isAdded()) {
                    mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
                } else {
                    mView.dismiss();
                    if (!mView.isAdded())
                        mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
                }
            }

            ManagerControler.getLeaveMissionList(token, nodid, AppHelper.getRequestType(), String.valueOf(page), new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    showGuid();
                    if (AppHelper.getRequestType().equals("mission")) {
                        showGuidMision();
                    }
                    try {
                        mView.dismiss();
                        if (!error) {
                            try {
                                JSONArray employeeArray = new JSONObject(message).getJSONArray("items");
                                last_page = new JSONObject(message).getInt("last_page");
                                per_page = new JSONObject(message).getInt("per_page");
                                total = new JSONObject(message).getInt("total");
                                if (page == 1) {
                                    if (employeeArray.length() > 0) {
                                        emptyText.setVisibility(View.GONE);
                                        showList(employeeArray);
                                    } else {
                                        emptyText.setVisibility(View.VISIBLE);
                                    }
                                } else {
                                    for (int i = 0; i < employeeArray.length(); i++) {
                                        LeaveModel model = (new GsonHelper<LeaveModel>()).ConvertStringToModel(employeeArray.getJSONObject(i).toString(),
                                                LeaveModel.class);
                                        dataList.add(model);
                                    }

                                    adapter.notifyDataSetChanged();
                                }
                                loading = false;
                            } catch (JSONException e) {
                                e.printStackTrace();
                                hasMore = false;
                                loading = false;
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
                            hasMore = false;
                            loading = false;
                        }
                    } catch (Exception ex) {
                        hasMore = false;
                        loading = false;
                    }


                }
            });
        }
    }

    private void showList(JSONArray array) throws JSONException {
        if (isAdded()) {
            dataList = new ArrayList<>();

            for (int i = 0; i < array.length(); i++) {
                LeaveModel model = (new GsonHelper<LeaveModel>()).ConvertStringToModel(array.getJSONObject(i).toString(),
                        LeaveModel.class);
                dataList.add(model);
            }
            adapter = new LeaveListAdapter(dataList);
            leaveList.setAdapter(adapter);

            leaveList.setLayoutManager(llm);
            leaveList.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    if (dy > 0){
                        LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                        assert layoutManager != null;
                        int visibleItemCount = layoutManager.getChildCount();
                        int totalItemCount = layoutManager.getItemCount();
                        int lastPosition = layoutManager.findFirstVisibleItemPosition();
                        if ((visibleItemCount + lastPosition) >= totalItemCount) {
                            if (!loading && hasMore) {
                                loading = true;
                                getData();
                            }
                        }
                    }
                }
            });


            ItemClickSupport.addTo(leaveList).setOnItemClickListener(new ItemClickSupport.OnItemClickListener() {
                @Override
                public void onItemClicked(RecyclerView recyclerView, int position, View v) {
                    final long editShiftId = dataList.get(position).getId();

                    if (DingApplication.getInstance().isManager()) {
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_EDITLEAVE_FRAGMENT,
                                String.valueOf(editShiftId));
                    } else {
                        ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_EDITLEAVE_FRAGMENT,
                                String.valueOf(editShiftId));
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
                    if (getActivity() == null) {
                        if (DingApplication.getInstance().isManager()) {
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ManagerActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        } else {
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), EmployeeManageActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        }
                    }else{
                        if (DingApplication.getInstance().isManager()) {
                            ((ManagerActivity)getActivity()).changeFragment(ManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
                        }else{
                            ((EmployeeManageActivity)getActivity()).changeFragment(EmployeeManageFragmentEnum.EMPLOYE_MANAGE_INSERTSTATE_FRAGMENT, "");
                        }
                        //getActivity().onBackPressed();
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
        if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()){
            fancyShowCaseView1.removeView();
        }
        if (fancyShowCaseView2 != null && fancyShowCaseView2.isShown()){
            fancyShowCaseView2.removeView();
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
