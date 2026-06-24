package com.myappsun.ding.View;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.myappsun.ding.Model.ReportTimeModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-16.
 */

public class LiveTimeAdapter extends RecyclerView.Adapter<LiveTimeAdapter.EmplyeeViewHolder> {
    private List<ReportTimeModel> data;
    private Context mContext;

    public LiveTimeAdapter(List<ReportTimeModel> countryList,Context context) {
        this.data = countryList;
        this.mContext = context;
    }

    @Override
    public LiveTimeAdapter.EmplyeeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.live_time_list_item, parent, false);
        AppHelper.changeFont(v);
        return new LiveTimeAdapter.EmplyeeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(LiveTimeAdapter.EmplyeeViewHolder holder, final int position) {
        ReportTimeModel c = data.get(position);
        if (c.getEnterTime() != null && !c.getEnterTime().isEmpty() && !c.getEnterTime().equals("--:--")){
            String enTimeSt = "";
            if (c.getEnterTypr().equals("mission")){
                enTimeSt = mContext.getResources().getString(R.string.mission_attendance_title2);
            }else if (c.getEnterTypr().equals("leave")){
                enTimeSt = mContext.getResources().getString(R.string.leave_attendance_title);
            }/*else{
                enTimeSt = mContext.getResources().getString(R.string.normal_attendance_title);
            }*/
            holder.startTime.setText(enTimeSt + " " + c.getEnterTime());
        }else{
            holder.startTime.setText("--:--");
        }

        if (c.getExitTime() != null && !c.getExitTime().isEmpty()  && !c.getExitTime().equals("--:--")){
            String exTimeSt = "";
            if (c.getExitType().equals("mission")){
                exTimeSt = mContext.getResources().getString(R.string.mission_attendance_title2);
            }else if (c.getExitType().equals("leave")){
                exTimeSt = mContext.getResources().getString(R.string.leave_attendance_title);
            }/*else{
                exTimeSt = mContext.getResources().getString(R.string.normal_attendance_title);
            }*/
            holder.endTime.setText(exTimeSt + " " + c.getExitTime());
        }else{
            holder.endTime.setText("--:--");
        }

        //holder.startTime.setText(c.getEnterTime());
        //holder.endTime.setText(c.getExitTime());

    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class EmplyeeViewHolder extends RecyclerView.ViewHolder {
        public TextView startTime,endTime;

        public EmplyeeViewHolder(View view) {
            super(view);
            startTime = (TextView) view.findViewById(R.id.enter_txt);
            endTime = (TextView) view.findViewById(R.id.exit_txt);

        }
    }
}
