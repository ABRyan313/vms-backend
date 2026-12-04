package com.example.vms.model.domain;

import com.example.vms.model.enums.DriverStatus;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Driver {

    private Long id;
    private String name;
    private String phone;
    private String email;
    private String licenseNumber;
    private LocalDate licenseExpiryDate;
    private String address;
    private DriverStatus status;
}
