package com.poc.justlifecustomerbookings.service;


import com.poc.justlifecustomerbookings.model.entity.Bookings;
import com.poc.justlifecustomerbookings.model.entity.Cleaner;
import com.poc.justlifecustomerbookings.model.entity.Vehicle;
import com.poc.justlifecustomerbookings.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
public class AvailabilityService {

    @Autowired
    private VehicleRepo vehicleRepository;

    @Autowired
    private CleanerRepo cleanerRepository;

    @Autowired
    private BookingRepo bookingRepository;

    // Working hours constants
    private static final LocalTime WORK_START_TIME = LocalTime.of(8, 0);
    private static final LocalTime WORK_END_TIME = LocalTime.of(22, 0);

    public Map<String, Object> checkAvailability(LocalDate date, LocalTime startTime, Integer duration, Integer cleanerCount) {
        Map<String, Object> result = new HashMap<>();
        result.put("date", date.toString());

        // Check if it's Friday
        if (date.getDayOfWeek() == DayOfWeek.FRIDAY) {
            result.put("available", false);
            result.put("message", "No service on Fridays");
            return result;
        }

        if (startTime != null && duration != null) {
            // Check specific time slot
            return checkSpecificTime(date, startTime, duration, cleanerCount);
        } else {
            // Get all available slots for the day
            return getAllAvailableSlots(date, cleanerCount);
        }
    }

    private Map<String, Object> checkSpecificTime(LocalDate date, LocalTime startTime, int duration, Integer cleanerCount) {
        Map<String, Object> result = new HashMap<>();
        result.put("date", date.toString());
        result.put("startTime", startTime.toString());
        result.put("duration", duration);

        LocalTime endTime = startTime.plusHours(duration);

        // Validate working hours
        if (!isWithinWorkingHours(startTime, endTime)) {
            result.put("available", false);
            result.put("message", "Outside working hours (08:00-22:00)");
            return result;
        }

        List<Map<String, Object>> availableVehicles = new ArrayList<>();
        List<Vehicle> allVehicles = vehicleRepository.findAll();

        for (Vehicle vehicle : allVehicles) {
            // Find available cleaners in this vehicle
            List<Cleaner> availableCleaners = cleanerRepository.findAvailableCleaners(
                    vehicle.getId(), date, startTime, endTime);

            // Apply 30-minute break rule
            availableCleaners = filterByBreakTime(availableCleaners, date, startTime, endTime);

            if (cleanerCount == null || availableCleaners.size() >= cleanerCount) {
                Map<String, Object> vehicleInfo = new HashMap<>();
                vehicleInfo.put("vehicleId", vehicle.getId());
                vehicleInfo.put("registration", vehicle.getRegistrationNumber());
                vehicleInfo.put("driver", vehicle.getDriverName());
                vehicleInfo.put("availableCleaners", availableCleaners.size());

                List<Map<String, Object>> cleanersInfo = new ArrayList<>();
                for (Cleaner cleaner : availableCleaners) {
                    Map<String, Object> cleanerInfo = new HashMap<>();
                    cleanerInfo.put("id", cleaner.getId());
                    cleanerInfo.put("name", cleaner.getName());
                    cleanerInfo.put("email", cleaner.getEmail());
                    cleanersInfo.add(cleanerInfo);
                }
                vehicleInfo.put("cleaners", cleanersInfo);

                availableVehicles.add(vehicleInfo);
            }
        }

        result.put("availableVehicles", availableVehicles);
        result.put("available", !availableVehicles.isEmpty());
        return result;
    }

    private Map<String, Object> getAllAvailableSlots(LocalDate date, Integer cleanerCount) {
        Map<String, Object> result = new HashMap<>();
        result.put("date", date.toString());

        List<Map<String, Object>> allSlots = new ArrayList<>();

        // Generate all possible start times from 08:00 to 20:00 (for 2-hour slots)
        LocalTime currentTime = WORK_START_TIME;

        while (currentTime.isBefore(WORK_END_TIME)) {
            // Check 2-hour slots
            if (currentTime.plusHours(2).isBefore(WORK_END_TIME) ||
                    currentTime.plusHours(2).equals(WORK_END_TIME)) {
                Map<String, Object> slot2h = checkTimeSlot(date, currentTime, 2, cleanerCount);
                allSlots.add(slot2h);
            }

            // Check 4-hour slots
            if (currentTime.plusHours(4).isBefore(WORK_END_TIME) ||
                    currentTime.plusHours(4).equals(WORK_END_TIME)) {
                Map<String, Object> slot4h = checkTimeSlot(date, currentTime, 4, cleanerCount);
                allSlots.add(slot4h);
            }

            // Move to next 30-minute interval
            currentTime = currentTime.plusMinutes(30);
        }

        result.put("availableSlots", allSlots);
        return result;
    }

    private Map<String, Object> checkTimeSlot(LocalDate date, LocalTime startTime, int duration, Integer cleanerCount) {
        LocalTime endTime = startTime.plusHours(duration);

        Map<String, Object> slotInfo = new HashMap<>();
        slotInfo.put("startTime", startTime.toString());
        slotInfo.put("endTime", endTime.toString());
        slotInfo.put("duration", duration);

        // Count available vehicles with enough cleaners
        int availableVehiclesCount = 0;
        List<Vehicle> allVehicles = vehicleRepository.findAll();

        for (Vehicle vehicle : allVehicles) {
            List<Cleaner> availableCleaners = cleanerRepository.findAvailableCleaners(
                    vehicle.getId(), date, startTime, endTime);

            availableCleaners = filterByBreakTime(availableCleaners, date, startTime, endTime);

            if (cleanerCount == null || availableCleaners.size() >= cleanerCount) {
                availableVehiclesCount++;
            }
        }

        slotInfo.put("available", availableVehiclesCount > 0);
        slotInfo.put("availableVehicles", availableVehiclesCount);
        return slotInfo;
    }

    private List<Cleaner> filterByBreakTime(List<Cleaner> cleaners, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<Cleaner> filteredCleaners = new ArrayList<>();

        for (Cleaner cleaner : cleaners) {
            boolean hasBreak = true;

            // Get cleaner's bookings for this daygetAllAvailableSlots
            List<Bookings> cleanerBookings = bookingRepository.findCleanerBookingsByDate(cleaner.getId(), date);

            for (Bookings booking : cleanerBookings) {
                // Check if there's at least 30 minutes break before
                if (startTime.isBefore(booking.getEndTime().plusMinutes(30)) &&
                        endTime.isAfter(booking.getStartTime())) {
                    hasBreak = false;
                    break;
                }

                // Check if there's at least 30 minutes break after
                if (booking.getStartTime().isBefore(endTime.plusMinutes(30)) &&
                        booking.getEndTime().isAfter(startTime)) {
                    hasBreak = false;
                    break;
                }
            }

            if (hasBreak) {
                filteredCleaners.add(cleaner);
            }
        }

        return filteredCleaners;
    }

    private boolean isWithinWorkingHours(LocalTime startTime, LocalTime endTime) {
        LocalTime workStart = LocalTime.of(8, 0);
        LocalTime workEnd = LocalTime.of(22, 0);

        return !startTime.isBefore(workStart) && !endTime.isAfter(workEnd);
    }
}