package com.example.vms.service;

import com.example.vms.exception.custom.NotFoundException;
import com.example.vms.mapper.DriverMapper;
import com.example.vms.model.domain.Driver;
import com.example.vms.model.domain.DriverVehicleAssignment;
import com.example.vms.model.domain.Vehicle;
import com.example.vms.persistence.entity.DriverVehicleAssignmentEntity;
import com.example.vms.persistence.entity.DriverEntity;
import com.example.vms.persistence.entity.VehicleEntity;
import com.example.vms.persistence.repository.DriverRepository;
import com.example.vms.persistence.repository.DriverVehicleAssignmentRepository;
import com.example.vms.persistence.repository.VehicleRepository;
import com.example.vms.mapper.VehicleMapper;
import lombok.RequiredArgsConstructor;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DriverVehicleAssignmentService {

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverVehicleAssignmentRepository assignmentRepository;
    private final DriverMapper driverMapper;
    private final VehicleMapper vehicleMapper;

    /**
     * Assigns a driver to a vehicle. Existing assignments involving either
     * the requested driver or vehicle are replaced atomically.
     */
    @Transactional
    public DriverVehicleAssignment assign(Long vehicleId, Long driverId) {
        VehicleEntity vehicle = findVehicle(vehicleId);
        DriverEntity driver = findDriver(driverId);

        var vehicleAssignment = assignmentRepository.findByVehicleId(vehicleId);
        var driverAssignment = assignmentRepository.findByDriverId(driverId);

        Long existingVehicleAssignmentId = vehicleAssignment
                .map(DriverVehicleAssignmentEntity::getId)
                .orElse(null);

        vehicleAssignment.ifPresent(assignmentRepository::delete);

        if (driverAssignment.isPresent()
                && !Objects.equals(
                        existingVehicleAssignmentId,
                        driverAssignment.get().getId()
                )) {
            assignmentRepository.delete(driverAssignment.get());
        }

        // Delete the old unique-key rows before inserting the replacement.
        assignmentRepository.flush();

        DriverVehicleAssignmentEntity assignment = new DriverVehicleAssignmentEntity();
        assignment.setDriver(driver);
        assignment.setVehicle(vehicle);
        DriverVehicleAssignmentEntity saved = assignmentRepository.saveAndFlush(assignment);

        return new DriverVehicleAssignment(saved.getId(), driverId, vehicleId);
    }

    @Transactional(readOnly = true)
    public Driver getDriverByVehicleId(Long vehicleId) {
        findVehicle(vehicleId);
        DriverVehicleAssignmentEntity assignment = assignmentRepository
                .findByVehicleId(vehicleId)
                .orElseThrow(() -> new NotFoundException(
                        "No driver is assigned to vehicle ID: " + vehicleId
                ));
        return driverMapper.entityToDomain(assignment.getDriver());
    }

    @Transactional(readOnly = true)
    public Vehicle getVehicleByDriverId(Long driverId) {
        findDriver(driverId);
        DriverVehicleAssignmentEntity assignment = assignmentRepository
                .findByDriverId(driverId)
                .orElseThrow(() -> new NotFoundException(
                        "No vehicle is assigned to driver ID: " + driverId
                ));
        return vehicleMapper.entityToDomain(assignment.getVehicle());
    }

    @Transactional
    public void unassign(Long vehicleId) {
        findVehicle(vehicleId);
        DriverVehicleAssignmentEntity assignment = assignmentRepository
                .findByVehicleId(vehicleId)
                .orElseThrow(() -> new NotFoundException(
                        "No driver is assigned to vehicle ID: " + vehicleId
                ));
        assignmentRepository.delete(assignment);
    }

    private DriverEntity findDriver(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Driver not found with ID: " + id));
    }

    private VehicleEntity findVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vehicle not found with ID: " + id));
    }
}
