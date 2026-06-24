package com.myappsun.ding.Activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.RegisterControler;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Fragments.BuyDingFragment;
import com.myappsun.ding.Model.AuthModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class BuyDingActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));
        //getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        setContentView(R.layout.buy_ding_activity);

        Toolbar toolbar = (Toolbar)findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        //getSupportActionBar().hide();
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                BuyDingFragment.newInstance(),"BUY_DING_FRAGMENT").commit();
        AppHelper.changeFont(toolbar);
        TextView titleView = (TextView)toolbar.findViewById(R.id.toolbar_title);
        titleView.setText(getResources().getString(R.string.want_ding_btn));

        /*ImageView backBtn = (ImageView)findViewById(R.id.back_btn);
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });*/
    }

    private void getNewToken() {

        RegisterControler.getNewToken( new GetRegisterControlerListener() {
            @Override
            public void onRegisterResultListener(boolean error, String message) {
                try{
                    SaveLocalData localData = new SaveLocalData(BuyDingActivity.this);
                    if (!error) {
                        AuthModel model = (new GsonHelper<AuthModel>()).ConvertStringToModel(message, AuthModel.class);
                        localData.setStringValue(PrefKeyName.TOKEN_STRING.toString(), model.getToken());
                        localData.setStringValue(PrefKeyName.UPDATE_KEY.toString(), model.getUpdate_key());
                        localData.setStringValue(PrefKeyName.EXPIRE_DATE.toString(), model.getExpiry());
                        localData.setBooleanValue(PrefKeyName.LOGIN_STATE.toString(), true);

                    } else {
                        if (message.contains("toserror")){
                            Intent mainIntent = new Intent(BuyDingActivity.this, SplashActivity.class);
                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                            mainIntent.putExtra("toserror","true");
                            startActivity(mainIntent);
                        }else{
                            Toast.makeText(BuyDingActivity.this, message, Toast.LENGTH_SHORT).show();
                        }

                    }
                }catch (Exception ex){
                    ex.printStackTrace();
                }
            }
        });
    }
}
