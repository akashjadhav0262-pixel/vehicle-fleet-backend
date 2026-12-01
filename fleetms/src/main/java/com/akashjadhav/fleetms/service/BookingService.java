
package com.akashjadhav.fleetms.service;

import com.akashjadhav.fleetms.dto.BookingRequest;
import com.akashjadhav.fleetms.exception.BookingConflictException;
import com.akashjadhav.fleetms.model.Booking;
import com.akashjadhav.fleetms.model.BookingStatus;
import com.akashjadhav.fleetms.model.User;
import com.akashjadhav.fleetms.model.Vehicle;
import com.akashjadhav.fleetms.model.VehicleStatus;
import com.akashjadhav.fleetms.repository.BookingRepository;
import com.akashjadhav.fleetms.repository.VehicleRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    // Create a new booking.
    @Transactional
    public Booking createBooking(BookingRequest request, User customer) {

        if (request == null || request.getVehicleId() == null ||
                request.getStartTime() == null || request.getEndTime() == null) {
            throw new IllegalArgumentException("Booking details are required.");
        }

        LocalDateTime startTime = request.getStartTime();
        LocalDateTime endTime = request.getEndTime();

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Booking start time cannot be in the past.");
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time.");
        }

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Vehicle not found with ID: " + request.getVehicleId()));

        if (vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            throw new IllegalArgumentException(
                    "This vehicle is currently under maintenance.");
        }

        List<BookingStatus> activeStatuses =
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

        boolean overlappingBooking = bookingRepository.existsOverlappingBooking(
                vehicle.getId(), startTime, endTime, activeStatuses);

        if (overlappingBooking) {
            throw new BookingConflictException(
                    "This vehicle is already booked for the selected time period.");
        }

        Duration duration = Duration.between(startTime, endTime);
        long hours = duration.toHours();

        if (hours <= 0) {
            throw new IllegalArgumentException(
                    "Booking duration must be at least one hour.");
        }

        BigDecimal totalPrice;

        if (hours >= 24) {

            long days = hours / 24;
            long remainingHours = hours % 24;

            BigDecimal dailyCost =
                    vehicle.getDailyRate().multiply(BigDecimal.valueOf(days));

            BigDecimal hourlyCost =
                    vehicle.getHourlyRate().multiply(BigDecimal.valueOf(remainingHours));

            totalPrice = dailyCost.add(hourlyCost);

        } else {

            totalPrice =
                    vehicle.getHourlyRate().multiply(BigDecimal.valueOf(hours));
        }

        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setVehicle(vehicle);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setTotalPrice(totalPrice);
        booking.setStatus(BookingStatus.PENDING);

        return bookingRepository.save(booking);
    }

    // Get all bookings based on user role.
    public List<Booking> getAllBookings() {

        User currentUser = getCurrentUser();

        if (hasRole("SYSTEM_ADMIN")) {
            return bookingRepository.findAll();
        }

        if (hasRole("VENDOR_ADMIN")) {
            return bookingRepository.findAll().stream()
                    .filter(booking ->
                            booking.getVehicle()
                                    .getVendorProfile()
                                    .getUser()
                                    .getId()
                                    .equals(currentUser.getId()))
                    .toList();
        }

        throw new AccessDeniedException(
                "You are not authorized to view all bookings.");
    }

    // Get bookings belonging to a specific customer.
    public List<Booking> getBookingsByCustomer(Long customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    // Get filtered booking history based on user role.
    public List<Booking> getFilteredBookings(
            BookingStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        User currentUser = getCurrentUser();

        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date.");
        }

        if (hasRole("SYSTEM_ADMIN")) {

            return bookingRepository.findAllBookingsFiltered(
                    status, startDate, endDate);
        }

        if (hasRole("VENDOR_ADMIN")) {

            return bookingRepository.findVendorBookingsFiltered(
                    currentUser.getId(), status, startDate, endDate);
        }

        if (hasRole("CUSTOMER")) {

            return bookingRepository.findCustomerBookingsFiltered(
                    currentUser.getId(), status, startDate, endDate);
        }

        throw new AccessDeniedException(
                "You are not authorized to view booking history.");
    }

    // Update booking status.
    @Transactional
    public Booking updateBookingStatus(Long bookingId, BookingStatus status) {

        User currentUser = getCurrentUser();

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Booking not found with ID: " + bookingId));

        if (!hasRole("VENDOR_ADMIN") && !hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException(
                    "You are not authorized to update booking status.");
        }

        if (hasRole("VENDOR_ADMIN") &&
                !isOwnVehicleBooking(booking, currentUser)) {
            throw new AccessDeniedException(
                    "You cannot update another vendor's booking.");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending bookings can be confirmed or rejected.");
        }

        if (status != BookingStatus.CONFIRMED &&
                status != BookingStatus.REJECTED) {
            throw new IllegalArgumentException(
                    "Vendors and admins can only confirm or reject pending bookings.");
        }

        if (status == BookingStatus.CONFIRMED &&
                booking.getVehicle().getStatus() == VehicleStatus.MAINTENANCE) {
            throw new IllegalArgumentException(
                    "A vehicle under maintenance cannot be booked.");
        }

        booking.setStatus(status);

        return bookingRepository.save(booking);
    }

    // Cancel a booking.
    @Transactional
    public Booking cancelBooking(Long bookingId, User currentUser) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Booking not found with ID: " + bookingId));

        boolean isAdmin = hasRole("SYSTEM_ADMIN");

        boolean isCustomer =
                hasRole("CUSTOMER") &&
                        booking.getCustomer().getId() == currentUser.getId();

        boolean isVendor =
                hasRole("VENDOR_ADMIN") &&
                        isOwnVehicleBooking(booking, currentUser);

        if (!isAdmin && !isCustomer && !isVendor) {
            throw new AccessDeniedException(
                    "You are not authorized to cancel this booking.");
        }

        if (booking.getStatus() != BookingStatus.PENDING &&
                booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only pending or confirmed bookings can be cancelled.");
        }

        if (!LocalDateTime.now().isBefore(booking.getStartTime())) {
            throw new IllegalArgumentException(
                    "A booking cannot be cancelled after its rental period has started.");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        return bookingRepository.save(booking);
    }

    // Check whether a booking belongs to the current vendor.
    private boolean isOwnVehicleBooking(Booking booking, User user) {

        return booking.getVehicle()
                .getVendorProfile()
                .getUser()
                .getId()
                .equals(user.getId());
    }

    // Get currently authenticated user.
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !(authentication.getPrincipal() instanceof User)) {
            throw new AccessDeniedException(
                    "User is not authenticated.");
        }

        return (User) authentication.getPrincipal();
    }

    // Check user role.
    private boolean hasRole(String role) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_" + role));
    }
}
