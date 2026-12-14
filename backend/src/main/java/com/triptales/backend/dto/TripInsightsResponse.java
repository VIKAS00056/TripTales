package com.triptales.backend.dto;

import java.util.ArrayList;
import java.util.List;

public class TripInsightsResponse {
    private Long tripId;
    private List<FoodRecommendationDto> localFoods = new ArrayList<>();
    private List<TravelerWeatherReportDto> travelerWeatherReports = new ArrayList<>();

    public TripInsightsResponse() {}

    public TripInsightsResponse(Long tripId, List<FoodRecommendationDto> localFoods, List<TravelerWeatherReportDto> travelerWeatherReports) {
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

    public List<FoodRecommendationDto> getLocalFoods() {
        return localFoods;
    }

    public void setLocalFoods(List<FoodRecommendationDto> localFoods) {
        this.localFoods = localFoods;
    }

    public List<TravelerWeatherReportDto> getTravelerWeatherReports() {
        return travelerWeatherReports;
    }

    public void setTravelerWeatherReports(List<TravelerWeatherReportDto> travelerWeatherReports) {
        this.travelerWeatherReports = travelerWeatherReports;
    }
}
