package com.poc.justlifecustomerbookings.repository;

import com.poc.justlifecustomerbookings.model.entity.BookingCleaner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingCleanerRepository extends JpaRepository<BookingCleaner, Long> {
}