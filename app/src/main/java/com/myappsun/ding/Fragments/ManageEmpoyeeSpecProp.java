package com.myappsun.ding.Fragments;

import android.app.Dialog;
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
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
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
 * Created by APPSUN101 on 2017-02-22.
 */

public class ManageEmpoyeeSpecProp extends Fragment {
    private List<String> genderData = new ArrayList<>();
    private List<String> shiftData = new ArrayList<>();
    private List<String> shiftTypeData = new ArrayList<>();
    private String idSt;
    private TextView nameTxt,lastNameTxr,mobileTxt,
            genderTxt,shiftTxt,reportViewTxt,statusTxt,coStatusTxt,physicalTxt,selfieRequired;
    private CatLoadingView mView;
    private EmployeeAddModel showmodel;
    private List<ShiftModel> dataList = new ArrayList<>();
    private AppCompatButton removeBtn;
    private boolean lastCanReport = false;
    private boolean lastNeedQr = false;
    public static final ManageEmpoyeeSpecProp newInstance(String data) {
        ManageEmpoyeeSpecProp f = new ManageEmpoyeeSpecProp();
        Bundle bdl = new Bundle(1);
        bdl.putString("modelst", data);
        f.setArguments(bdl);
        return f;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        idSt = getArguments().get("modelst").toString();
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.manage_emplyee_spec_prop, container, false);
        AppHelper.changeFont(v);
        Log.d("ContextStatus","ManageEmpoyeeSpecProp");
        mView = new CatLoadingView();
        mView.setCancelable(false);
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        ((TextView)toolbar.findViewById(R.id.toolbar_title)).setText(getActivity().getResources().getString(R.string.employee_spec_btn) + System.getProperty("line.separator") +
                DingApplication.getInstance().getNodTitle());

        nameTxt = (TextView) v.findViewById(R.id.city_txt);
        lastNameTxr = (TextView) v.findViewById(R.id.categgory_txt);
        mobileTxt = (TextView) v.findViewById(R.id.state_txt);
        genderTxt = (TextView) v.findViewById(R.id.job_txt);
        shiftTxt = (TextView) v.findViewById(R.id.type_txt);

        reportViewTxt = (TextView) v.findViewById(R.id.reportview_txt);
        statusTxt = (TextView) v.findViewById(R.id.status_txt);
        coStatusTxt = (TextView) v.findViewById(R.id.costatus_txt);
        physicalTxt = (TextView) v.findViewById(R.id.physical_txt);
        selfieRequired = (TextView) v.findViewById(R.id.selfie_txt);

