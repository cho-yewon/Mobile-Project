package com.inhatc.ecocheckinapp;

public class EcoPlace {
    private String name;
    private String category;
    private String description;
    private double latitude;
    private double longitude;

    public EcoPlace() {
        // Default constructor required for calls to DataSnapshot.getValue(EcoPlace.class)
    }

    public EcoPlace(String name, String category, String description, double latitude, double longitude) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}

