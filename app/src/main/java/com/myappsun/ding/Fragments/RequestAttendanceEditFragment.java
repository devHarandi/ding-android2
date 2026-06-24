package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.Controlers.ReportController;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.AttendanceReqModel;
import com.myappsun.ding.Model.ReportDayModel;
import com.myappsun.ding.Model.ReportTimeModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.View.MyGridLayoutManager;
import com.myappsun.ding.View.ReportDayTimeAdapter;
import com.myappsun.ding.View.RportAdapterListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by APPSUN101 on 7/24/2017.
 */

public class RequestAttendanceEditFragment extends Fragment {
    private String idSt;
    private CatLoadingView mView;
    private AttendanceReqModel reqModel;
    private RecyclerView dayList;
    private ReportDayModel dataList;
    private List<ReportTimeModel> timeList = new ArrayList<>();
    private TextView noItemTxt;
    private AppCompatTextView listTitleTxt;

    public static final RequestAttendanceEditFragment newInstance(String data) {
        RequestAttendanceEditFragment f = new RequestAttendanceEditFragment();
        Bundle bdl = new Bundle(1);
        bdl.putString("modelst", data);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        idSt = getArguments().get("modelst").toString();
        reqModel = (new GsonHelper<AttendanceReqModel>()).ConvertStringToModel(idSt,AttendanceReqModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.request_attendance_edit, container, false);

        mView = new CatLoadingView();
        Log.d("ContextStatus","RequestAttendanceEditFragment");
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);

        dayList = (RecyclerView)v.findViewById(R.id.thisday_list);
        noItemTxt = (TextView)v.findViewById(R.id.noitem_txt);
        listTitleTxt =(AppCompatTextView)v.findViewById(R.id.list_title);
        String persian = AppHelper.convertGDateToPDate(reqModel.getRequested_datetime().split(" ")[0],false);
        listTitleTxt.setText("لیست ورود و خروج های" + " " + persian);
        getReqData();

        TextView dateTxt = (TextView) v.findViewById(R.id.date_txt);
        TextView nameTxt = (TextView) v.findViewById(R.id.name_txt);
        TextView statusTxt = (TextView) v.findViewById(R.id.status_txt);
        TextView timeTxt = (TextView) v.findViewById(R.id.leave_type);
        AppCompatTextView employeeDescTxt = (AppCompatTextView) v.findViewById(R.id.desc_edttxt);
        TextInputLayout unitnameLayout = (TextInputLayout)v.findViewById(R.id.name_layout);
        unitnameLayout.setTypeface(DingApplication.getInstance().getCustomFont());
        employeeDescTxt.setMovementMethod(new ScrollingMovementMethod());

        employeeDescTxt.setText(reqModel.getEmployee_description());

        nameTxt.setText(reqModel.getEmployee_first_name() + " " + reqModel.getEmployee_last_name());
        dateTxt.setText(AppHelper.convertGDateToPDate(reqModel.getRequested_datetime().split(" ")[0], false));
        if (reqModel.is_finished()) {
            statusTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.status_title23) +
                    DingApplication.getInstance().getContext().getResources().getString(R.string.request_attendance_status_finish));
        } else{
            statusTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.status_title23) +
                    DingApplication.getInstance().getContext().getResources().getString(R.string.request_attendance_status_open));
        }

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
        timeTxt.setText(actionType + " " + exTimeSt + " ساعت " + timeString);

        FloatingActionButton addBtn = (FloatingActionButton)v.findViewById(R.id.leave_fab);

        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ManagerActivity)getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_TIMEEDITATTENDANCE_FRAGMENT,
                        (new GsonHelper<AttendanceReqModel>()).convertModelToString(reqModel));
            }
        });
        final AppCompatEditText ownerDestTxt = (AppCompatEditText)v.findViewById(R.id.ownerdest_edttxt);
        if (reqModel.getOwner_description() != null && !reqModel.getOwner_description().isEmpty()){
            ownerDestTxt.setText(reqModel.getOwner_description());
        }
        AppCompatButton confirmChange = (AppCompatButton)v.findViewById(R.id.register_btn);
        confirmChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String token = DingApplication.getInstance().getToken();
                int nodeid = DingApplication.getInstance().getNodId();
                if (!mView.isAdded())
                    mView.show(getActivity().getSupportFragmentManager(), "");
                if (isAdded()) {
                    ManagerControler.putAttendanceRequest(token, nodeid, reqModel.getId(), ownerDestTxt.getText().toString(), new GetRegisterControlerListener() {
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

                                    Toast.makeText(getActivity().getApplicationContext(), getActivity().getResources().getString(R.string.add_request_success_toast), Toast.LENGTH_SHORT).show();
                                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }

                        }
                    });
                }
            }
        });
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.request_attendance_text) +
                System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());


        AppHelper.changeFont(v);
        AppHelper.changeNumericFont(((TextView) toolbar.findViewById(R.id.toolbar_title)));
        return v;
    }

    private void getReqData() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            ReportController.getDayReport(token, nodeid, reqModel.getEmployee_id(), reqModel.getRequested_datetime().split(" ")[0], new GetRegisterControlerListener() {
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

                            dataList = (new GsonHelper<ReportDayModel>()).ConvertStringToModel(message, ReportDayModel.class);
                            setRecycler();
                        }
                    } catch (Exception ex) {

                    }

                }
            });
        }
    }
    private void setRecycler(){
        if (isAdded()) {
            timeList = dataList.getTimeList();
            if (timeList.size() > 0) {
                noItemTxt.setVisibility(View.GONE);
                ReportDayTimeAdapter adapter = new ReportDayTimeAdapter(dataList.getTimeList(), getActivity().getApplicationContext(), "", new RportAdapterListener() {
                    @Override
                    public void getAction(int pos, long id, String action) {
                        if (action.equals("remove")) {
                            showMessageDialog(id);
                        } else if (action.equals("edit")) {
                            String sendString = (new GsonHelper<ReportTimeModel>()).convertModelToString(timeList.get(pos));
                            ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_TIMEEDITATTENDANCE_FRAGMENT,
                                    (new GsonHelper<AttendanceReqModel>()).convertModelToString(reqModel) + "!" + sendString);
                        }
                    }
                });
                dayList.setAdapter(adapter);

                MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
                llm.setOrientation(LinearLayoutManager.VERTICAL);
                dayList.setLayoutManager(llm);
            } else {
                dayList.setVisibility(View.INVISIBLE);
                noItemTxt.setVisibility(View.VISIBLE);
            }
        }

    }
    private void showMessageDialog(final long id) {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.exit_dialog);

            TextView txtMessage = (TextView) dialog.findViewById(R.id.message_txt);
            txtMessage.setText(getActivity().getResources().getString(R.string.remove_confirm_msg));
            AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    removeAttendanceId(id);
                    dialog.dismiss();
                }
            });
            AppCompatButton cancelBtn = (AppCompatButton) dialog.findViewById(R.id.cancel_btn);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    return;

                }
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

    private void removeAttendanceId(long id){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            ReportController.removeDayTime(token, nodeid, reqModel.getEmployee_id(),
                    reqModel.getRequested_datetime().split(" ")[0], id, new GetRegisterControlerListener() {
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
                                    getReqData();
                                }
                            } catch (Exception ex) {

                            }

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

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    if (getActivity() != null){
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_REQUEST_MAIN_FRAGMENT, "");
                    }else{
                        Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ManagerActivity.class);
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
