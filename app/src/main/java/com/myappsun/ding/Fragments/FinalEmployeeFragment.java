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

import com.myappsun.ding.Model.UserNode;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;

/**
 * Created by APPSUN101 on 2017-02-08.
 */

public class FinalEmployeeFragment extends Fragment {
    String modelString;

    public static final FinalEmployeeFragment newInstance(String st) {
        FinalEmployeeFragment f = new FinalEmployeeFragment();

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

        View v = inflater.inflate(R.layout.employee_final_fragment, container, false);
        AppHelper.changeFont(v);
        Toolbar toolbar = (Toolbar)getActivity().findViewById(R.id.toolbar);
        TextView titleView = (TextView)toolbar.findViewById(R.id.toolbar_title);
        titleView.setText(getActivity().getResources().getString(R.string.welcome_msg));

        String gederTitle = "";
        Log.d("ContextStatus","FinalEmployeeFragment");
        if (AppHelper.getGlobalGender().contains(getActivity().getResources().getString(R.string.male_title))){
            gederTitle = getActivity().getResources().getString(R.string.male_title3);
        }else{
            gederTitle = getActivity().getResources().getString(R.string.female_title3);
        }

        UserNode model = (new GsonHelper<UserNode>()).ConvertStringToModel(modelString, UserNode.class);

        TextView genderTxt = (TextView)v.findViewById(R.id.title_one);
        genderTxt.setText(gederTitle + " " + model.getFirst_name() + " " + model.getLast_name());
        TextView unitNameTxt = (TextView)v.findViewById(R.id.title_two);

        String messageTxt = String.format(getActivity().getResources().getString(R.string.success_employee_accept_page_message),
                "",model.getTitle());
        unitNameTxt.setText(messageTxt);

        /*unitNameTxt.setText("شما با موفقیت در لیست حضور و غیاب سامانه دینگ" + " " + model.getBusiness_title() + " " + model.getTitle() +
                " " + "ثبت شدید.");*/

        AppCompatButton okBrn = (AppCompatButton)v.findViewById(R.id.ok_btn);
        okBrn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent employeeIntent = new Intent(getActivity().getApplicationContext(),SplashActivity.class);
                employeeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                getActivity().startActivity(employeeIntent);
            }
        });
        return v;
    }
}
