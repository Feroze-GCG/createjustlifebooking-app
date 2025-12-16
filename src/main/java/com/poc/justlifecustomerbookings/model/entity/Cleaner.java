package com.poc.justlifecustomerbookings.model.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cleaners")
public class Cleaner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @ManyToMany(mappedBy = "cleaners")
    private List<Bookings> bookings = new ArrayList<>();

    // Default constructor (required by JPA)
    public Cleaner() {}

    // Constructor with parameters
    public Cleaner(String name, String email, Vehicle vehicle) {
        this.name = name;
        this.email = email;
        this.vehicle = vehicle;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public List<Bookings> getBookings() { return bookings; }
    public void setBookings(List<Bookings> bookings) {
        this.bookings = bookings;
    }
}