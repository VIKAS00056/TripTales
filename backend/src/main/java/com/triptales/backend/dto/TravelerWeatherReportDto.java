package com.triptales.backend.dto;

public class TravelerWeatherReportDto {
    private String conditionSummary;
    private String excerpt;
    private String observedLocation;
    private SupportingCommentDto supportingComment;

    public TravelerWeatherReportDto() {}

    public TravelerWeatherReportDto(String conditionSummary, String excerpt, String observedLocation, SupportingCommentDto supportingComment) {
        this.conditionSummary = conditionSummary;
        this.excerpt = excerpt;
        this.observedLocation = observedLocation;
        this.supportingComment = supportingComment;
    }

    public String getConditionSummary() {
        return conditionSummary;
    }

    public void setConditionSummary(String conditionSummary) {
        this.conditionSummary = conditionSummary;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public void setExcerpt(String excerpt) {
        this.excerpt = excerpt;
    }

    public String getObservedLocation() {
        return observedLocation;
    }

    public void setObservedLocation(String observedLocation) {
        this.observedLocation = observedLocation;
    }

    public SupportingCommentDto getSupportingComment() {
        return supportingComment;
    }

    public void setSupportingComment(SupportingCommentDto supportingComment) {
        this.supportingComment = supportingComment;
    }
}
