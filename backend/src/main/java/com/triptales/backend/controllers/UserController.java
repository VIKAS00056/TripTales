package com.triptales.backend.controllers;

import com.triptales.backend.dto.ApiResponse;
import com.triptales.backend.dto.UpdateProfileRequest;
import com.triptales.backend.dto.UserResponse;
import com.triptales.backend.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final com.triptales.backend.services.TripService tripService;

    public UserController(UserService userService, com.triptales.backend.services.TripService tripService) {
        this.userService = userService;
        this.tripService = tripService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getCredentials() instanceof Long)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Unauthorized request"));
        }
        Long userId = (Long) authentication.getCredentials();
        try {
            UserResponse response = userService.getCurrentUser(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/me/saved-trips")
    public ResponseEntity<?> getMySavedTrips(Authentication authentication) {
        if (authentication == null || !(authentication.getCredentials() instanceof Long)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Unauthorized request"));
        }
        Long userId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(tripService.getSavedTrips(userId));
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateCurrentUser(Authentication authentication,
                                               @RequestBody UpdateProfileRequest request) {
        if (authentication == null || !(authentication.getCredentials() instanceof Long)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Unauthorized request"));
        }
        Long userId = (Long) authentication.getCredentials();
        try {
            UserResponse response = userService.updateCurrentUser(userId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable("id") Long id) {
        try {
            UserResponse response = userService.getUserById(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
