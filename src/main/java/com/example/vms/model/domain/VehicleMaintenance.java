package com.example.vms.model.domain;

import com.example.vms.model.enums.MaintenanceType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VehicleMaintenance {

    private Long id;
    private Long vehicleId;
    private LocalDate serviceDate;
    private MaintenanceType maintenanceType;
    private BigDecimal cost;
    private String workshopVendor;
    private String notes;
}
