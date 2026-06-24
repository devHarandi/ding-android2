package com.myappsun.ding.View;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

/**
 * Created by APPSUN101 on 2017-03-27.
 */

public class EmployeeShiftListItem extends LinearLayout {

    TextView startTime;
    TextView endTime;

    public EmployeeShiftListItem(Context context) {
        super(context);
        setOrientation(LinearLayout.HORIZONTAL);
        setPadding(15,15,15,15);
        setBackgroundResource(R.drawable.recycler_bg);
        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        final View inflate = inflater.inflate(R.layout.employee_shift_list_item, this, true);
        startTime = (TextView)inflate.findViewById(R.id.enter_txt);
        endTime = (TextView)inflate.findViewById(R.id.exit_txt);
        AppHelper.changeFont(endTime);
        AppHelper.changeFont(startTime);
        AppHelper.changeFont(inflate);
    }

    public EmployeeShiftListItem(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setStartTime(String enterTime) {
        startTime.setText(enterTime);
    }

    public void setEndTime(String exitTime) {
        endTime.setText(exitTime);
    }

    public String getStartTime() {
        return startTime.getText().toString();
    }

    public String getEndTime() {
        return endTime.getText().toString();
    }
}
