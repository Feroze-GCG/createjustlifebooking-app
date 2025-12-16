package com.poc.justlifecustomerbookings.contoller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class mainController {

    @GetMapping("/")
    public String home() {
        return "Cleaning Service Booking API is running!\n" +
                "Endpoints:\n" +
                "GET  /api/availability/{date} - Check availability for a day\n" +
                "GET  /api/availability?date=2024-01-15&time=10:00&duration=2 - Check specific time\n" +
                "POST /api/bookings - Create booking (params: customerName, customerEmail, customerPhone, date, time, duration, cleanerCount, vehicleId)\n" +
                "GET  /api/bookings - Get all bookings\n" +
                "GET  /api/bookings/{id} - Get booking by ID\n" +
                "PUT  /api/bookings/{id} - Update booking\n" +
                "DELETE /api/bookings/{id} - Cancel booking";
    }
}