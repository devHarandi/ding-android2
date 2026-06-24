package com.myappsun.ding.View;

import android.content.Context;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;

import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.Library.ir.smartlab.persiandatepicker.util.PersianCalendar;
import com.myappsun.ding.Model.OfficialHolidayModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Created by APPSUN101 on 2017-02-25.
 */

public class OfficialHoliddayAdapter extends RecyclerView.Adapter<OfficialHoliddayAdapter.EmplyeeViewHolder> {
    private List<OfficialHolidayModel> data;
    private RecyclerView mRecyclerView;
    private Context mContext;
    private OfficialHoliddayListener checkedListener;
    public OfficialHoliddayAdapter(List<OfficialHolidayModel> countryList,Context context,OfficialHoliddayListener checkedListener) {
        this.data = countryList;
        this.mContext = context;
        this.checkedListener = checkedListener;
    }

    @Override
    public OfficialHoliddayAdapter.EmplyeeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.holiday_official_list_item, parent, false);
        AppHelper.changeFont(v);
        return new OfficialHoliddayAdapter.EmplyeeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(OfficialHoliddayAdapter.EmplyeeViewHolder holder, final int position) {
        OfficialHolidayModel c = data.get(position);
        holder.nameTxt.setText(c.getTitle());
        Calendar cal = Calendar.getInstance(Locale.US);
        String[] date = c.getDate().split("-");
        cal.set(Calendar.YEAR, Integer.parseInt(date[0]));
        cal.set(Calendar.MONTH, Integer.parseInt(date[1]) - 1);
        cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(date[2]));
        cal.set(Calendar.HOUR_OF_DAY, 7);
        cal.set(Calendar.MINUTE, 30);
        cal.set(Calendar.SECOND, 30);
        PersianCalendar persianCalendar = new PersianCalendar();
        persianCalendar.setTimeInMillis(cal.getTimeInMillis());
        holder.dateTxt.setText(persianCalendar.getPersianLongDate());
        //holder.checkBox.setChecked(c.is_holiday());

        holder.checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                checkedListener.getItemChangeChecked(position,isChecked);
            }
        });
        if (!ManagerControler.officialRxceptionData.contains(c.getId())){
            holder.checkBox.setChecked(true);
        }else{
            holder.checkBox.setChecked(false);
        }
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class EmplyeeViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTxt,dateTxt;
        public AppCompatCheckBox checkBox;

        public EmplyeeViewHolder(View view) {
            super(view);
            nameTxt = (TextView) view.findViewById(R.id.official_name);
            dateTxt = (TextView) view.findViewById(R.id.official_date);
            checkBox = (AppCompatCheckBox) view.findViewById(R.id.isset_check);

        }
    }
}
