
package com.akashjadhav.fleetms.service;

import com.akashjadhav.fleetms.dto.VehicleRequest;
import com.akashjadhav.fleetms.model.Role;
import com.akashjadhav.fleetms.model.User;
import com.akashjadhav.fleetms.model.Vehicle;
import com.akashjadhav.fleetms.model.VehicleCategory;
import com.akashjadhav.fleetms.model.VehicleStatus;
import com.akashjadhav.fleetms.model.VendorProfile;
import com.akashjadhav.fleetms.repository.VehicleRepository;
import com.akashjadhav.fleetms.repository.VendorRepository;
import org.springframework.stereotype.Service;
import com.akashjadhav.fleetms.dto.VehicleResponse;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VendorRepository vendorRepository;

    public VehicleService(
            VehicleRepository vehicleRepository,
            VendorRepository vendorRepository) {
        this.vehicleRepository = vehicleRepository;
        this.vendorRepository = vendorRepository;
    }

    public Vehicle addVehicle(VehicleRequest request, User user) {

        if (user.getRole() != Role.VENDOR_ADMIN) {
            throw new RuntimeException(
                    "Only VENDOR_ADMIN can add vehicles!");
        }

        VendorProfile vendor = vendorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Vendor profile not found for logged-in user!"));

        Vehicle vehicle = new Vehicle();

        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setLicensePlate(request.getLicensePlate());
        vehicle.setCategory(request.getCategory());
        vehicle.setHourlyRate(request.getHourlyRate());
        vehicle.setDailyRate(request.getDailyRate());
        vehicle.setMonthlyRate(request.getMonthlyRate());
        vehicle.setRequiresDriver(request.isRequiresDriver());
        vehicle.setDriverName(request.getDriverName());
        vehicle.setDriverPhone(request.getDriverPhone());
        vehicle.setVendorProfile(vendor);

        return vehicleRepository.save(vehicle);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public List<Vehicle> getVehiclesByCategory(VehicleCategory category) {
        return vehicleRepository.findByCategory(category);
    }

    public List<Vehicle> getVehiclesByStatus(VehicleStatus status) {
        return vehicleRepository.findByStatus(status);
    }

    public Vehicle updateVehicleStatus(Long id, VehicleStatus status, User user) {

        if (user.getRole() != Role.VENDOR_ADMIN &&
                user.getRole() != Role.SYSTEM_ADMIN) {
            throw new RuntimeException("You are not authorized to update vehicle status!");
        }

        Vehicle vehicle;

        if (user.getRole() == Role.SYSTEM_ADMIN) {
            vehicle = vehicleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Vehicle not found!"));
        } else {
            vehicle = vehicleRepository
                    .findByIdAndVendorProfileUserId(id, user.getId())
                    .orElseThrow(() -> new RuntimeException(
                            "Vehicle not found or you do not own this vehicle!"
                    ));
        }

        vehicle.setStatus(status);

        return vehicleRepository.save(vehicle);
    }
    public VehicleResponse convertToResponse(Vehicle vehicle) {

        VehicleResponse response = new VehicleResponse();

        response.setId(vehicle.getId());
        response.setBrand(vehicle.getBrand());
        response.setModel(vehicle.getModel());
        response.setLicensePlate(vehicle.getLicensePlate());
        response.setCategory(vehicle.getCategory());
        response.setStatus(vehicle.getStatus());
        response.setHourlyRate(vehicle.getHourlyRate());
        response.setDailyRate(vehicle.getDailyRate());
        response.setMonthlyRate(vehicle.getMonthlyRate());
        response.setRequiresDriver(vehicle.isRequiresDriver());
        response.setDriverName(vehicle.getDriverName());
        response.setDriverPhone(vehicle.getDriverPhone());
        response.setVendorBusinessName(
                vehicle.getVendorProfile().getBusinessName()
        );

        return response;
    }
}
