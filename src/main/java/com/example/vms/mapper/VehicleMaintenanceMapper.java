package com.example.vms.mapper;

import com.example.vms.model.domain.VehicleMaintenance;
import com.example.vms.model.dto.maintenance.CreateVehicleMaintenanceRequest;
import com.example.vms.model.dto.maintenance.UpdateVehicleMaintenanceRequest;
import com.example.vms.persistence.entity.VehicleMaintenanceEntity;
import org.springframework.stereotype.Component;

@Component
public class VehicleMaintenanceMapper {

    public VehicleMaintenance entityToDomain(VehicleMaintenanceEntity entity) {
        return new VehicleMaintenance(
                entity.getId(),
                entity.getVehicle().getId(),
                entity.getServiceDate(),
                entity.getMaintenanceType(),
                entity.getCost(),
                entity.getWorkshopVendor(),
                entity.getNotes()
        );
    }

    public VehicleMaintenanceEntity createRequestToEntity(
            CreateVehicleMaintenanceRequest request
    ) {
        VehicleMaintenanceEntity entity = new VehicleMaintenanceEntity();
        entity.setServiceDate(request.serviceDate());
        entity.setMaintenanceType(request.maintenanceType());
        entity.setCost(request.cost());
        entity.setWorkshopVendor(request.workshopVendor().trim());
        entity.setNotes(normalizeNotes(request.notes()));
        return entity;
    }

    public void updateRequestToEntity(
            UpdateVehicleMaintenanceRequest request,
            VehicleMaintenanceEntity entity
    ) {
        entity.setServiceDate(request.serviceDate());
        entity.setMaintenanceType(request.maintenanceType());
        entity.setCost(request.cost());
        entity.setWorkshopVendor(request.workshopVendor().trim());
        entity.setNotes(normalizeNotes(request.notes()));
    }

    private String normalizeNotes(String notes) {
        return notes == null || notes.isBlank() ? null : notes.trim();
    }
}
