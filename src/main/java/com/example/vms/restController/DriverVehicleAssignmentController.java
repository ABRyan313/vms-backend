package com.example.vms.restController;

import com.example.vms.model.domain.Driver;
import com.example.vms.model.domain.DriverVehicleAssignment;
import com.example.vms.model.domain.Vehicle;
import com.example.vms.model.dto.assignment.AssignDriverRequest;
import com.example.vms.service.DriverVehicleAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Driver-Vehicle Assignment Resource",
        description = "API for assigning drivers to vehicles"
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class DriverVehicleAssignmentController {

    private final DriverVehicleAssignmentService assignmentService;

    @Operation(
            summary = "Assign or change a vehicle's driver",
            description = "Assigns the requested driver to the vehicle. Any previous assignment of that vehicle or driver is replaced."
    )
    @PutMapping("/vehicles/{vehicleId}/driver")
    public ResponseEntity<DriverVehicleAssignment> assignDriver(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long vehicleId,
            @Valid @RequestBody AssignDriverRequest request
    ) {
        return ResponseEntity.ok(
                assignmentService.assign(vehicleId, request.driverId())
        );
    }

    @Operation(summary = "Get the driver assigned to a vehicle")
    @GetMapping("/vehicles/{vehicleId}/driver")
    public ResponseEntity<Driver> getDriverByVehicle(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long vehicleId
    ) {
        return ResponseEntity.ok(
                assignmentService.getDriverByVehicleId(vehicleId)
        );
    }

    @Operation(summary = "Remove a vehicle's driver assignment")
    @DeleteMapping("/vehicles/{vehicleId}/driver")
    public ResponseEntity<Void> unassignDriver(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long vehicleId
    ) {
        assignmentService.unassign(vehicleId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get the vehicle assigned to a driver")
    @GetMapping("/drivers/{driverId}/vehicle")
    public ResponseEntity<Vehicle> getVehicleByDriver(
            @Positive(message = "Driver ID must be positive")
            @PathVariable Long driverId
    ) {
        return ResponseEntity.ok(
                assignmentService.getVehicleByDriverId(driverId)
        );
    }
}
