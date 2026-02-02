package com.tourguidesystem.LANKA.VISIT.repository;

import com.tourguidesystem.LANKA.VISIT.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    // Find reviews with rating greater than 4, ordered by creation date descending
    @Query("SELECT r FROM Review r WHERE r.rating > 4 ORDER BY r.createdAt DESC")
    List<Review> findHighRatedReviews();
    
    // Find reviews with rating greater than specified value
    @Query("SELECT r FROM Review r WHERE r.rating > :minRating ORDER BY r.createdAt DESC")
    List<Review> findReviewsByMinRating(@Param("minRating") Integer minRating);
    
    // Find all recent reviews ordered by creation date descending (for users to see other users' reviews)
    @Query("SELECT r FROM Review r ORDER BY r.createdAt DESC")
    List<Review> findAllRecentReviews();
    
    // Added for cascading delete of reviews when a user is deleted
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Review r where r.user.id = :userId")
    int deleteAllByUserId(@Param("userId") Long userId);
}


