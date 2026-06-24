package com.myappsun.ding.View;

import android.content.Context;
import android.graphics.Bitmap;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Model.EmployeListModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.nostra13.universalimageloader.core.ImageLoader;
import com.nostra13.universalimageloader.core.assist.FailReason;
import com.nostra13.universalimageloader.core.listener.ImageLoadingListener;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-21.
 */

public class ManageEmployeeAdapter extends RecyclerView.Adapter<ManageEmployeeAdapter.EmplyeeViewHolder> {
    private List<EmployeListModel> data;
    private RecyclerView mRecyclerView;
    private Context mContext;

    public ManageEmployeeAdapter(List<EmployeListModel> countryList, Context context) {
        this.data = countryList;
        this.mContext = context;
    }

    @Override
    public ManageEmployeeAdapter.EmplyeeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.manage_employee_list_item, parent, false);
        AppHelper.changeFont(v);
        return new ManageEmployeeAdapter.EmplyeeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(final ManageEmployeeAdapter.EmplyeeViewHolder holder, int position) {
        EmployeListModel c = data.get(position);
        holder.nameTxt.setText(c.getFirst_name() + " " + c.getLast_name());

        holder.stateTxt.setText("");

        if (c.getStatus().equals(Constants.EMPLOYEE_ACTION_INVITE)){
            holder.stateTxt.setText(mContext.getResources().getString(R.string.employee_status_invited_title2));
        }else if (c.getStatus().equals(Constants.EMPLOYEE_ACTION_ACCEPT)){
            holder.stateTxt.setText(mContext.getResources().getString(R.string.employee_status_accepted_title));
        }else if (c.getStatus().equals(Constants.EMPLOYEE_ACTION_REJECT)){
            holder.stateTxt.setText(mContext.getResources().getString(R.string.employee_status_rejected_title));
        }else if (c.getStatus().equals(Constants.EMPLOYEE_ACTION_ACTIVE)){
            holder.stateTxt.setText(mContext.getResources().getString(R.string.employee_status_activated_title2));
        }else{
            holder.stateTxt.setText("");
        }

        if (c.getTelegram_photo_key() == null || c.getTelegram_photo_key().isEmpty() || c.getTelegram_photo_key().equals("null")){
            holder.image.setImageResource(R.drawable.user1);
        }else{
            String token = DingApplication.getInstance().getToken();
            ImageLoader loader = DingApplication.getInstance().getImageLoder(token);
            String url = c.getTelegram_photo_key();
            loader.displayImage(url, holder.image, new ImageLoadingListener() {
                @Override
                public void onLoadingStarted(String imageUri, View view) {

                }

                @Override
                public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
                    holder.image.setImageResource(R.drawable.user1);
                }

                @Override
                public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {

                }

                @Override
                public void onLoadingCancelled(String imageUri, View view) {
                    holder.image.setImageResource(R.drawable.user1);
                }
            });
        }
        if (c.is_deleted()){
            holder.stateTxt.setText("");
            holder.rootView.setAlpha(0.4f);
        }else{
            holder.rootView.setAlpha(1f);
        }
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class EmplyeeViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTxt,stateTxt;

        public CircularImageView image;
        public View rootView;
        public EmplyeeViewHolder(View view) {
            super(view);
            nameTxt = (TextView) view.findViewById(R.id.employee_name);
            image = (CircularImageView) view.findViewById(R.id.employee_image);
            stateTxt = (TextView)view.findViewById(R.id.employee_state);
            rootView = view;
        }
    }
}
