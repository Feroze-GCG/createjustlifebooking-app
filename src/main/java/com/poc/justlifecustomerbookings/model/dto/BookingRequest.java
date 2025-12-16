package com.poc.justlifecustomerbookings.model.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

@Data
public class BookingRequest {

    @NotBlank(message = "Customer name is required")
    private String customerName;

    @Email(message = "Invalid email format")
    private String customerEmail;

    @NotBlank(message = "Customer phone is required")
    private String customerPhone;

    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime startTime;

    @NotNull(message = "Duration is required")
    @Min(value = 2, message = "Duration must be 2 or 4 hours")
    @Max(value = 4, message = "Duration must be 2 or 4 hours")
    private Integer duration; // 2 or 4 hours

    @NotNull(message = "Cleaner count is required")
    @Min(value = 1, message = "Cleaner count must be between 1 and 3")
    @Max(value = 3, message = "Cleaner count must be between 1 and 3")
    private Integer cleanerCount; // 1, 2, or 3

    private Long vehicleId; // Optional - can be null for availability check
}