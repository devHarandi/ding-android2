package com.myappsun.ding.View;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.myappsun.ding.Model.SubShiftModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Created by APPSUN101 on 2017-02-25.
 */

public class SubShiftListAdapter  extends RecyclerView.Adapter<SubShiftListAdapter.EmplyeeViewHolder> {
    private List<SubShiftModel> data;
    private RecyclerView mRecyclerView;
    private Context mContext;
    private OfficialHoliddayListener listener;

    public SubShiftListAdapter(List<SubShiftModel> countryList,Context context,OfficialHoliddayListener listener) {
        this.data = countryList;
        this.mContext = context;
        this.listener = listener;
    }

    @Override
    public SubShiftListAdapter.EmplyeeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.subshift_list_item, parent, false);
        AppHelper.changeFont(v);
        return new SubShiftListAdapter.EmplyeeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(SubShiftListAdapter.EmplyeeViewHolder holder, final int position) {
        SubShiftModel c = data.get(position);
        holder.startTime.setText(c.getStartTime());
        holder.endTime.setText(c.getEndTime());

        String[] startSplit = c.getStartTime().split(":");
        String[] endSplit = c.getEndTime().split(":");

        Calendar startCal = Calendar.getInstance(Locale.US);
        startCal.set(Calendar.HOUR_OF_DAY,Integer.parseInt(startSplit[0]));
        startCal.set(Calendar.MINUTE,Integer.parseInt(startSplit[1]));

        Calendar endCal = Calendar.getInstance(Locale.US);
        endCal.set(Calendar.HOUR_OF_DAY,Integer.parseInt(endSplit[0]));
        endCal.set(Calendar.MINUTE,Integer.parseInt(endSplit[1]));

        long millis = endCal.getTimeInMillis() - startCal.getTimeInMillis();
        int Hours = (int)(millis/(1000 * 60 * 60));
        int Mins = (int)(millis % (1000*60*60))/(1000*60);
        String diff = "";
        if (Mins < 10){
            diff = Hours + ":0" + Mins;
        }else{
            diff = Hours + ":0" + Mins;
        }
        holder.timeWidthTxt.setText(diff);
        holder.removeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.getItemChangeChecked(position,true);
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class EmplyeeViewHolder extends RecyclerView.ViewHolder {
        public TextView timeWidthTxt;
        public TextView startTime,endTime;
        public ImageView removeBtn;

        public EmplyeeViewHolder(View view) {
            super(view);
            timeWidthTxt = (TextView) view.findViewById(R.id.timewidth_txt);
            startTime = (TextView) view.findViewById(R.id.start_time_btn);
            endTime = (TextView) view.findViewById(R.id.end_time_btn);
            removeBtn = (ImageView)view.findViewById(R.id.remove_sub_btn);
        }
    }
}
