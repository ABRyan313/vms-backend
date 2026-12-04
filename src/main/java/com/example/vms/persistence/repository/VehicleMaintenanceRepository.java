package com.example.vms.persistence.repository;

import com.example.vms.persistence.entity.VehicleMaintenanceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleMaintenanceRepository
        extends JpaRepository<VehicleMaintenanceEntity, Long> {

    List<VehicleMaintenanceEntity>
    findAllByVehicle_IdOrderByServiceDateDescIdDesc(Long vehicleId);

    Optional<VehicleMaintenanceEntity> findByIdAndVehicle_Id(
            Long recordId,
            Long vehicleId
    );
}
