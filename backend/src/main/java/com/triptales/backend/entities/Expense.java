package com.triptales.backend.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "expenses")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false, unique = true)
    @JsonIgnore
    private Trip trip;

    @Column(name = "transport_cost", precision = 10, scale = 2)
    private BigDecimal transportCost = BigDecimal.ZERO;

    @Column(name = "accommodation_cost", precision = 10, scale = 2)
    private BigDecimal accommodationCost = BigDecimal.ZERO;

    @Column(name = "food_cost", precision = 10, scale = 2)
    private BigDecimal foodCost = BigDecimal.ZERO;

    @Column(name = "tickets_cost", precision = 10, scale = 2)
    private BigDecimal ticketsCost = BigDecimal.ZERO;

    @Column(name = "activities_cost", precision = 10, scale = 2)
    private BigDecimal activitiesCost = BigDecimal.ZERO;

    @Column(name = "shopping_cost", precision = 10, scale = 2)
    private BigDecimal shoppingCost = BigDecimal.ZERO;

    @Column(name = "other_cost", precision = 10, scale = 2)
    private BigDecimal otherCost = BigDecimal.ZERO;

    @Column(name = "total_cost", precision = 10, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(name = "cost_per_person", precision = 10, scale = 2)
    private BigDecimal costPerPerson = BigDecimal.ZERO;

    public Expense() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Trip getTrip() {
        return trip;
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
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

    public BigDecimal getTicketsCost() {
        return ticketsCost;
    }

    public void setTicketsCost(BigDecimal ticketsCost) {
        this.ticketsCost = ticketsCost;
    }

    public BigDecimal getActivitiesCost() {
        return activitiesCost;
    }

    public void setActivitiesCost(BigDecimal activitiesCost) {
        this.activitiesCost = activitiesCost;
    }

    public BigDecimal getShoppingCost() {
        return shoppingCost;
    }

    public void setShoppingCost(BigDecimal shoppingCost) {
        this.shoppingCost = shoppingCost;
    }

    public BigDecimal getOtherCost() {
        return otherCost;
    }

    public void setOtherCost(BigDecimal otherCost) {
        this.otherCost = otherCost;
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
}
