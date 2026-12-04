package com.example.vms.persistence.repository;

import com.example.vms.persistence.entity.DriverVehicleAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DriverVehicleAssignmentRepository
        extends JpaRepository<DriverVehicleAssignmentEntity, Long> {

    Optional<DriverVehicleAssignmentEntity> findByVehicleId(Long vehicleId);

    Optional<DriverVehicleAssignmentEntity> findByDriverId(Long driverId);

    boolean existsByDriverId(Long driverId);

    boolean existsByVehicleId(Long vehicleId);

    void deleteByVehicleId(Long vehicleId);

    void deleteByDriverId(Long driverId);
}
