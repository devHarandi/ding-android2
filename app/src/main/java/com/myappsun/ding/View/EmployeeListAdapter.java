package com.myappsun.ding.View;

import android.content.Context;
import android.graphics.Bitmap;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mikhaellopez.circularimageview.CircularImageView;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Model.EmplyeeModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.nostra13.universalimageloader.core.ImageLoader;
import com.nostra13.universalimageloader.core.assist.FailReason;
import com.nostra13.universalimageloader.core.listener.ImageLoadingListener;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-11.
 */

public class EmployeeListAdapter extends RecyclerView.Adapter<EmployeeListAdapter.EmplyeeViewHolder> {
    private List<EmplyeeModel> data;
    private RecyclerView mRecyclerView;
    private Context mContext;

    public EmployeeListAdapter(List<EmplyeeModel> countryList,Context context) {
        this.data = countryList;
        this.mContext = context;
    }

    @Override
    public EmployeeListAdapter.EmplyeeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.employee_list_item, parent, false);
        AppHelper.changeFont(v);
        return new EmplyeeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(final EmployeeListAdapter.EmplyeeViewHolder holder, int position) {
        EmplyeeModel c = data.get(position);
        holder.nameTxt.setText(c.getFirst_name() + " " + c.getLast_name());
        holder.stateTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.exit_title) + " " + c.getLast_action_time());
        holder.rootView.setAlpha(1f);
        if (c.getLast_action() == null || c.getLast_action().isEmpty()){
            if (c.getStatus().equalsIgnoreCase("delay")){
                holder.stateTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.delay_title)  + c.getExpected_time());
                holder.rootView.setAlpha(1f);
            }else if (c.getStatus().equalsIgnoreCase("planned")){
                String fg = String.format(DingApplication.getInstance().getContext().getResources().getString(R.string.wait_enter_title),c.getExpected_time());
                holder.stateTxt.setText(fg);
                holder.rootView.setAlpha(1f);
            }else if (c.getStatus().equalsIgnoreCase("not_planned")){
                holder.stateTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.absent_title));
                holder.rootView.setAlpha(0.4f);
            }
        }else{
            if (c.getLast_action().equalsIgnoreCase("in")){
                holder.stateTxt.setText(DingApplication.getInstance().getContext().getResources().getString(R.string.enter_title) + " " + c.getLast_action_time());
                holder.rootView.setAlpha(1f);
            }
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

        //holder.image.setImageResource(R.drawable.user1);
        if (c.getLast_action() != null){
            if (c.getLast_action().equalsIgnoreCase("in")){
                holder.image.setBorderColor(mContext.getResources().getColor(R.color.colorPrimary));
            }else{
                holder.image.setBorderColor(mContext.getResources().getColor(R.color.image_border_exit));
            }
        }else{
            holder.image.setBorderColor(mContext.getResources().getColor(R.color.image_border_exit));
        }

    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class EmplyeeViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTxt;
        public TextView stateTxt;
        public CircularImageView image;
        public View rootView;
        public EmplyeeViewHolder(View view) {
            super(view);
            nameTxt = (TextView) view.findViewById(R.id.employee_name);
            stateTxt = (TextView) view.findViewById(R.id.employee_state);
            image = (CircularImageView) view.findViewById(R.id.employee_image);
            rootView = view;

        }
    }
}
