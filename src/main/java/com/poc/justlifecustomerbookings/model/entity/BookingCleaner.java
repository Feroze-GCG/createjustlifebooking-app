package com.poc.justlifecustomerbookings.model.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "booking_cleaners")
@Data
public class BookingCleaner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Bookings booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cleaner_id")
    private Cleaner cleaner;
}