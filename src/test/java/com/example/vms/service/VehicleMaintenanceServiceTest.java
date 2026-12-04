package com.example.vms.service;

import com.example.vms.exception.custom.NotFoundException;
import com.example.vms.mapper.VehicleMaintenanceMapper;
import com.example.vms.model.domain.VehicleMaintenance;
import com.example.vms.model.dto.maintenance.CreateVehicleMaintenanceRequest;
import com.example.vms.model.dto.maintenance.UpdateVehicleMaintenanceRequest;
import com.example.vms.model.enums.MaintenanceType;
import com.example.vms.model.enums.VehicleStatus;
import com.example.vms.persistence.entity.VehicleEntity;
import com.example.vms.persistence.entity.VehicleMaintenanceEntity;
import com.example.vms.persistence.repository.VehicleMaintenanceRepository;
import com.example.vms.persistence.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VehicleMaintenanceServiceTest {

    @Mock
    private VehicleMaintenanceRepository maintenanceRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    private VehicleMaintenanceService maintenanceService;

    private VehicleEntity vehicle;

    private VehicleMaintenanceEntity maintenanceEntity;

    private VehicleMaintenanceMapper maintenanceMapper;

    private final Long VEHICLE_ID = 1L;
    private final Long RECORD_ID = 10L;

    @BeforeEach
    void setUp() {
        maintenanceMapper = new VehicleMaintenanceMapper();

        maintenanceService = new VehicleMaintenanceService(
                maintenanceRepository,
                vehicleRepository,
                maintenanceMapper
        );

        vehicle = new VehicleEntity(
                VEHICLE_ID,
                "DHAKA-METRO-1234",
                "Toyota",
                "Corolla",
                VehicleStatus.ACTIVE
        );

        maintenanceEntity = new VehicleMaintenanceEntity(
                RECORD_ID,
                vehicle,
                LocalDate.now().minusDays(5),
                MaintenanceType.OIL_CHANGE,
                new BigDecimal("2500.00"),
                "ABC Motors",
                "Engine oil replaced"
        );
    }

    // --------------------------------------------------
    // CREATE MAINTENANCE
    // --------------------------------------------------

    /**
     * Test Case 1:
     * Successfully create a maintenance record.
     */
    @Test
    void create_shouldReturnRecordId_whenVehicleExists() {

        CreateVehicleMaintenanceRequest request =
                new CreateVehicleMaintenanceRequest(
                        LocalDate.now().minusDays(5),
                        MaintenanceType.OIL_CHANGE,
                        new BigDecimal("2500.00"),
                        "ABC Motors",
                        "Engine oil replaced"
                );

        when(vehicleRepository.findById(VEHICLE_ID))
                .thenReturn(Optional.of(vehicle));

        when(maintenanceRepository.save(any(VehicleMaintenanceEntity.class)))
                .thenAnswer(invocation -> {
                    VehicleMaintenanceEntity entity =
                            invocation.getArgument(0);
                    entity.setId(RECORD_ID);
                    return entity;
                });

        Long result = maintenanceService.create(VEHICLE_ID, request);

        assertEquals(RECORD_ID, result);

        verify(vehicleRepository).findById(VEHICLE_ID);
        verify(maintenanceRepository).save(any(VehicleMaintenanceEntity.class));
    }

    /**
     * Test Case 2:
     * Reject maintenance creation when vehicle does not exist.
     */
    @Test
    void create_shouldThrowNotFoundException_whenVehicleDoesNotExist() {

        CreateVehicleMaintenanceRequest request =
                new CreateVehicleMaintenanceRequest(
                        LocalDate.now(),
                        MaintenanceType.REPAIR,
                        new BigDecimal("5000.00"),
                        "ABC Motors",
                        null
                );

        when(vehicleRepository.findById(VEHICLE_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> maintenanceService.create(VEHICLE_ID, request)
        );

        verify(maintenanceRepository, never()).save(any());
    }

    // --------------------------------------------------
    // GET MAINTENANCE HISTORY
    // --------------------------------------------------

    /**
     * Test Case 3:
     * Retrieve maintenance history for an existing vehicle.
     */
    @Test
    void getHistory_shouldReturnMaintenanceRecords_whenVehicleExists() {

        when(vehicleRepository.findById(VEHICLE_ID))
                .thenReturn(Optional.of(vehicle));

        when(maintenanceRepository
                .findAllByVehicle_IdOrderByServiceDateDescIdDesc(VEHICLE_ID))
                .thenReturn(List.of(maintenanceEntity));

        List<VehicleMaintenance> result =
                maintenanceService.getHistory(VEHICLE_ID);

        assertNotNull(result);
        assertEquals(1, result.size());

        VehicleMaintenance response = result.get(0);

        assertEquals(RECORD_ID, response.getId());
        assertEquals(VEHICLE_ID, response.getVehicleId());
        assertEquals(MaintenanceType.OIL_CHANGE, response.getMaintenanceType());
        assertEquals(new BigDecimal("2500.00"), response.getCost());
        assertEquals("ABC Motors", response.getWorkshopVendor());

        verify(maintenanceRepository)
                .findAllByVehicle_IdOrderByServiceDateDescIdDesc(VEHICLE_ID);
    }

    /**
     * Test Case 4:
     * Reject history retrieval when vehicle does not exist.
     */
    @Test
    void getHistory_shouldThrowNotFoundException_whenVehicleDoesNotExist() {

        when(vehicleRepository.findById(VEHICLE_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> maintenanceService.getHistory(VEHICLE_ID)
        );

        verify(maintenanceRepository, never())
                .findAllByVehicle_IdOrderByServiceDateDescIdDesc(anyLong());
    }

    // --------------------------------------------------
    // GET MAINTENANCE BY ID
    // --------------------------------------------------

    /**
     * Test Case 5:
     * Retrieve a maintenance record belonging to the vehicle.
     */
    @Test
    void getById_shouldReturnRecord_whenRecordBelongsToVehicle() {

        when(maintenanceRepository.findByIdAndVehicle_Id(
                RECORD_ID, VEHICLE_ID
        )).thenReturn(Optional.of(maintenanceEntity));

        VehicleMaintenance result =
                maintenanceService.getById(VEHICLE_ID, RECORD_ID);

        assertNotNull(result);
        assertEquals(RECORD_ID, result.getId());
        assertEquals(VEHICLE_ID, result.getVehicleId());
        assertEquals(MaintenanceType.OIL_CHANGE, result.getMaintenanceType());

        verify(maintenanceRepository)
                .findByIdAndVehicle_Id(RECORD_ID, VEHICLE_ID);
    }

    /**
     * Test Case 6:
     * Reject retrieval when record does not belong to the vehicle.
     */
    @Test
    void getById_shouldThrowNotFoundException_whenRecordDoesNotBelongToVehicle() {

        when(maintenanceRepository.findByIdAndVehicle_Id(
                RECORD_ID, VEHICLE_ID
        )).thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> maintenanceService.getById(VEHICLE_ID, RECORD_ID)
        );
    }

    // --------------------------------------------------
    // UPDATE MAINTENANCE
    // --------------------------------------------------

    /**
     * Test Case 7:
     * Successfully update an existing maintenance record.
     */
    @Test
    void update_shouldReturnUpdatedRecord_whenRecordExists() {

        UpdateVehicleMaintenanceRequest request =
                new UpdateVehicleMaintenanceRequest(
                        LocalDate.now().minusDays(2),
                        MaintenanceType.REPAIR,
                        new BigDecimal("4500.00"),
                        "XYZ Workshop",
                        "Brake pads replaced"
                );

        when(maintenanceRepository.findByIdAndVehicle_Id(
                RECORD_ID, VEHICLE_ID
        )).thenReturn(Optional.of(maintenanceEntity));

        when(maintenanceRepository.save(any(VehicleMaintenanceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VehicleMaintenance result =
                maintenanceService.update(VEHICLE_ID, RECORD_ID, request);

        assertNotNull(result);
        assertEquals(RECORD_ID, result.getId());
        assertEquals(VEHICLE_ID, result.getVehicleId());
        assertEquals(MaintenanceType.REPAIR, result.getMaintenanceType());
        assertEquals(new BigDecimal("4500.00"), result.getCost());
        assertEquals("XYZ Workshop", result.getWorkshopVendor());
        assertEquals("Brake pads replaced", result.getNotes());

        // Ensure vehicle ownership is unchanged.
        assertEquals(VEHICLE_ID, maintenanceEntity.getVehicle().getId());

        verify(maintenanceRepository).save(maintenanceEntity);
    }

    /**
     * Test Case 8:
     * Reject update when record does not belong to the vehicle.
     */
    @Test
    void update_shouldThrowNotFoundException_whenRecordDoesNotExist() {

        UpdateVehicleMaintenanceRequest request =
                new UpdateVehicleMaintenanceRequest(
                        LocalDate.now(),
                        MaintenanceType.REPAIR,
                        new BigDecimal("3000.00"),
                        "ABC Motors",
                        null
                );

        when(maintenanceRepository.findByIdAndVehicle_Id(
                RECORD_ID, VEHICLE_ID
        )).thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> maintenanceService.update(VEHICLE_ID, RECORD_ID, request)
        );

        verify(maintenanceRepository, never()).save(any());
    }

    // --------------------------------------------------
    // DELETE MAINTENANCE
    // --------------------------------------------------

    /**
     * Test Case 9:
     * Successfully delete an existing maintenance record.
     */
    @Test
    void delete_shouldDeleteRecord_whenRecordExists() {

        when(maintenanceRepository.findByIdAndVehicle_Id(
                RECORD_ID, VEHICLE_ID
        )).thenReturn(Optional.of(maintenanceEntity));

        assertDoesNotThrow(
                () -> maintenanceService.delete(VEHICLE_ID, RECORD_ID)
        );

        verify(maintenanceRepository).delete(maintenanceEntity);
    }

    /**
     * Test Case 10:
     * Reject deletion when record does not belong to the vehicle.
     */
    @Test
    void delete_shouldThrowNotFoundException_whenRecordDoesNotExist() {

        when(maintenanceRepository.findByIdAndVehicle_Id(
                RECORD_ID, VEHICLE_ID
        )).thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> maintenanceService.delete(VEHICLE_ID, RECORD_ID)
        );

        verify(maintenanceRepository, never())
                .delete(any(VehicleMaintenanceEntity.class));
    }
}
