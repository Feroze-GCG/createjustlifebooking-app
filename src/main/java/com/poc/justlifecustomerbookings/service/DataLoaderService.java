package com.poc.justlifecustomerbookings.service;

import com.poc.justlifecustomerbookings.model.entity.Vehicle;
import com.poc.justlifecustomerbookings.model.entity.Cleaner;
import com.poc.justlifecustomerbookings.repository.VehicleRepo;
import com.poc.justlifecustomerbookings.repository.CleanerRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

@Service
public class DataLoaderService implements CommandLineRunner {

    @Autowired
    private VehicleRepo vehicleRepository;

    @Autowired
    private CleanerRepo cleanerRepository;

    @Override
    public void run(String... args) throws Exception {
        // Check if data already exists
        if (vehicleRepository.count() == 0) {
            createSampleData();
        }
    }

    private void createSampleData() {
        System.out.println("Creating sample data...");

        // Create 5 vehicles
        String[] vehicleRegs = {"VH-001", "VH-002", "VH-003", "VH-004", "VH-005"};
        String[] driverNames = {"John Driver", "Mike Wilson", "Sarah Johnson", "David Brown", "Emma Davis"};

        for (int i = 0; i < 5; i++) {
            Vehicle vehicle = new Vehicle();
            vehicle.setRegistrationNumber(vehicleRegs[i]);
            vehicle.setDriverName(driverNames[i]);
            vehicle = vehicleRepository.save(vehicle);

            // Create 5 cleaners for each vehicle
            for (int j = 1; j <= 5; j++) {
                String cleanerNum = String.valueOf((i * 5) + j);
                Cleaner cleaner = new Cleaner();
                cleaner.setName("Cleaner " + cleanerNum);
                cleaner.setEmail("cleaner" + cleanerNum + "@justlife.com");
                cleaner.setVehicle(vehicle);
                cleanerRepository.save(cleaner);
            }
        }

        System.out.println("Sample data created successfully");
    }
}