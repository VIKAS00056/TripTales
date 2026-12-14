package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class TravelerWeatherReport implements Serializable {

    @SerializedName("conditionSummary")
    private String conditionSummary;

    @SerializedName("excerpt")
    private String excerpt;

    @SerializedName("observedLocation")
    private String observedLocation;

    @SerializedName("supportingComment")
    private SupportingComment supportingComment;

    public TravelerWeatherReport() {}

    public TravelerWeatherReport(String conditionSummary, String excerpt, String observedLocation, SupportingComment supportingComment) {
        this.conditionSummary = conditionSummary;
        this.excerpt = excerpt;
        this.observedLocation = observedLocation;
        this.supportingComment = supportingComment;
    }

    public String getConditionSummary() {
        return conditionSummary != null ? conditionSummary : "Ground Weather Report";
    }

    public void setConditionSummary(String conditionSummary) {
        this.conditionSummary = conditionSummary;
    }

    public String getExcerpt() {
        return excerpt != null ? excerpt : "";
    }

    public void setExcerpt(String excerpt) {
        this.excerpt = excerpt;
    }

    public String getObservedLocation() {
        return observedLocation != null ? observedLocation : "Destination";
    }

    public void setObservedLocation(String observedLocation) {
        this.observedLocation = observedLocation;
    }

    public SupportingComment getSupportingComment() {
        return supportingComment;
    }

    public void setSupportingComment(SupportingComment supportingComment) {
        this.supportingComment = supportingComment;
    }
}
