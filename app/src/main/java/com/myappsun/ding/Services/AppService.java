package com.myappsun.ding.Services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import android.util.Log;

import com.commonsware.cwac.wakeful.WakefulIntentService;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.SaveLocalData;

import static androidx.core.app.NotificationCompat.PRIORITY_MAX;

/**
 * Created by APPSUN101 on 7/19/2017.
 */

public class AppService extends WakefulIntentService {

    public static int notifpushid = 663322;
    public AppService() {
        super("AppService");
    }

    @Override
    protected void doWakefulWork(Intent intent) {
        String notifType = intent.getStringExtra("type");
        Log.d("REMINDERSERVICE","CALL SERVICE");
        final SaveLocalData local = new SaveLocalData(getApplicationContext());

        boolean remindCheck = local.getFCMBooleanValue(PrefKeyName.REMINDER_ALARM.toString());
        if (remindCheck){

            String st = "";
            if (notifType.equalsIgnoreCase("in")){
                st = DingApplication.getInstance().getContext().getResources().getString(R.string.reminder_intype_message);
            }else{
                st = DingApplication.getInstance().getContext().getResources().getString(R.string.reminder_outtype_message);
            }

            sendNotification("دینگ",st);
        }
    }
    private void sendNotification(String messageTitle, String messageBody) {
        Intent intent = new Intent(this, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0 /* Request code */, intent,
                PendingIntent.FLAG_ONE_SHOT);

        String channelId = "ding_reminder";
        Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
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
            notificationChannel.setSound(alarmSound,audioAttributes);

            assert notificationManager != null;
            notificationManager.createNotificationChannel(notificationChannel);
        }
        NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.drawable.ic_stat_ding_app_icon)
                        .setContentTitle(messageTitle)
                        .setContentText(messageBody)
                        .setAutoCancel(true)
                        .setSound(alarmSound)
                        .setContentIntent(pendingIntent)
                        .setPriority(PRIORITY_MAX)
                        .setVibrate(new long[]{0, 1000, 500, 1000})
                        .setLights(Color.RED, 1000, 1000);

        /*Notification notification = notificationBuilder.build();
        notification.ledARGB = 0xFFff0000;
        notification .flags = Notification.FLAG_SHOW_LIGHTS;
        notification.ledOnMS = 100;
        notification.ledOffMS = 100;*/
        assert notificationManager != null;
        notificationManager.notify(0 , notificationBuilder.build());
    }
}
