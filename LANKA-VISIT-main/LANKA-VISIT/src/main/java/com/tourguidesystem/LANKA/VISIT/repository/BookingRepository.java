package com.tourguidesystem.LANKA.VISIT.repository;

import com.tourguidesystem.LANKA.VISIT.model.Booking;
import com.tourguidesystem.LANKA.VISIT.model.Guide;
import com.tourguidesystem.LANKA.VISIT.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByGuideAndDate(Guide guide, LocalDate date);
    List<Booking> findByGuideAndDate(Guide guide, LocalDate date);

    @Query(value = "select * from bookings b where b.guide_id = :guideId and b.date = :date and b.status <> 'CANCELLED' and ( (b.start_time < CAST(:endTime as time)) and (b.end_time > CAST(:startTime as time)) )", nativeQuery = true)
    List<Booking> findOverlappingNative(@Param("guideId") Long guideId,
                                        @Param("date") LocalDate date,
                                        @Param("startTime") LocalTime startTime,
                                        @Param("endTime") LocalTime endTime);

    List<Booking> findByUserOrderByDateDesc(UserAccount user);
    
    boolean existsByUserAndDateAndStatusNot(UserAccount user, LocalDate date, Booking.Status status);

    long countByGuideId(Long guideId);
    long countByPlaceId(Long placeId);
    
    // Added for cascading delete of bookings when a place is deleted
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Booking b where b.place.id = :placeId")
    int deleteAllByPlaceId(@Param("placeId") Long placeId);
    
    // Added for cascading delete of bookings when a user is deleted
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Booking b where b.user.id = :userId")
    int deleteAllByUserId(@Param("userId") Long userId);
}


