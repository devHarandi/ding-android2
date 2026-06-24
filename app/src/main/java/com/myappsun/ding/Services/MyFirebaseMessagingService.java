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

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.SaveLocalData;

import java.util.Map;

import static androidx.core.app.NotificationCompat.PRIORITY_MAX;

/**
 * Created by APPSUN101 on 2017-03-15.
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {


    private static final String TAG = "MyFirebaseMsgService";


    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.d(TAG, "RECIEVE MESSAGE ");

        SaveLocalData local = new SaveLocalData(DingApplication.getInstance().getContext());
        if (local.getBooleanValue(PrefKeyName.LOGIN_STATE.toString())){
            return;
        }
        try {
            Log.d(TAG, "From: " + remoteMessage.getFrom());
            String title;
            String body;
            if (remoteMessage.getNotification() == null) {
                Map<String, String> fbnf = remoteMessage.getData();
                title = fbnf.get("title");
                body = fbnf.get("message");
            } else {
                title = remoteMessage.getNotification().getTitle();
                body = remoteMessage.getNotification().getBody();
            }
            sendNotification(title, body);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void onCreate() {
        Log.d(TAG, "CREATE SERVICE ");
        //AndroidInjection.inject(MyFirebaseMessagingService.this);
        super.onCreate();
    }

    @Override
    public void onNewToken(String refreshedToken) {
        Log.d("FIREBASE", "Refreshed token: " + refreshedToken);


        SaveLocalData entry = new SaveLocalData(getApplicationContext());
        if (entry.getBooleanValue(PrefKeyName.LOGIN_STATE.toString())){
            sendRegistrationToServer(refreshedToken);
        }
        entry.setStringValue(PrefKeyName.FCM_TOKEN_VALUE.toString(),refreshedToken);

    }

    private void sendRegistrationToServer(String refreshedToken) {
        final SaveLocalData local = new SaveLocalData(getApplicationContext());
        boolean isEnabled = true;
        if (DingApplication.getInstance().isManager())
            isEnabled = AppHelper.hasPushNotification();
        else
            local.setBooleanValue(PrefKeyName.FCM_IS_ENABLED.toString(),true);

        RegisterControler.sendPushToken( isEnabled, refreshedToken, new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try{
                    if (!error){
                        local.setBooleanValue(PrefKeyName.FCM_IS_REGISTERED.toString(), true);
                        Log.d("FIREBASE-REGISTER","CONFIRM");
                    }else{
                        if (message.contains("toserror")){
                            Intent mainIntent = new Intent(getApplicationContext(), SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror","true");
                            startActivity(mainIntent);
                        }else{
                            local.setBooleanValue(PrefKeyName.FCM_IS_REGISTERED.toString(), false);
                            Log.d("FIREBASE-REGISTER",message);
                        }

                    }
                }catch (Exception ex){
                    ex.printStackTrace();
                }

            }
        });
    }


    private void sendNotification(String messageTitle, String messageBody) {
        Intent intent = new Intent(this, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0 /* Request code */, intent,
                PendingIntent.FLAG_ONE_SHOT);

        String channelId = "ding_fcm";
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
            NotificationChannel notificationChannel = new NotificationChannel(channelId, "Ding Notifications", NotificationManager.IMPORTANCE_HIGH);

            // Configure the notification channel.
            notificationChannel.setDescription("Ding PushoNotification");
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

