package com.myappsun.ding.View;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.myappsun.ding.Fragments.ShiftSubSettingFragment;
import com.myappsun.ding.Utils.SmartFragmentStatePagerAdapter;

/**
 * Created by APPSUN101 on 2017-02-23.
 */

public class WeekDayPagerAdapter extends SmartFragmentStatePagerAdapter {
    int mNumOfTabs;

    public WeekDayPagerAdapter(FragmentManager fm, int NumOfTabs) {
        super(fm);
        this.mNumOfTabs = NumOfTabs;
    }

    @Override
    public Fragment getItem(int position) {

        switch (position) {
            case 0:
                ShiftSubSettingFragment tab1 = ShiftSubSettingFragment.newInstance(6);
                return tab1;
            case 1:
                ShiftSubSettingFragment tab2 = ShiftSubSettingFragment.newInstance(5);
                return tab2;
            case 2:
                ShiftSubSettingFragment tab3 = ShiftSubSettingFragment.newInstance(4);
                return tab3;
            case 3:
                ShiftSubSettingFragment tab4 = ShiftSubSettingFragment.newInstance(3);
                return tab4;
            case 4:
                ShiftSubSettingFragment tab5 = ShiftSubSettingFragment.newInstance(2);
                return tab5;
            case 5:
                ShiftSubSettingFragment tab6 = ShiftSubSettingFragment.newInstance(1);
                return tab6;
            case 6:
                ShiftSubSettingFragment tab7 = ShiftSubSettingFragment.newInstance(0);
                return tab7;
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return mNumOfTabs;
    }
}
