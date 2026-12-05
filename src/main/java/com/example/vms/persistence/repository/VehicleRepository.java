package com.example.vms.persistence.repository;

import com.example.vms.model.enums.VehicleStatus;
import com.example.vms.persistence.entity.VehicleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleRepository extends JpaRepository<VehicleEntity, Long>,
                                           JpaSpecificationExecutor<VehicleEntity> {

    boolean existsByVehicleNumber(String vehicleNumber);

    boolean existsByVehicleNumberAndIdNot(
            String vehicleNumber,
            Long id
    );

    long countByStatus(VehicleStatus status);
}