package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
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

import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.AttendanceReqModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.ItemClickSupport;
import com.myappsun.ding.View.MyGridLayoutManager;
import com.myappsun.ding.View.OfficialHoliddayListener;
import com.myappsun.ding.View.RequstAttendanceAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import me.toptas.fancyshowcase.FancyShowCaseView;
import me.toptas.fancyshowcase.OnViewInflateListener;

/**
 * Created by APPSUN101 on 2017-03-11.
 */

public class RequestAttendanceListFragment extends Fragment {

    private RecyclerView leaveList;
    private CatLoadingView mView;
    private TextView emptyText;
    private int page = 0;
    LinearLayoutManager llm;
    RequstAttendanceAdapter adapter;
    List<AttendanceReqModel> dataList;
    private boolean loading = false;
    private boolean hasMore = true;
    private FancyShowCaseView fancyShowCaseView3;

    private int last_page = 0,per_page = 0,total = 0;

    private View myView;
    public static final RequestAttendanceListFragment newInstance() {
        RequestAttendanceListFragment f = new RequestAttendanceListFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.request_leavelist_fragment, container, false);
        mView = new CatLoadingView();
        AppHelper.changeFont(v);

        emptyText = (TextView) v.findViewById(R.id.empty_list);

        emptyText.setText(getActivity().getResources().getString(R.string.norequest_attendance_status_finish));


        leaveList = (RecyclerView) v.findViewById(R.id.leave_list);
        llm = new MyGridLayoutManager(DingApplication.getInstance().getContext());
        llm.setOrientation(LinearLayoutManager.VERTICAL);
        getData();

        FloatingActionButton fab = (FloatingActionButton) v.findViewById(R.id.leave_fab);
        if (DingApplication.getInstance().isManager()) {
            fab.setVisibility(View.GONE);
        }else{
            fab.setVisibility(View.VISIBLE);
        }
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (DingApplication.getInstance().isManager()) {
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_ADDLEAVE_FRAGMENT, "");
                } else {
                    ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_ADDATTENDANCE_FRAGMENT, "");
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
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.attendance_rewquest_add_guid_help));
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

    private void getData() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();

        /*Fragment frag = getActivity().getSupportFragmentManager().findFragmentByTag("MVIEW_SHOW");
        if (frag != null){
            getActivity().getSupportFragmentManager().beginTransaction().remove(frag).commit();
        }*/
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

            ManagerControler.getRequestAttendanceList(token, nodid, String.valueOf(page), new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    if (!DingApplication.getInstance().isManager()) {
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
                                        dataList.clear();
                                        adapter.notifyDataSetChanged();
                                    }
                                } else {
                                    for (int i = 0; i < employeeArray.length(); i++) {
                                        AttendanceReqModel model = (new GsonHelper<AttendanceReqModel>()).ConvertStringToModel(employeeArray.getJSONObject(i).toString(),
                                                AttendanceReqModel.class);
                                        dataList.add(model);
                                    }

                                    adapter.notifyDataSetChanged();
                                }
                                loading = false;
                            } catch (JSONException e) {
                                hasMore = false;
                                loading = false;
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
                AttendanceReqModel model = (new GsonHelper<AttendanceReqModel>()).ConvertStringToModel(array.getJSONObject(i).toString(),
                        AttendanceReqModel.class);
                dataList.add(model);
            }
            adapter = new RequstAttendanceAdapter(dataList, getActivity().getApplicationContext(), new OfficialHoliddayListener() {
                @Override
                public void getItemChangeChecked(int pos, boolean isChecked) {
                    if (isChecked) {

                        long removeid = dataList.get(pos).getId();
                        String token = DingApplication.getInstance().getToken();
                        int nodid = DingApplication.getInstance().getNodId();
                        if (!mView.isAdded())
                            mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
                        ManagerControler.removeAttendanceRequest(token, nodid, removeid, new GetRegisterControlerListener() {
                            @Override
                            public void onRegisterResultListener(boolean error, String message) {
                                try {

                                    if (!error) {
                                        page = 0;
                                        getData();
                                    } else {
                                        mView.dismiss();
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
                                    mView.dismiss();
                                }


                            }
                        });
                    }
                }
            });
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
                    AttendanceReqModel editModel = dataList.get(position);

                    if (DingApplication.getInstance().isManager()/* && !dataList.get(position).is_finished()*/) {
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_EDITATTENDANCE_FRAGMENT,
                                (new GsonHelper<AttendanceReqModel>()).convertModelToString(editModel));
                    }/* else if (DingApplication.getInstance().isManager() && dataList.get(position).is_finished()) {
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_VIEWATTENDANCE_FRAGMENT,
                            (new GsonHelper<AttendanceReqModel>()).convertModelToString(editModel));
                }*/ else if (!DingApplication.getInstance().isManager()) {
                        ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_REQUEST_VIEWATTENDANCE_FRAGMENT,
                                (new GsonHelper<AttendanceReqModel>()).convertModelToString(editModel));
                    }

                }
            });
        }
    }

    public void onResume() {
        super.onResume();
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
        if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()){
            fancyShowCaseView3.removeView();
        }
        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        super.onPause();
    }
}
