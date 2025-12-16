package com.poc.justlifecustomerbookings.repository;

import com.poc.justlifecustomerbookings.model.entity.AvailabilitySlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AvailabilitySlotRepo extends JpaRepository<AvailabilitySlot, Long> {

    List<AvailabilitySlot> findByCleanerIdAndDateAndIsBookedFalse(
            Long cleanerId, LocalDate date);

    @Query("SELECT a FROM AvailabilitySlot a WHERE a.cleaner.id = :cleanerId " +
            "AND a.date = :date AND a.isBooked = false " +
            "AND a.startTime >= :startTime AND a.endTime <= :endTime")
    List<AvailabilitySlot> findAvailableSlotsForCleanerInTimeRange(
            @Param("cleanerId") Long cleanerId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime);

    @Query("SELECT a FROM AvailabilitySlot a WHERE a.cleaner.vehicle.id = :vehicleId " +
            "AND a.date = :date AND a.isBooked = false")
    List<AvailabilitySlot> findAvailableSlotsByVehicleAndDate(
            @Param("vehicleId") Long vehicleId,
            @Param("date") LocalDate date);
}