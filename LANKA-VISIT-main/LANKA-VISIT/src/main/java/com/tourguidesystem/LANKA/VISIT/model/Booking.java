package com.tourguidesystem.LANKA.VISIT.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private UserAccount user;
    
    @Column(name = "user_name")
    private String userName;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guide_id", nullable = false)
    @NotNull(message = "Guide is required")
    private Guide guide;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id", nullable = false)
    @NotNull(message = "Place is required")
    private Place place;
    
    @Column(nullable = false)
    @NotNull(message = "Date is required")
    private LocalDate date;
    
    @Column(name = "start_time", nullable = false)
    @NotNull(message = "Start time is required")
    private LocalTime startTime;
    
    @Column(name = "end_time", nullable = false)
    @NotNull(message = "End time is required")
    private LocalTime endTime;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;
    
    public enum Status {
        PENDING, PENDING_APPROVAL, APPROVED, REJECTED, CANCELLED
    }
    
    // Transient method to calculate total amount
    @Transient
    public Double getTotalAmountLkr() {
        if (guide != null && guide.getHourlyRate() != null && startTime != null && endTime != null) {
            long durationMinutes = java.time.Duration.between(startTime, endTime).toMinutes();
            double durationHours = durationMinutes / 60.0;
            return Math.round(durationHours * guide.getHourlyRate() * 100.0) / 100.0; // Round to 2 decimal places
        }
        return null;
    }
}
