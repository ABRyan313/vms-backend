package com.example.vms.RestController;

import com.example.vms.model.domain.Vehicle;
import com.example.vms.model.dto.CreateVehicleRequest;
import com.example.vms.model.dto.UpdateVehicleRequest;
import com.example.vms.service.VehicleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/Vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<List<Vehicle>> getAllVehicles(
            @ParameterObject Pageable pageable) {

        return ResponseEntity.ok(vehicleService.getAll(pageable));
    }



    @PostMapping
    public ResponseEntity<Long> createVehicle(
            @Valid @RequestBody CreateVehicleRequest request) {

        Long vehicleId = vehicleService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleId);
    }


    @GetMapping("/{id}")
    public ResponseEntity<Vehicle> getVehicle(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long id) {

        Vehicle vehicle = vehicleService.getById(id);

        return ResponseEntity.ok(vehicle);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vehicle> updateVehicle(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long id,
            @Valid @RequestBody UpdateVehicleRequest request) {

        Vehicle updatedVehicle = vehicleService.update(id, request);
        return ResponseEntity.ok(updatedVehicle);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long id) {

        vehicleService.delete(id);

        return ResponseEntity.noContent().build();
    }
}