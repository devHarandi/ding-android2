package com.myappsun.ding.Fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeActivity;
import com.myappsun.ding.Controlers.EmployeeControler;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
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

import me.dm7.barcodescanner.zbar.Result;
import me.dm7.barcodescanner.zbar.ZBarScannerView;

/**
 * Created by APPSUN101 on 2017-02-08.
 */

public class EmployeeQRFragment extends Fragment implements ZBarScannerView.ResultHandler {
    String modelString;
    private ImageView holderImage;
    private int nodeId;

    private boolean pauseCamera = false;
    private ZBarScannerView mScannerView;
    CatLoadingView mView;
    ViewGroup contentFrame;

    public static final EmployeeQRFragment newInstance(String st) {
        EmployeeQRFragment f = new EmployeeQRFragment();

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

        View v = inflater.inflate(R.layout.employee_qr_fragment, container, false);
        AppHelper.changeFont(v);


        UserNode model = (new GsonHelper<UserNode>()).ConvertStringToModel(modelString, UserNode.class);
        nodeId = model.getId();

        mView = new CatLoadingView();

        holderImage = (ImageView) v.findViewById(R.id.image_view);

        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        TextView titleView = (TextView) toolbar.findViewById(R.id.toolbar_title);
        titleView.setText(R.string.qrcode_scan);

        contentFrame = (ViewGroup) v.findViewById(R.id.content_frame);

        mScannerView = new ZBarScannerView(getActivity());
        contentFrame.addView(mScannerView);



        AppCompatButton continueBtn = (AppCompatButton) v.findViewById(R.id.scan_btn);
        continueBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (AppHelper.isCameraPermission) {
                    holderImage.setVisibility(View.GONE);
                    mScannerView.setResultHandler(EmployeeQRFragment.this);
                    mScannerView.startCamera();
                } else {
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.set_permission_msg), Toast.LENGTH_LONG).show();
                }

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
            final String token = data.getStringValue(PrefKeyName.TOKEN_STRING.toString());
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            EmployeeControler.sendEmployeeApprove(state, nodeId, token, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error ) {
                            if (isAdded()) {
                                RegisterControler.getUserInfo(new GetRegisterControlerListener() {
                                    @Override
                                    public void onRegisterResultListener(boolean error, String message) {
                                        mView.dismiss();
                                        if (!error) {
                                            SaveLocalData localData = new SaveLocalData(getActivity().getApplicationContext());
                                            localData.setStringValue(PrefKeyName.USER_INFO.toString(), message);
                                            AppHelper.saveRemonderModel();
                                            ((EmployeeActivity) getActivity()).changeFragment(EmplyeeFragmentsEnum.WAIT_FRAGMENT, "");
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



    private void showData(String data) {
        if (isAdded()) {
            SaveLocalData dataLocal = new SaveLocalData(getActivity().getApplicationContext());
            String token = dataLocal.getStringValue(PrefKeyName.TOKEN_STRING.toString());
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "");
            EmployeeControler.sendEmployeeQrCode(data, nodeId, token, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error && isAdded()) {
                            ((EmployeeActivity) getActivity()).changeFragment(EmplyeeFragmentsEnum.FINAL_LEVEL_FRAGMENT, modelString);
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

    @Override
    public void handleResult(Result rawResult) {
        showData(rawResult.getContents());
        mScannerView.stopCamera();

    }

    @Override
    public void onResume() {
        super.onResume();
        if (pauseCamera){
            pauseCamera = false;
            mScannerView.startCamera();
        }
    }

    @Override
    public void onPause() {
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        if (mScannerView != null) {
            pauseCamera = true;
            mScannerView.stopCamera();
        }
        super.onPause();

    }




}
