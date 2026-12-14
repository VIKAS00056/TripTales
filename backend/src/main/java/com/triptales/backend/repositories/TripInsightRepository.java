package com.triptales.backend.repositories;

import com.triptales.backend.entities.TripInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripInsightRepository extends JpaRepository<TripInsight, Long> {
    List<TripInsight> findByTripId(Long tripId);
    List<TripInsight> findByTripIdAndInsightType(Long tripId, String insightType);
    boolean existsByCommentIdAndInsightTypeAndTopicName(Long commentId, String insightType, String topicName);
}
