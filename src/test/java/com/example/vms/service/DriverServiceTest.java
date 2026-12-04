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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {

    @InjectMocks
    private DriverService driverService;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private DriverVehicleAssignmentRepository assignmentRepository;

    @Mock
    private DriverMapper driverMapper;

    @Test
    void getAll_shouldReturnMappedPage() {
        Pageable pageable = PageRequest.of(0, 10);
        DriverEntity entity = new DriverEntity();
        entity.setId(1L);
        Driver domain = new Driver();
        domain.setId(1L);
        Page<DriverEntity> entityPage = new PageImpl<>(List.of(entity), pageable, 1);

        when(driverRepository.findAll(
                ArgumentMatchers.<Specification<DriverEntity>>any(), eq(pageable)
        )).thenReturn(entityPage);
        when(driverMapper.entityToDomain(entity)).thenReturn(domain);

        Page<Driver> result = driverService.getAll(
                pageable, "John", null, DriverStatus.ACTIVE
        );

        assertEquals(1, result.getTotalElements());
        assertEquals(domain, result.getContent().get(0));
        verify(driverMapper).entityToDomain(entity);
    }

    @Test
    void create_shouldSaveDriverAndReturnId() {
        CreateDriverRequest request = createRequest();
        DriverEntity entity = new DriverEntity();
        DriverEntity saved = new DriverEntity();
        saved.setId(10L);

        when(driverRepository.existsByLicenseNumber("DL-100")).thenReturn(false);
        when(driverRepository.existsByPhone("+8801712345678")).thenReturn(false);
        when(driverMapper.createRequestToEntity(request)).thenReturn(entity);
        when(driverRepository.save(entity)).thenReturn(saved);

        assertEquals(10L, driverService.create(request));

        verify(driverRepository).save(entity);
    }

    @Test
    void create_shouldThrowWhenLicenseNumberAlreadyExists() {
        CreateDriverRequest request = createRequest();
        when(driverRepository.existsByLicenseNumber("DL-100")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> driverService.create(request));

        verifyNoInteractions(driverMapper);
        verify(driverRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowWhenPhoneAlreadyExists() {
        CreateDriverRequest request = createRequest();
        when(driverRepository.existsByLicenseNumber("DL-100")).thenReturn(false);
        when(driverRepository.existsByPhone("+8801712345678")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> driverService.create(request));

        verifyNoInteractions(driverMapper);
        verify(driverRepository, never()).save(any());
    }

    @Test
    void getById_shouldReturnMappedDriver() {
        DriverEntity entity = new DriverEntity();
        Driver expected = new Driver();
        when(driverRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(driverMapper.entityToDomain(entity)).thenReturn(expected);

        assertSame(expected, driverService.getById(1L));
    }

    @Test
    void getById_shouldThrowWhenDriverDoesNotExist() {
        when(driverRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> driverService.getById(404L));
        verifyNoInteractions(driverMapper);
    }

    @Test
    void update_shouldUpdateAndReturnDriver() {
        UpdateDriverRequest request = updateRequest();
        DriverEntity entity = new DriverEntity();
        entity.setId(1L);
        Driver expected = new Driver();

        when(driverRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(driverRepository.existsByLicenseNumberAndIdNot("DL-200", 1L))
                .thenReturn(false);
        when(driverRepository.existsByPhoneAndIdNot("+8801712345679", 1L))
                .thenReturn(false);
        when(driverRepository.save(entity)).thenReturn(entity);
        when(driverMapper.entityToDomain(entity)).thenReturn(expected);

        assertSame(expected, driverService.update(1L, request));
        verify(driverMapper).updateRequestToEntity(request, entity);
        verify(driverRepository).save(entity);
    }

    @Test
    void update_shouldThrowWhenLicenseBelongsToAnotherDriver() {
        UpdateDriverRequest request = updateRequest();
        when(driverRepository.findById(1L)).thenReturn(Optional.of(new DriverEntity()));
        when(driverRepository.existsByLicenseNumberAndIdNot("DL-200", 1L))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> driverService.update(1L, request));

        verify(driverRepository, never()).save(any());
    }

    @Test
    void update_shouldThrowWhenPhoneBelongsToAnotherDriver() {
        UpdateDriverRequest request = updateRequest();
        when(driverRepository.findById(1L)).thenReturn(Optional.of(new DriverEntity()));
        when(driverRepository.existsByLicenseNumberAndIdNot("DL-200", 1L))
                .thenReturn(false);
        when(driverRepository.existsByPhoneAndIdNot("+8801712345679", 1L))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> driverService.update(1L, request));

        verify(driverRepository, never()).save(any());
    }

    @Test
    void delete_shouldDeleteUnassignedDriver() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(new DriverEntity()));
        when(assignmentRepository.existsByDriverId(1L)).thenReturn(false);

        driverService.delete(1L);

        verify(driverRepository).deleteById(1L);
    }

    @Test
    void delete_shouldRejectAssignedDriver() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(new DriverEntity()));
        when(assignmentRepository.existsByDriverId(1L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> driverService.delete(1L));

        verify(driverRepository, never()).deleteById(anyLong());
    }

    @Test
    void delete_shouldThrowWhenDriverDoesNotExist() {
        when(driverRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> driverService.delete(404L));

        verifyNoInteractions(assignmentRepository);
        verify(driverRepository, never()).deleteById(anyLong());
    }

    private CreateDriverRequest createRequest() {
        return new CreateDriverRequest(
                "John Doe", "+8801712345678", "john@example.com",
                "DL-100", LocalDate.of(2028, 12, 31),
                "Dhaka", DriverStatus.ACTIVE
        );
    }

    private UpdateDriverRequest updateRequest() {
        return new UpdateDriverRequest(
                "John Doe", "+8801712345679", "john@example.com",
                "DL-200", LocalDate.of(2029, 12, 31),
                "Dhaka", DriverStatus.ACTIVE
        );
    }
}
