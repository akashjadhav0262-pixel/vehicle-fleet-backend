
package com.akashjadhav.fleetms.service;

import com.akashjadhav.fleetms.model.Booking;
import com.akashjadhav.fleetms.model.BookingStatus;
import com.akashjadhav.fleetms.model.Vehicle;
import com.akashjadhav.fleetms.model.VehicleStatus;
import com.akashjadhav.fleetms.repository.BookingRepository;
import com.akashjadhav.fleetms.repository.VehicleRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BookingAvailabilityScheduler {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Scheduled(fixedRate = 30000)
    @Transactional
    public void updateVehicleAvailability() {

        LocalDateTime now = LocalDateTime.now();

        System.out.println("====================================");
        System.out.println("SCHEDULER RUNNING AT: " + now);

        // Step 1: Find bookings whose rental periods have ended.
        List<Booking> completedBookings =
                bookingRepository.findByStatusAndEndTimeLessThanEqual(
                        BookingStatus.CONFIRMED, now);

        System.out.println("COMPLETED BOOKINGS FOUND: "
                + completedBookings.size());

        for (Booking booking : completedBookings) {

            booking.setStatus(BookingStatus.COMPLETED);
            bookingRepository.save(booking);

            System.out.println("BOOKING COMPLETED: " + booking.getId());
        }

        // Step 2: Find bookings currently in progress.
        List<Booking> activeBookings =
                bookingRepository.findByStatusAndStartTimeLessThanEqualAndEndTimeGreaterThan(
                        BookingStatus.CONFIRMED, now, now);

        System.out.println("ACTIVE BOOKINGS FOUND: "
                + activeBookings.size());

        Set<Long> activeVehicleIds = new HashSet<>();

        for (Booking booking : activeBookings) {

            Vehicle vehicle = booking.getVehicle();
            activeVehicleIds.add(vehicle.getId());

            if (vehicle.getStatus() != VehicleStatus.MAINTENANCE) {
                vehicle.setStatus(VehicleStatus.RENTED);
                vehicleRepository.save(vehicle);

                System.out.println("VEHICLE MARKED RENTED: "
                        + vehicle.getId());
            }
        }

        // Step 3: Restore availability for vehicles without active rentals.
        for (Booking booking : completedBookings) {

            Vehicle vehicle = booking.getVehicle();

            if (vehicle.getStatus() == VehicleStatus.RENTED
                    && !activeVehicleIds.contains(vehicle.getId())) {

                vehicle.setStatus(VehicleStatus.AVAILABLE);
                vehicleRepository.save(vehicle);

                System.out.println("VEHICLE MARKED AVAILABLE: "
                        + vehicle.getId());
            }
        }

        System.out.println("SCHEDULER EXECUTION COMPLETED");
        System.out.println("====================================");
    }
}
