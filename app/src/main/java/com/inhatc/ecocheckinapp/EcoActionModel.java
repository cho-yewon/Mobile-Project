package com.inhatc.ecocheckinapp;


public class EcoActionModel {
    public String email;
    public String place;
    public String memo;
    public double latitude;
    public double longitude;
    public String date;

    public EcoActionModel() {}

    public EcoActionModel(String email, String place, String memo, double latitude, double longitude, String date) {
        this.email = email;
        this.place = place;
        this.memo = memo;
        this.latitude = latitude;
        this.longitude = longitude;
        this.date = date;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPlace() {
        return place;
    }

    public void setPlace(String place) {
        this.place = place;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
