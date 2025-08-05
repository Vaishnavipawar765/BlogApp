package com.example.blogapp;



public class UserModel {
    private String name;
    private String email;
    private String userType;
    private String joinDate; // New field
    private String profileImageUrl;

    // Required empty constructor for Firebase
    public UserModel() {
    }

    public UserModel(String name, String email, String userType, String joinDate,String profileImageUrl) {
        this.name = name;
        this.email = email;
        this.userType = userType;
        this.joinDate = joinDate;
        this.profileImageUrl = profileImageUrl;
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(String joinDate) {
        this.joinDate = joinDate;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
}
