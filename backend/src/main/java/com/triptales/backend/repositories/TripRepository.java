package com.triptales.backend.repositories;

import com.triptales.backend.entities.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findByStatusOrderByCreatedAtDesc(Trip.Status status);

    List<Trip> findByStatusOrderByLikesCountDesc(Trip.Status status);

    List<Trip> findByStatusAndCostPerPersonLessThanEqualOrderByCostPerPersonAsc(Trip.Status status, BigDecimal maxBudget);

    List<Trip> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndStatus(Long userId, Trip.Status status);

    @Query("SELECT COALESCE(SUM(t.likesCount), 0) FROM Trip t WHERE t.user.id = :userId")
    long sumLikesByUserId(@Param("userId") Long userId);

    @Query("SELECT t FROM Trip t WHERE t.status = 'PUBLISHED' AND (" +
            "LOWER(t.destination) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.startingLocation) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.category) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Trip> searchTrips(@Param("query") String query);

    @Query("SELECT t FROM Trip t WHERE t.status = 'PUBLISHED' " +
            "AND (:category IS NULL OR LOWER(t.category) = LOWER(:category)) " +
            "AND (:transportType IS NULL OR LOWER(t.transportType) = LOWER(:transportType)) " +
            "AND (:maxBudget IS NULL OR t.costPerPerson <= :maxBudget) " +
            "AND (:minDuration IS NULL OR t.duration >= :minDuration) " +
            "AND (:maxDuration IS NULL OR t.duration <= :maxDuration)")
    List<Trip> filterTrips(
            @Param("category") String category,
            @Param("transportType") String transportType,
            @Param("maxBudget") BigDecimal maxBudget,
            @Param("minDuration") Integer minDuration,
            @Param("maxDuration") Integer maxDuration
    );
}
