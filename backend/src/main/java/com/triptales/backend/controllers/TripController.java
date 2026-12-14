package com.triptales.backend.controllers;

import com.triptales.backend.dto.TripResponse;
import com.triptales.backend.services.TripService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    private Long getUserIdOrNull(Authentication authentication) {
        if (authentication != null && authentication.getCredentials() instanceof Long) {
            return (Long) authentication.getCredentials();
        }
        return null;
    }

    @GetMapping
    public ResponseEntity<List<TripResponse>> getAllTrips(Authentication authentication) {
        List<TripResponse> trips = tripService.getAllTrips(getUserIdOrNull(authentication));
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/popular")
    public ResponseEntity<List<TripResponse>> getPopularTrips(Authentication authentication) {
        List<TripResponse> trips = tripService.getPopularTrips(getUserIdOrNull(authentication));
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/budget")
    public ResponseEntity<List<TripResponse>> getBudgetTrips(
            @RequestParam(value = "maxBudget", required = false) BigDecimal maxBudget,
            Authentication authentication) {
        List<TripResponse> trips = tripService.getBudgetTrips(maxBudget, getUserIdOrNull(authentication));
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/search")
    public ResponseEntity<List<TripResponse>> searchTrips(
            @RequestParam("query") String query,
            Authentication authentication) {
        List<TripResponse> trips = tripService.searchTrips(query, getUserIdOrNull(authentication));
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/filter")
    public ResponseEntity<List<TripResponse>> filterTrips(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "transportType", required = false) String transportType,
            @RequestParam(value = "maxBudget", required = false) BigDecimal maxBudget,
            @RequestParam(value = "minDuration", required = false) Integer minDuration,
            @RequestParam(value = "maxDuration", required = false) Integer maxDuration,
            Authentication authentication) {
        List<TripResponse> trips = tripService.filterTrips(
                category, transportType, maxBudget, minDuration, maxDuration, getUserIdOrNull(authentication)
        );
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTripById(@PathVariable("id") Long id, Authentication authentication) {
        try {
            TripResponse trip = tripService.getTripById(id, getUserIdOrNull(authentication));
            return ResponseEntity.ok(trip);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createTrip(
            @jakarta.validation.Valid @RequestBody com.triptales.backend.dto.CreateTripRequest request,
            Authentication authentication) {
        Long userId = getUserIdOrNull(authentication);
        if (userId == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(new com.triptales.backend.dto.ApiResponse(false, "Authentication required to create a trip"));
        }
        try {
            TripResponse response = tripService.createTrip(userId, request);
            return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new com.triptales.backend.dto.ApiResponse(false, e.getMessage()));
        }
    }

    // Likes
    @PostMapping("/{id}/likes")
    public ResponseEntity<?> likeTrip(@PathVariable("id") Long id, Authentication authentication) {
        Long userId = getUserIdOrNull(authentication);
        if (userId == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(new com.triptales.backend.dto.ApiResponse(false, "Authentication required"));
        }
        try {
            return ResponseEntity.ok(tripService.likeTrip(userId, id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new com.triptales.backend.dto.ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/likes")
    public ResponseEntity<?> unlikeTrip(@PathVariable("id") Long id, Authentication authentication) {
        Long userId = getUserIdOrNull(authentication);
        if (userId == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(new com.triptales.backend.dto.ApiResponse(false, "Authentication required"));
        }
        try {
            return ResponseEntity.ok(tripService.unlikeTrip(userId, id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new com.triptales.backend.dto.ApiResponse(false, e.getMessage()));
        }
    }

    // Comments
    @GetMapping("/{id}/comments")
    public ResponseEntity<List<com.triptales.backend.dto.CommentResponse>> getComments(@PathVariable("id") Long id) {
        return ResponseEntity.ok(tripService.getComments(id));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(
            @PathVariable("id") Long id,
            @jakarta.validation.Valid @RequestBody com.triptales.backend.dto.CommentRequest request,
            Authentication authentication) {
        Long userId = getUserIdOrNull(authentication);
        if (userId == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(new com.triptales.backend.dto.ApiResponse(false, "Authentication required"));
        }
        try {
            return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED)
                    .body(tripService.addComment(userId, id, request.getContent()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new com.triptales.backend.dto.ApiResponse(false, e.getMessage()));
        }
    }

    // Bookmarks / Saved Trips
    @PostMapping("/{id}/save")
    public ResponseEntity<?> saveTrip(@PathVariable("id") Long id, Authentication authentication) {
        Long userId = getUserIdOrNull(authentication);
        if (userId == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(new com.triptales.backend.dto.ApiResponse(false, "Authentication required"));
        }
        try {
            return ResponseEntity.ok(tripService.saveTrip(userId, id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new com.triptales.backend.dto.ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/save")
    public ResponseEntity<?> unsaveTrip(@PathVariable("id") Long id, Authentication authentication) {
        Long userId = getUserIdOrNull(authentication);
        if (userId == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(new com.triptales.backend.dto.ApiResponse(false, "Authentication required"));
        }
        try {
            return ResponseEntity.ok(tripService.unsaveTrip(userId, id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new com.triptales.backend.dto.ApiResponse(false, e.getMessage()));
        }
    }

    // Traveler Insights (Local Foods & Ground Reports)
    @GetMapping("/{id}/insights")
    public ResponseEntity<?> getTripInsights(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(tripService.getTripInsights(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new com.triptales.backend.dto.ApiResponse(false, e.getMessage()));
        }
    }

    // Live Destination Forecast (WeatherAPI.com)
    @GetMapping("/{id}/live-forecast")
    public ResponseEntity<?> getLiveForecast(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(tripService.getLiveForecast(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new com.triptales.backend.dto.ApiResponse(false, e.getMessage()));
        }
    }
}
