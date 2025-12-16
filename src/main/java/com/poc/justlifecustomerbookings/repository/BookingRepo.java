package com.poc.justlifecustomerbookings.repository;

import com.poc.justlifecustomerbookings.model.entity.Bookings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface BookingRepo extends JpaRepository<Bookings, Long> {
    List<Bookings> findByBookingDate(LocalDate date);
    List<Bookings> findByCustomerEmail(String email);

    // Find Bookings that overlap with given time
    @Query("SELECT b FROM Bookings b WHERE b.bookingDate = :date " +
            "AND b.status = 'CONFIRMED' " +
            "AND NOT (b.endTime <= :startTime OR b.startTime >= :endTime)")
    List<Bookings> findOverlappingBookings(@Param("date") LocalDate date,
                                          @Param("startTime") LocalTime startTime,
                                          @Param("endTime") LocalTime endTime);

    // Find bookings for a cleaner on a specific day
    @Query("SELECT b FROM Bookings b JOIN b.cleaners c " +
            "WHERE c.id = :cleanerId AND b.bookingDate = :date " +
            "AND b.status = 'CONFIRMED' " +
            "ORDER BY b.startTime")
    List<Bookings> findCleanerBookingsByDate(@Param("cleanerId") Long cleanerId,
                                            @Param("date") LocalDate date);
}