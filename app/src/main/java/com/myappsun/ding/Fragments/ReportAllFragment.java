package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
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
import com.myappsun.ding.Model.ReportModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.ItemClickSupport;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.View.MyGridLayoutManager;
import com.myappsun.ding.View.ReportDayAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportAllFragment extends Fragment {
    private List<ReportModel> reportData = new ArrayList<>();
    private String dataString;
    private String persianYearMonth = "";
    private String startDate = "";
    private String endDate = "";
    private long emloyeId;
    private RecyclerView listView;
    String employeName;
    private TextView errorTxt;

    private boolean refreshState = false;

    private CatLoadingView mView;
    public static final ReportAllFragment newInstance(String data)
    {
        ReportAllFragment f = new ReportAllFragment();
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

        View v = inflater.inflate(R.layout.report_all_fragment, container, false);
        listView = (RecyclerView)v.findViewById(R.id.day_list);
        TextView yearMonthTxt = (TextView)v.findViewById(R.id.select_year_btn);
        TextView fromTxt = (TextView)v.findViewById(R.id.from_btn);
        TextView toTxt = (TextView)v.findViewById(R.id.to_btn);

        errorTxt = (TextView)v.findViewById(R.id.noitem_txt);

        LinearLayout specialLayout = (LinearLayout)v.findViewById(R.id.special_layout);
        LinearLayout monthLayout = (LinearLayout)v.findViewById(R.id.monthly_layout);

        mView = new CatLoadingView();

        String[] dataModel = dataString.split(",");
        emloyeId = Long.parseLong(dataModel[0]);
        employeName = dataModel[1];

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
        nameTxt.setText(getActivity().getResources().getString(R.string.employee_title6) + " " + employeName);


        Toolbar toolbar = (Toolbar)getActivity().findViewById(R.id.toolbar);
        ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.report_special_title) + System.getProperty("line.separator") +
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
        getDataFromServer();
        return v;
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

    private void getDataFromServer(){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodeid = DingApplication.getInstance().getNodId();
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

            ReportController.getAllReport(token, nodeid, emloyeId, startDate, endDate, persianYearMonth, new GetRegisterControlerListener() {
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
                                JSONArray daysArray = jsonObject.getJSONArray("days");
                                if (daysArray.length() > 0) {
                                    reportData.clear();
                                    for (int i = 0; i < daysArray.length(); i++) {
                                        ReportModel model = (new GsonHelper<ReportModel>()).ConvertStringToModel(daysArray.getJSONObject(i).toString(),
                                                ReportModel.class);
                                        reportData.add(model);
                                    }
                                    showRecycler();
                                } else {
                                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.no_data_find_msg), Toast.LENGTH_SHORT).show();
                                }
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

    private void showRecycler(){
        if (isAdded()) {
            if (reportData != null && reportData.size() > 0) {
                errorTxt.setVisibility(View.GONE);
                ReportDayAdapter adapter = new ReportDayAdapter(reportData, getActivity().getApplicationContext());
                listView.setNestedScrollingEnabled(true);
                listView.setAdapter(adapter);
                MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
                llm.setOrientation(LinearLayoutManager.VERTICAL);
                listView.setLayoutManager(llm);

                ItemClickSupport.addTo(listView).setOnItemClickListener(new ItemClickSupport.OnItemClickListener() {
                    @Override
                    public void onItemClicked(RecyclerView recyclerView, int position, View v) {
                        ReportModel selectModel = reportData.get(position);
                        String sendData = selectModel.getDate();
                        ((ReportActivity) getActivity()).changeFragment(ReportFragmentEnum.REPORT_DAY_FRAGMENT, sendData + "," +
                                String.valueOf(emloyeId) + "," + employeName, false, false);
                    }
                });
            } else {
                errorTxt.setVisibility(View.VISIBLE);
            }
        }
    }

}
