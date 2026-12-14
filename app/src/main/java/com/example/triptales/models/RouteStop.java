package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class RouteStop implements Serializable {

    @SerializedName("id")
    private Long id;

    @SerializedName("stopOrder")
    private Integer stopOrder;

    @SerializedName("locationName")
    private String locationName;

    @SerializedName("distanceOrTime")
    private String distanceOrTime;

    @SerializedName("description")
    private String description;

    @SerializedName("latitude")
    private Double latitude;

    @SerializedName("longitude")
    private Double longitude;

    @SerializedName("dayNumber")
    private Integer dayNumber;

    @SerializedName("mapLink")
    private String mapLink;

    public RouteStop() {}

    public RouteStop(Integer stopOrder, String locationName, String distanceOrTime, String description) {
        this(stopOrder, locationName, distanceOrTime, description, Math.max(1, (stopOrder != null ? (stopOrder + 1) / 2 : 1)));
    }

    public RouteStop(Integer stopOrder, String locationName, String distanceOrTime, String description, Integer dayNumber) {
        this(stopOrder, locationName, distanceOrTime, description, dayNumber, "");
    }

    public RouteStop(Integer stopOrder, String locationName, String distanceOrTime, String description, Integer dayNumber, String mapLink) {
        this.stopOrder = stopOrder;
        this.locationName = locationName;
        this.distanceOrTime = distanceOrTime;
        this.description = description;
        this.dayNumber = dayNumber;
        this.mapLink = mapLink;
    }

    public RouteStop(Long id, Integer stopOrder, String locationName, String distanceOrTime, String description, Double latitude, Double longitude) {
        this.id = id;
        this.stopOrder = stopOrder;
        this.locationName = locationName;
        this.distanceOrTime = distanceOrTime;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.dayNumber = Math.max(1, (stopOrder != null ? (stopOrder + 1) / 2 : 1));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStopOrder() {
        return stopOrder != null ? stopOrder : 1;
    }

    public void setStopOrder(Integer stopOrder) {
        this.stopOrder = stopOrder;
    }

    public String getLocationName() {
        return locationName != null ? locationName : "";
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public String getDistanceOrTime() {
        return distanceOrTime != null ? distanceOrTime : "";
    }

    public void setDistanceOrTime(String distanceOrTime) {
        this.distanceOrTime = distanceOrTime;
    }

    public String getDescription() {
        return description != null ? description : "";
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Integer getDayNumber() {
        if (dayNumber != null && dayNumber > 0) {
            return dayNumber;
        }
        return Math.max(1, (getStopOrder() + 1) / 2);
    }

    public void setDayNumber(Integer dayNumber) {
        this.dayNumber = dayNumber;
    }

    public String getMapLink() {
        return mapLink != null ? mapLink : "";
    }

    public void setMapLink(String mapLink) {
        this.mapLink = mapLink;
    }
}
