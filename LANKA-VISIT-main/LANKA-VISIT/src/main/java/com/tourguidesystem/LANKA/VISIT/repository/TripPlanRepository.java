package com.tourguidesystem.LANKA.VISIT.repository;

import com.tourguidesystem.LANKA.VISIT.model.TripPlan;
import com.tourguidesystem.LANKA.VISIT.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TripPlanRepository extends JpaRepository<TripPlan, Long> {
    List<TripPlan> findByUserOrderByStartDateDesc(UserAccount user);
    
    // Added for cascading delete of trip plans when a user is deleted
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from TripPlan tp where tp.user.id = :userId")
    int deleteAllByUserId(@Param("userId") Long userId);
}
