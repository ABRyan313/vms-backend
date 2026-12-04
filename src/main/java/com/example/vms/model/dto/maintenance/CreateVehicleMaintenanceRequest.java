package com.example.vms.model.dto.maintenance;

import com.example.vms.model.enums.MaintenanceType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateVehicleMaintenanceRequest(

        @NotNull(message = "Service date is required")
        @PastOrPresent(message = "Service date cannot be in the future")
        LocalDate serviceDate,

        @NotNull(message = "Maintenance type is required")
        MaintenanceType maintenanceType,

        @NotNull(message = "Maintenance cost is required")
        @DecimalMin(value = "0.00", message = "Maintenance cost cannot be negative")
        @Digits(integer = 10, fraction = 2,
                message = "Cost must have at most 10 integer digits and 2 decimal places")
        BigDecimal cost,

        @NotBlank(message = "Workshop/vendor is required")
        @Size(max = 150, message = "Workshop/vendor cannot exceed 150 characters")
        String workshopVendor,

        @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
        String notes
) {
}
