package com.triptales.backend.repositories;

import com.triptales.backend.entities.TripRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripRouteRepository extends JpaRepository<TripRoute, Long> {
    List<TripRoute> findByTripIdOrderByStopOrderAsc(Long tripId);
}
