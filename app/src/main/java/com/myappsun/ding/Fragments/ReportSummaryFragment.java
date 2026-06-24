package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ReportActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Controlers.ReportController;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.ReportFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportSummaryFragment extends Fragment {

    private String dataString;
    private String persianYearMonth = "";
    private String startDate = "";
    private String endDate = "";
    private long emloyeId;

    private CatLoadingView mView;

    private TextView over_time,absent_time,delay_time,rush_time,leave_time,mission_time,shift_time,leave_days,work_time,mission_days;
    public static final ReportSummaryFragment newInstance(String data)
    {
        ReportSummaryFragment f = new ReportSummaryFragment();
        Bundle bdl = new Bundle();
        bdl.putString("datastring", data);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dataString = getArguments().get("datastring").toString();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.report_summary_fragment, container, false);

        TextView yearMonthTxt = (TextView)v.findViewById(R.id.select_year_btn);
        TextView fromTxt = (TextView)v.findViewById(R.id.from_btn);
        TextView toTxt = (TextView)v.findViewById(R.id.to_btn);

        LinearLayout specialLayout = (LinearLayout)v.findViewById(R.id.special_layout);
        LinearLayout monthLayout = (LinearLayout)v.findViewById(R.id.monthly_layout);

        mView = new CatLoadingView();

        String[] dataModel = dataString.split(",");
        emloyeId = Long.parseLong(dataModel[0]);
        String employeName = dataModel[1];

        if (dataModel.length == 4){
            specialLayout.setVisibility(View.INVISIBLE);
            monthLayout.setVisibility(View.VISIBLE);
            String[] per = dataModel[2].split("-");
            persianYearMonth = dataModel[2];
            yearMonthTxt.setText(AppHelper.getPersianMothName(Integer.parseInt(per[1])) + "/" + per[0]);
        }else{
            specialLayout.setVisibility(View.VISIBLE);
            monthLayout.setVisibility(View.INVISIBLE);
            startDate = dataModel[2];
            fromTxt.setText(AppHelper.convertGDateToPDate(startDate,true));
            endDate = dataModel[3];
            toTxt.setText(AppHelper.convertGDateToPDate(endDate,true));
        }

        TextView nameTxt = (TextView)v.findViewById(R.id.eploye_name_txt);
        nameTxt.setText(getActivity().getResources().getString(R.string.employee_title4) + " " + employeName);
        getSummaryReport();


        Toolbar toolbar = (Toolbar)getActivity().findViewById(R.id.toolbar);
        ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.report_summary_title) + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());
        AppHelper.changeFont(v);
        over_time = (TextView)v.findViewById(R.id.totalover_txt);
        absent_time = (TextView)v.findViewById(R.id.totalabsence_txt);
        delay_time = (TextView)v.findViewById(R.id.totaldelay_txt);
        rush_time = (TextView)v.findViewById(R.id.totalexit_txt);
        leave_time = (TextView)v.findViewById(R.id.totalvachour_txt);
        mission_time = (TextView)v.findViewById(R.id.totalmission_txt);
        shift_time = (TextView)v.findViewById(R.id.totalshift_txt);
        leave_days = (TextView)v.findViewById(R.id.totalvacday_txt);
        mission_days = (TextView)v.findViewById(R.id.totalmissionday_txt);
        work_time = (TextView)v.findViewById(R.id.totalwork_txt);
        return v;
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

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK){
                    if (getActivity() != null){
                        ((ReportActivity)getActivity()).changeFragment(ReportFragmentEnum.REPORT_MAIN_FRAGMENT,"",false,false);
                    }else{
                        Intent reportIntent = new Intent(DingApplication.getInstance().getContext(),ReportActivity.class);
                        DingApplication.getInstance().getContext().startActivity(reportIntent);
                    }
                    return true;
                }
                return false;
            }
        });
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
    private void getSummaryReport(){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");

            ReportController.getSummaryReport(token, nodeid, emloyeId, startDate, endDate, persianYearMonth, new GetRegisterControlerListener() {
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
                                if (getActivity() != null) {
                                    ((ReportActivity) getActivity()).changeFragment(ReportFragmentEnum.REPORT_MAIN_FRAGMENT, "", false, false);
                                } else {
                                    Intent reportIntent = new Intent(DingApplication.getInstance().getContext(), ReportActivity.class);
                                    DingApplication.getInstance().getContext().startActivity(reportIntent);
                                }
                            }

                        } else {
                            try {
                                JSONObject jsonObject = new JSONObject(message);
                                over_time.setText(jsonObject.getString("over_time"));
                                absent_time.setText(jsonObject.getString("absent_time"));
                                delay_time.setText(jsonObject.getString("delay_time"));
                                rush_time.setText(jsonObject.getString("rush_time"));
                                leave_time.setText(jsonObject.getString("leave_time"));
                                mission_time.setText(jsonObject.getString("mission_time"));
                                shift_time.setText(jsonObject.getString("shift_time"));
                                leave_days.setText(jsonObject.getString("leave_days"));
                                work_time.setText(jsonObject.getString("work_time"));
                                mission_days.setText(jsonObject.getString("mission_days"));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }

                    } catch (Exception ex) {

                    }


                }
            });
        }
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        super.onPause();
    }
}
