package com.poc.justlifecustomerbookings.model.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Data
public class AvailabilityResponse {
    private LocalDate date;
    private Map<String, List<TimeSlotDTO>> availabilityByVehicle;
    private List<CleanerAvailabilityDTO> detailedAvailability;
}

