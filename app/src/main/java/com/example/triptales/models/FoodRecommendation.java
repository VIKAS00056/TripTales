package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class FoodRecommendation implements Serializable {

    @SerializedName("foodName")
    private String foodName;

    @SerializedName("explanation")
    private String explanation;

    @SerializedName("mentionCount")
    private int mentionCount;

    @SerializedName("supportingComments")
    private List<SupportingComment> supportingComments = new ArrayList<>();

    public FoodRecommendation() {}

    public FoodRecommendation(String foodName, String explanation, int mentionCount, List<SupportingComment> supportingComments) {
        this.foodName = foodName;
        this.explanation = explanation;
        this.mentionCount = mentionCount;
        this.supportingComments = supportingComments != null ? supportingComments : new ArrayList<>();
    }

    public String getFoodName() {
        return foodName != null ? foodName : "Local Specialty";
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getExplanation() {
        return explanation != null ? explanation : "Recommended by travelers in destination comments.";
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public int getMentionCount() {
        return mentionCount;
    }

    public void setMentionCount(int mentionCount) {
        this.mentionCount = mentionCount;
    }

    public List<SupportingComment> getSupportingComments() {
        return supportingComments != null ? supportingComments : new ArrayList<>();
    }

    public void setSupportingComments(List<SupportingComment> supportingComments) {
        this.supportingComments = supportingComments;
    }
}
