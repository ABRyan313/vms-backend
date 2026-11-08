package com.example.vms.model.domain;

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
}
