package com.triptales.backend.dto;

import java.util.ArrayList;
import java.util.List;

public class LiveForecastResponse {
    private boolean available;
    private String message;
    private String locationName;
    private Double tempC;
    private Double tempF;
    private String conditionText;
    private String conditionIcon;
    private Double highTempC;
    private Double lowTempC;
    private Integer humidity;
    private Double windKph;
    private Double feelsLikeC;
    private List<ForecastDayDto> forecastDays = new ArrayList<>();

    public LiveForecastResponse() {}

    public static LiveForecastResponse unavailable(String message) {
        LiveForecastResponse res = new LiveForecastResponse();
        res.setAvailable(false);
        res.setMessage(message);
        return res;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public Double getTempC() {
        return tempC;
    }

    public void setTempC(Double tempC) {
        this.tempC = tempC;
    }

    public Double getTempF() {
        return tempF;
    }

    public void setTempF(Double tempF) {
        this.tempF = tempF;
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

    public Double getHighTempC() {
        return highTempC;
    }

    public void setHighTempC(Double highTempC) {
        this.highTempC = highTempC;
    }

    public Double getLowTempC() {
        return lowTempC;
    }

    public void setLowTempC(Double lowTempC) {
        this.lowTempC = lowTempC;
    }

    public Integer getHumidity() {
        return humidity;
    }

    public void setHumidity(Integer humidity) {
        this.humidity = humidity;
    }

    public Double getWindKph() {
        return windKph;
    }

    public void setWindKph(Double windKph) {
        this.windKph = windKph;
    }

    public Double getFeelsLikeC() {
        return feelsLikeC;
    }

    public void setFeelsLikeC(Double feelsLikeC) {
        this.feelsLikeC = feelsLikeC;
    }

    public List<ForecastDayDto> getForecastDays() {
        return forecastDays;
    }

    public void setForecastDays(List<ForecastDayDto> forecastDays) {
        this.forecastDays = forecastDays != null ? forecastDays : new ArrayList<>();
    }
}
