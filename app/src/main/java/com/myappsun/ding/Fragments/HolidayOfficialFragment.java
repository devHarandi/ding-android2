package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Library.horizontalnumberpicker.HorizontalNumberPicker;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Model.OfficialHolidayEditModel;
import com.myappsun.ding.Model.OfficialHolidayModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.View.MyGridLayoutManager;
import com.myappsun.ding.View.OfficialHoliddayAdapter;
import com.myappsun.ding.View.OfficialHoliddayListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Created by APPSUN101 on 2017-02-23.
 */

public class HolidayOfficialFragment extends Fragment {
    private List<OfficialHolidayModel> officialData = new ArrayList<>();
    private int selectedYear = 1395;
    private AppCompatButton yearBtn;
    private TextView yearTitle;
    private RecyclerView officialList;
    private CatLoadingView mView;
    private Dialog mdialog;

    public static final HolidayOfficialFragment newInstance() {
        HolidayOfficialFragment f = new HolidayOfficialFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        setRetainInstance(true);
        final View v = inflater.inflate(R.layout.holiday_officiial_fragment, container, false);
        AppHelper.changeFont(v);


        yearBtn = (AppCompatButton) v.findViewById(R.id.select_year_btn);
        yearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showYearDialog();
            }
        });

        yearTitle = (TextView) v.findViewById(R.id.year_title);
        officialList = (RecyclerView) v.findViewById(R.id.official_list);
        /*officialData.add(new OfficialHolidayModel(1,"شنبه 1 فروردین",true));
        officialData.add(new OfficialHolidayModel(2,"یکشنبه 2 فروردین",true));
        officialData.add(new OfficialHolidayModel(3,"دوشنبه 3 فروردین",true));*/
        mView = new CatLoadingView();
        AppCompatCheckBox allHoliDayCheck = (AppCompatCheckBox) v.findViewById(R.id.hasexpand_check);


        allHoliDayCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    ManagerControler.hasHoliday = true;
                    yearBtn.setEnabled(true);
                } else {
                    ManagerControler.hasHoliday = false;
                    yearBtn.setEnabled(false);
                    ManagerControler.officialRxceptionData = new ArrayList<>();
                    officialData.clear();
                    setRecycler();
                }
            }
        });
        if (ManagerControler.isEdit || ManagerControler.isDraft) {
            allHoliDayCheck.setChecked(ManagerControler.hasHoliday);
        } else {
            allHoliDayCheck.setChecked(true);
        }
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.set(Calendar.HOUR_OF_DAY, 7);
        cal.set(Calendar.MINUTE, 30);
        cal.set(Calendar.SECOND, 30);
        PersianCalendar pcal = new PersianCalendar(cal.getTimeInMillis());
        selectedYear = pcal.getPersianYear();
        if (ManagerControler.isEdit && allHoliDayCheck.isChecked()) {
            yearBtn.setText(String.valueOf(selectedYear));
            getOfficialHoliday();
        }
        return v;
    }

    private void getOfficialHoliday() {

            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            if (ManagerControler.isEdit) {
                if (isAdded()) {
                    ManagerControler.getEditShiftOfficialHoliday(token, nodid, ManagerControler.editShiftId, selectedYear, new GetRegisterControlerListener() {
                        @Override
                        public void onRegisterResultListener(boolean error, String message) {
                            try {
                                mView.dismiss();
                                if (!error) {
                                    try {
                                        JSONArray offHoliArray = (new JSONObject(message)).getJSONArray("items");
                                        if (offHoliArray.length() > 0) {
                                            officialData = new ArrayList<>();
                                            for (int i = 0; i < offHoliArray.length(); i++) {
                                                OfficialHolidayModel offHolModel =
                                                        (new GsonHelper<OfficialHolidayModel>()).ConvertStringToModel(offHoliArray.getJSONObject(i).toString(),
                                                                OfficialHolidayModel.class);
                                                if (!offHolModel.is_holiday()) {
                                                    ManagerControler.officialRxceptionData.add(offHolModel.getId());
                                                }
                                                officialData.add(offHolModel);
                                            }
                                            setRecycler();
                                        }
                                    } catch (JSONException e) {
                                        e.printStackTrace();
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
                                        Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                    }
                                }
                            } catch (Exception ex) {

                            }

                        }
                    });
                }
        } else {
                if (isAdded()){
                    ManagerControler.getOfficialHoliday(token, nodid, selectedYear, new GetRegisterControlerListener() {
                        @Override
                        public void onRegisterResultListener(boolean error, String message) {
                            try {
                                mView.dismiss();
                                if (!error) {
                                    try {
                                        JSONArray offHoliArray = (new JSONObject(message)).getJSONArray("items");
                                        if (offHoliArray.length() > 0) {
                                            officialData = new ArrayList<>();
                                            for (int i = 0; i < offHoliArray.length(); i++) {
                                                OfficialHolidayModel offHolModel =
                                                        (new GsonHelper<OfficialHolidayModel>()).ConvertStringToModel(offHoliArray.getJSONObject(i).toString(),
                                                                OfficialHolidayModel.class);
                                                officialData.add(offHolModel);
                                            }
                                        }
                                        setRecycler();
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                } else {
                                    if (message.contains("toserror")) {
                                        Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                        mainIntent.putExtra("toserror", "true");
                                        startActivity(mainIntent);
                                    } else {
                                        Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                    }
                                }
                            } catch (Exception ex) {

                            }

                        }
                    });
            }
        }

    }

    private void setRecycler() {
        if (isAdded()) {
            OfficialHoliddayAdapter adapter = new OfficialHoliddayAdapter(officialData, getActivity().getApplicationContext(), new OfficialHoliddayListener() {
                @Override
                public void getItemChangeChecked(int pos, boolean isChecked) {
                    OfficialHolidayModel model = new OfficialHolidayModel();
                    model = officialData.get(pos);
                    if (!isChecked) {
                        if (!ManagerControler.officialRxceptionData.contains(model.getId())) {
                            ManagerControler.officialRxceptionData.add(model.getId());
                            int ind = searchList(new OfficialHolidayEditModel(model.getId(), false));
                            if (ManagerControler.isEdit && ind < 0) {
                                ManagerControler.officialEditException.add(new OfficialHolidayEditModel(model.getId(), false));
                            } else {
                                if (ind < 0) {
                                    ManagerControler.officialEditException.add(new OfficialHolidayEditModel(model.getId(), false));
                                } else {
                                    ManagerControler.officialEditException.set(ind, new OfficialHolidayEditModel(model.getId(), false));
                                }

                            }
                        }
                    } else {

                        if (ManagerControler.officialRxceptionData.contains(model.getId())) {
                            int index = ManagerControler.officialRxceptionData.indexOf(model.getId());
                            ManagerControler.officialRxceptionData.remove(index);
                            int ind = searchList(new OfficialHolidayEditModel(model.getId(), true));
                            if (ManagerControler.isEdit && ind >= 0) {
                                ManagerControler.officialEditException.set(ind, new OfficialHolidayEditModel(model.getId(), true));
                            } else {
                                ManagerControler.officialEditException.add(new OfficialHolidayEditModel(model.getId(), true));
                            }
                        }
                    }

                }
            });
            officialList.setAdapter(adapter);
            MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
            llm.setOrientation(LinearLayoutManager.VERTICAL);
            officialList.setLayoutManager(llm);
        }
    }

    private int searchList(OfficialHolidayEditModel obj) {
        if (ManagerControler.officialEditException == null || ManagerControler.officialEditException.size() == 0) {
            return -1;
        }
        for (int i = 0; i < ManagerControler.officialEditException.size(); i++) {
            if (ManagerControler.officialEditException.get(i).getId() == obj.getId()) {
                return i;
            }
        }
        return -1;
    }

    private void showYearDialog() {
        if (isAdded()) {
            mdialog = new Dialog(getActivity());
            mdialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            mdialog.setContentView(R.layout.yearpicker_dialog);


            final HorizontalNumberPicker yearPicker = (HorizontalNumberPicker) mdialog.findViewById(R.id.intenal_year_picker);
            yearPicker.getButtonMinusView().setText("<");
            yearPicker.getButtonPlusView().setText(">");
            yearPicker.getButtonMinusView().setTextColor(getResources().getColor(R.color.text_color));
            yearPicker.getButtonPlusView().setTextColor(getResources().getColor(R.color.text_color));

            Calendar cal = Calendar.getInstance(Locale.US);
            cal.set(Calendar.HOUR_OF_DAY, 7);
            cal.set(Calendar.MINUTE, 30);
            cal.set(Calendar.SECOND, 30);
            PersianCalendar pcal = new PersianCalendar(cal.getTimeInMillis());
            int currentYear = pcal.getPersianYear();
            yearPicker.setMaxValue(currentYear + 1);
            yearPicker.setMinValue(currentYear - 1);
            yearPicker.setValue(currentYear);

            yearPicker.getTextValueView()
                    .setTextColor(getResources().getColor(R.color.text_color));
            yearPicker.getButtonMinusView().setBackgroundColor(getResources().getColor(R.color.background_dark));
            yearPicker.getButtonPlusView().setBackgroundColor(getResources().getColor(R.color.background_dark));
            yearPicker.getButtonPlusView().setTextSize(22);
            yearPicker.getButtonMinusView().setTextSize(22);
            yearPicker.getTextValueView().setTextSize(22);
            yearPicker.setBackgroundResource(R.drawable.button_background_light);
            yearPicker.setValue(selectedYear);

            ImageView cancelBtn = (ImageView) mdialog.findViewById(R.id.time_clos_btn);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mdialog.dismiss();
                }
            });

            ImageView setBtn = (ImageView) mdialog.findViewById(R.id.time_check_btn);
            setBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    yearBtn.setText(String.valueOf(yearPicker.getValue()));
                    yearTitle.setVisibility(View.VISIBLE);
                    selectedYear = yearPicker.getValue();
                    getOfficialHoliday();
                    mdialog.dismiss();
                }
            });
            ViewGroup view = (ViewGroup) mdialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(mdialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            mdialog.show();
            mdialog.getWindow().setAttributes(lp);
        }
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        if (mdialog != null && mdialog.isShowing())
            mdialog.dismiss();
        super.onPause();
    }
}
