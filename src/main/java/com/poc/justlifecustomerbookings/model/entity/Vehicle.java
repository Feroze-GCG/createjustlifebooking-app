package com.poc.justlifecustomerbookings.model.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String registrationNumber;
    private String driverName;

    @OneToMany(mappedBy = "vehicle")
    private List<Cleaner> cleaners = new ArrayList<>();

    // Default constructor (required by JPA)
    public Vehicle() {}

    // Constructor with parameters
    public Vehicle(String registrationNumber, String driverName) {
        this.registrationNumber = registrationNumber;
        this.driverName = driverName;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public List<Cleaner> getCleaners() { return cleaners; }
    public void setCleaners(List<Cleaner> cleaners) {
        this.cleaners = cleaners;
    }
}