package com.example.vms.mapper;

import com.example.vms.model.domain.Vehicle;
import com.example.vms.model.dto.CreateVehicleRequest;
import com.example.vms.model.dto.UpdateVehicleRequest;
import com.example.vms.model.enums.VehicleStatus;
import com.example.vms.persistence.entity.VehicleEntity;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {

    public Vehicle entityToDomain(VehicleEntity entity) {
        Vehicle domain = new Vehicle();
        BeanUtils.copyProperties(entity, domain);
        return domain;
    }

    public VehicleEntity createRequestToEntity(CreateVehicleRequest request) {
        VehicleEntity entity = new VehicleEntity();
        BeanUtils.copyProperties(request, entity);

        if (entity.getStatus() == null) {
            entity.setStatus(VehicleStatus.ACTIVE);
        }
        return entity;
    }

    public VehicleEntity updateRequestToEntity(UpdateVehicleRequest request, VehicleEntity entity) {

        entity.setVehicleNumber(request.vehicleNumber());
        entity.setBrand(request.brand());
        entity.setModel(request.model());

        if (request.status() != null) {
            entity.setStatus(request.status());
        }
        return entity;
    }
}
