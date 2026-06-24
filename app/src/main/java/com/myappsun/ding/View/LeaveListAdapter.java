package com.myappsun.ding.View;

import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Model.LeaveModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-11.
 */

public class LeaveListAdapter extends RecyclerView.Adapter<LeaveListAdapter.LeaveViewHolder> {

    private List<LeaveModel> data;

    public LeaveListAdapter(List<LeaveModel> countryList) {
        this.data = countryList;
    }

    @Override
    public LeaveListAdapter.LeaveViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.request_leavelist_item, parent, false);
        AppHelper.changeFont(v);
        return new LeaveListAdapter.LeaveViewHolder(v);
    }
//status_title23
    @Override
    public void onBindViewHolder(LeaveListAdapter.LeaveViewHolder holder, final int position) {
        final LeaveModel c = data.get(position);
        holder.nameTxt.setText(c.getName() + " " + c.getLastName());
        holder.dateTxt.setText(AppHelper.convertGDateToPDate(c.getDate(),false));
        if (c.getStatus().equals("requested")){
            holder.statusTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.status_title23) +
                    DingApplication.getInstance().getContext().getResources().getString(R.string.request_state_registered));
        }else  if (c.getStatus().equals("approved")){
            holder.statusTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.status_title23) +
                    DingApplication.getInstance().getContext().getResources().getString(R.string.request_state_accepted_title2));
        }else{
            holder.statusTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.status_title23) +
                    DingApplication.getInstance().getContext().getResources().getString(R.string.request_state_rejected_title2));
        }
        holder.typeTxt.setText(c.getType());
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class LeaveViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTxt, dateTxt,statusTxt,typeTxt;

        public LeaveViewHolder(View view) {
            super(view);
            nameTxt = (TextView) view.findViewById(R.id.name_txt);
            dateTxt = (TextView) view.findViewById(R.id.date_txt);
            statusTxt = (TextView) view.findViewById(R.id.status_txt);
            typeTxt = (TextView) view.findViewById(R.id.leave_type);
            if (DingApplication.getInstance().isManager()) {
                nameTxt.setVisibility(View.VISIBLE);
            }else{
                nameTxt.setVisibility(View.INVISIBLE);
            }
            if (AppHelper.getRequestType().equals("leave")){
                typeTxt.setVisibility(View.VISIBLE);
            }else{
                typeTxt.setVisibility(View.INVISIBLE);
            }
        }
    }
}
