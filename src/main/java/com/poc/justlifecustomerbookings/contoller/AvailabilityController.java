package com.poc.justlifecustomerbookings.contoller;

import com.poc.justlifecustomerbookings.service.AvailabilityService;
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
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Availability", description = "API for checking cleaning service availability")
public class AvailabilityController {

    @Autowired
    private AvailabilityService availabilityService;

    @GetMapping("/availability/{date}")
    @Operation(
            summary = "Check availability for a full day",
            description = "Returns all available time slots for a specific date"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved availability",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid date format",
                    content = @Content
            )
    })
    public Map<String, Object> getDayAvailability(
            @Parameter(
                    description = "Date to check availability (format: yyyy-MM-dd)",
                    example = "2024-01-15",
                    required = true
            )
            @PathVariable("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return availabilityService.checkAvailability(date, null, null, null);
    }

    @GetMapping("/availability")
    @Operation(
            summary = "Check specific time availability",
            description = "Returns available cleaners for a specific date, time, and duration"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully checked availability",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid parameters or outside working hours",
                    content = @Content
            )
    })
    public Map<String, Object> checkSpecificAvailability(
            @Parameter(
                    description = "Date for the appointment (format: yyyy-MM-dd)",
                    example = "2024-01-15",
                    required = true
            )
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,

            @Parameter(
                    description = "Start time for the appointment (format: HH:mm)",
                    example = "10:00",
                    required = true
            )
            @RequestParam(value = "time", required = false)
            @DateTimeFormat(pattern = "HH:mm")
            // Was incorrectly using date-time format
            String time,


            @Parameter(
                    description = "Duration in hours (must be 2 or 4)",
                    example = "2",
                    required = true
            )
            @RequestParam("duration") Integer duration,

            @Parameter(
                    description = "Number of cleaners required (optional, 1-3)",
                    example = "2"
            )
            @RequestParam(value = "cleaners", required = false) Integer cleanerCount) {
        LocalTime localTime = null;
        if (time != null && !time.isEmpty()) {
            localTime = LocalTime.parse(time);
        }
        return availabilityService.checkAvailability(date, localTime, duration, cleanerCount);
    }
}