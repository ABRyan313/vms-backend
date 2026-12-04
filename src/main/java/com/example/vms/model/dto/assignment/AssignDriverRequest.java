package com.example.vms.model.dto.assignment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignDriverRequest(
        @NotNull(message = "Driver ID is required")
        @Positive(message = "Driver ID must be positive")
        Long driverId
) {
}
