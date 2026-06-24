package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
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
import com.myappsun.ding.Model.ReportDayModel;
import com.myappsun.ding.Model.ReportTimeModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.View.MyGridLayoutManager;
import com.myappsun.ding.View.ReportDayTimeAdapter;
import com.myappsun.ding.View.RportAdapterListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportDayFragment extends Fragment {
    private String modelString;
    private CatLoadingView mView;
    private String sendDate;
    private long employeId;
    private String employeName;
    private RecyclerView listView;
    private ReportDayModel dataList;
    private TextView shiftTxt,totalWorkTxt,delayTxt,exitTxt,absenceTxt,overTxt,missionTxt,hourVacTxt,dayVacTxt,dayMissTxt,
                     noItemTxt;
    private List<ReportTimeModel> timeList = new ArrayList<>();

    private boolean refreshState = false;
    public static final ReportDayFragment newInstance(String data)
    {
        ReportDayFragment f = new ReportDayFragment();
        Bundle bdl = new Bundle();
        bdl.putString("modelstring", data);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        modelString = getArguments().get("modelstring").toString();
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.report_day_fragment, container, false);

        mView = new CatLoadingView();

        sendDate = modelString.split(",")[0];
        employeId = Long.parseLong(modelString.split(",")[1]);
        employeName =  modelString.split(",")[2];


        shiftTxt = (TextView)v.findViewById(R.id.totalshift_txt);
        totalWorkTxt = (TextView)v.findViewById(R.id.totalwork_txt);
        delayTxt = (TextView)v.findViewById(R.id.totaldelay_txt);
        exitTxt = (TextView)v.findViewById(R.id.totalexit_txt);
        absenceTxt = (TextView)v.findViewById(R.id.totalabsence_txt);
        overTxt = (TextView)v.findViewById(R.id.totalover_txt);
        missionTxt = (TextView)v.findViewById(R.id.totalmission_txt);
        hourVacTxt = (TextView)v.findViewById(R.id.totalvachour_txt);
        dayVacTxt = (TextView)v.findViewById(R.id.totalvacday_txt);
        dayMissTxt = (TextView)v.findViewById(R.id.totalmissday_txt);
        noItemTxt = (TextView)v.findViewById(R.id.noitem_txt);

        TextView nameTxt = (TextView)v.findViewById(R.id.eploye_name_txt);
        nameTxt.setText(getActivity().getResources().getString(R.string.employee_title5) + " " + employeName);
        listView = (RecyclerView)v.findViewById(R.id.thisday_list);

        String persian = AppHelper.convertGDateToPDate(sendDate,true);
        String[] persianDates = persian.split("/");

        String title = String.valueOf(String.valueOf(persianDates[2]) + " " + AppHelper.getPersianMothName(Integer.parseInt(persianDates[1])) +
                " " + String.valueOf(persianDates[0]));

        FloatingActionButton addBtn = (FloatingActionButton)v.findViewById(R.id.add_time_btn);
        if (!DingApplication.getInstance().isManager()){
            addBtn.setVisibility(View.GONE);
        }else{
            addBtn.setVisibility(View.VISIBLE);
        }
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ReportActivity)getActivity()).changeFragment(ReportFragmentEnum.REPORT_EDIT_FRAGMENT,
                        "edit" + "!" + "" + "!" + employeId + "!" + sendDate,false,false);
            }
        });

        Toolbar toolbar = (Toolbar)getActivity().findViewById(R.id.toolbar);
        TextView dateTxt = (TextView)v.findViewById(R.id.dadate_btn);
        dateTxt.setText(title);
        ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.report_special_page_title) +
                System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());
        ImageButton refreshBtn = (ImageButton) toolbar.findViewById(R.id.refresh_btn);
        refreshBtn.setVisibility(View.VISIBLE);
        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!refreshState){
                    refreshState = true;
                    getDataFromServer();
                }

            }
        });
        AppHelper.changeFont(v);
        AppHelper.changeNumericFont(((TextView)toolbar.findViewById(R.id.toolbar_title)));
        getDataFromServer();
        return v;
    }

    private void getDataFromServer() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            ReportController.getDayReport(token, nodeid, employeId, sendDate, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        refreshState = false;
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

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK){

                    if (getActivity() != null){
                        ((ReportActivity)getActivity()).changeFragment(ReportFragmentEnum.REPORT_ALL_FRAGMENT,"",false,false);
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
    private void setRecycler(){
        if (isAdded()) {
            timeList = dataList.getTimeList();
            if (timeList.size() > 0) {
                noItemTxt.setVisibility(View.GONE);
                ReportDayTimeAdapter adapter = new ReportDayTimeAdapter(dataList.getTimeList(), getActivity().getApplicationContext(), modelString, new RportAdapterListener() {
                    @Override
                    public void getAction(int pos, long id, String action) {
                        if (action.equals("remove")) {
                            showMessageDialog(id);
                        } else if (action.equals("edit")) {
                            String sendString = (new GsonHelper<ReportTimeModel>()).convertModelToString(timeList.get(pos));
                            ((ReportActivity) getActivity()).changeFragment(ReportFragmentEnum.REPORT_EDIT_FRAGMENT,
                                    "edit" + "!" + sendString + "!" + employeId + "!" + sendDate, false, false);
                        }
                    }
                });
                listView.setAdapter(adapter);

                MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
                llm.setOrientation(LinearLayoutManager.VERTICAL);
                listView.setLayoutManager(llm);
            } else {
                listView.setVisibility(View.INVISIBLE);
                noItemTxt.setVisibility(View.VISIBLE);
            }


            shiftTxt.setText(dataList.getTotalShift());
            totalWorkTxt.setText(dataList.getTotalWorked());
            delayTxt.setText(dataList.getTotalDelay());
            exitTxt.setText(dataList.getTotalExit());
            absenceTxt.setText(dataList.getTotalAbsende());
            overTxt.setText(dataList.getTotalOver());
            missionTxt.setText(dataList.getTotalMission());
            hourVacTxt.setText(dataList.getTotalHourVac());
            dayVacTxt.setText(dataList.isLeave() ? getActivity().getResources().getString(R.string.yes_title2) : getActivity().getResources().getString(R.string.no_title2));
            dayMissTxt.setText(dataList.isMission() ? getActivity().getResources().getString(R.string.yes_title3) : getActivity().getResources().getString(R.string.no_title3));
        }
    }

    private void removeAttendanceId(long id){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            ReportController.removeDayTime(token, nodeid, employeId, sendDate, id, new GetRegisterControlerListener() {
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
                            getDataFromServer();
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
