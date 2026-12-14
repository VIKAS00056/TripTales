package com.triptales.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class TripResponse {
    private Long id;
    private Long userId;
    private String authorName;
    private String authorAvatar;
    private String title;
    private String startingLocation;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer duration;
    private Integer travellerCount;
    private String category;
    private String transportType;
    private String description;
    private BigDecimal totalCost;
    private BigDecimal costPerPerson;
    private BigDecimal transportCost;
    private BigDecimal accommodationCost;
    private BigDecimal foodCost;
    private BigDecimal activitiesCost;
    private String status;
    private String bestMoments;
    private String problemsFaced;
    private String thingsToAvoid;
    private String travelTips;
    private String bestTimeToVisit;
    private String coverImageUrl;
    private Integer likesCount;
    private Boolean isLiked = false;
    private Boolean isSaved = false;
    private LocalDateTime createdAt;
    private List<String> intermediateStops;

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
        return authorName;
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getTravellerCount() {
        return travellerCount;
    }

    public void setTravellerCount(Integer travellerCount) {
        this.travellerCount = travellerCount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTransportType() {
        return transportType;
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

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public BigDecimal getCostPerPerson() {
        return costPerPerson;
    }

    public void setCostPerPerson(BigDecimal costPerPerson) {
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
        return likesCount;
    }

    public void setLikesCount(Integer likesCount) {
        this.likesCount = likesCount;
    }

    public Boolean getIsLiked() {
        return isLiked;
    }

    public void setIsLiked(Boolean isLiked) {
        this.isLiked = isLiked;
    }

    public Boolean getIsSaved() {
        return isSaved;
    }

    public void setIsSaved(Boolean isSaved) {
        this.isSaved = isSaved;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<String> getIntermediateStops() {
        return intermediateStops;
    }

    public void setIntermediateStops(List<String> intermediateStops) {
        this.intermediateStops = intermediateStops;
    }

    public BigDecimal getTransportCost() {
        return transportCost;
    }

    public void setTransportCost(BigDecimal transportCost) {
        this.transportCost = transportCost;
    }

    public BigDecimal getAccommodationCost() {
        return accommodationCost;
    }

    public void setAccommodationCost(BigDecimal accommodationCost) {
        this.accommodationCost = accommodationCost;
    }

    public BigDecimal getFoodCost() {
        return foodCost;
    }

    public void setFoodCost(BigDecimal foodCost) {
        this.foodCost = foodCost;
    }

    public BigDecimal getActivitiesCost() {
        return activitiesCost;
    }

    public void setActivitiesCost(BigDecimal activitiesCost) {
        this.activitiesCost = activitiesCost;
    }
}
