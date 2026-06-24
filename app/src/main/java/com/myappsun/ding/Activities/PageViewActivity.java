package com.myappsun.ding.Activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Library.viewpagerindicator.CirclePageIndicator;
import com.myappsun.ding.MainActivity;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.SmartFragmentStatePagerAdapter;
import com.nightonke.wowoviewpager.Animation.ViewAnimation;
import com.nightonke.wowoviewpager.Animation.WoWoAlphaAnimation;
import com.nightonke.wowoviewpager.Animation.WoWoRotationAnimation;
import com.nightonke.wowoviewpager.Animation.WoWoScaleAnimation;
import com.nightonke.wowoviewpager.Animation.WoWoTranslationAnimation;
import com.nightonke.wowoviewpager.Enum.Ease;
import com.nightonke.wowoviewpager.WoWoUtil;
import com.nightonke.wowoviewpager.WoWoViewPager;
import com.nightonke.wowoviewpager.WoWoViewPagerAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-04.
 */

public class PageViewActivity extends AppCompatActivity {

    private WoWoViewPager wowo;
    private WoWoViewPagerAdapter adapter;

    private int screenW = 1;
    private int screenH = 1;
    private int circleR = 1;

    private boolean selectedZero = false;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));
        //getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        setContentView(R.layout.pager_activity);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        Log.d("ContextStatus","PageViewActivity");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        final CirclePageIndicator indicator = (CirclePageIndicator) findViewById(R.id.indicator);
        indicator.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                return;
            }
        });
        /*SaveLocalData localData = new SaveLocalData(this);
        String infoModel = localData.getStringValue(PrefKeyName.USER_INFO.toString());
        AuthInfoModel model = (new GsonHelper<AuthInfoModel>().ConvertStringToModel(infoModel,AuthInfoModel.class));
        if (model.isCan_add_node() && model.getNodes().size() == 0){
            pager.setCurrentItem(5);
        }*/
        final TextView titleOneImage = (TextView) findViewById(R.id.title_ten);
        final TextView titleTwoImage = (TextView) findViewById(R.id.title_nine);
        final ImageView dingImage = (ImageView) findViewById(R.id.image_view2);
        titleOneImage.setVisibility(View.INVISIBLE);
        titleTwoImage.setVisibility(View.INVISIBLE);
        dingImage.setVisibility(View.INVISIBLE);
        wowo = (WoWoViewPager) findViewById(R.id.viewpager);

        final ViewPager viewPager = new ViewPager(this);
        List<Fragment> fragments = new ArrayList<Fragment>();
        SmartFragmentStatePagerAdapter pageAdapter = new SmartFragmentStatePagerAdapter(getSupportFragmentManager()) {
            @Override
            public Fragment getItem(int position) {
                return null;
            }

            @Override
            public int getCount() {
                return 3;
            }
        };
        viewPager.setAdapter(pageAdapter);
        indicator.setViewPager(viewPager);
        indicator.setCurrentItem(2);
        adapter = new WoWoViewPagerAdapter(getSupportFragmentManager());
        adapter.setFragmentsNumber(3);
        adapter.setColorRes(android.R.color.transparent);
        wowo.setAdapter(adapter);
        wowo.setCurrentItem(2);
        wowo.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                if (selectedZero && position == 1){
                    Toast.makeText(PageViewActivity.this, String.valueOf(position), Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onPageSelected(int position) {
                indicator.setCurrentItem(position);
                if (position == 0){
                    selectedZero = true;
                }else{
                    selectedZero = false;
                }
                if (position == 1){
                    titleOneImage.setVisibility(View.VISIBLE);
                    titleTwoImage.setVisibility(View.VISIBLE);
                    dingImage.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        AppCompatButton nextButton = (AppCompatButton)findViewById(R.id.continue_btn);
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent mainIntent = new Intent(PageViewActivity.this, MainActivity.class);
                mainIntent.putExtra("isWelcome","true");
                mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(mainIntent);
            }
        });
        final ViewGroup viewGroup = (ViewGroup) this.findViewById(android.R.id.content);
        AppHelper.changeFont(viewGroup);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        screenW = WoWoUtil.getScreenWidth(this);
        screenH = WoWoUtil.getScreenHeight(this);
        circleR = (int) Math.sqrt(screenW * screenW + screenH * screenH) + 10;


        setFirstPageAnimation();
        setSecondPageAnimation();
        setThirdPageAnimation();
    }


    /*private void setFivethPageAnimation() {
        TextView titleOneImage = (TextView) findViewById(R.id.title_one);
        ViewAnimation animationTitleOne = new ViewAnimation(titleOneImage);
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(3)
                .from(0)
                .to(1f)
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoTranslationAnimation.builder()
                .page(3)
                .fromX(screenW)
                .toX(titleOneImage.getTextScaleX())
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoTranslationAnimation.builder()
                .page(4)
                .fromX(titleOneImage.getTranslationX())
                .toX(-screenW)
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.InBack)
                .build());
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(4)
                .from(1f)
                .to(0f)
                .ease(Ease.Linear)
                .build());

        wowo.addAnimation(animationTitleOne);
        TextView titleTwoImage = (TextView) findViewById(R.id.title_two);
        ViewAnimation animationTitleTwo = new ViewAnimation(titleTwoImage);
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(3)
                .from(titleTwoImage.getAlpha())
                .to(1f)
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoTranslationAnimation.builder()
                .page(3)
                .fromX(screenW)
                .toX(titleTwoImage.getTextScaleX())
                .keepY(titleTwoImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoTranslationAnimation.builder()
                .page(4)
                .fromX(titleTwoImage.getTranslationX())
                .toX(-screenW)
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.InBack)
                .build());
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(4)
                .from(1f)
                .to(0f)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationTitleTwo);


        ImageView dingImage = (ImageView) findViewById(R.id.image_view);
        ViewAnimation animationPhone = new ViewAnimation(dingImage);
        animationPhone.add(WoWoAlphaAnimation.builder()
                .page(3)
                .from(0)
                .to(1)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoScaleAnimation.builder()
                .page(3)
                .fromXY(0.5f)
                .toXY(1)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoTranslationAnimation.builder()
                .page(3)
                .fromX(screenW)
                .toX(dingImage.getTranslationX())
                .keepY(dingImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoRotationAnimation.builder()
                .page(3)
                .fromZ(180)
                .toZ(0)
                .keepXY(0)
                .ease(Ease.Linear)
                .build());



        animationPhone.add(WoWoTranslationAnimation.builder()
                .page(4)
                .fromX(dingImage.getTranslationX())
                .toX(-screenW)
                .ease(Ease.Linear)
                .keepY(dingImage.getTranslationY())
                .build());

        animationPhone.add(WoWoAlphaAnimation.builder()
                .page(4)
                .from(1)
                .to(0)title_nine
                .ease(Ease.Linear)
                .build());

        animationPhone.add(WoWoRotationAnimation.builder()
                .page(4)
                .start(0)
                .end(1)
                .keepX(0)
                .keepY(0)
                .fromZ(0)
                .toZ(180)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoScaleAnimation.builder()
                .page(4)
                .fromXY(1)
                .toXY(0.5)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationPhone);
        wowo.setUseSameEaseBack(true);
        wowo.ready();
    }
    private void setFourthPageAnimation() {
        TextView titleOneImage = (TextView) findViewById(R.id.title_three);
        ViewAnimation animationTitleOne = new ViewAnimation(titleOneImage);
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(2)
                .from(0)
                .to(1f)
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoTranslationAnimation.builder()
                .page(2)
                .fromX(screenW)
                .toX(titleOneImage.getTextScaleX())
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoTranslationAnimation.builder()
                .page(3)
                .fromX(titleOneImage.getTranslationX())
                .toX(-screenW)
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.InBack)
                .build());
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(3)
                .from(1f)
                .to(0f)
                .ease(Ease.Linear)
                .build());

        wowo.addAnimation(animationTitleOne);
        TextView titleTwoImage = (TextView) findViewById(R.id.title_four);
        ViewAnimation animationTitleTwo = new ViewAnimation(titleTwoImage);
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(2)
                .from(titleTwoImage.getAlpha())
                .to(1f)
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoTranslationAnimation.builder()
                .page(2)
                .fromX(screenW)
                .toX(titleTwoImage.getTextScaleX())
                .keepY(titleTwoImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoTranslationAnimation.builder()
                .page(3)
                .fromX(titleTwoImage.getTranslationX())
                .toX(-screenW)
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.InBack)
                .build());
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(3)
                .from(1f)
                .to(0f)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationTitleTwo);


        ImageView dingImage = (ImageView) findViewById(R.id.image_view1);
        ViewAnimation animationPhone = new ViewAnimation(dingImage);
        animationPhone.add(WoWoAlphaAnimation.builder()
                .page(2)
                .from(0)
                .to(1)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoScaleAnimation.builder()
                .page(2)
                .fromXY(0.5f)
                .toXY(1)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoTranslationAnimation.builder()
                .page(2)
                .fromX(screenW)
                .toX(dingImage.getTranslationX())
                .keepY(dingImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoRotationAnimation.builder()
                .page(2)
                .fromZ(180)
                .toZ(0)
                .keepXY(0)
                .ease(Ease.Linear)
                .build());



        animationPhone.add(WoWoTranslationAnimation.builder()
                .page(3)
                .fromX(dingImage.getTranslationX())
                .toX(-screenW)
                .ease(Ease.Linear)
                .keepY(dingImage.getTranslationY())
                .build());

        animationPhone.add(WoWoAlphaAnimation.builder()
                .page(3)
                .from(1)
                .to(0)
                .ease(Ease.Linear)
                .build());

        animationPhone.add(WoWoRotationAnimation.builder()
                .page(3)
                .start(0)
                .end(1)
                .keepX(0)
                .keepY(0)
                .fromZ(0)
                .toZ(180)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoScaleAnimation.builder()
                .page(3)
                .fromXY(1)
                .toXY(0.5)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationPhone);
        wowo.setUseSameEaseBack(true);
        wowo.ready();
    }*/

    private void setThirdPageAnimation() {
        TextView titleOneImage = (TextView) findViewById(R.id.title_one);
        ViewAnimation animationTitleOne = new ViewAnimation(titleOneImage);
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(1)
                .from(0)
                .to(1f)
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoTranslationAnimation.builder()
                .page(1)
                .fromX(screenW)
                .toX(titleOneImage.getTextScaleX())
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoTranslationAnimation.builder()
                .page(2)
                .fromX(titleOneImage.getTranslationX())
                .toX(-screenW)
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.InBack)
                .build());
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(2)
                .from(1f)
                .to(0f)
                .ease(Ease.Linear)
                .build());

        wowo.addAnimation(animationTitleOne);

        TextView titleTwoImage = (TextView) findViewById(R.id.title_two);
        ViewAnimation animationTitleTwo = new ViewAnimation(titleTwoImage);
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(1)
                .from(titleTwoImage.getAlpha())
                .to(1f)
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoTranslationAnimation.builder()
                .page(1)
                .fromX(screenW)
                .toX(titleTwoImage.getTextScaleX())
                .keepY(titleTwoImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoTranslationAnimation.builder()
                .page(2)
                .fromX(titleTwoImage.getTranslationX())
                .toX(-screenW)
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.InBack)
                .build());
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(2)
                .from(1f)
                .to(0f)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationTitleTwo);


        ImageView dingImage = (ImageView) findViewById(R.id.image_view);
        ViewAnimation animationPhone = new ViewAnimation(dingImage);
        animationPhone.add(WoWoAlphaAnimation.builder()
                .page(1)
                .from(0)
                .to(1)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoScaleAnimation.builder()
                .page(1)
                .fromXY(0.5f)
                .toXY(1)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoTranslationAnimation.builder()
                .page(1)
                .fromX(screenW)
                .toX(dingImage.getTranslationX())
                .keepY(dingImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoRotationAnimation.builder()
                .page(1)
                .fromZ(180)
                .toZ(0)
                .keepXY(0)
                .ease(Ease.Linear)
                .build());



        animationPhone.add(WoWoTranslationAnimation.builder()
                .page(2)
                .fromX(dingImage.getTranslationX())
                .toX(-screenW)
                .ease(Ease.Linear)
                .keepY(dingImage.getTranslationY())
                .build());

        animationPhone.add(WoWoAlphaAnimation.builder()
                .page(2)
                .from(1)
                .to(0)
                .ease(Ease.Linear)
                .build());

        animationPhone.add(WoWoRotationAnimation.builder()
                .page(2)
                .start(0)
                .end(1)
                .keepX(0)
                .keepY(0)
                .fromZ(0)
                .toZ(180)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoScaleAnimation.builder()
                .page(2)
                .fromXY(1)
                .toXY(0.5)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationPhone);
        wowo.setUseSameEaseBack(true);
        wowo.ready();
    }

    private void setSecondPageAnimation() {
        TextView titleOneImage = (TextView) findViewById(R.id.title_three);
        ViewAnimation animationTitleOne = new ViewAnimation(titleOneImage);
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(0)
                .from(0)
                .to(1f)
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoTranslationAnimation.builder()
                .page(0)
                .fromX(screenW)
                .toX(titleOneImage.getTextScaleX())
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoTranslationAnimation.builder()
                .page(1)
                .fromX(findViewById(R.id.title_three).getTranslationX())
                .toX(-screenW)
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.InBack)
                .build());
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(1)
                .from(1f)
                .to(0f)
                .ease(Ease.Linear)
                .build());

        wowo.addAnimation(animationTitleOne);
        TextView titleTwoImage = (TextView) findViewById(R.id.title_four);
        ViewAnimation animationTitleTwo = new ViewAnimation(titleTwoImage);
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(0)
                .from(titleTwoImage.getAlpha())
                .to(1f)
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoTranslationAnimation.builder()
                .page(0)
                .fromX(screenW)
                .toX(titleTwoImage.getTextScaleX())
                .keepY(titleTwoImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoTranslationAnimation.builder()
                .page(1)
                .fromX(titleTwoImage.getTranslationX())
                .toX(-screenW)
                .keepY(titleOneImage.getTranslationY())
                .ease(Ease.InBack)
                .build());
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(1)
                .from(1f)
                .to(0f)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationTitleTwo);


        ImageView dingImage = (ImageView) findViewById(R.id.image_view1);
        ViewAnimation animationPhone = new ViewAnimation(dingImage);
        animationPhone.add(WoWoAlphaAnimation.builder()
                .page(0)
                .from(0)
                .to(1)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoScaleAnimation.builder()
                .page(0)
                .fromXY(0.5f)
                .toXY(1)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoTranslationAnimation.builder()
                .page(0)
                .fromX(screenW)
                .toX(dingImage.getTranslationX())
                .keepY(dingImage.getTranslationY())
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoRotationAnimation.builder()
                .page(0)
                .fromZ(180)
                .toZ(0)
                .keepXY(0)
                .ease(Ease.Linear)
                .build());



        animationPhone.add(WoWoTranslationAnimation.builder()
                .page(1)
                .fromX(dingImage.getTranslationX())
                .toX(-screenW)
                .ease(Ease.Linear)
                .keepY(dingImage.getTranslationY())
                .build());

        animationPhone.add(WoWoAlphaAnimation.builder()
                .page(1)
                .from(1)
                .to(0)
                .ease(Ease.Linear)
                .build());

        animationPhone.add(WoWoRotationAnimation.builder()
                .page(1)
                .start(0)
                .end(1)
                .keepX(0)
                .keepY(0)
                .fromZ(0)
                .toZ(180)
                .ease(Ease.Linear)
                .build());
        animationPhone.add(WoWoScaleAnimation.builder()
                .page(1)
                .fromXY(1)
                .toXY(0.5)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationPhone);
        wowo.setUseSameEaseBack(true);
        wowo.ready();
    }

    private void setFirstPageAnimation() {

        ImageView handOneImage = (ImageView) findViewById(R.id.image_view2);
        ViewAnimation animationSlideOneImage = new ViewAnimation(handOneImage);
        animationSlideOneImage.add(WoWoTranslationAnimation.builder()
                .page(0)
                .fromX(handOneImage.getTranslationX())
                .toX(-screenW)
                .ease(Ease.Linear)
                .keepY(handOneImage.getTranslationY())
                .build());

        animationSlideOneImage.add(WoWoAlphaAnimation.builder()
                .page(0)
                .from(1)
                .to(0)
                .ease(Ease.Linear)
                .build());

        animationSlideOneImage.add(WoWoRotationAnimation.builder()
                .page(0)
                .start(0)
                .end(1)
                .keepX(0)
                .keepY(0)
                .fromZ(0)
                .toZ(180)
                .ease(Ease.Linear)
                .build());
        animationSlideOneImage.add(WoWoScaleAnimation.builder()
                .page(0)
                .fromXY(1)
                .toXY(0.5)
                .ease(Ease.Linear)
                .build());
        animationSlideOneImage.add(WoWoAlphaAnimation.builder()
                .page(1)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationSlideOneImage.add(WoWoAlphaAnimation.builder()
                .page(2)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationSlideOneImage.add(WoWoAlphaAnimation.builder()
                .page(3)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationSlideOneImage.add(WoWoAlphaAnimation.builder()
                .page(4)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationSlideOneImage.add(WoWoAlphaAnimation.builder()
                .page(5)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationSlideOneImage);


        TextView titleOneImage = (TextView) findViewById(R.id.title_nine);
        ViewAnimation animationTitleOne = new ViewAnimation(titleOneImage);
        animationTitleOne.add(WoWoTranslationAnimation.builder()
                .page(0)
                .fromX(titleOneImage.getTranslationX())
                .toX(-screenW)
                .ease(Ease.InBack)
                .keepY(titleOneImage.getTranslationY())
                .build());

        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(0)
                .from(1)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(1)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(2)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationTitleOne);
        /*animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(3)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(4)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationTitleOne.add(WoWoAlphaAnimation.builder()
                .page(5)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        wowo.addAnimation(animationTitleOne);*/


        TextView titleTwoImage = (TextView) findViewById(R.id.title_ten);
        ViewAnimation animationTitleTwo = new ViewAnimation(titleTwoImage);
        animationTitleTwo.add(WoWoTranslationAnimation.builder()
                .page(0)
                .fromX(titleTwoImage.getTranslationX())
                .toX(-screenW)
                .ease(Ease.InBack)
                .keepY(titleTwoImage.getTranslationY())
                .build());

        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(0)
                .from(1)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(1)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(2)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        /*animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(3)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(4)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());
        animationTitleTwo.add(WoWoAlphaAnimation.builder()
                .page(5)
                .from(0)
                .to(0)
                .ease(Ease.Linear)
                .build());*/
        wowo.addAnimation(animationTitleTwo);
        wowo.setUseSameEaseBack(true);
        wowo.ready();
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    protected void onPause() {
        finish();
        super.onPause();
    }
}
