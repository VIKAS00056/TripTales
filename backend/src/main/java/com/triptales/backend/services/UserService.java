package com.triptales.backend.services;

import com.triptales.backend.dto.UpdateProfileRequest;
import com.triptales.backend.dto.UserResponse;
import com.triptales.backend.entities.Trip;
import com.triptales.backend.entities.User;
import com.triptales.backend.repositories.TripRepository;
import com.triptales.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TripRepository tripRepository;

    public UserService(UserRepository userRepository, TripRepository tripRepository) {
        this.userRepository = userRepository;
        this.tripRepository = tripRepository;
    }

    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        long tripsCount = tripRepository.countByUserIdAndStatus(userId, Trip.Status.PUBLISHED);
        long likesCount = tripRepository.sumLikesByUserId(userId);

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getBio(),
                user.getProfileImageUrl(),
                tripsCount,
                likesCount,
                user.getCreatedAt()
        );
    }

    @Transactional
    public UserResponse updateCurrentUser(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        if (request.getFullName() != null && !request.getFullName().trim().isEmpty()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio().trim());
        }
        if (request.getProfileImageUrl() != null) {
            user.setProfileImageUrl(request.getProfileImageUrl().trim());
        }

        User updated = userRepository.save(user);
        long tripsCount = tripRepository.countByUserIdAndStatus(userId, Trip.Status.PUBLISHED);
        long likesCount = tripRepository.sumLikesByUserId(userId);

        return new UserResponse(
                updated.getId(),
                updated.getFullName(),
                updated.getEmail(),
                updated.getBio(),
                updated.getProfileImageUrl(),
                tripsCount,
                likesCount,
                updated.getCreatedAt()
        );
    }

    public UserResponse getUserById(Long userId) {
        return getCurrentUser(userId);
    }
}
