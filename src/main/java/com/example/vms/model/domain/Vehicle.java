package com.example.vms.model.domain;

import com.example.vms.model.enums.VehicleStatus;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Vehicle {

    private Long id;
    private String vehicleNumber;
    private String brand;
    private String model;
    private VehicleStatus status;
}
