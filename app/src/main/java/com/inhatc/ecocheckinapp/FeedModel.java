package com.inhatc.ecocheckinapp;

public class FeedModel {
    private String email;     // 작성자 닉네임
    private String imageUrl;     // 이미지 URL
    private String content;      // 본문
    private long timestamp;      // 작성 시간
    private String title;
    private double latitude;
    private double longitude;

    public FeedModel() {}  // Firebase 직렬화용

    public FeedModel(String email, String imageUrl, String content, long timestamp, String title, double latitude, double longitude) {
        this.email = email;
        this.imageUrl = imageUrl;
        this.content = content;
        this.timestamp = timestamp;
        this.title = title;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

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
}
