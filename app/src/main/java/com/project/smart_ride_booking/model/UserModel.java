package com.project.smart_ride_booking.model;

public class UserModel {
    private String phone;
    private String username;
    private long createdTimeStamp; // changed to 'long'

    public UserModel() {
        // Required for Firebase
    }

    public UserModel(String phone, String username, long createdTimeStamp) {
        this.phone = phone;
        this.username = username;
        this.createdTimeStamp = createdTimeStamp;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getCreatedTimeStamp() {
        return createdTimeStamp;
    }

    public void setCreatedTimeStamp(long createdTimeStamp) {
        this.createdTimeStamp = createdTimeStamp;
    }
}
