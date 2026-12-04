package com.example.vms.service;

import com.example.vms.exception.custom.BadRequestException;
import com.example.vms.exception.custom.DuplicateResourceException;
import com.example.vms.exception.custom.NotFoundException;
import com.example.vms.mapper.DriverMapper;
import com.example.vms.model.domain.Driver;
import com.example.vms.model.dto.driver.CreateDriverRequest;
import com.example.vms.model.dto.driver.UpdateDriverRequest;
import com.example.vms.model.enums.DriverStatus;
import com.example.vms.persistence.entity.DriverEntity;
import com.example.vms.persistence.repository.DriverRepository;
import com.example.vms.persistence.repository.DriverVehicleAssignmentRepository;
import com.example.vms.persistence.specification.DriverSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final DriverVehicleAssignmentRepository assignmentRepository;
    private final DriverMapper driverMapper;

    @Transactional(readOnly = true)
    public Page<Driver> getAll(
            Pageable pageable,
            String name,
            String licenseNumber,
            DriverStatus status
    ) {
        var specification = DriverSpecification.withFilters(name, licenseNumber, status);
        return driverRepository.findAll(specification, pageable)
                .map(driverMapper::entityToDomain);
    }

    @Transactional
    public Long create(CreateDriverRequest request) {
        validateUniqueFields(request.licenseNumber(), request.phone(), null);

        DriverEntity entity = driverMapper.createRequestToEntity(request);
        return driverRepository.save(entity).getId();
    }

    @Transactional(readOnly = true)
    public Driver getById(Long id) {
        return driverMapper.entityToDomain(findEntityById(id));
    }

    @Transactional
    public Driver update(Long id, UpdateDriverRequest request) {
        DriverEntity entity = findEntityById(id);
        validateUniqueFields(request.licenseNumber(), request.phone(), id);

        driverMapper.updateRequestToEntity(request, entity);
        return driverMapper.entityToDomain(driverRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        findEntityById(id);

        if (assignmentRepository.existsByDriverId(id)) {
            throw new BadRequestException(
                    "Driver is currently assigned to a vehicle. Remove the assignment first."
            );
        }

        driverRepository.deleteById(id);
    }

    private void validateUniqueFields(
            String licenseNumber,
            String phone,
            Long currentDriverId
    ) {
        boolean duplicateLicense = currentDriverId == null
                ? driverRepository.existsByLicenseNumber(licenseNumber.trim())
                : driverRepository.existsByLicenseNumberAndIdNot(
                        licenseNumber.trim(), currentDriverId
                );

        if (duplicateLicense) {
            throw new DuplicateResourceException("License number already exists");
        }

        boolean duplicatePhone = currentDriverId == null
                ? driverRepository.existsByPhone(phone.trim())
                : driverRepository.existsByPhoneAndIdNot(phone.trim(), currentDriverId);

        if (duplicatePhone) {
            throw new DuplicateResourceException("Phone number already exists");
        }
    }

    private DriverEntity findEntityById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Driver not found with ID: " + id));
    }
}
