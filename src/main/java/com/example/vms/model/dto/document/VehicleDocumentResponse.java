
package com.example.vms.model.dto.document;

import com.example.vms.model.enums.DocumentStatus;
import com.example.vms.model.enums.DocumentType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record VehicleDocumentResponse(

        Long id,
        Long vehicleId,
        DocumentType documentType,
        String originalFilename,
        String contentType,
        Long fileSize,
        LocalDate issueDate,
        LocalDate expiryDate,
        LocalDateTime uploadedAt,
        LocalDateTime updatedAt,
        DocumentStatus status,
        Long daysUntilExpiry

) {
}