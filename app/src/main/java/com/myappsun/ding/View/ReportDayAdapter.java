package com.myappsun.ding.View;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Model.ReportModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportDayAdapter extends RecyclerView.Adapter<ReportDayAdapter.ReportViewHolder> {
    private List<ReportModel> data;
    private RecyclerView mRecyclerView;
    private Context mContext;

    public ReportDayAdapter(List<ReportModel> countryList,Context context) {
        this.data = countryList;
        this.mContext = context;
    }

    @Override
    public ReportDayAdapter.ReportViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.report_all_item, parent, false);
        AppHelper.changeFont(v);
        return new ReportDayAdapter.ReportViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ReportDayAdapter.ReportViewHolder holder, int position) {
        ReportModel c = data.get(position);
        holder.totalTxt.setText(c.getTotalWorked());

        String thirdText = "";
        String firstText = "";
        String secondText = "";
        if (c.getTimeList().size() > 0){
            firstText = c.getTimeList().get(0).getEnterTime() + " " + mContext.getResources().getString(R.string.detailed_report_row_attendances_item) + c.getTimeList().get(0).getExitTime();
            if (c.getTimeList().size() > 1){
                secondText = c.getTimeList().get(1).getEnterTime() + " " + mContext.getResources().getString(R.string.detailed_report_row_attendances_item) + c.getTimeList().get(1).getExitTime();
            }
            if (c.getTimeList().size() > 2){
                thirdText = c.getTimeList().get(2).getEnterTime() + " " + mContext.getResources().getString(R.string.detailed_report_row_attendances_item) + c.getTimeList().get(2).getExitTime();
            }
        }
        holder.firstTime.setText(firstText);
        holder.secondTime.setText(secondText);
        holder.thirdTime.setText(thirdText);

        if (c.is_mission() || c.isDay_leave()){
            holder.leaveMission.setVisibility(View.VISIBLE);
            if (c.is_mission() && c.isDay_leave() ){
                holder.leaveMission.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.report_list_mission));
            }
            if (c.isDay_leave() && !c.is_mission()){
                holder.leaveMission.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.report_list_leave));
            }
        }else{
            holder.leaveMission.setVisibility(View.GONE);
        }
        String persian = AppHelper.convertGDateToPDate(c.getDate(),false);
        //String[] persianDates = persian.split("/");

        holder.monthTxt.setText(persian);

        //holder.dayTxt.setText(String.valueOf(persianDates[2]));
        //holder.monthTxt.setText(AppHelper.getPersianMothName(Integer.parseInt(persianDates[1])));
        //holder.yearTxt.setText(String.valueOf(persianDates[0]));
        holder.rootLayout.setBackgroundResource(R.drawable.recycler_bg);
        if (!c.getStatus().equalsIgnoreCase("ok")){
            holder.rootLayout.setBackgroundResource(R.drawable.recycler_bg_alert);
        }
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class ReportViewHolder extends RecyclerView.ViewHolder {
        public TextView totalTxt,firstTime,secondTime,thirdTime,dayTxt,monthTxt,yearTxt,leaveMission;
        public LinearLayout rootLayout;
        public ReportViewHolder(View view) {
            super(view);
            totalTxt = (TextView) view.findViewById(R.id.total_txt);
            firstTime = (TextView) view.findViewById(R.id.first_time_txt);
            secondTime = (TextView) view.findViewById(R.id.second_time_txt);
            thirdTime = (TextView) view.findViewById(R.id.third_time_txt);
            //dayTxt = (TextView) view.findViewById(R.id.day_txt);
            monthTxt = (TextView) view.findViewById(R.id.month_txt);
            //yearTxt = (TextView) view.findViewById(R.id.year_txt);
            rootLayout = (LinearLayout)view.findViewById(R.id.root);
            leaveMission = (TextView)view.findViewById(R.id.leave_mission_txt);
        }
    }
}
