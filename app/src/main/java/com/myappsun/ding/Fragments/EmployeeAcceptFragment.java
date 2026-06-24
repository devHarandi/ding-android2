package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeActivity;
import com.myappsun.ding.Activities.FirstMenuActivity;
import com.myappsun.ding.Controlers.EmployeeControler;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.EmplyeeFragmentsEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.UserNode;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import org.json.JSONObject;

/**
 * Created by APPSUN101 on 2017-02-08.
 */

public class EmployeeAcceptFragment extends Fragment {
    String modelString;
    int nodeId;
    CatLoadingView mView;

    public static final EmployeeAcceptFragment newInstance(String st) {
        EmployeeAcceptFragment f = new EmployeeAcceptFragment();

        Bundle bdl = new Bundle();
        bdl.putString("modelstring", st);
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

        View v = inflater.inflate(R.layout.employee_accept_fragment, container, false);
        AppHelper.changeFont(v);
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        TextView titleView = (TextView) toolbar.findViewById(R.id.toolbar_title);

        mView = new CatLoadingView();
        Log.d("ContextStatus","EmployeeAcceptFragment");
        UserNode model = (new GsonHelper<UserNode>()).ConvertStringToModel(modelString, UserNode.class);
        //TextView titleTxt = (TextView)v.findViewById(R.id.title_up);
        //titleTxt.setText(model.getUnitName());
        titleView.setText(model.getTitle());
        nodeId = model.getId();

        TextView genderTxt = (TextView) v.findViewById(R.id.title_two);
        String gederTitle = "";

        if (AppHelper.getGlobalGender().contains(getActivity().getResources().getString(R.string.male_title))) {
            gederTitle = getActivity().getResources().getString(R.string.male_title3);
        } else if (AppHelper.getGlobalGender().contains(getActivity().getResources().getString(R.string.female_title))) {
            gederTitle = getActivity().getResources().getString(R.string.female_title3);
        } else {
            gederTitle = "";
        }
        genderTxt.setText(gederTitle + " " + model.getFirst_name() + " " + model.getLast_name());
        TextView unitNameTxt = (TextView) v.findViewById(R.id.title_three);

        String messageTxt = String.format(getActivity().getResources().getString(R.string.employee_accept_page_message),
                "", model.getTitle());
        unitNameTxt.setText(messageTxt);

        /*unitNameTxt.setText("شما در لیست حضور و غیاب سامانه دینگ" + " " + model.getBusiness_title() + " " + model.getTitle() +
        " " + "تعریف شده اید.");*/

        AppCompatButton acceptBrn = (AppCompatButton) v.findViewById(R.id.accept_btn);
        acceptBrn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendAnswer(Constants.EMPLOYEE_ACTION_ACCEPT);

            }
        });
        AppCompatButton rejectBtn = (AppCompatButton) v.findViewById(R.id.reject_btn);
        rejectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendAnswer(Constants.EMPLOYEE_ACTION_REJECT);
            }
        });
        return v;
    }

    private void sendAnswer(final String state) {
        if (isAdded()) {
            SaveLocalData data = new SaveLocalData(getActivity().getApplicationContext());
            String token = DingApplication.getInstance().getToken();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            EmployeeControler.sendEmployeeApprove(state, nodeId, token, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {
                            if (isAdded()) {
                                if (state.equals(Constants.EMPLOYEE_ACTION_ACCEPT)) {
                                    try {
                                        JSONObject json = new JSONObject(message);
                                        boolean isRequired = json.getBoolean("is_physical_required");
                                        mView.dismiss();
                                        if (isRequired)
                                            ((EmployeeActivity) getActivity()).changeFragment(EmplyeeFragmentsEnum.QRCODE_FRAGMENT, modelString);
                                        else
                                            ((EmployeeActivity) getActivity()).changeFragment(EmplyeeFragmentsEnum.FINAL_LEVEL_FRAGMENT, modelString);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            } else {
                                RegisterControler.getUserInfo(new GetRegisterControlerListener() {
                                    @Override
                                    public void onRegisterResultListener(boolean error, String message) {
                                        mView.dismiss();
                                        if (!error) {
                                            SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                                            localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                                            AppHelper.saveRemonderModel();
                                            Intent pagerIntent = new Intent(getActivity().getApplicationContext(), FirstMenuActivity.class);
                                            pagerIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                            startActivity(pagerIntent);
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
                                mView.dismiss();
                                Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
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
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        super.onPause();
    }
}
