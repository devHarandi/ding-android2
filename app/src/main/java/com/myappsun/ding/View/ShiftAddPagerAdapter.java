package com.myappsun.ding.View;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.myappsun.ding.Fragments.HolidayInternalFragment;
import com.myappsun.ding.Fragments.HolidayOfficialFragment;
import com.myappsun.ding.Fragments.ManageAddShift;
import com.myappsun.ding.Utils.SmartFragmentStatePagerAdapter;

/**
 * Created by APPSUN101 on 2017-03-01.
 */

public class ShiftAddPagerAdapter extends SmartFragmentStatePagerAdapter {
    int mNumOfTabs;

    public ShiftAddPagerAdapter(FragmentManager fm, int NumOfTabs) {
        super(fm);
        this.mNumOfTabs = NumOfTabs;
    }

    @Override
    public Fragment getItem(int position) {

        switch (position) {
            case 0:
                HolidayInternalFragment tab1 = new HolidayInternalFragment();
                return tab1;
            case 1:
                HolidayOfficialFragment tab2 = new HolidayOfficialFragment();
                return tab2;
            case 2:
                ManageAddShift tab3 = new ManageAddShift();
                return tab3;
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return mNumOfTabs;
    }
}
