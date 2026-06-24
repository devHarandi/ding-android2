package com.myappsun.ding.Utils;

import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-07.
 */

public class GsonHelper<T> {

    public GsonHelper() {
    }

    public String convertModelToString(T model){
        Gson gson = new Gson();
        String result = gson.toJson(model);
        return result;
    }

    public T ConvertStringToModel(String json,Class<T> type){
        Gson gson = new Gson();
        T result = (T) gson.fromJson(json,type);
        return result;
    }

    public JSONObject convertToJson(T model){
        Gson gson = new Gson();
        String json = gson.toJson(model,model.getClass());
        try {
            JSONObject obj = new JSONObject(json);
            return obj;
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<T> convertStringToList(String json, Class<T> type, String key){
        List<T> list= new ArrayList<>();
        try {
            JSONObject object = new JSONObject(json);
            JSONArray array =  object.getJSONArray(key);
            if (array != null && array.length() > 0){
                for(int i = 0; i < array.length(); i++){
                    T item = new GsonHelper<T>().ConvertStringToModel(array.getJSONObject(i).toString(),type);
                    list.add(item);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return list;
    }
}
