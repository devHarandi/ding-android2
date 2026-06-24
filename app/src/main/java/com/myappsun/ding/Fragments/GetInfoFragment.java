package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.textfield.TextInputLayout;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.Toast;

import com.myappsun.ding.Activities.ConnectDingActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterDingDeviceControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Enums.RegisterDeviceFragmentsEnum;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.BasicInfoModel;
import com.myappsun.ding.Model.BusinessesModel;
import com.myappsun.ding.Model.CategoryModel;
import com.myappsun.ding.Model.CityModel;
import com.myappsun.ding.Model.InfoModel;
import com.myappsun.ding.Model.StateModel;
import com.myappsun.ding.Model.TypeModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.View.MySpinnerAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-06.
 */

public class GetInfoFragment extends Fragment {

    private List<String> categoryList = new ArrayList<String>();
    private List<String> jobList = new ArrayList<String>();
    private List<String> typeList = new ArrayList<String>();
    private List<String> genderList = new ArrayList<String>();
    private List<String> stateList = new ArrayList<String>();
    private List<String> cityList = new ArrayList<String>();
    private List<CityModel> tempCities = new ArrayList<>();
    private List<BusinessesModel> tempBusinesses = new ArrayList<>();

    private int catSelect = 0, jobSelect = 0, typeSelect = 0, genderSelect = 0,
            stateSelect = 0, citySelect = 0;
    private InfoModel model;
    private String modelInfo;
    private boolean wantType = false;
    private BasicInfoModel basicInfoModel;

    CatLoadingView mView;

    public static final GetInfoFragment newInstance(String modelSt) {
        GetInfoFragment f = new GetInfoFragment();
        Bundle bdl = new Bundle();
        bdl.putString("model", modelSt);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        modelInfo = getArguments().get("model").toString();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.get_info_fragment, container, false);
        AppHelper.changeFont(v);


