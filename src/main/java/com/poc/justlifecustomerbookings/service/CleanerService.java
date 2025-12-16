package com.poc.justlifecustomerbookings.service;

import com.poc.justlifecustomerbookings.model.entity.Cleaner;
import com.poc.justlifecustomerbookings.model.entity.Vehicle;
import com.poc.justlifecustomerbookings.repository.CleanerRepo;
import com.poc.justlifecustomerbookings.repository.VehicleRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CleanerService {

    private final CleanerRepo cleanerRepository;
    private final VehicleRepo vehicleRepository;

    public List<Cleaner> getAllCleaners() {
        return cleanerRepository.findAll();
    }

    public List<Cleaner> getCleanersByVehicle(Long vehicleId) {
        return cleanerRepository.findByVehicleId(vehicleId);
    }

    @Transactional
    public void generateAvailabilitySlots(LocalDate date, List<Cleaner> cleaners) {
        // Skip Fridays
        if (date.getDayOfWeek() == DayOfWeek.FRIDAY) {
            log.info("Skipping availability generation for Friday: {}", date);
            return;
        }

        // Define working hours
        LocalTime workStart = LocalTime.of(8, 0);
        LocalTime workEnd = LocalTime.of(22, 0);

        for (Cleaner cleaner : cleaners) {
            // Generate 2-hour and 4-hour slots
            generateSlotsForCleaner(cleaner, date, workStart, workEnd, 2);
            generateSlotsForCleaner(cleaner, date, workStart, workEnd, 4);
        }
    }

    private void generateSlotsForCleaner(Cleaner cleaner, LocalDate date,
                                         LocalTime workStart, LocalTime workEnd, int duration) {
        LocalTime current = workStart;

        while (current.plusHours(duration).isBefore(workEnd) ||
                current.plusHours(duration).equals(workEnd)) {

            // Create availability slot
            // In real implementation, you would create AvailabilitySlot entities here
            log.debug("Generated slot for cleaner {}: {} - {} ({} hours)",
                    cleaner.getId(), current, current.plusHours(duration), duration);

            // Move to next slot with 30-minute break
            current = current.plusHours(duration).plusMinutes(30);
        }
    }
}