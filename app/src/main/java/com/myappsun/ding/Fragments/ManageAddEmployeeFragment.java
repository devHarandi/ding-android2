package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.textfield.TextInputLayout;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Library.formattedittext.MaskedEditText;
import com.myappsun.ding.Model.EmployeeAddModel;
import com.myappsun.ding.Model.ShiftModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.View.MySpinnerAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-21.
 */

public class ManageAddEmployeeFragment extends Fragment {
    private List<String> genderData = new ArrayList<>();
    private List<String> shiftData = new ArrayList<>();
    private List<String> shiftTypeData = new ArrayList<>();
    private CatLoadingView mView;
    private List<ShiftModel> dataList = new ArrayList<>();
    private Spinner shiftTypeSpinner, genderSpinner, shiftSpinner;
    private AppCompatEditText nameTxt, lastNameTxt;
    private AppCompatCheckBox neddQrChk, viewReportChk, selfieRequired;
    private MaskedEditText mobileTxt;
    private String modelString = "";
    private EmployeeAddModel editModel = null;
    private MySpinnerAdapter shifttypedapter;

    private boolean advanceVisible = false;

    public static final ManageAddEmployeeFragment newInstance(String editData) {
        ManageAddEmployeeFragment f = new ManageAddEmployeeFragment();
        Bundle bdl = new Bundle(1);
        bdl.putString("modelst", editData);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        modelString = getArguments().get("modelst").toString();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.manage_add_employee_fragment, container, false);
        AppHelper.changeFont(v);
        Log.d("ContextStatus","ManageAddEmployeeFragment");
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.add_employee_title) + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());
        mView = new CatLoadingView();
        getAllShift(v);
        return v;
    }

    private void initView(View v) {
        genderData.add(getActivity().getResources().getString(R.string.gender_title2));
        genderData.add(getActivity().getResources().getString(R.string.male_title));
        genderData.add(getActivity().getResources().getString(R.string.female_title));

        shiftData.add(getActivity().getResources().getString(R.string.shift_title4));
        shiftData.add(getActivity().getResources().getString(R.string.has_shift_title2));
        shiftData.add(getActivity().getResources().getString(R.string.donthas_shift_title3));

        nameTxt = (AppCompatEditText) v.findViewById(R.id.name_edttxt);
        lastNameTxt = (AppCompatEditText) v.findViewById(R.id.lastname_edttxt);
        mobileTxt = (MaskedEditText) v.findViewById(R.id.phone_edttxt);
        neddQrChk = (AppCompatCheckBox) v.findViewById(R.id.reqired_check);
        viewReportChk = (AppCompatCheckBox) v.findViewById(R.id.report_check);
        selfieRequired = (AppCompatCheckBox) v.findViewById(R.id.selfie_check);

        TextInputLayout nameLayout = (TextInputLayout) v.findViewById(R.id.name_layout);
        TextInputLayout lastnameLayout = (TextInputLayout) v.findViewById(R.id.lastname_layout);
        nameLayout.setTypeface(DingApplication.getInstance().getCustomFont());
        lastnameLayout.setTypeface(DingApplication.getInstance().getCustomFont());


        final RelativeLayout advanceTitle = (RelativeLayout) v.findViewById(R.id.advance_title);
        final LinearLayout advanceLayout = (LinearLayout) v.findViewById(R.id.advance_layout);

        advanceTitle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (advanceVisible) {
                    advanceVisible = false;
                    advanceLayout.setVisibility(View.GONE);
                } else {
                    advanceVisible = true;
                    advanceLayout.setVisibility(View.VISIBLE);
                }
            }
        });
        final ImageView addShiftBtn = (ImageView) v.findViewById(R.id.add_shift_btn);

        if (((ManagerActivity) getActivity()).tempData.size() > 0) {
            nameTxt.setText(((ManagerActivity) getActivity()).tempData.get("first_name"));
            lastNameTxt.setText(((ManagerActivity) getActivity()).tempData.get("last_name"));
            mobileTxt.setText(((ManagerActivity) getActivity()).tempData.get("mobile_number"));
            ((ManagerActivity) getActivity()).tempData.clear();
        }
        shiftSpinner = (Spinner) v.findViewById(R.id.shift_spinner);

        genderSpinner = (Spinner) v.findViewById(R.id.gender_spinner);
        shiftTypeSpinner = (Spinner) v.findViewById(R.id.shiftselect_spinner);

        MySpinnerAdapter genderAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, genderData);
        MySpinnerAdapter shiftdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, shiftData);
        shifttypedapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, shiftTypeData);

        genderAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        shiftdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        shifttypedapter.setDropDownViewResource(R.layout.spinner_item_drop);

        shiftSpinner.setAdapter(shiftdapter);
        genderSpinner.setAdapter(genderAdapter);
        shiftTypeSpinner.setAdapter(shifttypedapter);

        if (AppHelper.isModeSimple()) {
            shiftSpinner.setVisibility(View.GONE);
            neddQrChk.setVisibility(View.GONE);
            v.findViewById(R.id.qrcode_desc_txt).setVisibility(View.GONE);
            viewReportChk.setVisibility(View.GONE);
            shiftTypeSpinner.setVisibility(View.GONE);
            addShiftBtn.setVisibility(View.GONE);
            advanceTitle.setVisibility(View.GONE);
        } else {
            shiftSpinner.setVisibility(View.VISIBLE);
            neddQrChk.setVisibility(View.VISIBLE);
            v.findViewById(R.id.qrcode_desc_txt).setVisibility(View.VISIBLE);
            viewReportChk.setVisibility(View.VISIBLE);
            shiftTypeSpinner.setVisibility(View.VISIBLE);
            addShiftBtn.setVisibility(View.VISIBLE);
            advanceTitle.setVisibility(View.VISIBLE);
        }
        if (!modelString.isEmpty() && modelString != null) {
            editModel = (new GsonHelper<EmployeeAddModel>()).ConvertStringToModel(modelString, EmployeeAddModel.class);
            nameTxt.setText(editModel.getFirst_name());
            lastNameTxt.setText(editModel.getLast_name());
            mobileTxt.setText(editModel.getCellphone().replace("0098", ""));
            neddQrChk.setChecked(editModel.is_physical_required());
            selfieRequired.setChecked(editModel.isIs_selfie_required());
            viewReportChk.setChecked(editModel.isCan_view_node_report());

            if (editModel.getShift_id() == 0) {
                shiftTypeSpinner.setSelection(0);
                shiftSpinner.setSelection(2);
                shiftTypeSpinner.setVisibility(View.GONE);
                addShiftBtn.setVisibility(View.GONE);
            } else {
                shiftSpinner.setSelection(1);
                shiftTypeSpinner.setVisibility(View.VISIBLE);
                addShiftBtn.setVisibility(View.VISIBLE);
                MySpinnerAdapter shifttypedapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                        R.layout.spinner_item, shiftTypeData);
                shifttypedapter.setDropDownViewResource(R.layout.spinner_item_drop);
                shiftTypeSpinner.setAdapter(shifttypedapter);
                int index = shiftTypeData.indexOf(editModel.getShiftTitle());
                shiftTypeSpinner.setSelection(index);
            }
            genderSpinner.setSelection(editModel.getGender().equals("male") ? 1 : 2);
        }

        shiftSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 1) {
                    shiftTypeSpinner.setSelection(0);
                    shiftTypeSpinner.setVisibility(View.GONE);
                    addShiftBtn.setVisibility(View.GONE);
                } else {
                    shiftTypeSpinner.setSelection(0);
                    shiftTypeSpinner.setVisibility(View.VISIBLE);
                    addShiftBtn.setVisibility(View.VISIBLE);
                }
            }
        });


        addShiftBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ManagerActivity) getActivity()).isAddEmployee = true;
                ((ManagerActivity) getActivity()).tempData.put("first_name", nameTxt.getText().toString());
                ((ManagerActivity) getActivity()).tempData.put("last_name", lastNameTxt.getText().toString());
                ((ManagerActivity) getActivity()).tempData.put("mobile_number", mobileTxt.getText().toString());
                ManagerControler.isDraft = false;
                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_SHIFT_FRAGMENT, "");
            }
        });

        AppCompatButton okBtn = (AppCompatButton) v.findViewById(R.id.continue_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()) {
                    String mobileNumber = mobileTxt.getText().toString();
                    mobileNumber = AppHelper.farsiDigitToFarsi(mobileNumber);
                    mobileNumber = mobileNumber.replace("(", "");
                    mobileNumber = mobileNumber.replace(")", "");
                    mobileNumber = mobileNumber.replace(" ", "");
                    mobileNumber = mobileNumber.replace("-", "");
                    mobileNumber = mobileNumber.replace("_", "");
                    mobileNumber = mobileNumber.replaceAll("[^\\d]", "");
                    if (!mobileNumber.startsWith("0")) {
                        mobileNumber = "0098" + mobileNumber;
                    }

                    EmployeeAddModel model = new EmployeeAddModel();
                    model.setFirst_name(nameTxt.getText().toString());
                    model.setLast_name(lastNameTxt.getText().toString());
                    model.setCellphone(mobileNumber);
                    if (shiftSpinner.getSelectedItemPosition() == 1) {
                        int index = shiftTypeSpinner.getSelectedItemPosition();
                        model.setShift_id(dataList.get(index - 1).getId());
                        model.setShiftTitle(dataList.get(index - 1).getTitle());
                    }
                    model.setIs_physical_required(neddQrChk.isChecked());
                    model.setIs_selfie_required(selfieRequired.isChecked());
                    model.setGender(genderSpinner.getSelectedItemPosition() == 2 ? "female" : "male");
                    model.setCan_view_node_report(viewReportChk.isChecked());

                    String sendModel = (new GsonHelper<EmployeeAddModel>()).convertModelToString(model);
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_CONFIRM_ADDEMPLOYEE_FRAGMENT, sendModel);
                }

            }
        });
    }

    private boolean validateForm() {
        String errorMsg = "";
        boolean isError = true;

        if (nameTxt.getText().toString().trim().isEmpty()) {
            nameTxt.setError(getActivity().getResources().getString(R.string.select_name_msg2));
            errorMsg = errorMsg + System.getProperty("line.separator") + getActivity().getResources().getString(R.string.select_name_msg2);

            isError = false;
        } else {
            nameTxt.setError(null);
        }
        if (lastNameTxt.getText().toString().trim().isEmpty()) {
            lastNameTxt.setError(getActivity().getResources().getString(R.string.select_lastname_msg2));
            errorMsg = errorMsg + System.getProperty("line.separator") + getActivity().getResources().getString(R.string.select_lastname_msg2);
            isError = false;
        } else {
            lastNameTxt.setError(null);
        }
        if (shiftSpinner.getSelectedItemPosition() == 1) {
            if (shiftTypeSpinner.getSelectedItemPosition() == 0) {
                errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.select_shift_msg);
                //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_shift_msg), Toast.LENGTH_SHORT).show();
                isError = false;
            }
        }
        if (genderSpinner.getSelectedItemPosition() == 0) {
            errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.select_gender_msg2);
            //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_gender_msg), Toast.LENGTH_SHORT).show();
            isError = false;
        }
        boolean mChecker = mobileNumberChecker();
        if (!mChecker) {
            errorMsg = errorMsg + System.getProperty("line.separator") + mobileTxt.getError();
        }
        if (mChecker && isError) {
            return true;
        } else {
            if (!errorMsg.isEmpty())
                Toast.makeText(getActivity().getApplicationContext(), errorMsg, Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    //region +++++++++++++++++++++Mobile Checker+++++++++++++++++++++
    private boolean mobileNumberChecker() {
        boolean isError = true;
        String number = mobileTxt.getText().toString();
        number = number.replace("(", "");
        number = number.replace(")", "");
        number = number.replace(" ", "");
        number = number.replace("-", "");
        number = number.replace("_", "");
        number = number.replaceAll("[^\\d]", "");
        number = AppHelper.farsiDigitToFarsi(number);

        if (number.isEmpty()) {
            mobileTxt.setError(getActivity().getResources().getString(R.string.mobile_insert_msg2));
            isError = false;
        } else if (number.length() != 10) {
            mobileTxt.setError(getActivity().getResources().getString(R.string.mobile_no_msg));
            isError = false;
        } else {
            if (number.startsWith("0")) {
                mobileTxt.setError(getActivity().getResources().getString(R.string.mobile_zero_msg));
                isError = false;
            } else if (!number.startsWith("9")) {
                mobileTxt.setError(getActivity().getResources().getString(R.string.add_mobile_ninedigit_error));
                isError = false;
            } else {
                mobileTxt.setError(null);
                isError = true;
            }
        }
        return isError;
    }
    //endregion

    private void getAllShift(final View v) {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");

            ManagerControler.getShiftList(token, nodid, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {
                            if (isAdded()) {
                                try {
                                    JSONArray employeeArray = new JSONObject(message).getJSONArray("items");
                                    shiftTypeData.clear();
                                    shiftTypeData.add(getActivity().getResources().getString(R.string.select_shift_title));
                                    if (employeeArray.length() > 0) {
                                        for (int i = 0; i < employeeArray.length(); i++) {
                                            ShiftModel model = (new GsonHelper<ShiftModel>()).ConvertStringToModel(employeeArray.getJSONObject(i).toString(),
                                                    ShiftModel.class);
                                            dataList.add(model);
                                            shiftTypeData.add(model.getTitle());
                                        }
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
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
                        initView(v);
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

                    if (getActivity() != null) {
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYEE_LIST_FRAGMENT, "");
                    } else {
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
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        super.onPause();
    }
}
