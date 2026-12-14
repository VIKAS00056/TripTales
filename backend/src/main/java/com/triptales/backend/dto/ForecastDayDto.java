package com.triptales.backend.dto;

public class ForecastDayDto {
    private String date;
    private String dayOfWeek;
    private Double avgTempC;
    private Double minTempC;
    private Double maxTempC;
    private String conditionText;
    private String conditionIcon;
    private Integer chanceOfRain;

    public ForecastDayDto() {}

    public ForecastDayDto(String date, String dayOfWeek, Double avgTempC, Double minTempC, Double maxTempC, String conditionText, String conditionIcon, Integer chanceOfRain) {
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
        return dayOfWeek;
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
        return conditionText;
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
        return chanceOfRain;
    }

    public void setChanceOfRain(Integer chanceOfRain) {
        this.chanceOfRain = chanceOfRain;
    }
}
