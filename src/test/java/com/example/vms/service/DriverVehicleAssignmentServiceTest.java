package com.example.vms.service;

import com.example.vms.exception.custom.NotFoundException;
import com.example.vms.mapper.DriverMapper;
import com.example.vms.mapper.VehicleMapper;
import com.example.vms.model.domain.Driver;
import com.example.vms.model.domain.Vehicle;
import com.example.vms.persistence.entity.DriverEntity;
import com.example.vms.persistence.entity.DriverVehicleAssignmentEntity;
import com.example.vms.persistence.entity.VehicleEntity;
import com.example.vms.persistence.repository.DriverRepository;
import com.example.vms.persistence.repository.DriverVehicleAssignmentRepository;
import com.example.vms.persistence.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DriverVehicleAssignmentServiceTest {

    @InjectMocks
    private DriverVehicleAssignmentService assignmentService;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private DriverVehicleAssignmentRepository assignmentRepository;

    @Mock
    private DriverMapper driverMapper;

    @Mock
    private VehicleMapper vehicleMapper;

    @Test
    void assign_shouldCreateCurrentAssignment() {
        VehicleEntity vehicle = new VehicleEntity();
        DriverEntity driver = new DriverEntity();
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));
        when(driverRepository.findById(20L)).thenReturn(Optional.of(driver));
        when(assignmentRepository.findByVehicleId(10L)).thenReturn(Optional.empty());
        when(assignmentRepository.findByDriverId(20L)).thenReturn(Optional.empty());
        when(assignmentRepository.saveAndFlush(any(DriverVehicleAssignmentEntity.class)))
                .thenAnswer(invocation -> {
                    DriverVehicleAssignmentEntity saved = invocation.getArgument(0);
                    saved.setId(30L);
                    return saved;
                });

        var result = assignmentService.assign(10L, 20L);

        assertEquals(30L, result.getId());
        assertEquals(20L, result.getDriverId());
        assertEquals(10L, result.getVehicleId());
        verify(assignmentRepository).flush();
        verify(assignmentRepository).saveAndFlush(any(DriverVehicleAssignmentEntity.class));
    }

    @Test
    void assign_shouldReplaceVehicleAndDriverExistingAssignments() {
        VehicleEntity targetVehicle = new VehicleEntity();
        DriverEntity targetDriver = new DriverEntity();
        DriverVehicleAssignmentEntity oldVehicleAssignment =
                new DriverVehicleAssignmentEntity();
        oldVehicleAssignment.setId(1L);
        DriverVehicleAssignmentEntity oldDriverAssignment =
                new DriverVehicleAssignmentEntity();
        oldDriverAssignment.setId(2L);

        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(targetVehicle));
        when(driverRepository.findById(20L)).thenReturn(Optional.of(targetDriver));
        when(assignmentRepository.findByVehicleId(10L))
                .thenReturn(Optional.of(oldVehicleAssignment));
        when(assignmentRepository.findByDriverId(20L))
                .thenReturn(Optional.of(oldDriverAssignment));
        when(assignmentRepository.saveAndFlush(any(DriverVehicleAssignmentEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assignmentService.assign(10L, 20L);

        verify(assignmentRepository).delete(oldVehicleAssignment);
        verify(assignmentRepository).delete(oldDriverAssignment);
        verify(assignmentRepository).flush();
        verify(assignmentRepository).saveAndFlush(any(DriverVehicleAssignmentEntity.class));
    }

    @Test
    void getDriverByVehicleId_shouldReturnAssignedDriver() {
        VehicleEntity vehicle = new VehicleEntity();
        DriverEntity driverEntity = new DriverEntity();
        Driver expected = new Driver();
        DriverVehicleAssignmentEntity assignment = new DriverVehicleAssignmentEntity();
        assignment.setDriver(driverEntity);

        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));
        when(assignmentRepository.findByVehicleId(10L)).thenReturn(Optional.of(assignment));
        when(driverMapper.entityToDomain(driverEntity)).thenReturn(expected);

        assertSame(expected, assignmentService.getDriverByVehicleId(10L));
    }

    @Test
    void getDriverByVehicleId_shouldThrowWhenNoAssignmentExists() {
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(new VehicleEntity()));
        when(assignmentRepository.findByVehicleId(10L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> assignmentService.getDriverByVehicleId(10L));
    }

    @Test
    void getVehicleByDriverId_shouldReturnAssignedVehicle() {
        DriverEntity driver = new DriverEntity();
        VehicleEntity vehicleEntity = new VehicleEntity();
        Vehicle expected = new Vehicle();
        DriverVehicleAssignmentEntity assignment = new DriverVehicleAssignmentEntity();
        assignment.setVehicle(vehicleEntity);

        when(driverRepository.findById(20L)).thenReturn(Optional.of(driver));
        when(assignmentRepository.findByDriverId(20L)).thenReturn(Optional.of(assignment));
        when(vehicleMapper.entityToDomain(vehicleEntity)).thenReturn(expected);

        assertSame(expected, assignmentService.getVehicleByDriverId(20L));
    }

    @Test
    void unassign_shouldDeleteCurrentAssignment() {
        DriverVehicleAssignmentEntity assignment = new DriverVehicleAssignmentEntity();
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(new VehicleEntity()));
        when(assignmentRepository.findByVehicleId(10L)).thenReturn(Optional.of(assignment));

        assignmentService.unassign(10L);

        verify(assignmentRepository).delete(assignment);
    }

    @Test
    void unassign_shouldThrowWhenNoAssignmentExists() {
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(new VehicleEntity()));
        when(assignmentRepository.findByVehicleId(10L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> assignmentService.unassign(10L));
        verify(assignmentRepository, never()).delete(any());
    }
}
