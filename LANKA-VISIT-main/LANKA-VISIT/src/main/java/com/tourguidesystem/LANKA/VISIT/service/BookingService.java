package com.tourguidesystem.LANKA.VISIT.service;

import com.tourguidesystem.LANKA.VISIT.model.Booking;
import com.tourguidesystem.LANKA.VISIT.model.Guide;
import com.tourguidesystem.LANKA.VISIT.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public boolean isGuideAvailable(Guide guide, LocalDate date) {
        return !bookingRepository.existsByGuideAndDate(guide, date);
    }

    @Transactional
    public Booking createBookingIfAvailable(Booking booking) {
        if (!isTimeSlotAvailable(booking.getGuide(), booking.getDate(), booking.getStartTime(), booking.getEndTime())) {
            throw new IllegalStateException("Guide is already booked in this time slot");
        }
        return bookingRepository.save(booking);
    }

    public boolean isTimeSlotAvailable(Guide guide, LocalDate date, LocalTime startTime, LocalTime endTime) {
        if (endTime.isBefore(startTime) || endTime.equals(startTime)) {
            return false;
        }
        return bookingRepository.findOverlappingNative(guide.getId(), date, startTime, endTime).isEmpty();
    }
}


