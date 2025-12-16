package com.poc.justlifecustomerbookings.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AvailabilityRequest {

    @NotNull(message = "Date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @JsonFormat(pattern = "HH:mm")
    private String startTime; // Optional

    private Integer duration; // Optional (2 or 4)

    private Integer cleanerCount; // Optional (1, 2, or 3)
}