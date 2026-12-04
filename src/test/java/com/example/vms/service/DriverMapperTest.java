package com.example.vms.mapper;

import com.example.vms.model.dto.driver.CreateDriverRequest;
import com.example.vms.model.dto.driver.UpdateDriverRequest;
import com.example.vms.model.enums.DriverStatus;
import com.example.vms.persistence.entity.DriverEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DriverMapperTest {

    private final DriverMapper mapper = new DriverMapper();

    @Test
    void createRequestToEntity_shouldMapFieldsAndDefaultStatus() {
        CreateDriverRequest request = new CreateDriverRequest(
                "  John Doe  ", " +8801712345678 ", " john@example.com ",
                " DL-123 ", LocalDate.of(2028, 12, 31),
                " Dhaka ", null
        );

        DriverEntity result = mapper.createRequestToEntity(request);

        assertEquals("John Doe", result.getName());
        assertEquals("+8801712345678", result.getPhone());
        assertEquals("john@example.com", result.getEmail());
        assertEquals("DL-123", result.getLicenseNumber());
        assertEquals(LocalDate.of(2028, 12, 31), result.getLicenseExpiryDate());
        assertEquals("Dhaka", result.getAddress());
        assertEquals(DriverStatus.ACTIVE, result.getStatus());
    }

    @Test
    void createRequestToEntity_shouldPreserveExplicitStatus() {
        CreateDriverRequest request = new CreateDriverRequest(
                "John", "123", null, "DL-1",
                LocalDate.of(2028, 1, 1), null, DriverStatus.INACTIVE
        );

        assertEquals(
                DriverStatus.INACTIVE,
                mapper.createRequestToEntity(request).getStatus()
        );
    }

    @Test
    void updateRequestToEntity_shouldUpdateFieldsAndPreserveStatusWhenNull() {
        DriverEntity entity = new DriverEntity();
        entity.setStatus(DriverStatus.INACTIVE);

        UpdateDriverRequest request = new UpdateDriverRequest(
                "Jane", "456", null, "DL-2",
                LocalDate.of(2030, 1, 1), "Chattogram", null
        );

        mapper.updateRequestToEntity(request, entity);

        assertEquals("Jane", entity.getName());
        assertEquals("456", entity.getPhone());
        assertNull(entity.getEmail());
        assertEquals("DL-2", entity.getLicenseNumber());
        assertEquals(LocalDate.of(2030, 1, 1), entity.getLicenseExpiryDate());
        assertEquals("Chattogram", entity.getAddress());
        assertEquals(DriverStatus.INACTIVE, entity.getStatus());
    }

    @Test
    void entityToDomain_shouldMapAllFields() {
        DriverEntity entity = new DriverEntity(
                5L, "John", "123", "john@example.com", "DL-5",
                LocalDate.of(2028, 5, 1), "Dhaka", DriverStatus.ACTIVE
        );

        var result = mapper.entityToDomain(entity);

        assertEquals(5L, result.getId());
        assertEquals("John", result.getName());
        assertEquals("123", result.getPhone());
        assertEquals("john@example.com", result.getEmail());
        assertEquals("DL-5", result.getLicenseNumber());
        assertEquals(LocalDate.of(2028, 5, 1), result.getLicenseExpiryDate());
        assertEquals("Dhaka", result.getAddress());
        assertEquals(DriverStatus.ACTIVE, result.getStatus());
    }
}
