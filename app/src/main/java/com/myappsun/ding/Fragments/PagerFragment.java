package com.myappsun.ding.Fragments;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class PagerFragment extends Fragment {
    public static final String EXTRA_MESSAGE = "EXTRA_MESSAGE";
    private String title;
    public static final PagerFragment newInstance(String message)
    {
        PagerFragment f = new PagerFragment();
        Bundle bdl = new Bundle(1);
        bdl.putString(EXTRA_MESSAGE, message);
        f.setArguments(bdl);
        return f;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        title = getArguments().get("EXTRA_MESSAGE").toString();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.begin_slider_fragment, container, false);
        AppHelper.changeFont(v);
        TextView messageTextView = (TextView)v.findViewById(R.id.temp_pager_txt);
        messageTextView.setText(title);
        return v;

    }
}
