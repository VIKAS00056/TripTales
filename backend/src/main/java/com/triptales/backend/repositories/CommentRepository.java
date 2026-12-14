package com.triptales.backend.repositories;

import com.triptales.backend.entities.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTripIdOrderByCreatedAtDesc(Long tripId);
    long countByTripId(Long tripId);
}
