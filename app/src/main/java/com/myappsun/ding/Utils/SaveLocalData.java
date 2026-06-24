package com.myappsun.ding.Utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Created by APPSUN101 on 2017-02-13.
 */

public class SaveLocalData {
    SharedPreferences pref;
    SharedPreferences.Editor editor;
    Context _context;
    int PRIVATE_MODE = 0;
    private static final String PREF_NAME = "LocalData";

    public SaveLocalData(Context context){
        this._context = context;
        pref = _context.getSharedPreferences(PREF_NAME, PRIVATE_MODE);
        editor = pref.edit();
    }

    public void setStringValue(String name,String value){
        editor.putString(name,value);
        editor.commit();
    }

    public void setBooleanValue(String name,boolean value){
        editor.putBoolean(name,value);
        editor.commit();
    }

    public void setIntegerValue(String name,int value){
        editor.putInt(name,value);
        editor.commit();
    }
    public String getStringValue(String name){
        return pref.getString(name,"");
    }

    public boolean getBooleanValue(String name){
        return pref.getBoolean(name,false);
    }

    public int getIntegerValue(String name){
        return pref.getInt(name,-1);
    }

    public boolean getFCMBooleanValue(String name){
        return pref.getBoolean(name,true);
    }

}
