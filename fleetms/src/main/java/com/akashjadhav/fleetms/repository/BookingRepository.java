
package com.akashjadhav.fleetms.repository;

import com.akashjadhav.fleetms.model.Booking;
import com.akashjadhav.fleetms.model.BookingStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findByVehicleId(Long vehicleId);

    // Check whether a vehicle has an overlapping booking.
    @Query("""
        SELECT COUNT(b) > 0
        FROM Booking b
        WHERE b.vehicle.id = :vehicleId
        AND b.status IN :statuses
        AND b.startTime < :endTime
        AND b.endTime > :startTime
    """)
    boolean existsOverlappingBooking(
            @Param("vehicleId") Long vehicleId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("statuses") List<BookingStatus> statuses
    );

    // Find currently active confirmed bookings.
    List<Booking> findByStatusAndStartTimeLessThanEqualAndEndTimeGreaterThan(
            BookingStatus status,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    // Find confirmed bookings whose rental period has ended.
    List<Booking> findByStatusAndEndTimeLessThanEqual(
            BookingStatus status,
            LocalDateTime endTime
    );

    // Customer booking history with optional filters.
    @Query("""
        SELECT b FROM Booking b
        WHERE b.customer.id = :customerId
        AND (:status IS NULL OR b.status = :status)
        AND (:startDate IS NULL OR b.startTime >= :startDate)
        AND (:endDate IS NULL OR b.startTime <= :endDate)
        ORDER BY b.createdAt DESC
    """)
    List<Booking> findCustomerBookingsFiltered(
            @Param("customerId") Long customerId,
            @Param("status") BookingStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Vendor booking history with optional filters.
    @Query("""
        SELECT b FROM Booking b
        WHERE b.vehicle.vendorProfile.user.id = :vendorUserId
        AND (:status IS NULL OR b.status = :status)
        AND (:startDate IS NULL OR b.startTime >= :startDate)
        AND (:endDate IS NULL OR b.startTime <= :endDate)
        ORDER BY b.createdAt DESC
    """)
    List<Booking> findVendorBookingsFiltered(
            @Param("vendorUserId") Long vendorUserId,
            @Param("status") BookingStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // System administrator booking history with optional filters.
    @Query("""
        SELECT b FROM Booking b
        WHERE (:status IS NULL OR b.status = :status)
        AND (:startDate IS NULL OR b.startTime >= :startDate)
        AND (:endDate IS NULL OR b.startTime <= :endDate)
        ORDER BY b.createdAt DESC
    """)
    List<Booking> findAllBookingsFiltered(
            @Param("status") BookingStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
