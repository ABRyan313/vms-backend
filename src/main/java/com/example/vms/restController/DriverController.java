package com.example.vms.restController;

import com.example.vms.model.domain.Driver;
import com.example.vms.model.dto.driver.CreateDriverRequest;
import com.example.vms.model.dto.driver.UpdateDriverRequest;
import com.example.vms.model.enums.DriverStatus;
import com.example.vms.service.DriverService;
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

@Tag(name = "Driver Resource", description = "API for managing drivers")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService driverService;

    @Operation(
            summary = "Get all drivers",
            description = "Retrieve drivers with optional name, license number and status filters, sorting and pagination."
    )
    @GetMapping
    public ResponseEntity<Page<Driver>> getAllDrivers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String licenseNumber,
            @RequestParam(required = false) DriverStatus status,
            @ParameterObject
            @PageableDefault(page = 0, size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(
                driverService.getAll(pageable, name, licenseNumber, status)
        );
    }

    @Operation(summary = "Create a driver")
    @PostMapping
    public ResponseEntity<Long> createDriver(
            @Valid @RequestBody CreateDriverRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(driverService.create(request));
    }

    @Operation(summary = "Get a driver by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Driver> getDriver(
            @Positive(message = "Driver ID must be positive")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(driverService.getById(id));
    }

    @Operation(summary = "Update a driver by ID")
    @PutMapping("/{id}")
    public ResponseEntity<Driver> updateDriver(
            @Positive(message = "Driver ID must be positive")
            @PathVariable Long id,
            @Valid @RequestBody UpdateDriverRequest request
    ) {
        return ResponseEntity.ok(driverService.update(id, request));
    }

    @Operation(summary = "Delete a driver by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(
            @Positive(message = "Driver ID must be positive")
            @PathVariable Long id
    ) {
        driverService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
