package com.myappsun.ding.View;

import android.content.Intent;
import android.net.Uri;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Model.DrawerMenuModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;

import java.util.List;

/**
 * Created by APPSUN101 on 2017-03-11.
 */

public class DrawerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<DrawerMenuModel> data;

    public DrawerAdapter(List<DrawerMenuModel> countryList) {
        this.data = countryList;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v;
        switch (viewType){
            case VIEW_TYPES.Normal:
                v = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.manager_drawer_menu_item, parent, false);
                AppHelper.changeFont(v);
                return new DrawerAdapter.DrawerViewHolder(v);
            case VIEW_TYPES.Footer:
                v = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.drawer_footer_item, parent, false);
                AppHelper.changeFont(v);
                return new DrawerAdapter.FooterViewHolder(v);
            case VIEW_TYPES.Advanced:
                v = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.drawer_menu_advanced, parent, false);
                AppHelper.changeFont(v);
                return new DrawerAdapter.AdvancesViewHolder(v);
            default:
                v = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.manager_drawer_menu_item, parent, false);
                AppHelper.changeFont(v);
                return new DrawerAdapter.DrawerViewHolder(v);
        }


    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        DrawerMenuModel c = data.get(position);
        if (holder instanceof DrawerAdapter.DrawerViewHolder){
            ((DrawerAdapter.DrawerViewHolder)holder).nameTxt.setText(c.getTitle());
            /*if (DingApplication.getInstance().isManager() && c.getTitle().contains(DingApplication.getInstance().getContext().getResources().getString(R.string.attendance_title_drawermenu)) &&
                    !AppHelper.canAttendance()){
                ((DrawerAdapter.DrawerViewHolder)holder).nameTxt.setTextColor(R.color.text_hint_color);
            }else{
                ((DrawerAdapter.DrawerViewHolder)holder).nameTxt.setTextColor(R.color.text_color);
            }*/
            ((DrawerAdapter.DrawerViewHolder)holder).nameTxt.setTag(c.getId());
            ((DrawerAdapter.DrawerViewHolder)holder).menuImage.setImageResource(c.getImageRes());
        }else if (holder instanceof DrawerAdapter.AdvancesViewHolder){

        }else{
            ((DrawerAdapter.FooterViewHolder)holder).supportBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    intent.setData(Uri.parse("tel:" + "02172089000"));
                    /*if (ActivityCompat.checkSelfPermission(DingApplication.getInstance().getContext(), Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                        Toast.makeText(DingApplication.getInstance().getContext(), "شما اجازه استفاده از این قابلیت را برای برنامه قبول نکرده اید.", Toast.LENGTH_SHORT).show();
                    }*/
                    DingApplication.getInstance().getContext().startActivity(intent);
                }
            });
            ((DrawerAdapter.FooterViewHolder)holder).siteBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(DingApplication.getInstance().getBaseDingUrl()));
                    browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    DingApplication.getInstance().getContext().startActivity(browserIntent);
                }
            });
            ((DrawerAdapter.FooterViewHolder)holder).telegramBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(DingApplication.getInstance().getTelegramDingUrl()));
                    browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    DingApplication.getInstance().getContext().startActivity(browserIntent);
                }
            });
            ((DrawerAdapter.FooterViewHolder)holder).botBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(DingApplication.getInstance().getTelegramBotUrl()));
                    browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    DingApplication.getInstance().getContext().startActivity(browserIntent);
                }
            });
        }

    }
    @Override
    public int getItemViewType(int position) {

        if(data.get(position).isFooter())
            return VIEW_TYPES.Footer;
        else {
            if (data.get(position).isAdvance()){
                return VIEW_TYPES.Advanced;
            }else{
                return VIEW_TYPES.Normal;
            }

        }

    }
    @Override
    public int getItemCount() {
        return data.size();
    }

    public class DrawerViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTxt;
        public ImageView menuImage;

        public DrawerViewHolder(View view) {
            super(view);
            nameTxt = (TextView) view.findViewById(R.id.menu_text);
            menuImage = (ImageView) view.findViewById(R.id.memu_image);
        }
    }

    public class FooterViewHolder extends RecyclerView.ViewHolder {
        public AppCompatButton supportBtn,siteBtn,telegramBtn,botBtn;

        public FooterViewHolder(View itemView) {
            super(itemView);
            supportBtn = (AppCompatButton)itemView.findViewById(R.id.support_btn);
            siteBtn = (AppCompatButton)itemView.findViewById(R.id.site_btn);
            telegramBtn = (AppCompatButton)itemView.findViewById(R.id.telegram_btn);
            botBtn = (AppCompatButton)itemView.findViewById(R.id.bot_btn);
        }
    }

    public class AdvancesViewHolder extends RecyclerView.ViewHolder {
        public AdvancesViewHolder(View itemView) {
            super(itemView);
        }
    }
    private class VIEW_TYPES {
        public static final int Normal = 1;
        public static final int Footer = 2;
        public static final int Advanced = 3;
    }
}
