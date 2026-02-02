package com.tourguidesystem.LANKA.VISIT.service;

import com.tourguidesystem.LANKA.VISIT.model.Booking;
import com.tourguidesystem.LANKA.VISIT.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingMigrationService {

    @Autowired
    private BookingRepository bookingRepository;

    @Transactional
    public void updateExistingBookingsWithUserName() {
        List<Booking> bookingsWithoutUserName = bookingRepository.findAll().stream()
                .filter(booking -> booking.getUserName() == null || booking.getUserName().trim().isEmpty())
                .toList();

        for (Booking booking : bookingsWithoutUserName) {
            if (booking.getUser() != null) {
                String userName = booking.getUser().getFullName() != null ? 
                    booking.getUser().getFullName() : booking.getUser().getEmail();
                booking.setUserName(userName);
                bookingRepository.save(booking);
                System.out.println("Updated booking ID " + booking.getId() + " with user name: " + userName);
            }
        }
        
        System.out.println("Migration completed. Updated " + bookingsWithoutUserName.size() + " bookings.");
    }
}

