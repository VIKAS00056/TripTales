package com.triptales.backend.dto;

import java.util.ArrayList;
import java.util.List;

public class FoodRecommendationDto {
    private String foodName;
    private String explanation;
    private int mentionCount;
    private List<SupportingCommentDto> supportingComments = new ArrayList<>();

    public FoodRecommendationDto() {}

    public FoodRecommendationDto(String foodName, String explanation, int mentionCount, List<SupportingCommentDto> supportingComments) {
        this.foodName = foodName;
        this.explanation = explanation;
        this.mentionCount = mentionCount;
        this.supportingComments = supportingComments != null ? supportingComments : new ArrayList<>();
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getExplanation() {
        return explanation;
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

    public List<SupportingCommentDto> getSupportingComments() {
        return supportingComments;
    }

    public void setSupportingComments(List<SupportingCommentDto> supportingComments) {
        this.supportingComments = supportingComments;
    }
}
