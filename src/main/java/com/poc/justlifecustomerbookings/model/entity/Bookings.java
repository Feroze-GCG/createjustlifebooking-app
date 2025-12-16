package com.poc.justlifecustomerbookings.model.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
public class Bookings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;
    private String customerEmail;
    private String customerPhone;

    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int duration; // 2 or 4 hours
    private int cleanerCount; // 1, 2, or 3
    private String status = "CONFIRMED";

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @ManyToMany
    @JoinTable(
            name = "booking_cleaners",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "cleaner_id")
    )
    private List<Cleaner> cleaners = new ArrayList<>();

    private LocalDateTime createdAt;

    // Default constructor (required by JPA)
    public Bookings() {}

    // Constructor with parameters
    public Bookings(String customerName, String customerEmail, String customerPhone,
                   LocalDate bookingDate, LocalTime startTime, int duration,
                   int cleanerCount, Vehicle vehicle) {
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.duration = duration;
        this.endTime = startTime.plusHours(duration);
        this.cleanerCount = cleanerCount;
        this.vehicle = vehicle;
    }

    // Pre-save method
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
        if (duration > 0) {
            this.endTime = startTime.plusHours(duration);
        }
    }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public int getDuration() { return duration; }
    public void setDuration(int duration) {
        this.duration = duration;
        if (startTime != null) {
            this.endTime = startTime.plusHours(duration);
        }
    }

    public int getCleanerCount() { return cleanerCount; }
    public void setCleanerCount(int cleanerCount) {
        this.cleanerCount = cleanerCount;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
    }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public List<Cleaner> getCleaners() { return cleaners; }
    public void setCleaners(List<Cleaner> cleaners) {
        this.cleaners = cleaners;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}