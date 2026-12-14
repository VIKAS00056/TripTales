package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TripResponse implements Serializable {

    @SerializedName("id")
    private Long id;

    @SerializedName("userId")
    private Long userId;

    @SerializedName("authorName")
    private String authorName;

    @SerializedName("authorAvatar")
    private String authorAvatar;

    @SerializedName("title")
    private String title;

    @SerializedName("startingLocation")
    private String startingLocation;

    @SerializedName("destination")
    private String destination;

    @SerializedName("startDate")
    private String startDate;

    @SerializedName("endDate")
    private String endDate;

    @SerializedName("duration")
    private Integer duration;

    @SerializedName("travellerCount")
    private Integer travellerCount;

    @SerializedName("category")
    private String category;

    @SerializedName("transportType")
    private String transportType;

    @SerializedName("description")
    private String description;

    @SerializedName("totalCost")
    private Double totalCost;

    @SerializedName("costPerPerson")
    private Double costPerPerson;

    @SerializedName("transportCost")
    private Double transportCost;

    @SerializedName("accommodationCost")
    private Double accommodationCost;

    @SerializedName("foodCost")
    private Double foodCost;

    @SerializedName("activitiesCost")
    private Double activitiesCost;

    @SerializedName("status")
    private String status;

    @SerializedName("bestMoments")
    private String bestMoments;

    @SerializedName("problemsFaced")
    private String problemsFaced;

    @SerializedName("thingsToAvoid")
    private String thingsToAvoid;

    @SerializedName("travelTips")
    private String travelTips;

    @SerializedName("bestTimeToVisit")
    private String bestTimeToVisit;

    @SerializedName("coverImageUrl")
    private String coverImageUrl;

    @SerializedName("likesCount")
    private Integer likesCount = 0;

    @SerializedName("isLiked")
    private Boolean isLiked = false;

    @SerializedName("isSaved")
    private Boolean isSaved = false;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("intermediateStops")
    private List<String> intermediateStops;

    @SerializedName("routeDetails")
    private List<RouteStop> routeDetails;

    public List<RouteStop> getRouteDetails() {
        if (routeDetails != null && !routeDetails.isEmpty()) {
            return routeDetails;
        }
        if (intermediateStops != null && !intermediateStops.isEmpty()) {
            List<RouteStop> synthesized = new ArrayList<>();
            for (int i = 0; i < intermediateStops.size(); i++) {
                synthesized.add(new RouteStop(i + 1, intermediateStops.get(i), "", "Scenic waypoint along this route."));
            }
            return synthesized;
        }
        return Collections.emptyList();
    }

    public void setRouteDetails(List<RouteStop> routeDetails) {
        this.routeDetails = routeDetails;
    }

    public TripResponse() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getAuthorName() {
        return authorName != null ? authorName : "Fellow Traveller";
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorAvatar() {
        return authorAvatar;
    }

    public void setAuthorAvatar(String authorAvatar) {
        this.authorAvatar = authorAvatar;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStartingLocation() {
        return startingLocation;
    }

    public void setStartingLocation(String startingLocation) {
        this.startingLocation = startingLocation;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public Integer getDuration() {
        return duration != null ? duration : 1;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getTravellerCount() {
        return travellerCount != null ? travellerCount : 1;
    }

    public void setTravellerCount(Integer travellerCount) {
        this.travellerCount = travellerCount;
    }

    public String getCategory() {
        return category != null ? category : "Adventure";
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTransportType() {
        return transportType != null ? transportType : "Car";
    }

    public void setTransportType(String transportType) {
        this.transportType = transportType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getTotalCost() {
        return totalCost != null ? totalCost : 0.0;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public Double getCostPerPerson() {
        return costPerPerson != null ? costPerPerson : 0.0;
    }

    public void setCostPerPerson(Double costPerPerson) {
        this.costPerPerson = costPerPerson;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBestMoments() {
        return bestMoments;
    }

    public void setBestMoments(String bestMoments) {
        this.bestMoments = bestMoments;
    }

    public String getProblemsFaced() {
        return problemsFaced;
    }

    public void setProblemsFaced(String problemsFaced) {
        this.problemsFaced = problemsFaced;
    }

    public String getThingsToAvoid() {
        return thingsToAvoid;
    }

    public void setThingsToAvoid(String thingsToAvoid) {
        this.thingsToAvoid = thingsToAvoid;
    }

    public String getTravelTips() {
        return travelTips;
    }

    public void setTravelTips(String travelTips) {
        this.travelTips = travelTips;
    }

    public String getBestTimeToVisit() {
        return bestTimeToVisit;
    }

    public void setBestTimeToVisit(String bestTimeToVisit) {
        this.bestTimeToVisit = bestTimeToVisit;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public Integer getLikesCount() {
        return likesCount != null ? likesCount : 0;
    }

    public void setLikesCount(Integer likesCount) {
        this.likesCount = likesCount;
    }

    public Boolean getIsLiked() {
        return isLiked != null && isLiked;
    }

    public void setIsLiked(Boolean isLiked) {
        this.isLiked = isLiked;
    }

    public Boolean getIsSaved() {
        return isSaved != null && isSaved;
    }

    public void setIsSaved(Boolean isSaved) {
        this.isSaved = isSaved;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<String> getIntermediateStops() {
        return intermediateStops;
    }

    public void setIntermediateStops(List<String> intermediateStops) {
        this.intermediateStops = intermediateStops;
    }

    public Double getTransportCost() {
        if (transportCost != null && transportCost > 0) return transportCost;
        return Math.round(getTotalCost() * 0.35 * 100.0) / 100.0;
    }

    public void setTransportCost(Double transportCost) {
        this.transportCost = transportCost;
    }

    public Double getAccommodationCost() {
        if (accommodationCost != null && accommodationCost > 0) return accommodationCost;
        return Math.round(getTotalCost() * 0.35 * 100.0) / 100.0;
    }

    public void setAccommodationCost(Double accommodationCost) {
        this.accommodationCost = accommodationCost;
    }

    public Double getFoodCost() {
        if (foodCost != null && foodCost > 0) return foodCost;
        return Math.round(getTotalCost() * 0.20 * 100.0) / 100.0;
    }

    public void setFoodCost(Double foodCost) {
        this.foodCost = foodCost;
    }

    public Double getActivitiesCost() {
        if (activitiesCost != null && activitiesCost > 0) return activitiesCost;
        double remaining = getTotalCost() - getTransportCost() - getAccommodationCost() - getFoodCost();
        return Math.round(Math.max(0.0, remaining) * 100.0) / 100.0;
    }

    public void setActivitiesCost(Double activitiesCost) {
        this.activitiesCost = activitiesCost;
    }
}
