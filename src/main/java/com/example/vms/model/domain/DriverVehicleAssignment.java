package com.example.vms.model.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DriverVehicleAssignment {

    private Long id;
    private Long driverId;
    private Long vehicleId;
}
