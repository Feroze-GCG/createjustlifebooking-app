package com.poc.justlifecustomerbookings.contoller;

import com.poc.justlifecustomerbookings.model.entity.Bookings;
import com.poc.justlifecustomerbookings.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "API for managing cleaning service bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    @Operation(
            summary = "Create a new booking",
            description = "Creates a booking for cleaning service with specified parameters"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Booking created successfully",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid parameters or no availability",
                    content = @Content
            )
    })
    public Map<String, Object> createBooking(
            @Parameter(
                    description = "Customer's full name",
                    example = "John Smith",
                    required = true
            )
            @RequestParam("customerName") String customerName,

            @Parameter(
                    description = "Customer's email address",
                    example = "john.smith@example.com",
                    required = true
            )
            @RequestParam("customerEmail") String customerEmail,

            @Parameter(
                    description = "Customer's phone number",
                    example = "+1234567890",
                    required = true
            )
            @RequestParam("customerPhone") String customerPhone,

            @Parameter(
                    description = "Date for the service (format: yyyy-MM-dd)",
                    example = "2024-01-15",
                    required = true
            )
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,

            @Parameter(
                    description = "Start time (format: HH:mm)",
                    example = "10:00",
                    required = true
            )
            @RequestParam("time") @DateTimeFormat(pattern = "HH:mm") LocalTime time,

            @Parameter(
                    description = "Duration in hours (2 or 4)",
                    example = "2",
                    required = true
            )
            @RequestParam("duration") int duration,

            @Parameter(
                    description = "Number of cleaners needed (1-3)",
                    example = "2",
                    required = true
            )
            @RequestParam("cleanerCount") int cleanerCount,

            @Parameter(
                    description = "ID of the vehicle to use",
                    example = "1",
                    required = true
            )
            @RequestParam("vehicleId") Long vehicleId) {

        return bookingService.createBooking(customerName, customerEmail, customerPhone,
                date, time, duration, cleanerCount, vehicleId);
    }

    @GetMapping
    @Operation(
            summary = "Get all bookings",
            description = "Returns a list of all bookings in the system"
    )
    public List<Bookings> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get booking by ID",
            description = "Returns details of a specific booking"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Booking found",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Booking not found",
                    content = @Content
            )
    })
    public Bookings getBooking(
            @Parameter(
                    description = "Booking ID",
                    example = "1",
                    required = true
            )
            @PathVariable("id") Long id) {
        return bookingService.getBookingById(id);
    }

    @GetMapping("/customer/{email}")
    @Operation(
            summary = "Get bookings by customer email",
            description = "Returns all bookings for a specific customer"
    )
    public List<Bookings> getBookingsByCustomer(
            @Parameter(
                    description = "Customer email address",
                    example = "john.smith@example.com",
                    required = true
            )
            @PathVariable("email") String email) {
        return bookingService.getBookingsByCustomer(email);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a booking",
            description = "Updates the date, time, duration, or cleaner count of an existing booking"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Booking updated successfully",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid parameters or no availability for new time",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Booking not found",
                    content = @Content
            )
    })
    public Map<String, Object> updateBooking(
            @Parameter(
                    description = "Booking ID to update",
                    example = "1",
                    required = true
            )
            @PathVariable("id") Long bookingId,

            @Parameter(
                    description = "New date for the service (optional)",
                    example = "2024-01-16"
            )
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate newDate,

            @Parameter(
                    description = "New start time (optional)",
                    example = "14:00"
            )
            @RequestParam(value = "time", required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime newStartTime,

            @Parameter(
                    description = "New duration (optional, 2 or 4)",
                    example = "4"
            )
            @RequestParam(value = "duration", required = false) Integer newDuration,

            @Parameter(
                    description = "New cleaner count (optional, 1-3)",
                    example = "3"
            )
            @RequestParam(value = "cleanerCount", required = false) Integer newCleanerCount) {

        return bookingService.updateBooking(bookingId, newDate, newStartTime, newDuration, newCleanerCount);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Cancel a booking",
            description = "Cancels an existing booking and frees up the time slot"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Booking cancelled successfully",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Booking not found",
                    content = @Content
            )
    })
    public Map<String, Object> cancelBooking(
            @Parameter(
                    description = "Booking ID to cancel",
                    example = "1",
                    required = true
            )
            @PathVariable("id") Long bookingId) {
        return bookingService.cancelBooking(bookingId);
    }
}