package com.example.vms.model.dto;

import com.example.vms.model.enums.VehicleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateVehicleRequest(@NotBlank(message = "Vehicle number is required")
                                    @Size(max = 30)
                                    String vehicleNumber,

                                   @NotBlank(message = "Vehicle brand is required")
                                    @Size(max = 50)
                                    String brand,

                                   @NotBlank(message = "Vehicle model is required")
                                    @Size(max = 50)
                                    String model,

                                   VehicleStatus status) {
}
