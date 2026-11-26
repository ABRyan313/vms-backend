
package com.example.vms.mapper;

import com.example.vms.model.dto.document.VehicleDocumentResponse;
import com.example.vms.model.enums.DocumentStatus;
import com.example.vms.persistence.entity.VehicleDocumentEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class VehicleDocumentMapper {

    public VehicleDocumentResponse entityToResponse(
            VehicleDocumentEntity entity,
            int expiryWarningDays
    ) {
        LocalDate today = LocalDate.now();
        LocalDate expiryDate = entity.getExpiryDate();

        DocumentStatus status = calculateStatus(
                expiryDate,
                today,
                expiryWarningDays
        );

        Long daysUntilExpiry = expiryDate == null
                ? null
                : ChronoUnit.DAYS.between(today, expiryDate);

        return new VehicleDocumentResponse(
                entity.getId(),
                entity.getVehicle().getId(),
                entity.getDocumentType(),
                entity.getOriginalFilename(),
                entity.getContentType(),
                entity.getFileSize(),
                entity.getIssueDate(),
                expiryDate,
                entity.getUploadedAt(),
                entity.getUpdatedAt(),
                status,
                daysUntilExpiry
        );
    }

    private DocumentStatus calculateStatus(
            LocalDate expiryDate,
            LocalDate today,
            int expiryWarningDays
    ) {
        if (expiryDate == null) {
            return DocumentStatus.UNKNOWN;
        }

        if (expiryDate.isBefore(today)) {
            return DocumentStatus.EXPIRED;
        }

        if (!expiryDate.isAfter(today.plusDays(expiryWarningDays))) {
            return DocumentStatus.EXPIRING_SOON;
        }

        return DocumentStatus.VALID;
    }
}