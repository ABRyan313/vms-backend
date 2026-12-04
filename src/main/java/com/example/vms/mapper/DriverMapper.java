package com.example.vms.mapper;

import com.example.vms.model.domain.Driver;
import com.example.vms.model.dto.driver.CreateDriverRequest;
import com.example.vms.model.dto.driver.UpdateDriverRequest;
import com.example.vms.model.enums.DriverStatus;
import com.example.vms.persistence.entity.DriverEntity;
import org.springframework.stereotype.Component;

@Component
public class DriverMapper {

    public Driver entityToDomain(DriverEntity entity) {
        return new Driver(
                entity.getId(),
                entity.getName(),
                entity.getPhone(),
                entity.getEmail(),
                entity.getLicenseNumber(),
                entity.getLicenseExpiryDate(),
                entity.getAddress(),
                entity.getStatus()
        );
    }

    public DriverEntity createRequestToEntity(CreateDriverRequest request) {
        DriverEntity entity = new DriverEntity();
        entity.setName(normalizeRequired(request.name()));
        entity.setPhone(normalizeRequired(request.phone()));
        entity.setEmail(normalizeOptional(request.email()));
        entity.setLicenseNumber(normalizeRequired(request.licenseNumber()));
        entity.setLicenseExpiryDate(request.licenseExpiryDate());
        entity.setAddress(normalizeOptional(request.address()));
        entity.setStatus(request.status() == null ? DriverStatus.ACTIVE : request.status());
        return entity;
    }

    public void updateRequestToEntity(
            UpdateDriverRequest request,
            DriverEntity entity
    ) {
        entity.setName(normalizeRequired(request.name()));
        entity.setPhone(normalizeRequired(request.phone()));
        entity.setEmail(normalizeOptional(request.email()));
        entity.setLicenseNumber(normalizeRequired(request.licenseNumber()));
        entity.setLicenseExpiryDate(request.licenseExpiryDate());
        entity.setAddress(normalizeOptional(request.address()));

        if (request.status() != null) {
            entity.setStatus(request.status());
        }
    }

    private String normalizeRequired(String value) {
        return value.trim();
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
