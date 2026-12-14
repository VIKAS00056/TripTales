package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class LiveForecastResponse implements Serializable {

    @SerializedName("available")
    private boolean available;

    @SerializedName("message")
    private String message;

    @SerializedName("locationName")
    private String locationName;

    @SerializedName("tempC")
    private Double tempC;

    @SerializedName("tempF")
    private Double tempF;

    @SerializedName("conditionText")
    private String conditionText;

    @SerializedName("conditionIcon")
    private String conditionIcon;

    @SerializedName("highTempC")
    private Double highTempC;

    @SerializedName("lowTempC")
    private Double lowTempC;

    @SerializedName("humidity")
    private Integer humidity;

    @SerializedName("windKph")
    private Double windKph;

    @SerializedName("feelsLikeC")
    private Double feelsLikeC;

    @SerializedName("forecastDays")
    private List<ForecastDay> forecastDays = new ArrayList<>();

    public LiveForecastResponse() {}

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

    public List<ForecastDay> getForecastDays() {
        return forecastDays != null ? forecastDays : new ArrayList<>();
    }

    public void setForecastDays(List<ForecastDay> forecastDays) {
        this.forecastDays = forecastDays;
    }
}
