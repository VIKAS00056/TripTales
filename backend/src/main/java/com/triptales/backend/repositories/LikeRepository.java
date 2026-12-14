package com.triptales.backend.repositories;

import com.triptales.backend.entities.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByUserIdAndTripId(Long userId, Long tripId);
    boolean existsByUserIdAndTripId(Long userId, Long tripId);
    void deleteByUserIdAndTripId(Long userId, Long tripId);
    long countByTripId(Long tripId);
}
