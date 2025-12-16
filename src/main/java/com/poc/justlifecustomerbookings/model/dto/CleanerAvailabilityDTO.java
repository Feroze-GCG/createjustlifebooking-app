package com.poc.justlifecustomerbookings.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class CleanerAvailabilityDTO {
    private Long cleanerId;
    private String cleanerName;
    private Long vehicleId;
    private String vehicleRegistration;
    private List<TimeSlotDTO> availableSlots;
}