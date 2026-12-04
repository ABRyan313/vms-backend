package com.example.vms.restController;

import com.example.vms.model.domain.VehicleMaintenance;
import com.example.vms.model.dto.maintenance.CreateVehicleMaintenanceRequest;
import com.example.vms.model.dto.maintenance.UpdateVehicleMaintenanceRequest;
import com.example.vms.service.VehicleMaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Exposes REST endpoints for vehicle maintenance records and history.
 */
@Validated
@Tag(
        name = "Vehicle Maintenance Resource",
        description = "API for recording and managing vehicle maintenance history"
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/vehicles/{vehicleId}/maintenance")
public class VehicleMaintenanceController {

    private final VehicleMaintenanceService maintenanceService;

    @Operation(summary = "Record maintenance for a vehicle")
    @PostMapping
    public ResponseEntity<Long> createMaintenance(
            @Positive @PathVariable Long vehicleId,
            @Valid @RequestBody CreateVehicleMaintenanceRequest request
    ) {
        Long recordId = maintenanceService.create(vehicleId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(recordId);
    }

    @Operation(summary = "Get maintenance history for a vehicle")
    @GetMapping
    public ResponseEntity<List<VehicleMaintenance>> getMaintenanceHistory(
            @Positive @PathVariable Long vehicleId
    ) {
        return ResponseEntity.ok(
                maintenanceService.getHistory(vehicleId)
        );
    }

    @Operation(summary = "Get a maintenance record by ID")
    @GetMapping("/{recordId}")
    public ResponseEntity<VehicleMaintenance> getMaintenanceRecord(
            @Positive @PathVariable Long vehicleId,
            @Positive @PathVariable Long recordId
    ) {
        return ResponseEntity.ok(
                maintenanceService.getById(vehicleId, recordId)
        );
    }

    @Operation(summary = "Update a vehicle maintenance record")
    @PutMapping("/{recordId}")
    public ResponseEntity<VehicleMaintenance> updateMaintenance(
            @Positive @PathVariable Long vehicleId,
            @Positive @PathVariable Long recordId,
            @Valid @RequestBody UpdateVehicleMaintenanceRequest request
    ) {
        return ResponseEntity.ok(
                maintenanceService.update(vehicleId, recordId, request)
        );
    }

    @Operation(summary = "Delete a vehicle maintenance record")
    @DeleteMapping("/{recordId}")
    public ResponseEntity<Void> deleteMaintenance(
            @Positive @PathVariable Long vehicleId,
            @Positive @PathVariable Long recordId
    ) {
        maintenanceService.delete(vehicleId, recordId);
        return ResponseEntity.noContent().build();
    }
}
