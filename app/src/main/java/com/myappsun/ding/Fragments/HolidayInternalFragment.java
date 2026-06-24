package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Library.horizontalnumberpicker.HorizontalNumberPicker;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.PersianDatePicker;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Model.InternalHolidayModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.View.InternalHoliddayAdapter;
import com.myappsun.ding.View.MyGridLayoutManager;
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

public class HolidayInternalFragment extends Fragment {

    private int selectedYear = 1395;
    private AppCompatButton yearBtn;
    private TextView yearTitle;
    private RecyclerView internalList;
    private CatLoadingView mView;
    private AppCompatButton dateBtn;
    private Dialog mdialog;
    public static final HolidayInternalFragment newInstance() {
        HolidayInternalFragment f = new HolidayInternalFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        setRetainInstance(true);
        final View v = inflater.inflate(R.layout.holiday_internal_fragment, container, false);
        AppHelper.changeFont(v);

        yearBtn = (AppCompatButton) v.findViewById(R.id.select_year_btn);
        yearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shoeYearDialog();
            }
        });

        dateBtn = (AppCompatButton) v.findViewById(R.id.add_subshift_btn);
        dateBtn.setEnabled(false);
        dateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });
        yearTitle = (TextView) v.findViewById(R.id.year_title);

        mView = new CatLoadingView();
        internalList = (RecyclerView) v.findViewById(R.id.internal_list);
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.set(Calendar.HOUR_OF_DAY, 7);
        cal.set(Calendar.MINUTE, 30);
        cal.set(Calendar.SECOND, 30);
        PersianCalendar pcal = new PersianCalendar(cal.getTimeInMillis());
        selectedYear = pcal.getPersianYear();
        if (ManagerControler.isEdit) {
            yearBtn.setText(String.valueOf(selectedYear));
            dateBtn.setEnabled(true);
            getEditHoliday();
        }

        return v;
    }

    private void getEditHoliday() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            ManagerControler.getEditShiftInternalHoliday(token, nodid, ManagerControler.editShiftId, selectedYear, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {
                            try {
                                JSONObject objroot = new JSONObject(message);
                                JSONArray array = objroot.getJSONArray("items");
                                if (array.length() > 0) {
                                    for (int i = 0; i < array.length(); i++) {
                                        JSONObject obj = array.getJSONObject(i);
                                        InternalHolidayModel model = (new GsonHelper<InternalHolidayModel>()).
                                                ConvertStringToModel(obj.toString(), InternalHolidayModel.class);
                                        model.setPersianYear(String.valueOf(selectedYear));
                                        if (searchList(ManagerControler.internalEditList, model) < 0 &&
                                                searchList(ManagerControler.internalData, model) < 0) {
                                            ManagerControler.internalData.add(model);
                                        }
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
    }

    private int searchList(List<InternalHolidayModel> list,InternalHolidayModel obj){
        int r = -1;
        if (list == null || list.size() == 0){
            return r;
        }
        for (int i = 0; i < list.size();i++){
            if (list.get(i).getId() == obj.getId() ){
                r = i;
            }
        }
        return r;
    }

    private void setRecycler() {
        if (isAdded()) {
            final List<InternalHolidayModel> tempList = new ArrayList<>();
            if (ManagerControler.internalData != null && ManagerControler.internalData.size() > 0) {
                for (int s = 0; s < ManagerControler.internalData.size(); s++) {
                    InternalHolidayModel tempModel = ManagerControler.internalData.get(s);
                    if (tempModel.getPersianYear().equals(String.valueOf(selectedYear))) {
                        tempList.add(tempModel);
                    }
                }

            }
            InternalHoliddayAdapter adapter = new InternalHoliddayAdapter(tempList, getActivity().getApplicationContext(),
                    new OfficialHoliddayListener() {
                        @Override
                        public void getItemChangeChecked(int pos, boolean isChecked) {
                            showMessageDialog(pos, tempList);
                        }
                    });
            internalList.setAdapter(adapter);
            MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
            llm.setOrientation(LinearLayoutManager.VERTICAL);
            internalList.setLayoutManager(llm);
        }
    }

    private void removeHoliday(int position,List<InternalHolidayModel> tempList){
        if (isAdded()) {
            int ind = searchModel(tempList.get(position));
            if (ManagerControler.isEdit) {

                InternalHolidayModel editModel = ManagerControler.internalData.get(ind);
                editModel.setDeleted(true);
                if (editModel.getId() != 0) {
                    ManagerControler.internalEditList.add(editModel);
                } else {
                    List<Integer> indexes = new ArrayList<>();
                    for (int i = 0; i < ManagerControler.internalEditList.size(); i++) {
                        InternalHolidayModel mm = ManagerControler.internalEditList.get(i);
                        if (mm.getTitle().equalsIgnoreCase(editModel.getTitle()) &&
                                mm.getDate().equalsIgnoreCase(editModel.getDate())) {
                            indexes.add(i);
                        }
                    }
                    for (int j = 0; j < indexes.size(); j++) {
                        ManagerControler.internalEditList.remove(indexes.get(j));
                    }
                }

            }
            ManagerControler.internalData.remove(ind);
            setRecycler();
        }
    }
    private void showMessageDialog(final int position,final List<InternalHolidayModel> tempList) {
        if (isAdded()) {
            mdialog = new Dialog(getActivity());
            mdialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            mdialog.setContentView(R.layout.exit_dialog);

            AppCompatButton okBtn = (AppCompatButton) mdialog.findViewById(R.id.ok_btn);
            okBtn.setText(getActivity().getResources().getString(R.string.yes_delete_intholoday_dialog_message));
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    removeHoliday(position, tempList);
                    mdialog.dismiss();
                }
            });
            AppCompatButton cancelBtn = (AppCompatButton) mdialog.findViewById(R.id.cancel_btn);
            cancelBtn.setText(getActivity().getResources().getString(R.string.no_delete_intholoday_dialog_message));
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mdialog.dismiss();
                    return;

                }
            });

            TextView messageTxt = (TextView) mdialog.findViewById(R.id.message_txt);
            messageTxt.setText(getActivity().getResources().getString(R.string.delete_intholoday_dialog_message));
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
    private int searchModel(InternalHolidayModel model){
        if (ManagerControler.internalData != null && ManagerControler.internalData.size() > 0) {
            for (int s = 0; s < ManagerControler.internalData.size(); s++) {
                InternalHolidayModel tempModel = ManagerControler.internalData.get(s);
                if (tempModel.getPersianYear().equals(model.getPersianYear()) &&
                        tempModel.getTitle().equals(model.getTitle()) &&
                        tempModel.getDate().equals(model.getDate())) {
                    return s;
                }
            }

        }
        return -1;
    }

    private void shoeYearDialog() {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.yearpicker_dialog);


            final HorizontalNumberPicker yearPicker = (HorizontalNumberPicker) dialog.findViewById(R.id.intenal_year_picker);
            yearPicker.getButtonMinusView().setText("<");
            yearPicker.getButtonPlusView().setText(">");

            Calendar cal = Calendar.getInstance(Locale.US);
            cal.set(Calendar.HOUR_OF_DAY, 7);
            cal.set(Calendar.MINUTE, 30);
            cal.set(Calendar.SECOND, 30);
            PersianCalendar pcal = new PersianCalendar(cal.getTimeInMillis());
            int currentYear = pcal.getPersianYear();
            yearPicker.setMaxValue(currentYear + 1);
            yearPicker.setMinValue(currentYear - 1);
            yearPicker.setValue(currentYear);

            yearPicker.getButtonMinusView().setTextColor(getResources().getColor(R.color.text_color));
            yearPicker.getButtonPlusView().setTextColor(getResources().getColor(R.color.text_color));
            yearPicker.getTextValueView()
                    .setTextColor(getResources().getColor(R.color.text_color));
            yearPicker.getButtonMinusView().setBackgroundColor(getResources().getColor(R.color.background_dark));
            yearPicker.getButtonPlusView().setBackgroundColor(getResources().getColor(R.color.background_dark));
            yearPicker.getButtonPlusView().setTextSize(22);
            yearPicker.getButtonMinusView().setTextSize(22);
            yearPicker.getTextValueView().setTextSize(22);
            yearPicker.setBackgroundResource(R.drawable.button_background_light);
            yearPicker.setValue(selectedYear);

            ImageView cancelBtn = (ImageView) dialog.findViewById(R.id.time_clos_btn);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });

            ImageView setBtn = (ImageView) dialog.findViewById(R.id.time_check_btn);
            setBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dateBtn.setEnabled(true);
                    yearBtn.setText(String.valueOf(yearPicker.getValue()));
                    yearTitle.setVisibility(View.VISIBLE);
                    selectedYear = yearPicker.getValue();
                    if (ManagerControler.isEdit) {
                        getEditHoliday();
                    }
                    if (ManagerControler.isDraft) {
                        setRecycler();
                    }
                    dialog.dismiss();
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

    private void showDatePicker() {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.date_picker_dialog);


            ImageView cancelBtn = (ImageView) dialog.findViewById(R.id.time_clos_btn);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });

            final EditText titleHolTxt = (EditText) dialog.findViewById(R.id.holiday_title);

            final PersianDatePicker datePicker = (PersianDatePicker) dialog.findViewById(R.id.persian_datepicker);
            datePicker.setOneYear(selectedYear);

            ImageView setBtn = (ImageView) dialog.findViewById(R.id.time_check_btn);
            setBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (titleHolTxt.getText().toString().trim().isEmpty()) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.seelct_holiday_name_msg), Toast.LENGTH_SHORT).show();
                    } else {

                        InternalHolidayModel intModel = new InternalHolidayModel();
                        intModel.setTitle(titleHolTxt.getText().toString());
                        long mili = datePicker.getDisplayPersianDate().getTimeInMillis();
                        Calendar cal = Calendar.getInstance(Locale.US);
                        cal.setTimeInMillis(mili);
                        int year = cal.get(Calendar.YEAR);
                        int month = cal.get(Calendar.MONTH) + 1;
                        int day = cal.get(Calendar.DAY_OF_MONTH);
                        String sendDate = String.valueOf(year) + "-" +
                                String.valueOf(month) + "-" +
                                String.valueOf(day);
                        intModel.setDate(sendDate);
                        intModel.setPersianYear(String.valueOf(selectedYear));
                        ManagerControler.internalData.add(intModel);
                        if (ManagerControler.isEdit) {
                            ManagerControler.internalEditList.add(new InternalHolidayModel(0, intModel.getTitle(), sendDate, false, String.valueOf(selectedYear)));
                        }
                        setRecycler();
                        dialog.dismiss();
                    }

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
    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()){
            mView.dismiss();
        }
        if (mdialog != null && mdialog.isShowing())
            mdialog.dismiss();
        super.onPause();
    }
}
