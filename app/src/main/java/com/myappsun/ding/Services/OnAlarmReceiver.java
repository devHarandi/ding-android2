package com.myappsun.ding.Services;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import android.util.Log;

import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Model.ReminderModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import java.util.Calendar;
import java.util.Locale;

import static androidx.core.app.NotificationCompat.PRIORITY_MAX;

/**
 * Created by APPSUN101 on 7/19/2017.
 */

public class OnAlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        SaveLocalData localData = new SaveLocalData(DingApplication.getInstance().getContext());
        Log.d("REMINDERSERVICE", "CALL OnAlarmReceiver");
        if (AppHelper.hasReminder() && localData.getBooleanValue(PrefKeyName.LOGIN_STATE.toString())) {
            Log.d("REMINDERSERVICE", "CALL hasReminder");
            int id = intent.getIntExtra("id", -1);
            if (id != -1) {
                SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
                int total = local.getIntegerValue(PrefKeyName.LAST_PENDING_ID.toString());

                ReminderModel model = (new GsonHelper<ReminderModel>()).
                        ConvertStringToModel(local.getStringValue(PrefKeyName.REMINDER_MODEL.toString()), ReminderModel.class);
                String lastAttendance = "";
                /*if (model.getItems().get(id).getType().equalsIgnoreCase("in")) {
                    lastAttendance = local.getStringValue(PrefKeyName.LAST_ATTENDANCE_IN.toString());
                } else {
                    lastAttendance = local.getStringValue(PrefKeyName.LAST_ATTENDANCE_OUT.toString());
                }*/
                String farDateTime = model.getItems().get(id).getDate();
                String farDate = farDateTime.split(" ")[0];
                String farTime = farDateTime.split(" ")[1];
                Calendar farCal = Calendar.getInstance(Locale.US);
                farCal.set(Calendar.YEAR, Integer.parseInt(farDate.split("-")[0]));
                farCal.set(Calendar.MONTH, Integer.parseInt(farDate.split("-")[1]) - 1);
                farCal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(farDate.split("-")[2]));
                farCal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(farTime.split(":")[0]));
                farCal.set(Calendar.MINUTE, Integer.parseInt(farTime.split(":")[1]));
                farCal.set(Calendar.SECOND, 0);

                if (lastAttendance != null && !lastAttendance.isEmpty()) {
                    Log.d("REMINDERSERVICE", "lastType " + lastAttendance.split("!")[1]);
                    Log.d("REMINDERSERVICE", "lastDateTime " + lastAttendance.split("!")[0]);

                    String lastType = lastAttendance.split("!")[1];
                    String lastDateTime = lastAttendance.split("!")[0];
                    String lastDate = lastDateTime.split(" ")[0];
                    String lastTime = lastDateTime.split(" ")[1];
                    Calendar lastCal = Calendar.getInstance(Locale.US);
                    lastCal.set(Calendar.YEAR, Integer.parseInt(lastDate.split("-")[0]));
                    lastCal.set(Calendar.MONTH, Integer.parseInt(lastDate.split("-")[1]) - 1);
                    lastCal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(lastDate.split("-")[2]));
                    if (lastTime.contains(":")) {
                        lastCal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(lastTime.split(":")[0]));
                        lastCal.set(Calendar.MINUTE, Integer.parseInt(lastTime.split(":")[1]));
                    } else if (lastTime.contains("-")) {
                        lastCal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(lastTime.split("-")[0]));
                        lastCal.set(Calendar.MINUTE, Integer.parseInt(lastTime.split("-")[1]));
                    }

                    lastCal.set(Calendar.SECOND, 0);
                    lastCal.add(Calendar.MINUTE, 60);

                    if (model.getItems().get(id).getType().equalsIgnoreCase(lastType)) {
                        Log.d("REMINDERSERVICE", "model.getItems().get(id).getType().equalsIgnoreCase(lastType)");

                        if (lastCal.getTimeInMillis() < farCal.getTimeInMillis()) {
                            Log.d("REMINDERSERVICE", "lastCal.getTimeInMillis() < farCal.getTimeInMillis()");
                            /*Intent serviceIntent = new Intent(context, AppService.class);
                            serviceIntent.putExtra("type", model.getItems().get(id).getType());
                            WakefulIntentService.sendWakefulWork(context, serviceIntent);*/
                            initNotif(context, model.getItems().get(id).getType());
                        } else {
                            Log.d("REMINDERSERVICE", "lastCal.getTimeInMillis() > farCal.getTimeInMillis()");
                        }
                    } else {
                        Log.d("REMINDERSERVICE", "!model.getItems().get(id).getType().equalsIgnoreCase(lastType)");
                        /*Intent serviceIntent = new Intent(context, AppService.class);
                        serviceIntent.putExtra("type", model.getItems().get(id).getType());
                        WakefulIntentService.sendWakefulWork(context, serviceIntent);*/
                        initNotif(context, model.getItems().get(id).getType());
                    }
                } else {
                    Log.d("REMINDERSERVICE", "lastAttendance == null");
                    /*Intent serviceIntent = new Intent(context, AppService.class);
                    serviceIntent.putExtra("type", model.getItems().get(id).getType());
                    WakefulIntentService.sendWakefulWork(context, serviceIntent);*/
                    initNotif(context, model.getItems().get(id).getType());
                }


            }

            if (id != -1) {
                Intent i = new Intent(context, OnAlarmReceiver.class);
                PendingIntent sender = PendingIntent.getBroadcast(context, id, i, PendingIntent.FLAG_ONE_SHOT);
                AlarmManager mgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
                mgr.cancel(sender);
            }
        }
    }

    private void initNotif(Context ctx, String notifType) {
        final SaveLocalData local = new SaveLocalData(ctx.getApplicationContext());

        boolean remindCheck = local.getFCMBooleanValue(PrefKeyName.REMINDER_ALARM.toString());
        if (remindCheck) {

            String st = "";
            if (notifType.equalsIgnoreCase("in")) {
                st = DingApplication.getInstance().getContext().getResources().getString(R.string.reminder_intype_message);
            } else {
                st = DingApplication.getInstance().getContext().getResources().getString(R.string.reminder_outtype_message);
            }

            sendNotification(ctx, "دینگ", st);
        }
    }

    private void sendNotification(Context ctx, String messageTitle, String messageBody) {
        Intent intent = new Intent(ctx, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(ctx, 0 /* Request code */, intent,
                PendingIntent.FLAG_ONE_SHOT);

        String channelId = "ding_reminder";
        Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationManager notificationManager =
                (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build();
            NotificationChannel existingChannel = notificationManager.getNotificationChannel(channelId);

            if (existingChannel != null) {
                notificationManager.deleteNotificationChannel(existingChannel.getId());
            }
            NotificationChannel notificationChannel = new NotificationChannel(channelId, "Ding Reminder", NotificationManager.IMPORTANCE_HIGH);

            // Configure the notification channel.
            notificationChannel.setDescription("Ding Reminder");
            notificationChannel.enableLights(true);
            notificationChannel.setLightColor(Color.RED);
            notificationChannel.setVibrationPattern(new long[]{0, 1000, 500, 1000});
            notificationChannel.enableVibration(true);
            notificationChannel.setSound(alarmSound, audioAttributes);

            assert notificationManager != null;
            notificationManager.createNotificationChannel(notificationChannel);
        }
        NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(ctx, channelId)
                        .setSmallIcon(R.drawable.ic_stat_ding_app_icon)
                        .setContentTitle(messageTitle)
                        .setContentText(messageBody)
                        .setAutoCancel(true)
                        .setSound(alarmSound)
                        .setContentIntent(pendingIntent)
                        .setPriority(PRIORITY_MAX)
                        .setVibrate(new long[]{0, 1000, 500, 1000})
                        .setLights(Color.RED, 1000, 1000)
                        .setColor(Color.rgb(0,191,165));

        /*Notification notification = notificationBuilder.build();
        notification.ledARGB = 0xFFff0000;
        notification .flags = Notification.FLAG_SHOW_LIGHTS;
        notification.ledOnMS = 100;
        notification.ledOffMS = 100;*/
        assert notificationManager != null;
        notificationManager.notify(0, notificationBuilder.build());
    }
}
