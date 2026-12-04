package com.example.vms.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "driver_vehicle_assignments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_assignment_driver",
                        columnNames = "driver_id"
                ),
                @UniqueConstraint(
                        name = "uk_assignment_vehicle",
                        columnNames = "vehicle_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DriverVehicleAssignmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private DriverEntity driver;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private VehicleEntity vehicle;
}
