package com.poc.justlifecustomerbookings.service;

import com.poc.justlifecustomerbookings.model.entity.Bookings;
import com.poc.justlifecustomerbookings.model.entity.Cleaner;
import com.poc.justlifecustomerbookings.model.entity.Vehicle;
import com.poc.justlifecustomerbookings.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
public class BookingService {

    @Autowired
    private BookingRepo bookingRepository;

    @Autowired
    private VehicleRepo vehicleRepository;

    @Autowired
    private CleanerRepo cleanerRepository;

    @Autowired
    private AvailabilityService availabilityService;

    // Working hours constants
    private static final LocalTime WORK_START_TIME = LocalTime.of(8, 0);
    private static final LocalTime WORK_END_TIME = LocalTime.of(22, 0);

    @Transactional
    public Map<String, Object> createBooking(String customerName, String customerEmail, String customerPhone,
                                             LocalDate date, LocalTime startTime, int duration,
                                             int cleanerCount, Long vehicleId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // Validate booking
            String error = validateBooking(date, startTime, duration, cleanerCount);
            if (error != null) {
                result.put("success", false);
                result.put("error", error);
                return result;
            }

            // Get vehicle
            Vehicle vehicle = vehicleRepository.findById(vehicleId).orElse(null);
            if (vehicle == null) {
                result.put("success", false);
                result.put("error", "Vehicle not found");
                return result;
            }

            LocalTime endTime = startTime.plusHours(duration);

            // Additional validation for working hours
            if (startTime.isBefore(WORK_START_TIME)) {
                result.put("success", false);
                result.put("error", "First appointment cannot start before 08:00");
                return result;
            }

            if (endTime.isAfter(WORK_END_TIME)) {
                result.put("success", false);
                result.put("error", "Last appointment must finish before 22:00");
                return result;
            }

            // Check availability
            Map<String, Object> availability = availabilityService.checkAvailability(date, startTime, duration, cleanerCount);
            if (!(boolean) availability.get("available")) {
                result.put("success", false);
                result.put("error", "No availability for selected time");
                return result;
            }

            // Get available cleaners from this vehicle
            List<Cleaner> availableCleaners = cleanerRepository.findAvailableCleaners(
                    vehicleId, date, startTime, endTime);

            // Apply break rule
            availableCleaners = filterByBreakTime(availableCleaners, date, startTime, endTime);

            if (availableCleaners.size() < cleanerCount) {
                result.put("success", false);
                result.put("error", "Not enough available cleaners. Available: " + availableCleaners.size());
                return result;
            }

            // Create booking
            Bookings booking = new Bookings();
            booking.setCustomerName(customerName);
            booking.setCustomerEmail(customerEmail);
            booking.setCustomerPhone(customerPhone);
            booking.setBookingDate(date);
            booking.setStartTime(startTime);
            booking.setDuration(duration);
            booking.setCleanerCount(cleanerCount);
            booking.setVehicle(vehicle);

            // Select cleaners (first N available)
            List<Cleaner> selectedCleaners = new ArrayList<>();
            for (int i = 0; i < cleanerCount; i++) {
                selectedCleaners.add(availableCleaners.get(i));
            }
            booking.setCleaners(selectedCleaners);

            // Save booking
            bookingRepository.save(booking);

            result.put("success", true);
            result.put("message", "Booking created successfully");
            result.put("bookingId", booking.getId());

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "Error: " + e.getMessage());
        }

        return result;
    }

    @Transactional
    public Map<String, Object> updateBooking(Long bookingId, LocalDate newDate, LocalTime newStartTime,
                                             Integer newDuration, Integer newCleanerCount) {
        Map<String, Object> result = new HashMap<>();

        try {
            Bookings booking = bookingRepository.findById(bookingId).orElse(null);
            if (booking == null) {
                result.put("success", false);
                result.put("error", "Booking not found");
                return result;
            }

            // Use existing values if new ones not provided
            LocalDate date = newDate != null ? newDate : booking.getBookingDate();
            LocalTime startTime = newStartTime != null ? newStartTime : booking.getStartTime();
            int duration = newDuration != null ? newDuration : booking.getDuration();
            int cleanerCount = newCleanerCount != null ? newCleanerCount : booking.getCleanerCount();

            // Validate
            String error = validateBooking(date, startTime, duration, cleanerCount);
            if (error != null) {
                result.put("success", false);
                result.put("error", error);
                return result;
            }

            LocalTime endTime = startTime.plusHours(duration);

            // Additional validation for working hours
            if (startTime.isBefore(WORK_START_TIME)) {
                result.put("success", false);
                result.put("error", "First appointment cannot start before 08:00");
                return result;
            }

            if (endTime.isAfter(WORK_END_TIME)) {
                result.put("success", false);
                result.put("error", "Last appointment must finish before 22:00");
                return result;
            }

            // Check if time changed
            boolean timeChanged = !date.equals(booking.getBookingDate()) ||
                    !startTime.equals(booking.getStartTime()) ||
                    duration != booking.getDuration();

            if (timeChanged) {
                // Check availability for new time
                Map<String, Object> availability = availabilityService.checkAvailability(
                        date, startTime, duration, cleanerCount);

                if (!(boolean) availability.get("available")) {
                    result.put("success", false);
                    result.put("error", "No availability for new time");
                    return result;
                }

                // Get vehicle
                Vehicle vehicle = booking.getVehicle();

                // Get available cleaners
                List<Cleaner> availableCleaners = cleanerRepository.findAvailableCleaners(
                        vehicle.getId(), date, startTime, endTime);

                // Filter by break
                availableCleaners = filterByBreakTime(availableCleaners, date, startTime, endTime);

                // Remove current cleaners from the list (they're already booked for this time)
                availableCleaners.removeAll(booking.getCleaners());

                if (availableCleaners.size() < cleanerCount) {
                    result.put("success", false);
                    result.put("error", "Not enough available cleaners for new time");
                    return result;
                }

                // Select new cleaners if needed
                List<Cleaner> selectedCleaners = new ArrayList<>();
                if (cleanerCount <= booking.getCleaners().size()) {
                    // Use same cleaners if possible
                    selectedCleaners = booking.getCleaners().subList(0, cleanerCount);
                } else {
                    // Need more cleaners
                    selectedCleaners.addAll(booking.getCleaners());
                    for (int i = 0; i < cleanerCount - booking.getCleaners().size(); i++) {
                        selectedCleaners.add(availableCleaners.get(i));
                    }
                }

                booking.setCleaners(selectedCleaners);
            }

            // Update booking
            booking.setBookingDate(date);
            booking.setStartTime(startTime);
            booking.setDuration(duration);
            booking.setCleanerCount(cleanerCount);

            bookingRepository.save(booking);

            result.put("success", true);
            result.put("message", "Booking updated successfully");

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "Error: " + e.getMessage());
        }

        return result;
    }

    @Transactional
    public Map<String, Object> cancelBooking(Long bookingId) {
        Map<String, Object> result = new HashMap<>();

        try {
            Bookings booking = bookingRepository.findById(bookingId).orElse(null);
            if (booking == null) {
                result.put("success", false);
                result.put("error", "Booking not found");
                return result;
            }

            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);

            result.put("success", true);
            result.put("message", "Booking cancelled successfully");

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "Error: " + e.getMessage());
        }

        return result;
    }

    public List<Bookings> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Bookings getBookingById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

    public List<Bookings> getBookingsByCustomer(String email) {
        return bookingRepository.findByCustomerEmail(email);
    }

    private String validateBooking(LocalDate date, LocalTime startTime, int duration, int cleanerCount) {
        // Check if it's Friday
        if (date.getDayOfWeek() == DayOfWeek.FRIDAY) {
            return "No bookings on Fridays";
        }

        // Check working hours (basic check)
        LocalTime endTime = startTime.plusHours(duration);
        if (startTime.isBefore(WORK_START_TIME) || endTime.isAfter(WORK_END_TIME)) {
            return "Working hours are 08:00-22:00";
        }

        // Check if appointment starts exactly at or after 8:00
        if (startTime.isBefore(WORK_START_TIME)) {
            return "First appointment cannot start before 08:00";
        }

        // Check if appointment finishes before 22:00
        if (endTime.isAfter(WORK_END_TIME)) {
            return "Last appointment must finish before 22:00";
        }

        // Check duration
        if (duration != 2 && duration != 4) {
            return "Duration must be 2 or 4 hours";
        }

        // Check cleaner count
        if (cleanerCount < 1 || cleanerCount > 3) {
            return "Cleaner count must be 1, 2, or 3";
        }

        return null;
    }

    private List<Cleaner> filterByBreakTime(List<Cleaner> cleaners, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<Cleaner> filtered = new ArrayList<>();

        for (Cleaner cleaner : cleaners) {
            boolean hasBreak = true;
            List<Bookings> bookings = bookingRepository.findCleanerBookingsByDate(cleaner.getId(), date);

            for (Bookings booking : bookings) {
                // Check 30-minute break requirement
                LocalTime bookingEndWithBreak = booking.getEndTime().plusMinutes(30);
                LocalTime slotStartWithBreak = startTime.minusMinutes(30);

                // Check if new booking overlaps with existing booking + 30-minute break
                if (startTime.isBefore(bookingEndWithBreak) && endTime.isAfter(booking.getStartTime())) {
                    hasBreak = false;
                    break;
                }

                // Check if existing booking overlaps with new booking + 30-minute break
                if (booking.getStartTime().isBefore(endTime.plusMinutes(30)) &&
                        booking.getEndTime().isAfter(slotStartWithBreak)) {
                    hasBreak = false;
                    break;
                }
            }

            if (hasBreak) {
                filtered.add(cleaner);
            }
        }

        return filtered;
    }
}