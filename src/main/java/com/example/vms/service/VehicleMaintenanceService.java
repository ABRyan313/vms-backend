package com.example.vms.service;

import com.example.vms.exception.custom.NotFoundException;
import com.example.vms.mapper.VehicleMaintenanceMapper;
import com.example.vms.model.domain.VehicleMaintenance;
import com.example.vms.model.dto.maintenance.CreateVehicleMaintenanceRequest;
import com.example.vms.model.dto.maintenance.UpdateVehicleMaintenanceRequest;
import com.example.vms.persistence.entity.VehicleEntity;
import com.example.vms.persistence.entity.VehicleMaintenanceEntity;
import com.example.vms.persistence.repository.VehicleMaintenanceRepository;
import com.example.vms.persistence.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages maintenance records and maintenance history for vehicles.
 */
@Service
@RequiredArgsConstructor
public class VehicleMaintenanceService {

    private final VehicleMaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleMaintenanceMapper maintenanceMapper;

    /**
     * Records a maintenance event for an existing vehicle.
     *
     * @param vehicleId vehicle that received maintenance
     * @param request maintenance details
     * @return ID of the created maintenance record
     */
    @Transactional
    public Long create(
            Long vehicleId,
            CreateVehicleMaintenanceRequest request
    ) {
        VehicleEntity vehicle = findVehicle(vehicleId);

        VehicleMaintenanceEntity entity =
                maintenanceMapper.createRequestToEntity(request);
        entity.setVehicle(vehicle);

        return maintenanceRepository.save(entity).getId();
    }

    /**
     * Returns the vehicle's complete maintenance history, newest first.
     *
     * @param vehicleId vehicle whose history is requested
     * @return maintenance records ordered by service date descending
     */
    @Transactional(readOnly = true)
    public List<VehicleMaintenance> getHistory(Long vehicleId) {
        findVehicle(vehicleId);

        return maintenanceRepository
                .findAllByVehicle_IdOrderByServiceDateDescIdDesc(vehicleId)
                .stream()
                .map(maintenanceMapper::entityToDomain)
                .toList();
    }

    /**
     * Retrieves one maintenance record belonging to the specified vehicle.
     *
     * @param vehicleId owning vehicle ID
     * @param recordId maintenance record ID
     * @return matching maintenance record
     */
    @Transactional(readOnly = true)
    public VehicleMaintenance getById(Long vehicleId, Long recordId) {
        return maintenanceMapper.entityToDomain(
                findMaintenanceRecord(vehicleId, recordId)
        );
    }

    /**
     * Updates a maintenance record without changing its owning vehicle.
     *
     * @param vehicleId owning vehicle ID
     * @param recordId record to update
     * @param request replacement maintenance details
     * @return updated maintenance record
     */
    @Transactional
    public VehicleMaintenance update(
            Long vehicleId,
            Long recordId,
            UpdateVehicleMaintenanceRequest request
    ) {
        VehicleMaintenanceEntity entity =
                findMaintenanceRecord(vehicleId, recordId);

        maintenanceMapper.updateRequestToEntity(request, entity);

        return maintenanceMapper.entityToDomain(
                maintenanceRepository.save(entity)
        );
    }

    /**
     * Deletes a maintenance record belonging to the specified vehicle.
     *
     * @param vehicleId owning vehicle ID
     * @param recordId record to delete
     */
    @Transactional
    public void delete(Long vehicleId, Long recordId) {
        VehicleMaintenanceEntity entity =
                findMaintenanceRecord(vehicleId, recordId);
        maintenanceRepository.delete(entity);
    }

    private VehicleEntity findVehicle(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new NotFoundException(
                        "Vehicle not found with ID: " + vehicleId
                ));
    }

    private VehicleMaintenanceEntity findMaintenanceRecord(
            Long vehicleId,
            Long recordId
    ) {
        return maintenanceRepository.findByIdAndVehicle_Id(
                recordId,
                vehicleId
        ).orElseThrow(() -> new NotFoundException(
                "Maintenance record not found with ID: " + recordId
                        + " for vehicle ID: " + vehicleId
        ));
    }
}
