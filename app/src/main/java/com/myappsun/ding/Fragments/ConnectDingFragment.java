package com.myappsun.ding.Fragments;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.ConnectDingActivity;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.RegisterDeviceFragmentsEnum;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import me.dm7.barcodescanner.zbar.Result;
import me.dm7.barcodescanner.zbar.ZBarScannerView;


/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class ConnectDingFragment extends Fragment implements ZBarScannerView.ResultHandler {
    private ZBarScannerView mScannerView;
    private ImageView holderImage;
    ViewGroup contentFrame;
    private boolean pauseCamera = false;
    public static final ConnectDingFragment newInstance() {
        ConnectDingFragment f = new ConnectDingFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.connect_ding_fragment, container, false);
        AppHelper.changeFont(v);


        holderImage = (ImageView) v.findViewById(R.id.image_view);


        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        TextView titleView = (TextView) toolbar.findViewById(R.id.toolbar_title);
        titleView.setText(R.string.connect_ding_title_frag);

        contentFrame = (ViewGroup) v.findViewById(R.id.content_frame);
        mScannerView = new ZBarScannerView(getActivity());
        contentFrame.addView(mScannerView);


        AppCompatButton continueBtn = (AppCompatButton) v.findViewById(R.id.scan_btn);
        continueBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (AppHelper.isCameraPermission) {
                    v.setVisibility(View.INVISIBLE);
                    holderImage.setVisibility(View.GONE);
                    mScannerView.setResultHandler(ConnectDingFragment.this);
                    mScannerView.startCamera();
                } else {
                    Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.set_permission_msg), Toast.LENGTH_LONG).show();

                }
            }
        });
        return v;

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
                    getActivity().onBackPressed();
                    return true;
                }
                return false;
            }
        });
        if (pauseCamera){
            pauseCamera = false;
            mScannerView.startCamera();
        }
    }


    private void showData(String data) {
        if (isAdded()) {
            try {
                ((ConnectDingActivity) getActivity()).changeFragment(RegisterDeviceFragmentsEnum.INSERT_PASSWORD, data);
            } catch (Exception ex) {
                Toast.makeText(DingApplication.getInstance().getContext(), getResources().getString(R.string.try_again_msg), Toast.LENGTH_SHORT).show();
            }
        }

    }

    @Override
    public void handleResult(Result rawResult) {
        showData(rawResult.getContents());
        mScannerView.stopCamera();

    }

    @Override
    public void onPause() {
        super.onPause();
        if (mScannerView != null) {
            pauseCamera = true;
            mScannerView.stopCamera();
        }
    }

}
