package com.myappsun.ding.View;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Model.ShiftModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-22.
 */

public class ManageShiftAdapter  extends RecyclerView.Adapter<ManageShiftAdapter.EmplyeeViewHolder> {
    private List<ShiftModel> data;
    private RecyclerView mRecyclerView;
    private Context mContext;
    private AdapterListener listener;
    public ManageShiftAdapter(List<ShiftModel> countryList,Context context,AdapterListener listener) {
        this.data = countryList;
        this.mContext = context;
        this.listener = listener;
    }

    @Override
    public ManageShiftAdapter.EmplyeeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.shift_list_item, parent, false);
        AppHelper.changeFont(v);
        return new ManageShiftAdapter.EmplyeeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ManageShiftAdapter.EmplyeeViewHolder holder, final int position) {
        final ShiftModel c = data.get(position);
        holder.nameTxt.setText(c.getTitle());
        /*if (c.getId() == -2){
            holder.removeBtn.setVisibility(View.INVISIBLE);
        }else{
            holder.removeBtn.setVisibility(View.VISIBLE);
        }*/
        holder.editBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.getAction(position, c.getId(), Constants.RECYCLER_EDIT_ACTION);
            }
        });
        holder.removeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.getAction(position, c.getId(), Constants.RECYCLER_REMOVE_ACTION);
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class EmplyeeViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTxt;
        public CircularImageView image;
        public ImageView removeBtn, editBtn;
        public EmplyeeViewHolder(View view) {
            super(view);
            nameTxt = (TextView) view.findViewById(R.id.employee_name);
            removeBtn = (ImageView) view.findViewById(R.id.remove_btn);
            editBtn = (ImageView) view.findViewById(R.id.edit_btn);

        }
    }
}
