package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class CreateTripRequest implements Serializable {

    @SerializedName("title")
    private String title;

    @SerializedName("startingLocation")
    private String startingLocation;

    @SerializedName("destination")
    private String destination;

    @SerializedName("duration")
    private Integer duration = 1;

    @SerializedName("travellerCount")
    private Integer travellerCount = 1;

    @SerializedName("category")
    private String category;

    @SerializedName("transportType")
    private String transportType;

    @SerializedName("description")
    private String description;

    @SerializedName("intermediateStops")
    private List<String> intermediateStops;

    @SerializedName("routeDetails")
    private List<RouteStop> routeDetails;

    @SerializedName("routeDescription")
    private String routeDescription;

    @SerializedName("hotelName")
    private String hotelName;

    @SerializedName("stayType")
    private String stayType;

    @SerializedName("numberOfNights")
    private Integer numberOfNights;

    @SerializedName("stayReview")
    private String stayReview;

    @SerializedName("famousLocalFood")
    private String famousLocalFood;

    @SerializedName("recommendedRestaurants")
    private String recommendedRestaurants;

    @SerializedName("transportExpense")
    private Double transportExpense = 0.0;

    @SerializedName("accommodationExpense")
    private Double accommodationExpense = 0.0;

    @SerializedName("foodExpense")
    private Double foodExpense = 0.0;

    @SerializedName("ticketsExpense")
    private Double ticketsExpense = 0.0;

    @SerializedName("activitiesExpense")
    private Double activitiesExpense = 0.0;

    @SerializedName("shoppingExpense")
    private Double shoppingExpense = 0.0;

    @SerializedName("otherExpense")
    private Double otherExpense = 0.0;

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

    @SerializedName("status")
    private String status = "PUBLISHED";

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

    public List<RouteStop> getRouteDetails() {
        return routeDetails;
    }

    public void setRouteDetails(List<RouteStop> routeDetails) {
        this.routeDetails = routeDetails;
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

    public Double getTransportExpense() {
        return transportExpense;
    }

    public void setTransportExpense(Double transportExpense) {
        this.transportExpense = transportExpense;
    }

    public Double getAccommodationExpense() {
        return accommodationExpense;
    }

    public void setAccommodationExpense(Double accommodationExpense) {
        this.accommodationExpense = accommodationExpense;
    }

    public Double getFoodExpense() {
        return foodExpense;
    }

    public void setFoodExpense(Double foodExpense) {
        this.foodExpense = foodExpense;
    }

    public Double getTicketsExpense() {
        return ticketsExpense;
    }

    public void setTicketsExpense(Double ticketsExpense) {
        this.ticketsExpense = ticketsExpense;
    }

    public Double getActivitiesExpense() {
        return activitiesExpense;
    }

    public void setActivitiesExpense(Double activitiesExpense) {
        this.activitiesExpense = activitiesExpense;
    }

    public Double getShoppingExpense() {
        return shoppingExpense;
    }

    public void setShoppingExpense(Double shoppingExpense) {
        this.shoppingExpense = shoppingExpense;
    }

    public Double getOtherExpense() {
        return otherExpense;
    }

    public void setOtherExpense(Double otherExpense) {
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
