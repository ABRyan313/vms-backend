package com.example.vms.service;

import com.example.vms.exception.custom.DuplicateResourceException;
import com.example.vms.exception.custom.NotFoundException;
import com.example.vms.mapper.VehicleMapper;
import com.example.vms.model.domain.Vehicle;
import com.example.vms.model.dto.CreateVehicleRequest;
import com.example.vms.model.dto.UpdateVehicleRequest;
import com.example.vms.persistence.entity.VehicleEntity;
import com.example.vms.persistence.repository.VehicleRepository;
import com.example.vms.persistence.repository.DriverVehicleAssignmentRepository;
import com.example.vms.exception.custom.BadRequestException;
import com.example.vms.model.enums.VehicleStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VehicleServiceTest {

    @InjectMocks
    private VehicleService vehicleService;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private DriverVehicleAssignmentRepository assignmentRepository;

    @Mock
    private VehicleMapper vehicleMapper;


    @Test
    void getAll_shouldReturnMappedPage() {
        Pageable pageable = PageRequest.of(0, 10);

        VehicleEntity entity = new VehicleEntity();
        entity.setId(1L);
        entity.setVehicleNumber("ABC-123");

        Vehicle domain = new Vehicle();
        domain.setId(1L);
        domain.setVehicleNumber("ABC-123");

        Page<VehicleEntity> entityPage =
                new PageImpl<>(List.of(entity), pageable, 1);

        when(vehicleRepository.findAll(
                ArgumentMatchers.<Specification<VehicleEntity>>any(),
                eq(pageable)
        )).thenReturn(entityPage);

        when(vehicleMapper.entityToDomain(entity))
                .thenReturn(domain);

        Page<Vehicle> result = vehicleService.getAll(
                pageable,
                null,
                null,
                null,
                null
        );

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(domain, result.getContent().get(0));

        verify(vehicleRepository).findAll(
                ArgumentMatchers.<Specification<VehicleEntity>>any(),
                eq(pageable)
        );

        verify(vehicleMapper).entityToDomain(entity);
    }

    @Test
    void create_shouldMapRequestAndReturnSavedVehicleId() {
        CreateVehicleRequest request = new CreateVehicleRequest("DHAKA-1234",
                "Toyota",
                "Corolla",
                null);
        VehicleEntity entityToSave = new VehicleEntity();
        VehicleEntity savedEntity = new VehicleEntity();
        savedEntity.setId(42L);

        when(vehicleMapper.createRequestToEntity(request)).thenReturn(entityToSave);
        when(vehicleRepository.save(entityToSave)).thenReturn(savedEntity);

        Long result = vehicleService.create(request);

        assertEquals(42L, result);
        verify(vehicleMapper).createRequestToEntity(request);
        verify(vehicleRepository).save(entityToSave);
    }

    @Test
    void getById_returnsMappedVehicle() throws NotFoundException {
        Long id = 1L;
        VehicleEntity entity = mock(VehicleEntity.class);
        Vehicle vehicle = mock(Vehicle.class);

        when(vehicleRepository.findById(id)).thenReturn(Optional.of(entity));
        when(vehicleMapper.entityToDomain(entity)).thenReturn(vehicle);

        Vehicle result = vehicleService.getById(id);

        assertSame(vehicle, result);
        verify(vehicleMapper).entityToDomain(entity);
    }

    @Test
    void getById_throwsNotFoundExceptionWhenVehicleDoesNotExist() {
        Long id = 1L;
        when(vehicleRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> vehicleService.getById(id));
        verifyNoInteractions(vehicleMapper);
    }

    @Test
    void update_shouldUpdateVehicle_whenVehicleExistsAndNumberIsUnique() {
        // Arrange
        Long id = 1L;

        UpdateVehicleRequest request = new UpdateVehicleRequest(
                "XYZ-999",
                "Honda",
                "Civic",
                null
        );

        VehicleEntity entity = new VehicleEntity();
        entity.setId(id);
        entity.setVehicleNumber("ABC-123");
        entity.setBrand("Toyota");
        entity.setModel("Corolla");
        entity.setStatus(VehicleStatus.ACTIVE);

        Vehicle domain = new Vehicle();
        domain.setId(id);
        domain.setStatus(VehicleStatus.MAINTENANCE);

        when(vehicleRepository.findById(id))
                .thenReturn(Optional.of(entity));

        when(vehicleRepository.existsByVehicleNumberAndIdNot(
                "XYZ-999", id
        )).thenReturn(false);

        when(vehicleMapper.updateRequestToEntity(request, entity))
                .thenReturn(entity);

        when(vehicleRepository.save(entity))
                .thenReturn(entity);

        when(vehicleMapper.entityToDomain(entity))
                .thenReturn(domain);

        // Act
        Vehicle result = vehicleService.update(id, request);

        // Assert
        assertNotNull(result);
        assertEquals(VehicleStatus.MAINTENANCE, result.getStatus());

        verify(vehicleMapper).updateRequestToEntity(request, entity);
        verify(vehicleRepository).save(entity);
        verify(vehicleMapper).entityToDomain(entity);
    }

    @Test
    void update_shouldPreserveExistingStatus_whenRequestStatusIsNull() {
        // Arrange
        Long id = 1L;

        UpdateVehicleRequest request = new UpdateVehicleRequest(
                "XYZ-999",
                "Honda",
                "Civic",
                null
        );

        VehicleEntity entity = new VehicleEntity();
        entity.setId(id);
        entity.setVehicleNumber("ABC-123");
        entity.setStatus(VehicleStatus.MAINTENANCE);

        Vehicle domain = new Vehicle();
        domain.setStatus(VehicleStatus.MAINTENANCE);

        when(vehicleRepository.findById(id))
                .thenReturn(Optional.of(entity));

        when(vehicleRepository.existsByVehicleNumberAndIdNot(
                "XYZ-999", id
        )).thenReturn(false);

        when(vehicleMapper.updateRequestToEntity(request, entity))
                .thenReturn(entity);

        when(vehicleRepository.save(entity))
                .thenReturn(entity);

        when(vehicleMapper.entityToDomain(entity))
                .thenReturn(domain);

        // Act
        Vehicle result = vehicleService.update(id, request);

        // Assert
        assertEquals(VehicleStatus.MAINTENANCE, result.getStatus());

        verify(vehicleMapper).updateRequestToEntity(request, entity);
        verify(vehicleRepository).save(entity);
    }

    @Test
    void update_shouldThrowNotFoundException_whenVehicleDoesNotExist() {
        Long id = 1L;
        UpdateVehicleRequest request = new UpdateVehicleRequest("XYZ-999", "Honda", "Civic", null);

        when(vehicleRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> vehicleService.update(id, request));
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void update_shouldThrowDuplicateResourceException_whenVehicleNumberExistsForAnotherVehicle() {
        Long id = 1L;
        UpdateVehicleRequest request = new UpdateVehicleRequest("XYZ-999", "Honda", "Civic", null);

        VehicleEntity entity = new VehicleEntity();
        entity.setId(id);

        when(vehicleRepository.findById(id)).thenReturn(Optional.of(entity));
        when(vehicleRepository.existsByVehicleNumberAndIdNot("XYZ-999", id)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> vehicleService.update(id, request));
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void delete_shouldDeleteVehicle_whenVehicleExists() throws NotFoundException {
        Long vehicleId = 1L;
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(new VehicleEntity()));
        when(assignmentRepository.existsByVehicleId(vehicleId)).thenReturn(false);

        vehicleService.delete(vehicleId);

        verify(vehicleRepository, times(1)).findById(vehicleId);
        verify(assignmentRepository).existsByVehicleId(vehicleId);
        verify(vehicleRepository, times(1)).deleteById(vehicleId);
    }

    @Test
    void delete_shouldRejectVehicleWithAssignedDriver() {
        Long vehicleId = 1L;
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(new VehicleEntity()));
        when(assignmentRepository.existsByVehicleId(vehicleId)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> vehicleService.delete(vehicleId));

        verify(vehicleRepository, never()).deleteById(anyLong());
    }

    @Test
    void delete_shouldThrowNotFoundException_whenVehicleDoesNotExist() {
        Long vehicleId = 999L;
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> vehicleService.delete(vehicleId));
        verify(vehicleRepository, times(1)).findById(vehicleId);
        verifyNoInteractions(assignmentRepository);
        verify(vehicleRepository, never()).deleteById(anyLong());
    }
}