        if (DingApplication.getInstance().getBasicInfo() == null) {
            mView = new CatLoadingView();
            getBasicInfo(v);
        } else {
            initViews(v);
        }
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);

        return v;
    }

    private void getBasicInfo(final View myView) {
        if (isAdded()) {
            SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            RegisterDingDeviceControler.getBasicInfo(localData.getStringValue(PrefKeyName.TOKEN_STRING.toString()),
                    new GetRegisterControlerListener() {
                        @Override
                        public void onRegisterResultListener(boolean error, String message) {
                            try {
                                mView.dismiss();
                                if (!error) {
                                    if (isAdded()) {
                                        BasicInfoModel model = (new GsonHelper<BasicInfoModel>()).ConvertStringToModel(message, BasicInfoModel.class);
                                        DingApplication.getInstance().setBasicInfo(model);
                                        initViews(myView);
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
                                    }
                                    if (message.contains("neterror")) {
                                        showMessageDialog(myView);
                                        return;
                                    } else if (message.contains("timeouterror")) {
                                        showMessageDialog(myView);
                                        return;
                                    } else if (message.contains("servererror")) {
                                        showMessageDialog(myView);
                                        return;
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

    private void showMessageDialog(final View myView) {

        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.refresh_net_dialog);
        dialog.setCancelable(false);

        AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getBasicInfo(myView);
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

    @Override
    public void onResume() {
        super.onResume();
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.SCAN_QRCODE, "");
                    return true;
                }
                return false;
            }
        });
    }

    private void initViews(View v) {

        basicInfoModel = DingApplication.getInstance().getBasicInfo();

        categoryList.add(getActivity().getResources().getString(R.string.category_title));
        for (CategoryModel cat : basicInfoModel.getCategories()) {
            categoryList.add(cat.getTitle());
        }

        jobList.add(getActivity().getResources().getString(R.string.job_title));

        typeList.add(getActivity().getResources().getString(R.string.type_title));
        for (TypeModel type : basicInfoModel.getTypes()) {
            typeList.add(type.getTitle());
        }

        genderList.add(getActivity().getResources().getString(R.string.gender_title));
        genderList.add(getActivity().getResources().getString(R.string.male_title));
        genderList.add(getActivity().getResources().getString(R.string.female_title));

        stateList.add(getActivity().getResources().getString(R.string.state_title2));
        for (StateModel state : basicInfoModel.getStates()) {
            stateList.add(state.getTitle());
        }
        cityList.add(getActivity().getResources().getString(R.string.city_title2));

        final Spinner catSpinner = (Spinner) v.findViewById(R.id.category_spinner);
        final Spinner jobSpinner = (Spinner) v.findViewById(R.id.job_spinner);
        final Spinner typeSpinner = (Spinner) v.findViewById(R.id.type_spinner);
        final Spinner genderSpinner = (Spinner) v.findViewById(R.id.gender_spinner);
        final Spinner stateSpinner = (Spinner) v.findViewById(R.id.state_spinner);
        final Spinner citySpinner = (Spinner) v.findViewById(R.id.city_spinner);

        TextInputLayout nameLayout = (TextInputLayout) v.findViewById(R.id.name_layout);
        TextInputLayout lastnameLayout = (TextInputLayout) v.findViewById(R.id.lastname_layout);
        TextInputLayout unitnameLayout = (TextInputLayout) v.findViewById(R.id.unitname_layout);
        nameLayout.setTypeface(DingApplication.getInstance().getCustomFont());
        lastnameLayout.setTypeface(DingApplication.getInstance().getCustomFont());
        unitnameLayout.setTypeface(DingApplication.getInstance().getCustomFont());

        MySpinnerAdapter catAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, categoryList);
        MySpinnerAdapter jobdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, jobList);
        MySpinnerAdapter typeAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, typeList);
        MySpinnerAdapter genderAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, genderList);
        MySpinnerAdapter stateAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, stateList);
        MySpinnerAdapter cityAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                R.layout.spinner_item, cityList);

        catAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        jobdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        typeAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        genderAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        stateAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
        cityAdapter.setDropDownViewResource(R.layout.spinner_item_drop);

        catSpinner.setAdapter(catAdapter);
        jobSpinner.setAdapter(jobdapter);
        typeSpinner.setAdapter(typeAdapter);
        genderSpinner.setAdapter(genderAdapter);
        stateSpinner.setAdapter(stateAdapter);
        citySpinner.setAdapter(cityAdapter);
        typeSpinner.setVisibility(View.GONE);
        jobSpinner.setVisibility(View.GONE);

        catSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                catSelect = position;
                if (catSelect != 0) {
                    List<BusinessesModel> businessesModels = basicInfoModel.getAllBussinesByCat(basicInfoModel.getCategories().get(catSelect - 1).getId());
                    tempBusinesses.clear();
                    tempBusinesses = businessesModels;
                    jobList.clear();
                    jobSpinner.setVisibility(View.VISIBLE);
                    jobList.add(getActivity().getResources().getString(R.string.job_title));
                    for (BusinessesModel b : businessesModels) {
                        jobList.add(b.getTitle());
                    }
                } else {
                    tempBusinesses.clear();
                    jobList.clear();
                    jobList.add(getActivity().getResources().getString(R.string.job_title));
                    typeSpinner.setVisibility(View.GONE);
                    jobSpinner.setVisibility(View.GONE);

                }

                MySpinnerAdapter jobdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                        R.layout.spinner_item, jobList);
                jobdapter.setDropDownViewResource(R.layout.spinner_item_drop);
                jobSpinner.setAdapter(jobdapter);
                if (modelInfo != null && !modelInfo.isEmpty()) {
                    final InfoModel getModel = (new GsonHelper<InfoModel>()).ConvertStringToModel(modelInfo, InfoModel.class);
                    jobSpinner.setSelection(jobList.indexOf(getModel.getJob()));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        jobSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                jobSelect = position;
                if (jobSelect != 0) {
                    if (tempBusinesses.get(jobSelect - 1).getHas_type() == 1) {
                        typeSpinner.setVisibility(View.VISIBLE);
                        wantType = true;
                    } else {
                        typeSpinner.setSelection(0);
                        typeSpinner.setVisibility(View.GONE);
                        wantType = false;
                    }
                } else {
                    typeSpinner.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                typeSelect = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        genderSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                genderSelect = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        stateSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                stateSelect = position;
                if (stateSelect != 0) {
                    List<CityModel> citiModels = basicInfoModel.getAllCityByState(basicInfoModel.getStates().get(stateSelect - 1).getId());
                    cityList.clear();
                    cityList.add(getActivity().getResources().getString(R.string.city_title2));
                    tempCities.clear();
                    tempCities = citiModels;
                    for (CityModel c : citiModels) {
                        cityList.add(c.getTitle());
                    }
                } else {
                    cityList.clear();
                    cityList.add(getActivity().getResources().getString(R.string.city_title2));
                    tempCities.clear();
                }

                MySpinnerAdapter cityAdapter = new MySpinnerAdapter(getActivity().getApplicationContext(),
                        R.layout.spinner_item, cityList);
                cityAdapter.setDropDownViewResource(R.layout.spinner_item_drop);
                citySpinner.setAdapter(cityAdapter);
                if (modelInfo != null && !modelInfo.isEmpty()) {
                    final InfoModel getModel = (new GsonHelper<InfoModel>()).ConvertStringToModel(modelInfo, InfoModel.class);
                    citySpinner.setSelection(cityList.indexOf(getModel.getCity()));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        citySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                citySelect = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        AppHelper.changeFont(v);
        if (modelInfo != null && !modelInfo.isEmpty()) {
            final InfoModel getModel = (new GsonHelper<InfoModel>()).ConvertStringToModel(modelInfo, InfoModel.class);
            catSpinner.setSelection(categoryList.indexOf(getModel.getCategory()));
            jobSpinner.setSelection(jobList.indexOf(getModel.getJob()));
            typeSpinner.setSelection(typeList.indexOf(getModel.getType()));
            genderSpinner.setSelection(genderList.indexOf(getModel.getGender()));
            stateSpinner.setSelection(stateList.indexOf(getModel.getState()));
            citySpinner.setSelection(cityList.indexOf(getModel.getCity()));
            ((AppCompatEditText) v.findViewById(R.id.unitname_edttxt)).setText(getModel.getUnitName());
            if (DingApplication.getInstance().getNodId() <= 0) {
                ((AppCompatEditText) v.findViewById(R.id.yourname_edttxt)).setText(getModel.getYourName());
                ((AppCompatEditText) v.findViewById(R.id.yourlastname_edttxt)).setText(getModel.getYourLastName());
            }
        }
        AppCompatButton registerBtn = (AppCompatButton) v.findViewById(R.id.continue_btn);
        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (infoChecker()) {
                    String modelJson = (new GsonHelper<InfoModel>()).convertModelToString(model);
                    ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.CONFIRM_INFO, modelJson);
                }
            }
        });
        if (DingApplication.getInstance().getNodId() > 0) {
            ((AppCompatEditText) v.findViewById(R.id.yourname_edttxt)).setVisibility(View.GONE);
            ((AppCompatEditText) v.findViewById(R.id.yourlastname_edttxt)).setVisibility(View.GONE);
            ((Spinner) v.findViewById(R.id.gender_spinner)).setVisibility(View.GONE);
        } else {
            ((AppCompatEditText) v.findViewById(R.id.yourname_edttxt)).setVisibility(View.VISIBLE);
            ((AppCompatEditText) v.findViewById(R.id.yourlastname_edttxt)).setVisibility(View.VISIBLE);
            ((Spinner) v.findViewById(R.id.gender_spinner)).setVisibility(View.VISIBLE);
        }
    }

    //region ++++++++++++++Info Checker+++++++++++++++++++++
    private boolean infoChecker() {
        String errorMsg = "";
        boolean isError = true;

        if (catSelect == 0) {
            errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.select_category_msg);
            isError = false;
        }
        if (jobSelect == 0) {
            errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.select_job_msg);
            //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_job_msg), Toast.LENGTH_SHORT).show();
            isError = false;
        }
        if (typeSelect == 0 && wantType) {
            errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.select_type_msg);
            //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_type_msg), Toast.LENGTH_SHORT).show();
            isError = false;
        }

        if (stateSelect == 0) {
            errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.select_state_msg);
            //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_state_msg), Toast.LENGTH_SHORT).show();
            isError = false;
        }
        if (citySelect == 0) {
            errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.select_city_msg);
            //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_city_msg), Toast.LENGTH_SHORT).show();
            isError = false;
        }
        AppCompatEditText unitNameTxt = (AppCompatEditText) getActivity().findViewById(R.id.unitname_edttxt);
        AppCompatEditText yourNameTxt = (AppCompatEditText) getActivity().findViewById(R.id.yourname_edttxt);
        AppCompatEditText lastNameTxt = (AppCompatEditText) getActivity().findViewById(R.id.yourlastname_edttxt);

        if (unitNameTxt.getText().toString().trim().isEmpty()) {
            unitNameTxt.setError(getResources().getString(R.string.select_unitname_msg));
            isError = false;
        } else {
            unitNameTxt.setError(null);
        }
        if (DingApplication.getInstance().getNodId() <= 0) {
            if (yourNameTxt.getText().toString().trim().isEmpty()) {
                yourNameTxt.setError(getResources().getString(R.string.select_name_msg));
                isError = false;
            } else {
                yourNameTxt.setError(null);
            }
            if (lastNameTxt.getText().toString().trim().isEmpty()) {
                lastNameTxt.setError(getResources().getString(R.string.select_lastname_msg));
                isError = false;
            } else {
                lastNameTxt.setError(null);
            }
            if (genderSelect == 0) {
                errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.select_gender_msg);
                // Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_gender_msg), Toast.LENGTH_SHORT).show();
                isError = false;
            }
        }

        if (isError) {
            model = new InfoModel();
            model.setCategory(categoryList.get(catSelect));
            model.setCategoryId(basicInfoModel.getCategories().get(catSelect - 1).getId());

            if (wantType) {
                model.setType(typeList.get(typeSelect));
                model.setTypeId(basicInfoModel.getTypes().get(typeSelect - 1).getId());
            } else {
                model.setType("");
                model.setTypeId(0);
            }
            model.setUnitName(unitNameTxt.getText().toString());
            if (DingApplication.getInstance().getNodId() <= 0) {
                model.setYourName(yourNameTxt.getText().toString());
                model.setYourLastName(lastNameTxt.getText().toString());
                model.setGender(genderList.get(genderSelect));
            } else {
                model.setYourName(AppHelper.getGlobalName());
                model.setYourLastName(AppHelper.getGlobalLastName());
                model.setGender(AppHelper.getGlobalGender());
            }

            model.setState(stateList.get(stateSelect));
            model.setStateId(basicInfoModel.getStates().get(stateSelect - 1).getId());

            model.setCity(cityList.get(citySelect));
            model.setCityId(tempCities.get(citySelect - 1).getId());
            model.setJob(jobList.get(jobSelect));
            model.setJobId(tempBusinesses.get(jobSelect - 1).getId());
        } else {
            Toast.makeText(getActivity().getApplicationContext(), errorMsg, Toast.LENGTH_SHORT).show();
        }

        return isError;
    }
    //endregion


    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        super.onPause();
    }
}
