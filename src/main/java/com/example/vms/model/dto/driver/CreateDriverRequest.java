package com.example.vms.model.dto.driver;

import com.example.vms.model.enums.DriverStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateDriverRequest(
        @NotBlank(message = "Driver name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Driver phone is required")
        @Size(max = 20)
        String phone,

        @Email(message = "Email must be valid")
        @Size(max = 150)
        String email,

        @NotBlank(message = "License number is required")
        @Size(max = 50)
        String licenseNumber,

        @NotNull(message = "License expiry date is required")
        LocalDate licenseExpiryDate,

        @Size(max = 500)
        String address,

        DriverStatus status
) {
}
