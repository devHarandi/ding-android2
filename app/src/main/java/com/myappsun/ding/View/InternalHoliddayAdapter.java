package com.myappsun.ding.View;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Model.InternalHolidayModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Created by APPSUN101 on 2017-02-25.
 */

public class InternalHoliddayAdapter extends RecyclerView.Adapter<InternalHoliddayAdapter.EmplyeeViewHolder> {
    private List<InternalHolidayModel> data;
    private RecyclerView mRecyclerView;
    private Context mContext;
    private OfficialHoliddayListener listener;

    public InternalHoliddayAdapter(List<InternalHolidayModel> countryList,Context context,OfficialHoliddayListener listener) {
        this.data = countryList;
        this.mContext = context;
        this.listener = listener;
    }

    @Override
    public InternalHoliddayAdapter.EmplyeeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.holiday_internal_list_item, parent, false);
        AppHelper.changeFont(v);
        return new InternalHoliddayAdapter.EmplyeeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(InternalHoliddayAdapter.EmplyeeViewHolder holder, final int position) {
        InternalHolidayModel c = data.get(position);
        holder.nameTxt.setText(c.getTitle());

        Calendar cal = Calendar.getInstance(Locale.US);
        String[] date = c.getDate().split("-");
        cal.set(Calendar.YEAR, Integer.parseInt(date[0]));
        cal.set(Calendar.MONTH, Integer.parseInt(date[1]) - 1);
        cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(date[2]));
        PersianCalendar persianCalendar = new PersianCalendar();
        persianCalendar.setTimeInMillis(cal.getTimeInMillis());
        holder.dateTxt.setText(persianCalendar.getPersianLongDate());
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
        public TextView nameTxt,dateTxt;
        public ImageView removeBtn;

        public EmplyeeViewHolder(View view) {
            super(view);
            nameTxt = (TextView) view.findViewById(R.id.internal_name);
            dateTxt = (TextView) view.findViewById(R.id.internal_date);
            removeBtn = (ImageView) view.findViewById(R.id.left_image);
        }
    }
}
