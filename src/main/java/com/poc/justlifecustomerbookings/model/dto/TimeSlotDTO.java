package com.poc.justlifecustomerbookings.model.dto;

import lombok.Data;
import java.time.LocalTime;

@Data
public class TimeSlotDTO {
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean available;
    private Integer availableCleanerCount;
}