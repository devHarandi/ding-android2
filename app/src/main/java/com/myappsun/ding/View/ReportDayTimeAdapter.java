package com.myappsun.ding.View;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Model.ReportTimeModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-27.
 */

public class ReportDayTimeAdapter extends RecyclerView.Adapter<ReportDayTimeAdapter.ReportViewHolder> {
    private List<ReportTimeModel> data;
    private Context mContext;
    private String modelSt;
    private RportAdapterListener listener;

    public ReportDayTimeAdapter(List<ReportTimeModel> countryList, Context context, String modelSt,
                                RportAdapterListener listener) {
        this.data = countryList;
        this.mContext = context;
        this.modelSt = modelSt;
        this.listener = listener;
    }

    @Override
    public ReportDayTimeAdapter.ReportViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.report_day_list_item, parent, false);
        AppHelper.changeFont(v);
        return new ReportDayTimeAdapter.ReportViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ReportDayTimeAdapter.ReportViewHolder holder, final int position) {
        final ReportTimeModel c = data.get(position);
        final String modelString = modelSt + "!" + String.valueOf(position);
        if (c.getEnterTime() != null && !c.getEnterTime().isEmpty() && !c.getEnterTime().equals("--:--")){
            String enTimeSt = "";
            if (c.getEnterTypr().equals("mission")){
                enTimeSt = mContext.getResources().getString(R.string.mission_attendance_title2);
            }else if (c.getEnterTypr().equals("leave")){
                enTimeSt = mContext.getResources().getString(R.string.leave_attendance_title);
            }/*else{
                enTimeSt = mContext.getResources().getString(R.string.normal_attendance_title);
            }*/
            holder.enterTxt.setText(enTimeSt + " " + c.getEnterTime());
        }else{
            holder.enterTxt.setText("--:--");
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
            holder.exitTxt.setText(exTimeSt + " " + c.getExitTime());
        }else{
            holder.exitTxt.setText("--:--");
        }

        holder.editBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.getAction(position, c.getId(), "edit");
            }
        });
        holder.removeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.getAction(position, c.getId(), "remove");
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class ReportViewHolder extends RecyclerView.ViewHolder {
        public TextView enterTxt, exitTxt;
        public ImageView removeBtn, editBtn;

        public ReportViewHolder(View view) {
            super(view);
            enterTxt = (TextView) view.findViewById(R.id.enter_txt);
            exitTxt = (TextView) view.findViewById(R.id.exit_txt);
            removeBtn = (ImageView) view.findViewById(R.id.remove_btn);
            editBtn = (ImageView) view.findViewById(R.id.edit_btn);
            if (!DingApplication.getInstance().isManager()){
                editBtn.setVisibility(View.INVISIBLE);
                removeBtn.setVisibility(View.INVISIBLE);
            }else{
                editBtn.setVisibility(View.VISIBLE);
                removeBtn.setVisibility(View.VISIBLE);
            }
        }
    }
}
