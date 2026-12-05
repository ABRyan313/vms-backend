package com.example.vms.persistence.repository;

import com.example.vms.persistence.entity.VehicleMaintenanceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    long countByServiceDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(m.cost), 0)
        FROM VehicleMaintenanceEntity m
        WHERE m.serviceDate BETWEEN :startDate AND :endDate
        """)
    BigDecimal sumCostBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(m.cost), 0)
        FROM VehicleMaintenanceEntity m
        """)
    BigDecimal sumAllCost();
}
