package com.example.vms.service;

import com.example.vms.exception.custom.DuplicateResourceException;
import com.example.vms.exception.custom.NotFoundException;
import com.example.vms.mapper.VehicleMapper;
import com.example.vms.model.domain.Vehicle;
import com.example.vms.model.dto.CreateVehicleRequest;
import com.example.vms.model.dto.UpdateVehicleRequest;
import com.example.vms.model.enums.VehicleStatus;
import com.example.vms.persistence.entity.VehicleEntity;
import com.example.vms.persistence.repository.VehicleRepository;
import com.example.vms.persistence.repository.DriverVehicleAssignmentRepository;
import com.example.vms.exception.custom.BadRequestException;
import com.example.vms.persistence.specification.VehicleSpecification;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@RequiredArgsConstructor
@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DriverVehicleAssignmentRepository assignmentRepository;
    private final VehicleMapper vehicleMapper;

    @Transactional(readOnly = true)
    public Page<Vehicle> getAll(  Pageable pageable,
                                  String vehicleNumber,
                                  String brand,
                                  String model,
                                  VehicleStatus status) {

        var specification = VehicleSpecification.withFilters(
                vehicleNumber,
                brand,
                model,
                status
        );
        return vehicleRepository.findAll(specification, pageable)
                .map(vehicleMapper::entityToDomain);
    }

    /**
     * Creates a vehicle from the supplied request.
     *
     * @param request the data used to create the vehicle
     * @return the ID of the newly created vehicle
     * @throws DuplicateResourceException if a vehicle with the requested
     *         vehicle number already exists
     */
    public Long create(CreateVehicleRequest request) {

            if (vehicleRepository.existsByVehicleNumber(
                    request.vehicleNumber())) {

                throw new DuplicateResourceException(
                        "Vehicle number already exists"
                );
            }

        var entityToSave = vehicleMapper.createRequestToEntity(request);
        var savedEntity = vehicleRepository.save(entityToSave);
        return savedEntity.getId();
    }

    @Transactional(readOnly = true)
    public Vehicle getById(Long id) {
        var vehicleEntity = this.findEntityById(id);
        return vehicleMapper.entityToDomain(vehicleEntity);
    }


    /**
     * Updates an existing vehicle identified by its ID.
     *
     * <p>Retrieves the vehicle, verifies its existence, checks for duplicate
     * vehicle numbers among other records, and applies the updated details.</p>
     *
     * @param id the unique identifier of the vehicle to update
     * @param request the updated vehicle data
     * @throws NotFoundException if no vehicle exists with the specified ID
     * @throws DuplicateResourceException if another vehicle already uses the
     *         requested vehicle number
     */
    @Transactional
    public Vehicle update(Long id, UpdateVehicleRequest request) {
        var entity = findEntityById(id);

        if (vehicleRepository.existsByVehicleNumberAndIdNot(
                request.vehicleNumber(), id)) {
            throw new DuplicateResourceException(
                    "Vehicle number already exists"
            );
        }

        vehicleMapper.updateRequestToEntity(request, entity);

        var updatedEntity = vehicleRepository.save(entity);

        return vehicleMapper.entityToDomain(updatedEntity);
    }

    @Transactional
    public void delete(Long id) {
        this.findEntityById(id);

        if (assignmentRepository.existsByVehicleId(id)) {
            throw new BadRequestException(
                    "Vehicle currently has an assigned driver. Remove the assignment first."
            );
        }

        vehicleRepository.deleteById(id);
    }

    private VehicleEntity findEntityById(Long id) throws NotFoundException {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException( "Vehicle not found with ID: " + id));
    }
}
