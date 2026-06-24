package com.myappsun.ding.Services;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Model.ReminderModel;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Created by APPSUN101 on 7/19/2017.
 */

public class OnBootReceiver  extends BroadcastReceiver {
    private static final int PERIOD=1000;   // 30 seconds

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("REMINDERSERVICE","CALL OnBootReceiver");
        AlarmManager mgr=(AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
        SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
        int total = local.getIntegerValue(PrefKeyName.LAST_PENDING_ID.toString());

        ReminderModel model = (new GsonHelper<ReminderModel>()).
                ConvertStringToModel(local.getStringValue(PrefKeyName.REMINDER_MODEL.toString()),ReminderModel.class);

        try{
            if (model != null && !model.isHas_reminder() && total > 0){
                clearePendings(total,context);
            }
            if (model != null && model.getItems() != null && model.getItems().size() > 0 ){
                if (total > 0){
                    clearePendings(total,context);
                }

                for(int j = 0; j < model.getItems().size();j++){
                    try{
                        Intent i = new Intent(context, OnAlarmReceiver.class);
                        i.putExtra("id",j);
                        PendingIntent pi= PendingIntent.getBroadcast(context, j,
                                i, PendingIntent.FLAG_ONE_SHOT);
                        String dateTime = model.getItems().get(j).getDate();
                        String date = dateTime.split(" ")[0];
                        String time = dateTime.split(" ")[1];
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm", Locale.US);
                        String currentDateandTime = sdf.format(new Date());

                        String fatDateTime = date.split("-")[0] + date.split("-")[1] + date.split("-")[2] +
                                time.split(":")[0] + time.split(":")[1];
                        long nowNumber = Long.parseLong(currentDateandTime);
                        long farNumber = Long.parseLong(fatDateTime);
                        if (nowNumber < farNumber){

                            Calendar cal = Calendar.getInstance(Locale.US);
                            cal.set(Calendar.YEAR,Integer.parseInt(date.split("-")[0]));
                            cal.set(Calendar.MONTH,Integer.parseInt(date.split("-")[1]) - 1);
                            cal.set(Calendar.DAY_OF_MONTH,Integer.parseInt(date.split("-")[2]));
                            cal.set(Calendar.HOUR_OF_DAY,Integer.parseInt(time.split(":")[0]));
                            cal.set(Calendar.MINUTE,Integer.parseInt(time.split(":")[1]));
                            mgr.set(AlarmManager.RTC_WAKEUP,
                                    cal.getTimeInMillis(),
                                    pi);
                            Log.d("REMINDERSERVICE","ADD " + date.split("-")[0] + String.valueOf(Integer.parseInt(date.split("-")[1]))
                                    + date.split("-")[2] + time.split(":")[0] + time.split(":")[1]);
                        }
                    }catch (Exception ex){

                    }
                }
                local.setIntegerValue(PrefKeyName.LAST_PENDING_ID.toString(),model.getItems().size());
            }
        }catch (Exception exc){
            exc.printStackTrace();
        }


    }

    private void clearePendings(int total,Context context){
        try{
            Log.d("REMINDERSERVICE","CALL clearePendings");
            for (int i = 0; i < total;i++){
                Intent intent = new Intent(context, OnAlarmReceiver.class);
                intent.putExtra("id",i);
                PendingIntent sender = PendingIntent.getBroadcast(context, i, intent, PendingIntent.FLAG_ONE_SHOT);
                AlarmManager mgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
                mgr.cancel(sender);
            }
        }catch (Exception ex){

        }
    }
}
