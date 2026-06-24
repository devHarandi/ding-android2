package com.myappsun.ding.Model;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by APPSUN101 on 2017-02-14.
 */

public class BasicInfoModel {
    List<StateModel> states;
    List<CityModel> cities;
    List<CategoryModel> categories;
    List<BusinessesModel> businesses;
    List<TypeModel> types;

    public BasicInfoModel() {
    }

    public BasicInfoModel(List<StateModel> states, List<CityModel> cities, List<CategoryModel> categories, List<BusinessesModel> businesses, List<TypeModel> types) {
        this.states = states;
        this.cities = cities;
        this.categories = categories;
        this.businesses = businesses;
        this.types = types;
    }

    public List<StateModel> getStates() {
        return states;
    }

    public void setStates(List<StateModel> states) {
        this.states = states;
    }

    public List<CityModel> getCities() {
        return cities;
    }

    public void setCities(List<CityModel> cities) {
        this.cities = cities;
    }

    public List<CategoryModel> getCategories() {
        return categories;
    }

    public void setCategories(List<CategoryModel> categories) {
        this.categories = categories;
    }

    public List<BusinessesModel> getBusinesses() {
        return businesses;
    }

    public void setBusinesses(List<BusinessesModel> businesses) {
        this.businesses = businesses;
    }

    public List<TypeModel> getTypes() {
        return types;
    }

    public void setTypes(List<TypeModel> types) {
        this.types = types;
    }

    public List<CityModel> getAllCityByState(int stateid){
        List<CityModel> findCities = new ArrayList<>();
        for(CityModel city: cities){
            if (city.getState_id() == stateid){
                findCities.add(city);
            }
        }
        return findCities;
    }

    public List<BusinessesModel> getAllBussinesByCat(int catid){
        List<BusinessesModel> findBusinesses = new ArrayList<>();
        for(BusinessesModel businesses: this.businesses){
            if (businesses.getCategory_id() == catid){
                findBusinesses.add(businesses);
            }
        }
        return findBusinesses;
    }
}