        AppCompatButton propBtn = (AppCompatButton)v.findViewById(R.id.correct_btn);
        propBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPropDialog();
            }
        });
        AppCompatButton shiftBtn = (AppCompatButton)v.findViewById(R.id.ok_btn);

        getEmployeProp();

        genderData.add(getActivity().getResources().getString(R.string.gender_title3));
        genderData.add(getActivity().getResources().getString(R.string.male_title));
        genderData.add(getActivity().getResources().getString(R.string.female_title));

        shiftData.add(getActivity().getResources().getString(R.string.shift_title));
        shiftData.add(getActivity().getResources().getString(R.string.has_shift_title3));
        shiftData.add(getActivity().getResources().getString(R.string.donthas_shift_title));

        if (AppHelper.isModeSimple()){
            v.findViewById(R.id.type_txt).setVisibility(View.GONE);
            shiftTxt.setVisibility(View.GONE);
            physicalTxt.setVisibility(View.GONE);
            v.findViewById(R.id.physical_title).setVisibility(View.GONE);
            v.findViewById(R.id.reportview_title).setVisibility(View.GONE);
            v.findViewById(R.id.type_title).setVisibility(View.GONE);
            reportViewTxt.setVisibility(View.GONE);
        }else{
            v.findViewById(R.id.type_txt).setVisibility(View.VISIBLE);
            shiftTxt.setVisibility(View.VISIBLE);
            physicalTxt.setVisibility(View.VISIBLE);
            v.findViewById(R.id.physical_title).setVisibility(View.VISIBLE);
            v.findViewById(R.id.reportview_title).setVisibility(View.VISIBLE);
            v.findViewById(R.id.type_title).setVisibility(View.VISIBLE);
            reportViewTxt.setVisibility(View.VISIBLE);
        }

        if (AppHelper.isModeSimple()){
            shiftBtn.setVisibility(View.INVISIBLE);

        }else{
            shiftBtn.setVisibility(View.VISIBLE);

        }
        shiftBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addShiftDialog();
            }
        });

        /*String verificaTionCode = AppHelper.getVerificationCode();
        if (!verificaTionCode.isEmpty()){
            Bitmap myBitmap = QRCode.from(verificaTionCode).bitmap();
            ImageView myImage = (ImageView) v.findViewById(R.id.qr_code_image);
            myImage.setImageBitmap(myBitmap);
        }*/
        removeBtn = (AppCompatButton)v.findViewById(R.id.disable_btn);

        removeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!showmodel.is_deleted()){
                    showMessageDialog(getActivity().getResources().getString(R.string.remove_employee_confirm_msg),0);
                }else{
                    showMessageDialog(getActivity().getResources().getString(R.string.reco_employee_confirm_msg),1);
                }

            }
        });
        return v;
    }

    private void reCopratef(){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            ManagerControler.putEmployeeCoprated(token, nodid, Long.parseLong(idSt), new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {
                            removeBtn.setText(getActivity().getResources().getString(R.string.employee_status_remove_title));
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.save_changes_msg2), Toast.LENGTH_SHORT).show();
                            getEmployeProp();
                        } else {
                            Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }

    private void removeEmployee(){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            ManagerControler.removeEmployee(token, nodid, Long.parseLong(idSt), new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {
                            removeBtn.setText(getActivity().getResources().getString(R.string.employee_status_recop_title));
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.proccess_success_msg), Toast.LENGTH_SHORT).show();
                            getEmployeProp();
                        } else {
                            Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }
    private void showMessageDialog(String message,final int action) {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.exit_dialog);

            TextView messageTxt = (TextView) dialog.findViewById(R.id.message_txt);
            messageTxt.setText(message);
            AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (action == 0) {
                        removeEmployee();
                    } else {
                        reCopratef();
                    }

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
    private void getEmployeProp(){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            ManagerControler.getEmployeeInfo(token, nodid, Long.parseLong(idSt), new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        if (!error) {
                            showmodel = (new GsonHelper<EmployeeAddModel>()).ConvertStringToModel(message, EmployeeAddModel.class);
                            nameTxt.setText(showmodel.getFirst_name());
                            lastNameTxr.setText(showmodel.getLast_name());
                            mobileTxt.setText(showmodel.getCellphone());
                            if (showmodel.getGender() != null)
                                genderTxt.setText(showmodel.getGender().equals("male") ? getActivity().getResources().getString(R.string.male_title) : getActivity().getResources().getString(R.string.female_title));
                            shiftTxt.setText(showmodel.getShift_id() == 0 ? getActivity().getResources().getString(R.string.donthas_shift_title5) : showmodel.getShiftTitle());
                            reportViewTxt.setText(showmodel.isCan_view_node_report() ? getActivity().getResources().getString(R.string.can_view_report_value) :
                                    getActivity().getResources().getString(R.string.cant_view_report_value));
                            //statusTxt
                            if (showmodel.getStatus().equals(Constants.EMPLOYEE_ACTION_INVITE)) {
                                statusTxt.setText(getActivity().getResources().getString(R.string.employee_status_invited_title));
                            } else if (showmodel.getStatus().equals(Constants.EMPLOYEE_ACTION_ACCEPT)) {
                                statusTxt.setText(getActivity().getResources().getString(R.string.employee_status_accepted_title));
                            } else if (showmodel.getStatus().equals(Constants.EMPLOYEE_ACTION_ACTIVE)) {
                                statusTxt.setText(getActivity().getResources().getString(R.string.employee_status_activated_title));
                            } else if (showmodel.getStatus().equals(Constants.EMPLOYEE_ACTION_REJECT)) {
                                statusTxt.setText(getActivity().getResources().getString(R.string.employee_status_rejected_title));
                            }
                            physicalTxt.setText((showmodel.is_physical_required() ? getActivity().getResources().getString(R.string.physical_need_value) :
                                    getActivity().getResources().getString(R.string.physical_notneed_value)));
                            selfieRequired.setText(showmodel.isIs_selfie_required() ? getActivity().getResources().getString(R.string.physical_need_value) :
                                    getActivity().getResources().getString(R.string.physical_notneed_value));
                            if (showmodel.is_deleted()) {
                                removeBtn.setText(getActivity().getResources().getString(R.string.employee_status_recop_title));
                                coStatusTxt.setText(getActivity().getResources().getString(R.string.employee_status_remove_title));
                            } else {
                                removeBtn.setText(getActivity().getResources().getString(R.string.employee_status_remove_title2));
                                coStatusTxt.setText(getActivity().getResources().getString(R.string.recostatus_title));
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
                        getAllShift();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }

    private void showPropDialog(){
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity(),R.style.AppTheme);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.employe_prop_dialog);
            genderData.clear();
            genderData.add(getActivity().getResources().getString(R.string.gender_title4));
            genderData.add(getActivity().getResources().getString(R.string.male_title));
            genderData.add(getActivity().getResources().getString(R.string.female_title));


            final AppCompatEditText nameEditTxt = (AppCompatEditText) dialog.findViewById(R.id.name_edttxt);
            TextInputLayout nameLayout = (TextInputLayout) dialog.findViewById(R.id.name_layout);
            TextInputLayout lastnameLayout = (TextInputLayout) dialog.findViewById(R.id.lastname_layout);
            nameLayout.setTypeface(DingApplication.getInstance().getCustomFont());
            lastnameLayout.setTypeface(DingApplication.getInstance().getCustomFont());

            final AppCompatEditText lastNameEditText = (AppCompatEditText) dialog.findViewById(R.id.lastname_edttxt);
            final AppCompatCheckBox viewReportCheck = (AppCompatCheckBox) dialog.findViewById(R.id.report_check);
            final AppCompatCheckBox qrneedReportCheck = (AppCompatCheckBox) dialog.findViewById(R.id.qrneed_check);
            final AppCompatCheckBox selfieCheck = (AppCompatCheckBox) dialog.findViewById(R.id.selfie_check);

            if (AppHelper.isModeSimple()) {
                viewReportCheck.setVisibility(View.GONE);
                qrneedReportCheck.setVisibility(View.GONE);
            } else {
                viewReportCheck.setVisibility(View.VISIBLE);
                qrneedReportCheck.setVisibility(View.VISIBLE);
            }
            lastCanReport = showmodel.isCan_view_node_report();
            viewReportCheck.setChecked(showmodel.isCan_view_node_report());
            selfieCheck.setChecked(showmodel.isIs_selfie_required());

            lastNeedQr = showmodel.is_physical_required();
            qrneedReportCheck.setChecked(showmodel.is_physical_required());

            nameEditTxt.setText(nameTxt.getText());
            lastNameEditText.setText(lastNameTxr.getText());
            //phoneEditTx.setText(mobileTxt.getText().toString().replace("0098",""));

            final Spinner genderSpinner = (Spinner) dialog.findViewById(R.id.gender_spinner);
            MySpinnerAdapter genderAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                    R.layout.spinner_item, genderData);
            genderAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
            genderSpinner.setAdapter(genderAdapter);
            if (showmodel.getGender() != null)
                genderSpinner.setSelection(showmodel.getGender().equals("male") ? 1 : 2);

            ImageView closeDialog = (ImageView) dialog.findViewById(R.id.prop_clos_btn);
            closeDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            ImageView okDialog = (ImageView) dialog.findViewById(R.id.prop_check_btn);
            okDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (validateForm(nameEditTxt, lastNameEditText, genderSpinner)) {
                        showmodel.setCan_view_node_report(viewReportCheck.isChecked());
                        showmodel.setIs_physical_required(qrneedReportCheck.isChecked());
                        showmodel.setIs_selfie_required(selfieCheck.isChecked());
                        sendDataToServer(nameEditTxt, lastNameEditText, genderSpinner);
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

    private void sendDataToServer(EditText nameEditTxt, EditText lastNameEditText, Spinner genderSpinner) {
        if (isAdded()) {
            showmodel.setFirst_name(nameEditTxt.getText().toString());
            showmodel.setLast_name(lastNameEditText.getText().toString());
            showmodel.setGender(genderSpinner.getSelectedItemPosition() == 2 ? "female" : "male");

            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");

            ManagerControler.putEmployeePropSpec(token, nodid, showmodel.getId(), showmodel, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {

                            nameTxt.setText(showmodel.getFirst_name());
                            lastNameTxr.setText(showmodel.getLast_name());
                            mobileTxt.setText(showmodel.getCellphone());
                            genderTxt.setText(showmodel.getGender().equals("male") ? getActivity().getResources().getString(R.string.male_title) : getActivity().getResources().getString(R.string.female_title));
                            shiftTxt.setText(String.valueOf(showmodel.getShiftTitle()));
                            getEmployeProp();
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.save_changes_msg3), Toast.LENGTH_SHORT).show();
                        } else {
                            showmodel.setCan_view_node_report(lastCanReport);
                            showmodel.setIs_physical_required(lastNeedQr);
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
                        ex.printStackTrace();
                    }

                }
            });
        }
    }

    private boolean validateForm(EditText name,EditText lastname,Spinner gender){
        if (name.getText().toString().isEmpty()){
            name.setError(getActivity().getResources().getString(R.string.select_name_msg22));
            return false;
        }
        if (lastname.getText().toString().isEmpty()){
            lastname.setError(getActivity().getResources().getString(R.string.select_lastname_msg22));
            return false;
        }

        if(gender.getSelectedItemPosition() == 0){
            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_gender_msg3) , Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }


    private void addShiftDialog(){
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.employe_shift_dialog);


            shiftData.clear();
            shiftData.add(getActivity().getResources().getString(R.string.shift_title));
            shiftData.add(getActivity().getResources().getString(R.string.has_shift_title3));
            shiftData.add(getActivity().getResources().getString(R.string.donthas_shift_title4));

            final ImageView addShiftBtn = (ImageView) dialog.findViewById(R.id.add_shift_btn);

            final Spinner shiftSpinner = (Spinner) dialog.findViewById(R.id.shift_spinner);
            final Spinner shiftTypeSpinner = (Spinner) dialog.findViewById(R.id.shiftselect_spinner);

            MySpinnerAdapter shiftdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                    R.layout.spinner_item, shiftData);
            MySpinnerAdapter shifttypedapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                    R.layout.spinner_item, shiftTypeData);
            shiftdapter.setDropDownViewResource(R.layout.spinner_item_drop);
            shifttypedapter.setDropDownViewResource(R.layout.spinner_item_drop);

            shiftSpinner.setAdapter(shiftdapter);
            shiftTypeSpinner.setAdapter(shifttypedapter);

            shiftTypeSpinner.setEnabled(false);

            shiftSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (position != 1) {
                        shiftTypeSpinner.setSelection(0);
                        shiftTypeSpinner.setEnabled(false);
                        addShiftBtn.setVisibility(View.GONE);
                        shiftTypeSpinner.setVisibility(View.GONE);
                    } else {
                        shiftTypeSpinner.setEnabled(true);
                        addShiftBtn.setVisibility(View.VISIBLE);
                        shiftTypeSpinner.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });

            shiftSpinner.setSelection(showmodel.getShift_id() == 0 ? 0 : 1);
            if (showmodel.getShift_id() == 0) {
                shiftTypeSpinner.setEnabled(false);
                addShiftBtn.setVisibility(View.GONE);
                shiftTypeSpinner.setVisibility(View.GONE);
            } else {
                shiftTypeSpinner.setEnabled(true);
                addShiftBtn.setVisibility(View.VISIBLE);
                shiftTypeSpinner.setVisibility(View.VISIBLE);
            }
            //shiftTypeSpinner.setEnabled(showmodel.getShift_id() == 0 ? false : true);
            if (showmodel.getShift_id() > 0) {
                int index = shiftTypeData.indexOf(showmodel.getShiftTitle());
                shiftTypeSpinner.setSelection(index);
            }
        /*shiftSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 1){
                    shiftTypeSpinner.setEnabled(true);
                }else{
                    shiftTypeSpinner.setSelection(0);
                    shiftTypeSpinner.setEnabled(false);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });*/

            ImageView closeDialog = (ImageView) dialog.findViewById(R.id.shift_clos_btn);
            closeDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            ImageView okDialog = (ImageView) dialog.findViewById(R.id.shft_check_btn);
            okDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (shiftSpinner.getSelectedItemPosition() == 1 && shiftTypeSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_shift_msg2), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (shiftSpinner.getSelectedItemPosition() != 1) {
                        showmodel.setShift_id(0);
                        showmodel.setShiftTitle("");
                        sendShift(0);
                    } else {
                        int index = shiftTypeSpinner.getSelectedItemPosition();
                        showmodel.setShift_id(dataList.get(index - 1).getId());
                        showmodel.setShiftTitle(dataList.get(index - 1).getTitle());
                        sendShift(dataList.get(index - 1).getId());
                    }
                    dialog.dismiss();
                }
            });


            addShiftBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ((ManagerActivity) getActivity()).isEmployeeEdit = true;
                    ((ManagerActivity) getActivity()).employeId = Long.parseLong(idSt);
                    ManagerControler.isDraft = false;
                    ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_SHIFT_FRAGMENT, "");
                    dialog.dismiss();
                }
            });
            ViewGroup view = (ViewGroup) dialog.getWindow().getDecorView();
            AppHelper.changeFont(view);
            boolean tempb = shiftTypeSpinner.isEnabled();

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(dialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.show();
            dialog.getWindow().setAttributes(lp);
        }
    }

    private void sendShift(long shiftid){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();

            ManagerControler.putEmployeePropShift(token, nodid, showmodel.getId(), shiftid, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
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
                            if (showmodel.getShift_id() == 0) {
                                shiftTxt.setText(getActivity().getResources().getString(R.string.donthas_shift_title));
                            } else {
                                shiftTxt.setText(showmodel.getShiftTitle());
                            }
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.save_changes_msg4), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }

    private void getAllShift(){
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();

            ManagerControler.getShiftList(token, nodid, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        if (!error) {
                            try {
                                JSONArray employeeArray = new JSONObject(message).getJSONArray("items");
                                shiftTypeData.clear();
                                shiftTypeData.add(getActivity().getResources().getString(R.string.select_shift_title2));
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
                        mView.dismiss();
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

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK){
                    if (getActivity() != null){
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_EMPLOYEE_LIST_FRAGMENT, "");
                    }else{
                        Intent managerIntent = new Intent(DingApplication.getInstance().getContext(),ManagerActivity.class);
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
