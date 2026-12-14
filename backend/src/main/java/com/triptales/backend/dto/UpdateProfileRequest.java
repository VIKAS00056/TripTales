package com.triptales.backend.dto;

public class UpdateProfileRequest {
    private String fullName;
    private String bio;
    private String profileImageUrl;

    public UpdateProfileRequest() {}

    public UpdateProfileRequest(String fullName, String bio, String profileImageUrl) {
        this.fullName = fullName;
        this.bio = bio;
        this.profileImageUrl = profileImageUrl;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
}
