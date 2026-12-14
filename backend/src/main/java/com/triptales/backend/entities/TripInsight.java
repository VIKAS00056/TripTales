package com.triptales.backend.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "trip_insights", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"comment_id", "insight_type", "topic_name"})
})
public class TripInsight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    @JsonIgnore
    private Trip trip;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "comment_id", nullable = false)
    private Comment comment;

    @Column(name = "insight_type", nullable = false, length = 32)
    private String insightType; // "LOCAL_FOOD" or "WEATHER_REPORT"

    @Column(name = "topic_name", nullable = false, length = 128)
    private String topicName; // e.g. "Siddu", "Thukpa & Butter Tea", "Heavy Downpour & Mist"

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation; // Short excerpt/context supported by the source comment

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public TripInsight() {}

    public TripInsight(Trip trip, Comment comment, String insightType, String topicName, String explanation) {
        this.trip = trip;
        this.comment = comment;
        this.insightType = insightType;
        this.topicName = topicName;
        this.explanation = explanation;
        this.createdAt = LocalDateTime.now();
    }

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

    public Comment getComment() {
        return comment;
    }

    public void setComment(Comment comment) {
        this.comment = comment;
    }

    public String getInsightType() {
        return insightType;
    }

    public void setInsightType(String insightType) {
        this.insightType = insightType;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
