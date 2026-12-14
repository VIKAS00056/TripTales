package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TripInsightsResponse implements Serializable {

    @SerializedName("tripId")
    private Long tripId;

    @SerializedName("localFoods")
    private List<FoodRecommendation> localFoods = new ArrayList<>();

    @SerializedName("travelerWeatherReports")
    private List<TravelerWeatherReport> travelerWeatherReports = new ArrayList<>();

    public TripInsightsResponse() {}

    public TripInsightsResponse(Long tripId, List<FoodRecommendation> localFoods, List<TravelerWeatherReport> travelerWeatherReports) {
        this.tripId = tripId;
        this.localFoods = localFoods != null ? localFoods : new ArrayList<>();
        this.travelerWeatherReports = travelerWeatherReports != null ? travelerWeatherReports : new ArrayList<>();
    }

    public Long getTripId() {
        return tripId;
    }

    public void setTripId(Long tripId) {
        this.tripId = tripId;
    }

    public List<FoodRecommendation> getLocalFoods() {
        return localFoods != null ? localFoods : new ArrayList<>();
    }

    public void setLocalFoods(List<FoodRecommendation> localFoods) {
        this.localFoods = localFoods;
    }

    public List<TravelerWeatherReport> getTravelerWeatherReports() {
        return travelerWeatherReports != null ? travelerWeatherReports : new ArrayList<>();
    }

    public void setTravelerWeatherReports(List<TravelerWeatherReport> travelerWeatherReports) {
        this.travelerWeatherReports = travelerWeatherReports;
    }
}
