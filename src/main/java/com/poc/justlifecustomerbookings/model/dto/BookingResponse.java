package com.poc.justlifecustomerbookings.model.dto;

import com.poc.justlifecustomerbookings.model.enums.BookingsStatus;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BookingResponse {
    private Long id;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private Integer cleanerCount;
    private BookingsStatus status;
    private VehicleDTO vehicle;
    private List<CleanerDTO> cleaners;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

