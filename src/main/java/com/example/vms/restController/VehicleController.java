package com.example.vms.restController;

import com.example.vms.model.domain.Vehicle;
import com.example.vms.model.dto.CreateVehicleRequest;
import com.example.vms.model.dto.UpdateVehicleRequest;
import com.example.vms.model.enums.VehicleStatus;
import com.example.vms.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/**
 * Exposes REST endpoints for vehicle management.
 */
@Tag(name = "Vehicle Resource", description = "API for managing Vehicles")
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    @Operation( summary = "Get all Vehicles",
            description = "Retrieve vehicles with optional filtering, sorting and pagination.")
    @GetMapping
    public ResponseEntity<Page<Vehicle>> getAllVehicles(
            @RequestParam(required = false)
            String vehicleNumber,

            @RequestParam(required = false)
            String brand,

            @RequestParam(required = false)
            String model,

            @RequestParam(required = false)
            VehicleStatus status,

            @ParameterObject
            @PageableDefault(page = 0, size = 10)
            Pageable pageable) {

        return ResponseEntity.ok(
                vehicleService.getAll(
                        pageable,
                        vehicleNumber,
                        brand,
                        model,
                        status
                )
        );
    }


    @Operation(summary = "Create a new Vehicle")
    @PostMapping
    public ResponseEntity<Long> createVehicle(
            @Valid @RequestBody CreateVehicleRequest request) {

        Long vehicleId = vehicleService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleId);
    }

    @Operation(summary = "Get a Vehicle by id")
    @GetMapping("/{id}")
    public ResponseEntity<Vehicle> getVehicle(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long id) {

        Vehicle vehicle = vehicleService.getById(id);

        return ResponseEntity.ok(vehicle);
    }


    @Operation(summary = "Update a Vehicle by id")
    @PutMapping("/{id}")
    public ResponseEntity<Vehicle> updateVehicle(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long id,
            @Valid @RequestBody UpdateVehicleRequest request) {

        Vehicle updatedVehicle = vehicleService.update(id, request);
        return ResponseEntity.ok(updatedVehicle);
    }


    @Operation(summary = "Delete a Vehicle by id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long id) {

        vehicleService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
