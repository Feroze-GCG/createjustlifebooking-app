package com.poc.justlifecustomerbookings.repository;

import com.poc.justlifecustomerbookings.model.entity.Cleaner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface CleanerRepo extends JpaRepository<Cleaner, Long> {
    List<Cleaner> findByVehicleId(Long vehicleId);

    // Find available cleaners for a specific time
    @Query("SELECT c FROM Cleaner c WHERE c.vehicle.id = :vehicleId " +
            "AND c.id NOT IN (" +
            "SELECT cl.id FROM Bookings b JOIN b.cleaners cl " +
            "WHERE b.bookingDate = :date " +
            "AND b.status = 'CONFIRMED' " +
            "AND NOT (b.endTime <= :startTime OR b.startTime >= :endTime)" +
            ")")
    List<Cleaner> findAvailableCleaners(@Param("vehicleId") Long vehicleId,
                                        @Param("date") LocalDate date,
                                        @Param("startTime") LocalTime startTime,
                                        @Param("endTime") LocalTime endTime);
}