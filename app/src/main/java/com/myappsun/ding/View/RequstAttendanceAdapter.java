package com.myappsun.ding.View;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Model.AttendanceReqModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.List;

/**
 * Created by APPSUN101 on 7/23/2017.
 */

public class RequstAttendanceAdapter extends RecyclerView.Adapter<RequstAttendanceAdapter.LeaveViewHolder> {

    private List<AttendanceReqModel> data;
    private Context mContext;
    private OfficialHoliddayListener listener;

    public RequstAttendanceAdapter(List<AttendanceReqModel> countryList,Context ctx,OfficialHoliddayListener listener) {
        this.data = countryList;
        this.mContext = ctx;
        this.listener = listener;
    }

    @Override
    public RequstAttendanceAdapter.LeaveViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.request_attendancelist_item, parent, false);
        AppHelper.changeFont(v);
        return new RequstAttendanceAdapter.LeaveViewHolder(v);
    }

    //status_title23
    @Override
    public void onBindViewHolder(RequstAttendanceAdapter.LeaveViewHolder holder, final int position) {
        final AttendanceReqModel c = data.get(position);
        if (!c.is_finished() && !DingApplication.getInstance().isManager()){
            holder.removeImage.setVisibility(View.VISIBLE);
        }else{
            holder.removeImage.setVisibility(View.GONE);
        }
        holder.nameTxt.setText(c.getEmployee_first_name() + " " + c.getEmployee_last_name());
        holder.dateTxt.setText(AppHelper.convertGDateToPDate(c.getRequested_datetime().split(" ")[0], false));
        if (c.is_finished()) {
            holder.statusTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.status_title23) +
                    DingApplication.getInstance().getContext().getResources().getString(R.string.request_attendance_status_finish));
        } else{
            holder.statusTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.status_title23) +
                    DingApplication.getInstance().getContext().getResources().getString(R.string.request_attendance_status_open));
        }
        String timeSecondString = c.getRequested_datetime().split(" ")[1];
        String timeString = timeSecondString.split(":")[0] + ":" + timeSecondString.split(":")[1];

        String actionType = "";
        if (c.getAction().equals("in")){
            actionType = "ورود";
        }else{
            actionType = "خروج";
        }
        String exTimeSt = "";
        if (c.getType().equals("mission")){
            exTimeSt = mContext.getResources().getString(R.string.mission_attendance_title2);
        }else if (c.getType().equals("leave")){
            exTimeSt = mContext.getResources().getString(R.string.leave_attendance_title);
        }else{
            exTimeSt = "";
        }
        holder.typeTxt.setText(actionType + " " + exTimeSt + " ساعت " + timeString);
        /*holder.removeImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.getItemChangeChecked(position,true);
            }
        });*/
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class LeaveViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTxt, dateTxt, statusTxt, typeTxt;
        public ImageView removeImage;
        public LeaveViewHolder(View view) {
            super(view);
            nameTxt = (TextView) view.findViewById(R.id.name_txt);
            dateTxt = (TextView) view.findViewById(R.id.date_txt);
            statusTxt = (TextView) view.findViewById(R.id.status_txt);
            typeTxt = (TextView) view.findViewById(R.id.leave_type);
            removeImage = (ImageView) view.findViewById(R.id.remove_sub_btn);
        }
    }
}