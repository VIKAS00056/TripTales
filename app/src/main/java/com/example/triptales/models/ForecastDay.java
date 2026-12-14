package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class ForecastDay implements Serializable {

    @SerializedName("date")
    private String date;

    @SerializedName("dayOfWeek")
    private String dayOfWeek;

    @SerializedName("avgTempC")
    private Double avgTempC;

    @SerializedName("minTempC")
    private Double minTempC;

    @SerializedName("maxTempC")
    private Double maxTempC;

    @SerializedName("conditionText")
    private String conditionText;

    @SerializedName("conditionIcon")
    private String conditionIcon;

    @SerializedName("chanceOfRain")
    private Integer chanceOfRain;

    public ForecastDay() {}

    public ForecastDay(String date, String dayOfWeek, Double avgTempC, Double minTempC, Double maxTempC, String conditionText, String conditionIcon, Integer chanceOfRain) {
        this.date = date;
        this.dayOfWeek = dayOfWeek;
        this.avgTempC = avgTempC;
        this.minTempC = minTempC;
        this.maxTempC = maxTempC;
        this.conditionText = conditionText;
        this.conditionIcon = conditionIcon;
        this.chanceOfRain = chanceOfRain;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDayOfWeek() {
        return dayOfWeek != null ? dayOfWeek : "Day";
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public Double getAvgTempC() {
        return avgTempC;
    }

    public void setAvgTempC(Double avgTempC) {
        this.avgTempC = avgTempC;
    }

    public Double getMinTempC() {
        return minTempC;
    }

    public void setMinTempC(Double minTempC) {
        this.minTempC = minTempC;
    }

    public Double getMaxTempC() {
        return maxTempC;
    }

    public void setMaxTempC(Double maxTempC) {
        this.maxTempC = maxTempC;
    }

    public String getConditionText() {
        return conditionText != null ? conditionText : "Clear";
    }

    public void setConditionText(String conditionText) {
        this.conditionText = conditionText;
    }

    public String getConditionIcon() {
        return conditionIcon;
    }

    public void setConditionIcon(String conditionIcon) {
        this.conditionIcon = conditionIcon;
    }

    public Integer getChanceOfRain() {
        return chanceOfRain != null ? chanceOfRain : 0;
    }

    public void setChanceOfRain(Integer chanceOfRain) {
        this.chanceOfRain = chanceOfRain;
    }
}
