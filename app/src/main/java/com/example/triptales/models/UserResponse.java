package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;

public class UserResponse {
    @SerializedName("id")
    private Long id;

    @SerializedName("fullName")
    private String fullName;

    @SerializedName("email")
    private String email;

    @SerializedName("bio")
    private String bio;

    @SerializedName("profileImageUrl")
    private String profileImageUrl;

    @SerializedName("tripsCount")
    private long tripsCount;

    @SerializedName("likesCount")
    private long likesCount;

    public UserResponse() {}

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getBio() {
        return bio;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public long getTripsCount() {
        return tripsCount;
    }

    public long getLikesCount() {
        return likesCount;
    }
}
