
package com.example.vms.persistence.repository;

import com.example.vms.model.enums.DocumentType;
import com.example.vms.persistence.entity.VehicleDocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleDocumentRepository
        extends JpaRepository<VehicleDocumentEntity, Long> {

    List<VehicleDocumentEntity> findAllByVehicle_Id(Long vehicleId);

    Optional<VehicleDocumentEntity> findByIdAndVehicle_Id(
            Long documentId,
            Long vehicleId
    );

    Optional<VehicleDocumentEntity> findByVehicle_IdAndDocumentType(
            Long vehicleId,
            DocumentType documentType
    );

    List<VehicleDocumentEntity> findAllByExpiryDateBefore(
            LocalDate date
    );

    List<VehicleDocumentEntity> findAllByExpiryDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    long countByExpiryDateIsNull();

    long countByExpiryDateBefore(LocalDate date);

    long countByExpiryDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    long countByExpiryDateAfter(LocalDate date);
}