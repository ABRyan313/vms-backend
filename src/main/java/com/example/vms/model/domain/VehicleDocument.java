package com.example.vms.model.domain;

import com.example.vms.model.enums.DocumentStatus;
import com.example.vms.model.enums.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class VehicleDocument {
    private Long id;

    private Long vehicleId;

    private DocumentType documentType;

    private String originalFilename;

    private String contentType;

    private Long fileSize;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private LocalDateTime uploadedAt;

    private LocalDateTime updatedAt;

    private DocumentStatus status;

    private Long daysUntilExpiry;
}
