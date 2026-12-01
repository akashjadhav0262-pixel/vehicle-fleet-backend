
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

    List<Booking> findByStatusAndStartTimeLessThanEqualAndEndTimeGreaterThan(
            BookingStatus status,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    List<Booking> findByStatusAndEndTimeLessThanEqual(
            BookingStatus status,
            LocalDateTime endTime
    );
}
