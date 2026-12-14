package com.triptales.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CreateTripRequest {

    @NotBlank(message = "Trip title is required")
    private String title;

    @NotBlank(message = "Starting location is required")
    private String startingLocation;

    @NotBlank(message = "Destination is required")
    private String destination;

    private LocalDate startDate;
    private LocalDate endDate;

    @NotNull(message = "Duration in days is required")
    private Integer duration = 1;

    @NotNull(message = "Number of travellers is required")
    private Integer travellerCount = 1;

    @NotBlank(message = "Trip category is required")
    private String category;

    @NotBlank(message = "Transportation type is required")
    private String transportType;

    private String description;

    // Route Information
    private List<String> intermediateStops;
    private String routeDescription;

    // Accommodation
    private String hotelName;
    private String stayType;
    private Integer numberOfNights;
    private String stayReview;

    // Food
    private String famousLocalFood;
    private String recommendedRestaurants;

    // Expense Breakdown
    private BigDecimal transportExpense = BigDecimal.ZERO;
    private BigDecimal accommodationExpense = BigDecimal.ZERO;
    private BigDecimal foodExpense = BigDecimal.ZERO;
    private BigDecimal ticketsExpense = BigDecimal.ZERO;
    private BigDecimal activitiesExpense = BigDecimal.ZERO;
    private BigDecimal shoppingExpense = BigDecimal.ZERO;
    private BigDecimal otherExpense = BigDecimal.ZERO;

    // Experience & Tips
    private String bestMoments;
    private String problemsFaced;
    private String thingsToAvoid;
    private String travelTips;
    private String bestTimeToVisit;
    private String coverImageUrl;

    private String status = "PUBLISHED"; // DRAFT or PUBLISHED

    public CreateTripRequest() {}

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

    public List<String> getIntermediateStops() {
        return intermediateStops;
    }

    public void setIntermediateStops(List<String> intermediateStops) {
        this.intermediateStops = intermediateStops;
    }

    public String getRouteDescription() {
        return routeDescription;
    }

    public void setRouteDescription(String routeDescription) {
        this.routeDescription = routeDescription;
    }

    public String getHotelName() {
        return hotelName;
    }

    public void setHotelName(String hotelName) {
        this.hotelName = hotelName;
    }

    public String getStayType() {
        return stayType;
    }

    public void setStayType(String stayType) {
        this.stayType = stayType;
    }

    public Integer getNumberOfNights() {
        return numberOfNights;
    }

    public void setNumberOfNights(Integer numberOfNights) {
        this.numberOfNights = numberOfNights;
    }

    public String getStayReview() {
        return stayReview;
    }

    public void setStayReview(String stayReview) {
        this.stayReview = stayReview;
    }

    public String getFamousLocalFood() {
        return famousLocalFood;
    }

    public void setFamousLocalFood(String famousLocalFood) {
        this.famousLocalFood = famousLocalFood;
    }

    public String getRecommendedRestaurants() {
        return recommendedRestaurants;
    }

    public void setRecommendedRestaurants(String recommendedRestaurants) {
        this.recommendedRestaurants = recommendedRestaurants;
    }

    public BigDecimal getTransportExpense() {
        return transportExpense != null ? transportExpense : BigDecimal.ZERO;
    }

    public void setTransportExpense(BigDecimal transportExpense) {
        this.transportExpense = transportExpense;
    }

    public BigDecimal getAccommodationExpense() {
        return accommodationExpense != null ? accommodationExpense : BigDecimal.ZERO;
    }

    public void setAccommodationExpense(BigDecimal accommodationExpense) {
        this.accommodationExpense = accommodationExpense;
    }

    public BigDecimal getFoodExpense() {
        return foodExpense != null ? foodExpense : BigDecimal.ZERO;
    }

    public void setFoodExpense(BigDecimal foodExpense) {
        this.foodExpense = foodExpense;
    }

    public BigDecimal getTicketsExpense() {
        return ticketsExpense != null ? ticketsExpense : BigDecimal.ZERO;
    }

    public void setTicketsExpense(BigDecimal ticketsExpense) {
        this.ticketsExpense = ticketsExpense;
    }

    public BigDecimal getActivitiesExpense() {
        return activitiesExpense != null ? activitiesExpense : BigDecimal.ZERO;
    }

    public void setActivitiesExpense(BigDecimal activitiesExpense) {
        this.activitiesExpense = activitiesExpense;
    }

    public BigDecimal getShoppingExpense() {
        return shoppingExpense != null ? shoppingExpense : BigDecimal.ZERO;
    }

    public void setShoppingExpense(BigDecimal shoppingExpense) {
        this.shoppingExpense = shoppingExpense;
    }

    public BigDecimal getOtherExpense() {
        return otherExpense != null ? otherExpense : BigDecimal.ZERO;
    }

    public void setOtherExpense(BigDecimal otherExpense) {
        this.otherExpense = otherExpense;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
