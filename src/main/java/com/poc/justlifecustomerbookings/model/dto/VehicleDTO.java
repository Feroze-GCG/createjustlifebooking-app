package com.poc.justlifecustomerbookings.model.dto;

import lombok.Data;

@Data
public class VehicleDTO {
    private Long id;
    private String registrationNumber;
    private String model;
    private String driverName;
}