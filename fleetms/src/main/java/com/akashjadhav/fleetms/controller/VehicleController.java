package com.akashjadhav.fleetms.controller;

import com.akashjadhav.fleetms.dto.VehicleRequest;
import com.akashjadhav.fleetms.dto.VehicleResponse;
import com.akashjadhav.fleetms.model.User;
import com.akashjadhav.fleetms.model.Vehicle;
import com.akashjadhav.fleetms.model.VehicleCategory;
import com.akashjadhav.fleetms.model.VehicleStatus;
import com.akashjadhav.fleetms.service.VehicleService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<VehicleResponse> addVehicle(
            @RequestBody VehicleRequest request,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        Vehicle vehicle = vehicleService.addVehicle(request, currentUser);

        return new ResponseEntity<>(
                vehicleService.convertToResponse(vehicle),
                HttpStatus.CREATED
        );
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {

        List<VehicleResponse> vehicles = vehicleService.getAllVehicles()
                .stream()
                .map(vehicleService::convertToResponse)
                .toList();

        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByCategory(
            @PathVariable VehicleCategory category) {

        List<VehicleResponse> vehicles = vehicleService
                .getVehiclesByCategory(category)
                .stream()
                .map(vehicleService::convertToResponse)
                .toList();

        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByStatus(
            @PathVariable VehicleStatus status) {

        List<VehicleResponse> vehicles = vehicleService
                .getVehiclesByStatus(status)
                .stream()
                .map(vehicleService::convertToResponse)
                .toList();

        return ResponseEntity.ok(vehicles);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<VehicleResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam VehicleStatus status,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        Vehicle vehicle = vehicleService.updateVehicleStatus(
                id,
                status,
                currentUser
        );

        return ResponseEntity.ok(
                vehicleService.convertToResponse(vehicle)
        );
    }
}