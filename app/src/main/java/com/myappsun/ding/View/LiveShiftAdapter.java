package com.myappsun.ding.View;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.myappsun.ding.Model.SubShiftModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-16.
 */

public class LiveShiftAdapter extends RecyclerView.Adapter<LiveShiftAdapter.EmplyeeViewHolder> {
    private List<SubShiftModel> data;
    private Context mContext;

    public LiveShiftAdapter(List<SubShiftModel> countryList,Context context) {
        this.data = countryList;
        this.mContext = context;
    }

    @Override
    public LiveShiftAdapter.EmplyeeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.live_subshift_list_item, parent, false);
        AppHelper.changeFont(v);
        return new LiveShiftAdapter.EmplyeeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(LiveShiftAdapter.EmplyeeViewHolder holder, final int position) {
        SubShiftModel c = data.get(position);
        holder.startTime.setText(c.getStartTime());
        holder.endTime.setText(c.getEndTime());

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
